import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Stores the forecast information that the UI will display.
 *
 * <p>This class follows the ForecastPlan lifeline used in
 * Subm4_solution.pdf pages 13, 14 and 15. The Trip adds one entry for each
 * city, and then asks this class for a display string.</p>
 *
 * <p>Submission 6: entries keep their city, arrival time, forecast text, and
 * precipitation probability so the coordinator can return structured rows to
 * the UI. A missing probability is stored as {@code -1}; it is never silently
 * treated as 0.</p>
 */
public class ForecastPlan {

    private static final Pattern PROBABILITY_PATTERN =
            Pattern.compile("(\\d{1,3})\\s*%");

    private final ArrayList<Entry> entries;

    /**
     * Creates an empty forecast plan.
     */
    public ForecastPlan() {
        entries = new ArrayList<Entry>();
    }

    /**
     * Adds one forecast entry for a city.
     *
     * <p>This matches the page 13 call
     * {@code addEntry(cityName, time, forecastInfo)}. The precipitation
     * probability is read from the forecast text when one is present.</p>
     *
     * @param cityName the city name
     * @param time the arrival time to display
     * @param forecastInfo the forecast information to display
     */
    public void addEntry(String cityName, String time, String forecastInfo) {
        entries.add(new Entry(cityName, time, forecastInfo,
                parseProbability(forecastInfo)));
    }

    /**
     * Adds one forecast entry with an explicit probability.
     *
     * @param cityName the city name
     * @param time the arrival time to display
     * @param forecastInfo the forecast information to display
     * @param probability the probability from 0 to 100, or -1 when unavailable
     */
    public void addEntry(String cityName, String time, String forecastInfo,
            int probability) {
        entries.add(new Entry(cityName, time, forecastInfo, probability));
    }

    /**
     * Returns the structured entries for the UI.
     *
     * @return a read-only view of the entries
     */
    public List<Entry> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    /**
     * Returns how many entries this plan contains.
     *
     * @return the entry count
     */
    public int size() {
        return entries.size();
    }

    /**
     * Reads the precipitation probability from forecast text.
     *
     * @param forecastInfo the forecast text
     * @return the probability from 0 to 100, or -1 when it is unavailable
     */
    private static int parseProbability(String forecastInfo) {
        if (forecastInfo == null) {
            return -1;
        }

        Matcher number = PROBABILITY_PATTERN.matcher(forecastInfo);

        if (number.find()) {
            int probability = Integer.parseInt(number.group(1));

            if (probability >= 0 && probability <= 100) {
                return probability;
            }
        }

        return -1;
    }

    /**
     * Returns all forecast entries as one display string.
     *
     * <p>This matches the page 14 call {@code toString()}.</p>
     *
     * @return the formatted forecast entries
     */
    @Override
    public String toString() {
        if (entries.isEmpty()) {
            return "No forecast entries.";
        }

        StringBuilder result = new StringBuilder();

        for (Entry entry : entries) {
            result.append(entry.getCityName())
                    .append(" - arrival time ")
                    .append(entry.getArrivalTime())
                    .append(" - ")
                    .append(entry.getForecastInfo())
                    .append("\n");
        }

        return result.toString();
    }

    /**
     * One city's forecast entry.
     */
    public static final class Entry {
        private final String cityName;
        private final String arrivalTime;
        private final String forecastInfo;
        private final int probability;

        private Entry(String cityName, String arrivalTime, String forecastInfo,
                int probability) {
            this.cityName = cityName;
            this.arrivalTime = arrivalTime;
            this.forecastInfo = forecastInfo;
            this.probability = probability;
        }

        /**
         * Returns the city name.
         *
         * @return the city name
         */
        public String getCityName() {
            return cityName;
        }

        /**
         * Returns the calculated arrival time to display.
         *
         * @return the arrival time
         */
        public String getArrivalTime() {
            return arrivalTime;
        }

        /**
         * Returns the weather text for this city.
         *
         * @return the forecast information
         */
        public String getForecastInfo() {
            return forecastInfo;
        }

        /**
         * Returns the precipitation probability.
         *
         * @return the probability from 0 to 100, or -1 when unavailable
         */
        public int getProbability() {
            return probability;
        }

        /**
         * Reports whether a probability is available.
         *
         * @return true when the probability is 0 to 100
         */
        public boolean isAvailable() {
            return probability >= 0;
        }
    }
}
