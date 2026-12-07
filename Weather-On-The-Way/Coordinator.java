import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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
    private final Map<String, RouteData> savedTrips = new HashMap<>();
    private String lastForecastError;

    private static final DateTimeFormatter ARRIVAL_FORMAT =
            DateTimeFormatter.ofPattern("h:mm a", Locale.US);
    private static final Pattern PERCENT_PATTERN = Pattern.compile("(\\d+)\\s*%");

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
     * Saves the supplied route so it can be restored later in this session.
     *
     * <p>This mirrors the SAVE TRIP sequence from page 7. File reading and
     * writing are intentionally out of scope for Submission 5, so the route is
     * kept in memory only. Saving a route does not require a forecast.</p>
     *
     * @param fileName the name entered by the user
     * @param route the current route information collected by the UI
     * @return {@code null} on success, otherwise an error message for the UI
     */
    public String saveTrip(String fileName, RouteData route) {
        if (isBlank(fileName)) {
            return "Trip filename is required.";
        }
        if (route == null) {
            return "Trip information is required.";
        }
        if (isBlank(route.getOrigin())) {
            return "Starting city is required before saving.";
        }
        if (isBlank(route.getDestination())) {
            return "Destination is required before saving.";
        }
        if (route.getFinalTravelMinutes() <= 0) {
            return "Travel duration must be greater than 0 before saving.";
        }

        savedTrips.put(fileName.trim(), route);
        return null;
    }

    /**
     * Loads a route previously saved in this session.
     *
     * <p>This mirrors the LOAD TRIP sequence from page 8. No file is read; the
     * route comes from the in-memory save store.</p>
     *
     * @param fileName the name entered by the user
     * @return the saved route, or {@code null} if no route has that name
     */
    public RouteData loadTrip(String fileName) {
        if (isBlank(fileName)) {
            return null;
        }
        return savedTrips.get(fileName.trim());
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
     * Generates weather-plan rows for the current trip.
     *
     * <p>The arrival time for each city is calculated from the selected
     * departure date/time, the travel time of each leg, and the stop duration
     * at the preceding city. The precipitation probability is parsed from the
     * Environment Canada response.</p>
     *
     * <p>If the trip has no cities, or the Environment Canada connection
     * fails, an empty list is returned and {@link #getLastForecastError()}
     * describes the failure for the UI.</p>
     *
     * @param startTime user-selected departure date and time
     * @return calculated weather-plan rows for the UI to display
     */
    public List<WeatherEntry> getForecast(LocalDateTime startTime) {
        lastForecastError = null;

        if (startTime == null) {
            lastForecastError = "A departure date and time are required.";
            return new ArrayList<WeatherEntry>();
        }
        if (currentTrip == null) {
            lastForecastError = "No trip has been initialized.";
            return new ArrayList<WeatherEntry>();
        }

        List<City> cities = currentTrip.getCities();
        List<RouteSegment> segments = currentTrip.getRouteSegments();

        if (cities.isEmpty()) {
            lastForecastError = "No forecast is available for this trip.";
            return new ArrayList<WeatherEntry>();
        }

        List<WeatherEntry> entries = new ArrayList<WeatherEntry>();
        LocalDateTime arrival = startTime;

        for (int i = 0; i < cities.size(); i++) {
            City city = cities.get(i);

            if (i > 0) {
                City previous = cities.get(i - 1);
                arrival = arrival.plusMinutes(previous.getStopDuration());

                if (i - 1 < segments.size()) {
                    arrival = arrival.plusMinutes(segments.get(i - 1).getTravelTime());
                }
            }

            String forecastText;
            try {
                forecastText = envCanConnector.getForecast(
                        city.getName(), arrival.format(ARRIVAL_FORMAT));
            } catch (RuntimeException ex) {
                lastForecastError =
                        "The Environment Canada connection failed. Please try again.";
                return new ArrayList<WeatherEntry>();
            }

            int rainChance = parsePercent(forecastText);
            if (rainChance < 0) {
                lastForecastError = "The Environment Canada connection returned no usable forecast.";
                return new ArrayList<WeatherEntry>();
            }

            entries.add(new WeatherEntry(
                    city.getName(),
                    arrival.format(ARRIVAL_FORMAT),
                    rainChance));
        }

        return entries;
    }

    /**
     * Returns the error from the most recent forecast request.
     *
     * @return the error message, or {@code null} when the request succeeded
     */
    public String getLastForecastError() {
        return lastForecastError;
    }

    private int parsePercent(String forecastText) {
        if (forecastText == null) {
            return -1;
        }
        Matcher matcher = PERCENT_PATTERN.matcher(forecastText);
        if (!matcher.find()) {
            return -1;
        }
        return Integer.parseInt(matcher.group(1));
    }

    /**
     * One intermediate city captured for saving/loading.
     *
     * <p>Keeps the city name, the travel time to that city, and the stop
     * duration at that city.</p>
     */
    public static final class RouteStop {
        private final String cityName;
        private final int travelMinutes;
        private final int stopMinutes;

        public RouteStop(String cityName, int travelMinutes, int stopMinutes) {
            this.cityName = cityName;
            this.travelMinutes = travelMinutes;
            this.stopMinutes = stopMinutes;
        }

        public String getCityName() {
            return cityName;
        }

        public int getTravelMinutes() {
            return travelMinutes;
        }

        public int getStopMinutes() {
            return stopMinutes;
        }
    }

    /**
     * Route information passed between the UI and the Coordinator for
     * saving and loading.
     *
     * <p>The ordered stop list preserves intermediate cities in entered order,
     * along with each city's travel and stop durations.</p>
     */
    public static final class RouteData {
        private final String origin;
        private final String destination;
        private final int finalTravelMinutes;
        private final List<RouteStop> stops;

        public RouteData(String origin, String destination, int finalTravelMinutes,
                List<RouteStop> stops) {
            this.origin = origin;
            this.destination = destination;
            this.finalTravelMinutes = finalTravelMinutes;
            this.stops = stops == null
                    ? new ArrayList<RouteStop>()
                    : new ArrayList<RouteStop>(stops);
        }

        public String getOrigin() {
            return origin;
        }

        public String getDestination() {
            return destination;
        }

        public int getFinalTravelMinutes() {
            return finalTravelMinutes;
        }

        public List<RouteStop> getStops() {
            return new ArrayList<RouteStop>(stops);
        }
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
