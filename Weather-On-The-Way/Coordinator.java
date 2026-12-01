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
     * Structural save method from the approved class diagram.
     *
     * @param trip the trip to save
     * @param tripName the trip name
     */
    public void saveTrip(Trip trip, String tripName) {
        // Submission 5 dummy: no storage.
    }

    /**
     * Structural lookup method from the approved class diagram.
     *
     * @param tripName the trip name
     * @return null because no trips are stored yet
     */
    public Trip getTrip(String tripName) {
        // Submission 5 dummy: no trip storage.
        return null;
    }
}
