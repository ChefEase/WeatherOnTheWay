import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Coordinates the JavaFX UI and the model classes.
 *
 * <p>This follows the coordinator lifeline used in Subm4_solution.pdf and
 * keeps the methods required by the existing JavaFX UI. Submission 6: trip
 * start-up, origin/city/stop operations, city validation, text-file
 * save/load, and real forecast generation are wired to the model and
 * connector.</p>
 */
public class Coordinator {

    private Trip currentTrip;
    private EnvCanConnector envCanConnector;
    private WeatherNetworkConnector weatherNetworkConnector;
    private final Map<String, RouteData> savedTrips = new HashMap<>();
    private String lastForecastError;
    private String lastLoadError;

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

        currentTrip = new Trip(startCity.trim() + " to " + destCity.trim());
        return null;
    }

    /**
     * Starts a new trip and makes it the current trip.
     *
     * <p>This matches the START TRIP sequence from page 3. A fresh
     * {@link Trip} replaces any previous trip, so cities from an earlier trip
     * cannot leak into the new one.</p>
     *
     * @param name the trip name
     * @throws IllegalArgumentException when the name is null or blank
     */
    public void startTrip(String name) {
        if (isBlank(name)) {
            throw new IllegalArgumentException("A trip name is required.");
        }

        currentTrip = new Trip(name.trim());
    }

    /**
     * Adds and validates the starting city of the current trip.
     *
     * <p>This matches the ADD ORIGIN CITY sequence from page 4. The connector
     * performs the website lookup, while this method decides whether the city
     * may be added to the trip.</p>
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
        if (currentTrip.getCityCount() > 0) {
            return "The current trip already has an origin city.";
        }

        try {
            if (!envCanConnector.validateCity(cityName.trim())) {
                return "Invalid city: " + cityName + ".";
            }
        } catch (RuntimeException ex) {
            return "Could not validate " + cityName + ": " + ex.getMessage();
        }

        currentTrip.addOrigin(cityName.trim());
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
        if (currentTrip.getCityCount() == 0) {
            return "Add an origin city first.";
        }
        if (isBlank(cityName)) {
            return "City name is required.";
        }
        if (travelTime <= 0) {
            return "Travel duration must be greater than 0.";
        }

        try {
            if (!envCanConnector.validateCity(cityName.trim())) {
                return "Invalid city: " + cityName + ".";
            }
        } catch (RuntimeException ex) {
            return "Could not validate " + cityName + ": " + ex.getMessage();
        }

        currentTrip.addCity(cityName.trim(), travelTime, timeZoneChange);
        return null;
    }

    /**
     * Convenience destination update used by the final-destination UI.
     *
     * <p>Mirrors the ADD CITY sequence with the time-zone parameter removed.
     * Travel hours are converted to whole minutes exactly once.</p>
     *
     * @param cityName user-entered destination city
     * @param travelTime travel duration to the destination, in hours
     * @return {@code null} on success, otherwise an error message for the UI
     */
    public String addCity(String cityName, double travelTime) {
        if (!Double.isFinite(travelTime) || travelTime <= 0) {
            return "Travel duration must be greater than 0.";
        }

        int travelMinutes = (int) Math.round(travelTime * 60.0);

        if (travelMinutes <= 0) {
            return "Travel duration must be at least 1 minute.";
        }

        return addCity(cityName, travelMinutes, 0);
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
        if (!currentTrip.addStop(stopCity.trim(), stopMinutes)) {
            return "City not found in the trip: " + stopCity + ".";
        }

        return null;
    }

    /**
     * Generates the forecast plan for the current trip.
     *
     * <p>This matches the REQUEST FORECAST sequence from page 11. Arrival
     * times are calculated first, then Environment Canada is asked for every
     * city's forecast. The number of cities comes from the trip itself.</p>
     *
     * @param startTime the requested start time
     * @return the prepared forecast plan, or a failure message
     */
    public String getForecast(String startTime) {
        if (currentTrip == null) {
            return "Start a trip first.";
        }

        try {
            ForecastPlan plan = currentTrip.generateForecastPlan(startTime,
                    0f, envCanConnector);
            return plan.toString();
        } catch (RuntimeException ex) {
            return "Could not generate forecast: " + ex.getMessage();
        }
    }

    /**
     * Generates the weather-plan rows used by the JavaFX UI.
     *
     * <p>The rows now come from the trip's calculated arrival times and live
     * Environment Canada forecasts. If a city's forecast is unavailable, its
     * row is still returned with a {@code -1} probability and an
     * {@code "Unavailable"} display value, never a false 0%.</p>
     *
     * @param startTime user-selected departure date and time
     * @return one row per city, or an empty list when forecasting is not
     *         possible
     */
    public List<WeatherEntry> getForecast(LocalDateTime startTime) {
        lastForecastError = null;
        List<WeatherEntry> entries = new ArrayList<WeatherEntry>();

        if (startTime == null) {
            lastForecastError = "A departure date and time are required.";
            return entries;
        }
        if (currentTrip == null) {
            lastForecastError = "No trip has been initialized.";
            return entries;
        }
        if (currentTrip.getCityCount() == 0) {
            lastForecastError = "No forecast is available for this trip.";
            return entries;
        }

        try {
            ForecastPlan plan = currentTrip.generateForecastPlan(
                    startTime.toString(), 0f, envCanConnector);

            for (ForecastPlan.Entry entry : plan.getEntries()) {
                entries.add(new WeatherEntry(entry.getCityName(),
                        entry.getArrivalTime(), entry.getProbability(),
                        entry.getForecastInfo()));
            }
        } catch (RuntimeException ex) {
            lastForecastError = "The forecast could not be generated: "
                    + ex.getMessage();
            return new ArrayList<WeatherEntry>();
        }

        if (entries.isEmpty()) {
            lastForecastError = "No forecast is available for this trip.";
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

    /**
     * Saves the current trip using the agreed trip-name file contract.
     *
     * <p>This matches the SAVE TRIP sequence from page 7. The model writes the
     * text file; the coordinator checks that a trip exists and reports the
     * outcome to the UI.</p>
     *
     * @return a success or failure message for the UI
     */
    public String saveTrip() {
        if (currentTrip == null) {
            return "Start a trip first.";
        }

        try {
            currentTrip.saveTrip();
            return "Saved trip \"" + currentTrip.getTripName() + "\" to "
                    + Trip.fileNameFor(currentTrip.getTripName()) + ".";
        } catch (RuntimeException ex) {
            return "Could not save trip: " + ex.getMessage();
        }
    }

    /**
     * Saves the route information collected by the UI.
     *
     * <p>The route is kept for the current session and also written to the
     * agreed text file so it survives a restart.</p>
     *
     * @param fileName the name entered by the user
     * @param route the route information collected by the UI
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

        String key = fileName.trim();
        savedTrips.put(key, route);

        try {
            Trip trip = tripFromRoute(route, key);
            trip.saveTrip();
        } catch (RuntimeException ex) {
            return "Trip saved for this session, but the file could not be written: "
                    + ex.getMessage();
        }

        return null;
    }

    /**
     * Loads a saved route for the JavaFX UI.
     *
     * <p>The trip is reconstructed and becomes the current trip only after it
     * has loaded successfully.</p>
     *
     * @param fileName the name entered by the user
     * @return the saved route, or {@code null} if it cannot be loaded
     */
    public RouteData loadRoute(String fileName) {
        if (isBlank(fileName)) {
            lastLoadError = "Trip filename is required.";
            return null;
        }

        String key = fileName.trim();
        RouteData cached = savedTrips.get(key);

        if (cached != null) {
            currentTrip = tripFromRoute(cached, key);
            lastLoadError = null;
            return cached;
        }

        Trip loaded = loadTripFromDisk(key);

        if (loaded == null) {
            return null;
        }

        currentTrip = loaded;
        return routeFromTrip(loaded);
    }

    /**
     * Loads a trip from its saved text file.
     *
     * <p>This matches the LOAD TRIP sequence from page 8. The file is read
     * into a new {@link Trip} first. The current trip is replaced only after
     * the loaded data has been reconstructed successfully, so a missing or
     * invalid file leaves the current trip unchanged.</p>
     *
     * @param tripName the trip name, also used as the file name
     * @return a summary for the UI, or a failure message
     */
    public String loadTrip(String tripName) {
        if (isBlank(tripName)) {
            return "Enter a trip name to load.";
        }

        Trip loaded = loadTripFromDisk(tripName.trim());

        if (loaded == null) {
            return lastLoadError == null
                    ? "Could not load trip."
                    : lastLoadError;
        }

        currentTrip = loaded;
        return "Loaded trip \"" + loaded.getTripName() + "\": "
                + loaded.getCityCount() + " cities, "
                + loaded.getRouteSegmentCount() + " route segments, "
                + loaded.getTotalTravelTime() + " minutes driving, "
                + loaded.getTotalStopTime() + " minutes stopping.";
    }

    /**
     * Returns the error from the most recent load request.
     *
     * @return the error message, or {@code null} when loading succeeded
     */
    public String getLastLoadError() {
        return lastLoadError;
    }

    /**
     * Returns a message describing the current trip's state.
     *
     * @return a short summary, or a message when no trip exists
     */
    public String getTripSummary() {
        if (currentTrip == null) {
            return "No current trip.";
        }

        return "Trip \"" + currentTrip.getTripName() + "\": "
                + currentTrip.getCityCount() + " cities, "
                + currentTrip.getRouteSegmentCount() + " route segments, "
                + currentTrip.getTotalTravelTime() + " minutes driving, "
                + currentTrip.getTotalStopTime() + " minutes stopping.";
    }

    /**
     * Dummy version of the REVERSE TRIP sequence from page 9.
     */
    public void reverseTrip() {
        // Reversing is not implemented yet.
    }

    /**
     * Dummy version of the SPECIFY % VARIABILITY sequence from page 10.
     *
     * @param var the variability percentage
     */
    public void setPercVar(float var) {
        // Variability is not implemented yet.
    }

    /**
     * Reads a trip file without changing the current trip.
     *
     * @param tripName the trip name
     * @return the loaded trip, or {@code null} when it cannot be read
     */
    private Trip loadTripFromDisk(String tripName) {
        lastLoadError = null;
        File file = new File(Trip.fileNameFor(tripName));

        if (!file.isFile()) {
            lastLoadError = "Trip file not found: " + file.getName() + ".";
            return null;
        }

        try (Scanner scanner = new Scanner(file,
                StandardCharsets.UTF_8.name())) {
            Trip loaded = new Trip(tripName);
            loaded.load(scanner);
            return loaded;
        } catch (IOException ex) {
            lastLoadError = "Could not read trip file: "
                    + file.getName() + ".";
            return null;
        } catch (RuntimeException ex) {
            lastLoadError = "Could not load trip: " + ex.getMessage();
            return null;
        }
    }

    /**
     * Builds a trip from route information collected by the UI.
     *
     * @param route the route information
     * @param tripName the name to give the trip
     * @return the reconstructed trip
     */
    private Trip tripFromRoute(RouteData route, String tripName) {
        Trip trip = new Trip(tripName);
        trip.addOrigin(route.getOrigin());

        for (RouteStop stop : route.getStops()) {
            trip.addCity(stop.getCityName(), stop.getTravelMinutes(), 0);
            trip.addStop(stop.getCityName(), stop.getStopMinutes());
        }

        trip.addCity(route.getDestination(), route.getFinalTravelMinutes(), 0);
        return trip;
    }

    /**
     * Converts a trip into the route information used by the UI.
     *
     * @param trip the trip to convert
     * @return the route information, or {@code null} for an empty trip
     */
    private RouteData routeFromTrip(Trip trip) {
        if (trip.getCityCount() == 0) {
            return null;
        }

        int last = trip.getCityCount() - 1;
        String origin = trip.getCity(0).getName();
        String destination = trip.getCity(last).getName();
        int finalTravel = last > 0 && last - 1 < trip.getRouteSegmentCount()
                ? trip.getRouteSegment(last - 1).getTravelTime()
                : 0;
        List<RouteStop> stops = new ArrayList<RouteStop>();

        for (int i = 1; i < last; i++) {
            int travel = i - 1 < trip.getRouteSegmentCount()
                    ? trip.getRouteSegment(i - 1).getTravelTime()
                    : 0;
            stops.add(new RouteStop(trip.getCity(i).getName(), travel,
                    trip.getCity(i).getStopDuration()));
        }

        return new RouteData(origin, destination, finalTravel, stops);
    }

    /**
     * Checks whether text is null or blank.
     *
     * @param text the text to check
     * @return true when it is null, empty, or only whitespace
     */
    private boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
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
     * <p>The percentage is {@code -1} when weather is unavailable. Use
     * {@link #getRainChanceText()} for display so an unavailable forecast is
     * never shown as a false 0%.</p>
     */
    public static final class WeatherEntry {
        private final String cityName;
        private final String arrivalTime;
        private final int rainChancePercent;
        private final String forecastInfo;
        private final boolean available;
        private final String rainChanceText;

        public WeatherEntry(String cityName, String arrivalTime, int rainChancePercent) {
            this(cityName, arrivalTime, rainChancePercent, "");
        }

        public WeatherEntry(String cityName, String arrivalTime,
                int rainChancePercent, String forecastInfo) {
            this.cityName = cityName;
            this.arrivalTime = arrivalTime;
            this.rainChancePercent = rainChancePercent;
            this.forecastInfo = forecastInfo == null ? "" : forecastInfo;
            this.available = rainChancePercent >= 0;
            this.rainChanceText = available
                    ? rainChancePercent + "%"
                    : "Unavailable";
        }

        public String getCityName() {
            return cityName;
        }

        public String getArrivalTime() {
            return arrivalTime;
        }

        /**
         * Returns the precipitation probability.
         *
         * @return 0 to 100, or -1 when the forecast is unavailable
         */
        public int getRainChancePercent() {
            return rainChancePercent;
        }

        /**
         * Returns the text to display in the percentage column.
         *
         * @return a percentage such as {@code "40%"}, or {@code "Unavailable"}
         */
        public String getRainChanceText() {
            return rainChanceText;
        }

        /**
         * Reports whether a precipitation probability is available.
         *
         * @return true when the percentage is 0 to 100
         */
        public boolean isAvailable() {
            return available;
        }

        /**
         * Returns the original forecast text.
         *
         * @return the forecast information, or an empty string
         */
        public String getForecastInfo() {
            return forecastInfo;
        }
    }
}
