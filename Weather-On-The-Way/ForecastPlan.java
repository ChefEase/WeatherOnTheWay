import java.util.ArrayList;

/**
 * Stores the forecast information that the UI will display.
 *
 * <p>This class follows the ForecastPlan lifeline used in
 * Subm4_solution.pdf pages 13, 14 and 15. The Trip adds one entry for each
 * city, and then asks this class for a display string.</p>
 *
 * <p>Submission 5: the entries are dummy display strings. No real weather
 * retrieval, percentage calculation, arrival-time calculation, or
 * persistence is performed here.</p>
 */
public class ForecastPlan {

    private ArrayList<String> forecastEntries;

    /**
     * Creates an empty forecast plan.
     */
    public ForecastPlan() {
        forecastEntries = new ArrayList<String>();
    }

    /**
     * Adds one forecast entry for a city.
     *
     * <p>This matches the page 13 call
     * {@code addEntry(cityName, time, forecastInfo)}.</p>
     *
     * @param cityName the city name
     * @param time the time to display
     * @param forecastInfo the forecast information to display
     */
    public void addEntry(String cityName, String time, String forecastInfo) {
        String entry = cityName + " - arrival time " + time
                + " - " + forecastInfo;
        forecastEntries.add(entry);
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
        if (forecastEntries.isEmpty()) {
            return "No forecast entries.";
        }

        StringBuilder result = new StringBuilder();
        for (String entry : forecastEntries) {
            result.append(entry);
            result.append("\n");
        }
        return result.toString();
    }
}
