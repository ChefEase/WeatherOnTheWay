import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Environment Canada connector.
 *
 * <p>This is the only active weather connector for Submission 5. The forecast
 * method still returns a simple hardcoded response. City validation now uses
 * the Environment Canada website to confirm that a forecast page exists; no
 * API key is required.</p>
 */
public class EnvCanConnector extends WebsiteConnector {

    private static final String WEATHER_MENU_URL =
            "https://weather.gc.ca/mainmenu/weather_menu_e.html";
    private static final int CONNECT_TIMEOUT_MILLIS = 10000;
    private static final int READ_TIMEOUT_MILLIS = 15000;
    private static final String USER_AGENT =
            "Mozilla/5.0 (compatible; WeatherOnTheWay/1.0)";

    private static final Pattern FORM_PATTERN = Pattern.compile(
            "<form\\b[^>]*>(.*?)</form>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern ACTION_PATTERN = Pattern.compile(
            "\\baction\\s*=\\s*[\"']([^\"']+)[\"']",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern CITY_INPUT_PATTERN = Pattern.compile(
            "<input\\b[^>]*\\bname\\s*=\\s*[\"']city[\"'][^>]*>",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern TITLE_PATTERN = Pattern.compile(
            "<title[^>]*>(.*?)</title>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern LOCATION_LINK_PATTERN = Pattern.compile(
            "<a\\b[^>]*href\\s*=\\s*[\"'][^\"']*/en/location/index\\.html"
                    + "\\?coords=[^\"']*[\"'][^>]*>(.*?)</a>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern TAG_PATTERN = Pattern.compile(
            "<[^>]+>", Pattern.DOTALL);
    private static final Pattern NUMERIC_ENTITY_PATTERN = Pattern.compile(
            "&#(x?)([0-9a-fA-F]+);");
    private static final Pattern WHITESPACE_PATTERN = Pattern.compile("\\s+");
    private static final Pattern DIACRITIC_PATTERN = Pattern.compile("\\p{M}+");

    /**
     * Checks whether Environment Canada has a forecast page for the city.
     *
     * <p>The method reads the Environment Canada weather menu, finds its city
     * lookup form, submits the entered city, and accepts the city only when
     * the returned forecast title or result link matches that city exactly.
     * No city names are hard-coded.</p>
     *
     * @param cityName the city name to validate
     * @return true when a matching forecast page exists, false when the city
     *         is not found
     * @throws IllegalStateException when the Environment Canada website cannot
     *         be reached or returns an unexpected page
     */
    @Override
    public boolean validateCity(String cityName) {
        if (cityName == null || cityName.trim().isEmpty()) {
            return false;
        }

        String menuHtml = readPage(WEATHER_MENU_URL);
        URL lookupUrl = findCityLookupUrl(menuHtml);
        String address = addCityParameter(lookupUrl, cityName.trim());
        String resultHtml = readPage(address);
        String title = extractTitle(resultHtml);
        String lowerTitle = title.toLowerCase(Locale.ENGLISH);

        if (lowerTitle.contains("7 day forecast")) {
            int suffix = lowerTitle.indexOf(" - 7 day forecast");
            String forecastLabel = suffix > 0 ? title.substring(0, suffix) : title;
            return matchesCity(cityName, forecastLabel);
        }

        if (lowerTitle.contains("location search results")) {
            return hasExactLocationLink(resultHtml, cityName);
        }

        throw new IllegalStateException(
                "Environment Canada returned an unexpected city lookup page.");
    }

    /**
     * Finds the city lookup form on the Environment Canada weather menu.
     *
     * @param menuHtml the weather menu page
     * @return the absolute lookup URL from the form
     * @throws IllegalStateException when the menu has no city lookup form
     */
    private URL findCityLookupUrl(String menuHtml) {
        Matcher forms = FORM_PATTERN.matcher(menuHtml);

        while (forms.find()) {
            String form = forms.group();
            String body = forms.group(1);

            if (!CITY_INPUT_PATTERN.matcher(body).find()) {
                continue;
            }

            Matcher action = ACTION_PATTERN.matcher(form);
            if (action.find()) {
                try {
                    return URI.create(WEATHER_MENU_URL)
                            .resolve(action.group(1)).toURL();
                } catch (IllegalArgumentException | MalformedURLException ex) {
                    throw new IllegalStateException(
                            "Environment Canada returned an invalid city lookup URL.",
                            ex);
                }
            }
        }

        throw new IllegalStateException(
                "The Environment Canada weather menu has no city lookup form.");
    }

    /**
     * Adds the URL-encoded city name to a lookup URL.
     *
     * @param lookupUrl the city lookup URL
     * @param cityName the city name to submit
     * @return the complete lookup URL
     */
    private String addCityParameter(URL lookupUrl, String cityName) {
        String address = lookupUrl.toString();
        String separator = address.indexOf('?') >= 0 ? "&" : "?";
        return address + separator + "city=" + encode(cityName);
    }

    /**
     * URL-encodes a city name as UTF-8.
     *
     * @param value the text to encode
     * @return the encoded text
     */
    private String encode(String value) {
        try {
            return URLEncoder.encode(value, StandardCharsets.UTF_8.name());
        } catch (IOException ex) {
            throw new IllegalStateException("UTF-8 is not available.", ex);
        }
    }

    /**
     * Reads an Environment Canada page as UTF-8.
     *
     * @param address the page address
     * @return the page HTML
     * @throws IllegalStateException when the page cannot be retrieved
     */
    private String readPage(String address) {
        HttpURLConnection connection = null;

        try {
            URL url = URI.create(address).toURL();
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(CONNECT_TIMEOUT_MILLIS);
            connection.setReadTimeout(READ_TIMEOUT_MILLIS);
            connection.setInstanceFollowRedirects(true);
            connection.setRequestProperty("User-Agent", USER_AGENT);
            connection.setRequestProperty("Accept",
                    "text/html,application/xhtml+xml");
            connection.setRequestProperty("Accept-Language", "en-CA,en;q=0.9");

            int status = connection.getResponseCode();
            if (status < 200 || status >= 300) {
                throw new IllegalStateException(
                        "Environment Canada returned HTTP " + status
                        + " for " + address);
            }

            try (InputStream input = connection.getInputStream();
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(input,
                                    StandardCharsets.UTF_8))) {
                StringBuilder html = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    html.append(line).append('\n');
                }

                return html.toString();
            }
        } catch (IOException ex) {
            throw new IllegalStateException(
                    "Could not connect to the Environment Canada website: "
                    + ex.getMessage(), ex);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    /**
     * Extracts the title from an HTML page.
     *
     * @param html the page HTML
     * @return the decoded title, or an empty string when there is no title
     */
    private String extractTitle(String html) {
        Matcher title = TITLE_PATTERN.matcher(html);

        if (title.find()) {
            return unescapeHtml(title.group(1)).trim();
        }

        return "";
    }

    /**
     * Checks the search results for an exact city match.
     *
     * @param html the search results page
     * @param cityName the city name to find
     * @return true when a result link names the requested city
     */
    private boolean hasExactLocationLink(String html, String cityName) {
        Matcher link = LOCATION_LINK_PATTERN.matcher(html);

        while (link.find()) {
            String label = cleanText(link.group(1));
            if (matchesCity(cityName, label)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Compares a city name with a label such as "Moncton, NB".
     *
     * @param cityName the city name entered by the user
     * @param pageLabel the city label from Environment Canada
     * @return true when the names match exactly, ignoring case and accents
     */
    private boolean matchesCity(String cityName, String pageLabel) {
        String wanted = normalise(cityName);
        String label = normalise(pageLabel);

        if (wanted.isEmpty() || label.isEmpty()) {
            return false;
        }

        if (wanted.equals(label)) {
            return true;
        }

        int comma = label.lastIndexOf(',');
        return comma > 0 && wanted.equals(label.substring(0, comma).trim());
    }

    /**
     * Normalises text for city-name comparison.
     *
     * @param text the text to normalise
     * @return lower-case text without accents or repeated whitespace
     */
    private String normalise(String text) {
        String value = text == null ? "" : text.trim();
        value = Normalizer.normalize(value, Normalizer.Form.NFD);
        value = DIACRITIC_PATTERN.matcher(value).replaceAll("");
        value = WHITESPACE_PATTERN.matcher(value).replaceAll(" ");
        return value.toLowerCase(Locale.ENGLISH);
    }

    /**
     * Removes HTML tags and decodes entities from a link label.
     *
     * @param html the link contents
     * @return plain text
     */
    private String cleanText(String html) {
        String text = TAG_PATTERN.matcher(html).replaceAll("");
        return WHITESPACE_PATTERN.matcher(unescapeHtml(text)).replaceAll(" ")
                .trim();
    }

    /**
     * Decodes the HTML entities used in city names and page titles.
     *
     * @param text the text to decode
     * @return the decoded text
     */
    private String unescapeHtml(String text) {
        Matcher numeric = NUMERIC_ENTITY_PATTERN.matcher(text);
        StringBuffer decoded = new StringBuffer();

        while (numeric.find()) {
            int radix = numeric.group(1).isEmpty() ? 10 : 16;
            String replacement = numeric.group();

            try {
                int codePoint = Integer.parseInt(numeric.group(2), radix);
                replacement = new String(Character.toChars(codePoint));
            } catch (IllegalArgumentException ex) {
                // Keep the original entity when the code point is invalid.
            }

            numeric.appendReplacement(decoded,
                    Matcher.quoteReplacement(replacement));
        }

        numeric.appendTail(decoded);

        return decoded.toString()
                .replace("&nbsp;", " ")
                .replace("&quot;", "\"")
                .replace("&apos;", "'")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&amp;", "&");
    }

    /**
     * Returns hardcoded forecast information.
     *
     * <p>The required Submission 5 cities are included here. No real weather
     * data is retrieved.</p>
     *
     * @param cityName the city name
     * @param time the time to check
     * @return a hardcoded forecast string
     */
    @Override
    public String getForecast(String cityName, String time) {
        if ("Moncton".equalsIgnoreCase(cityName)) {
            return "30% chance of rain";
        }
        if ("Halifax".equalsIgnoreCase(cityName)) {
            return "10% chance of rain";
        }
        return "0% chance of rain";
    }
}
