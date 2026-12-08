import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Stores the forecast results that the UI will display.
 *
 * <p>The trip adds one entry for each city after the origin, and then asks
 * this class for a display string. The class only stores and formats results;
 * it does not contact any weather service or calculate arrival times.</p>
 *
 * <p>Entries stay in the order they are added, which is the trip's city
 * order. Each entry stores the city name, the arrival time, and the
 * precipitation probability supplied by the Coordinator or weather logic.</p>
 */
public class ForecastPlan {

    private final ArrayList<ForecastEntry> forecastEntries;

    /**
     * Creates a new, empty forecast plan.
     */
    public ForecastPlan() {
        forecastEntries = new ArrayList<ForecastEntry>();
    }

    /**
     * Adds one forecast entry for a city.
     *
     * @param cityName the city name
     * @param time the arrival time to display
     * @param forecastInfo the precipitation or forecast information to display
     */
    public void addEntry(String cityName, String time, String forecastInfo) {
        forecastEntries.add(new ForecastEntry(cityName, time, forecastInfo));
    }

    /**
     * Adds one forecast entry using a precipitation probability percentage.
     *
     * @param cityName the city name
     * @param time the arrival time to display
     * @param precipitationProbability the precipitation probability percentage
     */
    public void addEntry(String cityName, String time,
            int precipitationProbability) {
        addEntry(cityName, time, precipitationProbability + "%");
    }

    /**
     * Removes every stored forecast entry.
     */
    public void clear() {
        forecastEntries.clear();
    }

    /**
     * Returns a read-only view of the formatted display entries.
     *
     * @return the formatted forecast entries
     */
    public List<String> getEntries() {
        List<String> entries = new ArrayList<String>();

        for (ForecastEntry entry : forecastEntries) {
            entries.add(entry.toString());
        }

        return Collections.unmodifiableList(entries);
    }

    /**
     * Returns a read-only view of the structured forecast entries.
     *
     * <p>The entries remain in the order they were added, so the Coordinator
     * and UI can rely on the same city order used by the trip.</p>
     *
     * @return the structured forecast entries
     */
    public List<ForecastEntry> getForecastEntries() {
        return Collections.unmodifiableList(forecastEntries);
    }

    /**
     * Returns one formatted display entry.
     *
     * @param index the entry index
     * @return the formatted entry, or null when the index is invalid
     */
    public String getEntry(int index) {
        if (index < 0 || index >= forecastEntries.size()) {
            return null;
        }

        return forecastEntries.get(index).toString();
    }

    /**
     * Returns the number of stored forecast entries.
     *
     * @return the entry count
     */
    public int size() {
        return forecastEntries.size();
    }

    /**
     * Returns all forecast entries as one display string.
     *
     * @return the formatted forecast entries
     */
    @Override
    public String toString() {
        if (forecastEntries.isEmpty()) {
            return "No forecast entries.";
        }

        StringBuilder result = new StringBuilder();

        for (ForecastEntry entry : forecastEntries) {
            result.append(entry);
            result.append('\n');
        }

        return result.toString();
    }

    /**
     * One stored forecast row: city, arrival time, and precipitation.
     */
    public static final class ForecastEntry {

        private final String cityName;
        private final String arrivalTime;
        private final String precipitationProbability;

        /**
         * Creates a forecast entry.
         *
         * @param cityName the city name
         * @param arrivalTime the arrival time to display
         * @param precipitationProbability the precipitation information
         */
        public ForecastEntry(String cityName, String arrivalTime,
                String precipitationProbability) {
            this.cityName = cityName == null ? "" : cityName.trim();
            this.arrivalTime = arrivalTime == null
                    || arrivalTime.trim().isEmpty()
                    ? "Not calculated"
                    : arrivalTime.trim();
            this.precipitationProbability = precipitationProbability == null
                    || precipitationProbability.trim().isEmpty()
                    ? "No forecast available"
                    : precipitationProbability.trim();
        }

        /**
         * Returns the city name for this forecast row.
         *
         * @return the city name
         */
        public String getCityName() {
            return cityName;
        }

        /**
         * Returns the arrival time for this forecast row.
         *
         * @return the arrival time
         */
        public String getArrivalTime() {
            return arrivalTime;
        }

        /**
         * Returns the precipitation information for this forecast row.
         *
         * @return the precipitation probability
         */
        public String getPrecipitationProbability() {
            return precipitationProbability;
        }

        @Override
        public String toString() {
            return cityName + " - arrival time " + arrivalTime
                    + " - " + precipitationProbability;
        }
    }
}
