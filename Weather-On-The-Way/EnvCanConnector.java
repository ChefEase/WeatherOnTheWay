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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Environment Canada connector.
 *
 * <p>This is the only active weather connector for Submission 5. City
 * validation and hourly precipitation lookup both use the Environment Canada
 * website; no API key is required.</p>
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
            "<a\\b[^>]*href\\s*=\\s*[\"']([^\"']*/en/location/index\\.html"
                    + "\\?coords=[^\"']*)[\"'][^>]*>(.*?)</a>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern HOURLY_LINK_PATTERN = Pattern.compile(
            "<a\\b[^>]*href\\s*=\\s*[\"']([^\"']*/en/forecast/hourly/index"
                    + "\\.html\\?coords=[^\"']*)[\"']",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern ROW_PATTERN = Pattern.compile(
            "<tr\\b[^>]*>(.*?)</tr>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern DATE_ROW_PATTERN = Pattern.compile(
            "<th\\b[^>]*class\\s*=\\s*[\"'][^\"']*wxo-th-bkg[^\"']*[\"']"
                    + "[^>]*>(.*?)</th>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern TIME_CELL_PATTERN = Pattern.compile(
            "<td\\b[^>]*headers\\s*=\\s*[\"']header1[\"'][^>]*>(.*?)</td>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern PRECIP_CELL_PATTERN = Pattern.compile(
            "<td\\b[^>]*headers\\s*=\\s*[\"']header4[\"'][^>]*>(.*?)</td>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern NUMBER_PATTERN = Pattern.compile("(\\d{1,3})");
    private static final Pattern TAG_PATTERN = Pattern.compile(
            "<[^>]+>", Pattern.DOTALL);
    private static final Pattern NUMERIC_ENTITY_PATTERN = Pattern.compile(
            "&#(x?)([0-9a-fA-F]+);");
    private static final Pattern WHITESPACE_PATTERN = Pattern.compile("\\s+");
    private static final Pattern DIACRITIC_PATTERN = Pattern.compile("\\p{M}+");

    private static final DateTimeFormatter HOURLY_TIME_FORMAT =
            DateTimeFormatter.ofPattern("H:mm", Locale.ENGLISH);

    private static final DateTimeFormatter[] ARRIVAL_DATE_TIME_FORMATS = {
            DateTimeFormatter.ISO_LOCAL_DATE_TIME,
            DateTimeFormatter.ofPattern("yyyy-MM-dd H:mm", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("yyyy-MM-dd H:mm:ss", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("yyyy-MM-dd h:mm a", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("yyyy-MM-dd h:mm:ss a", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("d MMMM yyyy H:mm", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("d MMMM yyyy h:mm a", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("d MMM yyyy H:mm", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("d MMM yyyy h:mm a", Locale.ENGLISH)
    };

    private static final DateTimeFormatter[] ARRIVAL_TIME_FORMATS = {
            DateTimeFormatter.ofPattern("H:mm", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("H:mm:ss", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("h:mm:ss a", Locale.ENGLISH)
    };

    private static final DateTimeFormatter[] FORECAST_DATE_FORMATS = {
            DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH)
    };

    private static final String FORECAST_UNAVAILABLE_PREFIX =
            "Forecast unavailable: ";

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
        return findExactLocationUrl(html, cityName) != null;
    }

    /**
     * Finds the forecast page URL for an exact city match.
     *
     * @param html the search results page
     * @param cityName the city name to find
     * @return the matching location URL, or null when there is no exact match
     */
    private String findExactLocationUrl(String html, String cityName) {
        Matcher link = LOCATION_LINK_PATTERN.matcher(html);

        while (link.find()) {
            String label = cleanText(link.group(2));
            if (matchesCity(cityName, label)) {
                return unescapeHtml(link.group(1));
            }
        }

        return null;
    }

    /**
     * Compares a city name with a label such as "City, PROV".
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
     * Returns the hourly likelihood of precipitation for a city.
     *
     * <p>The city is resolved with the same lookup used by
     * {@link #validateCity(String)}. The hourly forecast table is then read
     * and the row whose date and hour contain the requested arrival time is
     * selected. A 10:30 arrival uses the 10:00 forecast interval. A time-only
     * value uses the next matching hour shown by Environment Canada, which
     * also handles midnight rollover.</p>
     *
     * @param cityName the city name
     * @param time the arrival date/time; ISO and common date/time formats are
     *        accepted, and a time-only value is also allowed
     * @return the probability followed by "chance of rain", or a descriptive
     *         "Forecast unavailable: ..." message when no matching forecast
     *         exists
     * @throws IllegalStateException when Environment Canada cannot be reached
     *         or returns an unexpected page
     */
    @Override
    public String getForecast(String cityName, String time) {
        if (cityName == null || cityName.trim().isEmpty()) {
            return unavailable("a city name is required");
        }
        if (time == null || time.trim().isEmpty()) {
            return unavailable("an arrival date/time is required");
        }

        ArrivalTime arrival;
        try {
            arrival = parseArrivalTime(time.trim());
        } catch (DateTimeParseException ex) {
            return unavailable("could not read arrival date/time \"" + time + "\"");
        }

        String menuHtml = readPage(WEATHER_MENU_URL);
        URL lookupUrl = findCityLookupUrl(menuHtml);
        String lookupAddress = addCityParameter(lookupUrl, cityName.trim());
        String lookupHtml = readPage(lookupAddress);
        String title = extractTitle(lookupHtml);
        String lowerTitle = title.toLowerCase(Locale.ENGLISH);

        String forecastAddress;
        String forecastHtml;

        if (lowerTitle.contains("7 day forecast")) {
            int suffix = lowerTitle.indexOf(" - 7 day forecast");
            String forecastLabel = suffix > 0 ? title.substring(0, suffix) : title;

            if (!matchesCity(cityName, forecastLabel)) {
                return unavailable("Environment Canada did not find the city \""
                        + cityName + "\"");
            }

            forecastAddress = lookupAddress;
            forecastHtml = lookupHtml;
        } else if (lowerTitle.contains("location search results")) {
            String locationLink = findExactLocationUrl(lookupHtml, cityName);

            if (locationLink == null) {
                return unavailable("Environment Canada did not find the city \""
                        + cityName + "\"");
            }

            forecastAddress = resolveUrl(lookupAddress, locationLink);
            forecastHtml = readPage(forecastAddress);
        } else {
            throw new IllegalStateException(
                    "Environment Canada returned an unexpected city lookup page.");
        }

        String hourlyLink = findHourlyForecastUrl(forecastHtml);
        if (hourlyLink == null) {
            return unavailable("no hourly forecast page was found for \""
                    + cityName + "\"");
        }

        String hourlyAddress = resolveUrl(forecastAddress, hourlyLink);
        String hourlyHtml = readPage(hourlyAddress);
        return extractPrecipitation(hourlyHtml, arrival, cityName);
    }

    /**
     * Reads the hourly forecast table and selects the requested interval.
     *
     * @param html the hourly forecast page
     * @param arrival the requested arrival date/time
     * @param cityName the city name used in error messages
     * @return the precipitation result or an unavailable message
     */
    private String extractPrecipitation(String html, ArrivalTime arrival,
            String cityName) {
        Matcher rows = ROW_PATTERN.matcher(html);
        LocalDate currentDate = null;

        while (rows.find()) {
            String row = rows.group(1);
            Matcher dateRow = DATE_ROW_PATTERN.matcher(row);

            if (dateRow.find()) {
                currentDate = parseForecastDate(cleanText(dateRow.group(1)));
                continue;
            }

            Matcher timeCell = TIME_CELL_PATTERN.matcher(row);
            Matcher precipCell = PRECIP_CELL_PATTERN.matcher(row);

            if (currentDate == null || !timeCell.find() || !precipCell.find()) {
                continue;
            }

            LocalTime rowTime = parseForecastTime(cleanText(timeCell.group(1)));
            if (rowTime == null
                    || !matchesArrivalHour(currentDate, rowTime, arrival)) {
                continue;
            }

            Integer probability =
                    parseProbability(cleanText(precipCell.group(1)));
            if (probability == null) {
                return unavailable("Environment Canada did not provide a "
                        + "precipitation probability for " + arrivalLabel(arrival)
                        + " in " + cityName);
            }

            return probability + "% chance of rain";
        }

        return unavailable("no hourly forecast covers " + arrivalLabel(arrival)
                + " for " + cityName);
    }

    /**
     * Finds the hourly forecast link on a city forecast page.
     *
     * @param html the city forecast page
     * @return the hourly forecast URL, or null when no link is present
     */
    private String findHourlyForecastUrl(String html) {
        Matcher link = HOURLY_LINK_PATTERN.matcher(html);

        if (link.find()) {
            return unescapeHtml(link.group(1));
        }

        return null;
    }

    /**
     * Resolves a link found in an Environment Canada page.
     *
     * @param baseAddress the page that contained the link
     * @param link the link to resolve
     * @return the absolute URL
     */
    private String resolveUrl(String baseAddress, String link) {
        try {
            return URI.create(baseAddress).resolve(unescapeHtml(link)).toString();
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException(
                    "Environment Canada returned an invalid forecast link.", ex);
        }
    }

    /**
     * Parses an arrival date/time or a time-only value.
     *
     * @param value the user-supplied value
     * @return the parsed arrival time
     * @throws DateTimeParseException when the value is not a supported format
     */
    private ArrivalTime parseArrivalTime(String value) {
        for (DateTimeFormatter format : ARRIVAL_DATE_TIME_FORMATS) {
            try {
                LocalDateTime dateTime = LocalDateTime.parse(value, format);
                return new ArrivalTime(dateTime.toLocalDate(),
                        dateTime.toLocalTime());
            } catch (DateTimeParseException ex) {
                // Try the next supported format.
            }
        }

        for (DateTimeFormatter format : ARRIVAL_TIME_FORMATS) {
            try {
                return new ArrivalTime(null, LocalTime.parse(value, format));
            } catch (DateTimeParseException ex) {
                // Try the next supported format.
            }
        }

        throw new DateTimeParseException("Unsupported arrival date/time",
                value, 0);
    }

    /**
     * Parses a date row such as "7 December 2026".
     *
     * @param text the date text from the table
     * @return the parsed date, or null when the row is not a recognised date
     */
    private LocalDate parseForecastDate(String text) {
        for (DateTimeFormatter format : FORECAST_DATE_FORMATS) {
            try {
                return LocalDate.parse(text, format);
            } catch (DateTimeParseException ex) {
                // Try the next supported date format.
            }
        }

        return null;
    }

    /**
     * Parses a table time such as "10:00".
     *
     * @param text the time text from the table
     * @return the parsed time, or null when it cannot be read
     */
    private LocalTime parseForecastTime(String text) {
        String value = text.replace('\u00A0', ' ').trim();

        if (value.startsWith("24:")) {
            value = "00:" + value.substring(3);
        }

        try {
            return LocalTime.parse(value, HOURLY_TIME_FORMAT);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    /**
     * Parses a precipitation probability cell.
     *
     * @param text the cell text
     * @return the probability from 0 to 100, or null when it is not available
     */
    private Integer parseProbability(String text) {
        Matcher number = NUMBER_PATTERN.matcher(text);

        if (number.find()) {
            int value = Integer.parseInt(number.group(1));

            if (value >= 0 && value <= 100) {
                return value;
            }
        }

        return null;
    }

    /**
     * Checks whether a table row contains the requested date and hour.
     *
     * @param rowDate the date of the row
     * @param rowTime the time of the row
     * @param arrival the requested arrival
     * @return true when the row is the interval containing the arrival
     */
    private boolean matchesArrivalHour(LocalDate rowDate, LocalTime rowTime,
            ArrivalTime arrival) {
        if (arrival.date != null && !arrival.date.equals(rowDate)) {
            return false;
        }

        return rowTime.getHour() == arrival.time.getHour();
    }

    /**
     * Formats an arrival for an unavailable-forecast message.
     *
     * @param arrival the parsed arrival
     * @return a readable label
     */
    private String arrivalLabel(ArrivalTime arrival) {
        String date = arrival.date == null ? "" : arrival.date + " ";
        return date + arrival.time;
    }

    /**
     * Builds the message used when a forecast cannot be returned.
     *
     * @param reason the reason the forecast is unavailable
     * @return the complete message
     */
    private String unavailable(String reason) {
        return FORECAST_UNAVAILABLE_PREFIX + reason;
    }

    /**
     * A parsed arrival date and time.
     *
     * <p>The date is null when the caller supplied only a time; in that case
     * the first matching hour on the hourly page is used.</p>
     */
    private static final class ArrivalTime {
        private final LocalDate date;
        private final LocalTime time;

        private ArrivalTime(LocalDate date, LocalTime time) {
            this.date = date;
            this.time = time;
        }
    }
}
