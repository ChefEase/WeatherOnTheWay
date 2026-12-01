import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Coordinates the JavaFX UI and the model classes.
 *
 * <p>This follows the coordinator lifeline used in Subm4_solution.pdf and
 * keeps the methods required by the existing JavaFX UI. Submission 5: every
 * operation is a dummy. There is no real trip management, calculation,
 * storage, external request, or sequence validation.</p>
 */
public class Coordinator {

    private Trip currentTrip;
    private EnvCanConnector envCanConnector;
    private WeatherNetworkConnector weatherNetworkConnector;

    /**
     * Creates the coordinator and its structural connector objects.
     *
     * <p>This follows the INIT sequence on page 2, but no website connection
     * is made.</p>
     */
    public Coordinator() {
        currentTrip = null;
        envCanConnector = new EnvCanConnector();
        weatherNetworkConnector = new WeatherNetworkConnector();
    }

    /**
     * Dummy trip initialisation used by the existing JavaFX UI.
     *
     * @param startCity the starting city entered in the UI
     * @param destCity the destination city entered in the UI
     * @return a dummy message for the UI
     */
    public String initTrip(String startCity, String destCity) {
        return "Coordinator received trip: " + startCity + " -> " + destCity + ".";
    }

    /**
     * Dummy stop update used by the existing JavaFX UI.
     *
     * @param stopCity the stop city entered in the UI
     * @param stopMinutes the stop duration in minutes
     * @return a dummy message for the UI
     */
    public String addStop(String stopCity, int stopMinutes) {
        return "Coordinator received stop: " + stopCity
                + " (" + stopMinutes + " min stop).";
    }

    /**
     * Dummy version of the START TRIP sequence from page 3.
     *
     * @param name the trip name
     */
    public void startTrip(String name) {
        // Submission 5 dummy: no real Trip object is created or stored.
    }

    /**
     * Dummy version of the ADD ORIGIN CITY sequence from page 4.
     *
     * @param cityName the starting city name
     */
    public void addOrigin(String cityName) {
        // Submission 5 dummy: no real city management.
    }

    /**
     * Dummy version of the ADD CITY sequence from page 5.
     *
     * @param cityName the city name
     * @param travelTime the travel time for the leg
     * @param timeZoneChange the time-zone change for the leg
     */
    public void addCity(String cityName, int travelTime, int timeZoneChange) {
        // Submission 5 dummy: no real route management.
    }

    /**
     * Dummy version of the REQUEST FORECAST sequence from page 11.
     *
     * @param startTime the requested start time
     * @return the hardcoded Submission 5 forecast plan
     */
    public String getForecast(String startTime) {
        ForecastPlan plan = new ForecastPlan();

        // Submission 5 dummy plan: the times are fixed display values and
        // the forecast text comes from the hardcoded Environment Canada
        // connector. No arrival-time or weather calculation is performed.
        plan.addEntry("Moncton", "10:30 AM",
                envCanConnector.getForecast("Moncton", startTime));
        plan.addEntry("Halifax", "1:20 PM",
                envCanConnector.getForecast("Halifax", startTime));

        return plan.toString();
    }

    /**
     * Dummy version of the SAVE TRIP sequence from page 7.
     */
    public void saveTrip() {
        // Submission 5 dummy: no file storage.
    }

    /**
     * Dummy version of the LOAD TRIP sequence from page 8.
     *
     * @param tripName the trip name
     * @return a dummy message
     */
    public String loadTrip(String tripName) {
        // Submission 5 dummy: no file loading.
        return "Trip loading is not implemented yet.";
    }

    /**
     * Dummy version of the REVERSE TRIP sequence from page 9.
     */
    public void reverseTrip() {
        // Submission 5 dummy: reversing is not implemented.
    }

    /**
     * Dummy version of the SPECIFY % VARIABILITY sequence from page 10.
     *
     * @param var the variability percentage
     */
    public void setPercVar(float var) {
        // Submission 5 dummy: variability is not implemented.
    }

    /**
     * Dummy destination update used by the final-destination UI.
     *
     * <p>Mirrors the ADD CITY sequence with the time-zone parameter removed,
     * because time zones are out of scope for this submission.</p>
     *
     * @param cityName user-entered destination city
     * @param travelTime travel duration to the destination, in hours
     * @return a dummy response for the UI to display
     */
    public String addCity(String cityName, double travelTime) {
        return "Coordinator received destination: " + cityName
                + " (" + travelTime + " h away).";
    }

    /**
     * Dummy weather-plan request used by the Generate Weather Plan button.
     *
     * <p>Mirrors the REQUEST FORECAST FOR TRIP sequence call
     * {@code getForecast(startTime)}. The returned rows are fixed dummy data;
     * no forecast is generated, no arrival times are calculated, and no API is
     * contacted.</p>
     *
     * @param startTime user-selected departure date and time
     * @return dummy weather-plan rows for the UI to display
     */
    public List<WeatherEntry> getForecast(LocalDateTime startTime) {
        List<WeatherEntry> entries = new ArrayList<>();
        entries.add(new WeatherEntry("Moncton", "10:30 AM", 30));
        entries.add(new WeatherEntry("Halifax", "1:20 PM", 10));
        return entries;
    }

    /**
     * One read-only row in the weather-plan results table.
     *
     * <p>This is a simple transfer type for the current dummy response. It does
     * not calculate, store, or fetch weather data.</p>
     */
    public static final class WeatherEntry {
        private final String cityName;
        private final String arrivalTime;
        private final int rainChancePercent;

        public WeatherEntry(String cityName, String arrivalTime, int rainChancePercent) {
            this.cityName = cityName;
            this.arrivalTime = arrivalTime;
            this.rainChancePercent = rainChancePercent;
        }

        public String getCityName() {
            return cityName;
        }

        public String getArrivalTime() {
            return arrivalTime;
        }

        public int getRainChancePercent() {
            return rainChancePercent;
        }
    }

}
