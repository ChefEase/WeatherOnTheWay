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
     * Initializes a new trip.
     *
     * <p>This only creates the trip object. The starting city, intermediate
     * cities, stops, and destination are added afterwards in entered order, so
     * initializing the trip does not discard cities the UI has already
     * collected.</p>
     *
     * @param startCity the starting city entered in the UI
     * @param destCity the destination city entered in the UI
     * @return {@code null} on success, otherwise an error message for the UI
     */
    public String initTrip(String startCity, String destCity) {
        if (isBlank(startCity)) {
            return "Starting city is required.";
        }
        if (isBlank(destCity)) {
            return "Destination city is required.";
        }

        currentTrip = new Trip(startCity + " to " + destCity);
        return null;
    }

    /**
     * Adds the starting city to the current trip.
     *
     * @param cityName the starting city name
     * @return {@code null} on success, otherwise an error message for the UI
     */
    public String addOrigin(String cityName) {
        if (currentTrip == null) {
            return "Trip has not been initialized.";
        }
        if (isBlank(cityName)) {
            return "Starting city is required.";
        }

        currentTrip.addOrigin(cityName);
        return null;
    }

    /**
     * Adds an intermediate city or the destination to the current trip.
     *
     * @param cityName the city name
     * @param travelTime the travel time for the leg, in minutes
     * @param timeZoneChange the time-zone change for the leg
     * @return {@code null} on success, otherwise an error message for the UI
     */
    public String addCity(String cityName, int travelTime, int timeZoneChange) {
        if (currentTrip == null) {
            return "Trip has not been initialized.";
        }
        if (isBlank(cityName)) {
            return "City name is required.";
        }
        if (travelTime <= 0) {
            return "Travel duration must be greater than 0.";
        }

        currentTrip.addCity(cityName, travelTime, timeZoneChange);
        return null;
    }

    /**
     * Adds a stop duration to the current trip.
     *
     * @param stopCity the city that has the stop
     * @param stopMinutes the stop duration in minutes
     * @return {@code null} on success, otherwise an error message for the UI
     */
    public String addStop(String stopCity, int stopMinutes) {
        if (currentTrip == null) {
            return "Trip has not been initialized.";
        }
        if (isBlank(stopCity)) {
            return "Stop city is required.";
        }
        if (stopMinutes < 0) {
            return "Stop duration cannot be negative.";
        }

        currentTrip.addStop(stopCity, stopMinutes);
        return null;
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
     * Convenience destination update used by the final-destination UI.
     *
     * <p>Mirrors the ADD CITY sequence with the time-zone parameter removed,
     * because time zones are out of scope for this submission.</p>
     *
     * @param cityName user-entered destination city
     * @param travelTime travel duration to the destination, in hours
     * @return {@code null} on success, otherwise an error message for the UI
     */
    public String addCity(String cityName, double travelTime) {
        if (!Double.isFinite(travelTime) || travelTime <= 0) {
            return "Travel duration must be greater than 0.";
        }

        int travelMinutes = (int) Math.round(travelTime * 60);
        if (travelMinutes <= 0) {
            return "Travel duration must be at least 1 minute.";
        }

        return addCity(cityName, travelMinutes, 0);
    }

    private boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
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
