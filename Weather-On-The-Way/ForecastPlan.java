import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Stores the forecast results that the UI will display.
 *
 * <p>The trip adds one entry for each city after the origin, and then asks
 * this class for a display string. The class only stores and formats results;
 * it does not contact any weather service.</p>
 */
public class ForecastPlan {

    private final ArrayList<String> forecastEntries;

    /**
     * Creates an empty forecast plan.
     */
    public ForecastPlan() {
        forecastEntries = new ArrayList<String>();
    }

    /**
     * Adds one forecast entry for a city.
     *
     * @param cityName the city name
     * @param time the arrival time to display
     * @param forecastInfo the forecast information to display
     */
    public void addEntry(String cityName, String time, String forecastInfo) {
        String name = cityName == null ? "" : cityName.trim();
        String arrival = time == null || time.trim().isEmpty()
                ? "Not calculated"
                : time.trim();
        String forecast = forecastInfo == null || forecastInfo.trim().isEmpty()
                ? "No forecast available"
                : forecastInfo.trim();

        forecastEntries.add(name + " - arrival time " + arrival
                + " - " + forecast);
    }

    /**
     * Removes every stored forecast entry.
     */
    public void clear() {
        forecastEntries.clear();
    }

    /**
     * Returns a read-only view of the stored entries.
     *
     * @return the forecast entries
     */
    public List<String> getEntries() {
        return Collections.unmodifiableList(forecastEntries);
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
        for (String entry : forecastEntries) {
            result.append(entry);
            result.append('\n');
        }
        return result.toString();
    }
}
