import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Coordinates the JavaFX UI and the model classes.
 *
 * <p>This follows the coordinator lifeline used in Subm4_solution.pdf and
 * keeps the methods required by the existing JavaFX UI. Submission 6:
 * trip start-up, origin/city/stop operations, city validation, and text-file
 * save/load are wired to the model and connector. Forecast generation remains
 * later work.</p>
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
     * Starts a trip from the existing JavaFX UI and records its origin.
     *
     * <p>This keeps the current interface working while using the same
     * {@link #startTrip(String)} and {@link #addOrigin(String)} operations as
     * the explicit trip flow. A validation or connection problem is returned
     * as a message instead of escaping into the UI event handler.</p>
     *
     * @param startCity the starting city entered in the UI
     * @param destCity the destination city entered in the UI
     * @return a message for the UI
     */
    public String initTrip(String startCity, String destCity) {
        try {
            startTrip(startCity + " to " + destCity);
            addOrigin(startCity);
            return "Trip started: " + startCity + " -> " + destCity + ".";
        } catch (RuntimeException ex) {
            return "Could not start trip: " + ex.getMessage();
        }
    }

    /**
     * Adds or updates a stop duration on a city in the current trip.
     *
     * <p>This method checks that a trip exists and that the duration is not
     * negative, then passes the request to {@link Trip#addStop(String, int)}.
     * The model performs the actual storage.</p>
     *
     * @param stopCity the stop city entered in the UI
     * @param stopMinutes the stop duration in minutes
     * @return a success or failure message for the UI
     */
    public String addStop(String stopCity, int stopMinutes) {
        if (currentTrip == null) {
            return "Start a trip first.";
        }
        if (stopCity == null || stopCity.trim().isEmpty()) {
            return "Enter a stop city.";
        }
        if (stopMinutes < 0) {
            return "Stop duration cannot be negative.";
        }
        if (!currentTrip.addStop(stopCity.trim(), stopMinutes)) {
            return "City not found in the trip: " + stopCity + ".";
        }

        return "Added " + stopMinutes + " min stop in " + stopCity + ".";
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
        if (name == null || name.trim().isEmpty()) {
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
     * @throws IllegalStateException when no trip has been started
     * @throws IllegalArgumentException when the city is blank or invalid
     */
    public void addOrigin(String cityName) {
        requireCurrentTrip();
        requireValidCity(cityName);

        if (currentTrip.getCityCount() > 0) {
            throw new IllegalStateException(
                    "The current trip already has an origin city.");
        }

        currentTrip.addOrigin(cityName.trim());
    }

    /**
     * Adds a city and its route segment using a travel time in minutes.
     *
     * <p>This matches the ADD CITY sequence from page 5. The city is
     * validated before the model stores it.</p>
     *
     * @param cityName the city name
     * @param travelTime the travel time for the leg, in minutes
     * @param timeZoneChange the time-zone change for the leg
     * @throws IllegalStateException when no trip or origin exists
     * @throws IllegalArgumentException when the city or travel time is invalid
     */
    public void addCity(String cityName, int travelTime, int timeZoneChange) {
        requireCurrentTrip();
        requireOrigin();

        if (travelTime <= 0) {
            throw new IllegalArgumentException(
                    "Travel time must be greater than 0 minutes.");
        }

        requireValidCity(cityName);
        currentTrip.addCity(cityName.trim(), travelTime, timeZoneChange);
    }

    /**
     * Adds a city and its route segment using a travel time in hours.
     *
     * <p>The hours are converted to whole minutes exactly once, so 1.5 hours
     * becomes 90 minutes. This overload returns a message for the UI instead
     * of throwing, because the current interface displays its result.</p>
     *
     * @param cityName the city name
     * @param travelTime the travel time for the leg, in hours
     * @return a success or failure message for the UI
     */
    public String addCity(String cityName, double travelTime) {
        if (currentTrip == null) {
            return "Start a trip first.";
        }
        if (currentTrip.getCityCount() == 0) {
            return "Add an origin city first.";
        }
        if (cityName == null || cityName.trim().isEmpty()) {
            return "Enter a city name.";
        }
        if (!Double.isFinite(travelTime) || travelTime <= 0) {
            return "Travel time must be greater than 0.";
        }

        int minutes = (int) Math.round(travelTime * 60.0);
        if (minutes <= 0) {
            return "Travel time is too short.";
        }

        boolean valid;
        try {
            valid = envCanConnector.validateCity(cityName.trim());
        } catch (RuntimeException ex) {
            return "Could not validate " + cityName + ": " + ex.getMessage();
        }

        if (!valid) {
            return "Invalid city: " + cityName + ".";
        }

        currentTrip.addCity(cityName.trim(), minutes, 0);
        return "Added " + cityName + " (" + minutes + " min travel).";
    }

    /**
     * Returns a message describing the current trip's state.
     *
     * <p>This supports independent checking from the BlueJ object bench
     * without exposing the {@link Trip} object to the UI.</p>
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
        if (tripName == null || tripName.trim().isEmpty()) {
            return "Enter a trip name to load.";
        }

        File file = new File(Trip.fileNameFor(tripName));

        if (!file.isFile()) {
            return "Trip file not found: " + file.getName() + ".";
        }

        try (Scanner scanner = new Scanner(file,
                StandardCharsets.UTF_8.name())) {
            Trip loaded = new Trip(tripName.trim());
            String summary = loaded.load(scanner);
            currentTrip = loaded;
            return summary;
        } catch (IOException ex) {
            return "Could not read trip file: " + file.getName() + ".";
        } catch (RuntimeException ex) {
            return "Could not load trip: " + ex.getMessage();
        }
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
     * Generates the weather-plan rows used by the existing JavaFX UI.
     *
     * <p>This mirrors the REQUEST FORECAST FOR TRIP sequence. The rows now
     * come from the trip's calculated arrival times and live Environment
     * Canada forecasts. If no usable trip exists, an empty list is returned
     * so the UI can display its existing "no forecast" state.</p>
     *
     * @param startTime user-selected departure date and time
     * @return one row per city, or an empty list when forecasting is not
     *         possible
     */
    public List<WeatherEntry> getForecast(LocalDateTime startTime) {
        List<WeatherEntry> entries = new ArrayList<>();

        if (currentTrip == null || currentTrip.getCityCount() == 0
                || startTime == null) {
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
            // Keep the UI-safe empty-list contract when the plan cannot be
            // built. Individual forecast failures are already represented as
            // unavailable entries by Trip.
        }

        return entries;
    }

    /**
     * Ensures a current trip exists.
     *
     * @throws IllegalStateException when no trip has been started
     */
    private void requireCurrentTrip() {
        if (currentTrip == null) {
            throw new IllegalStateException("Start a trip first.");
        }
    }

    /**
     * Ensures the current trip already has an origin city.
     *
     * @throws IllegalStateException when there is no origin city
     */
    private void requireOrigin() {
        if (currentTrip.getCityCount() == 0) {
            throw new IllegalStateException("Add an origin city first.");
        }
    }

    /**
     * Validates a city through the Environment Canada connector.
     *
     * @param cityName the city name to check
     * @throws IllegalArgumentException when the name is blank or not found
     */
    private void requireValidCity(String cityName) {
        if (cityName == null || cityName.trim().isEmpty()) {
            throw new IllegalArgumentException("Enter a city name.");
        }
        if (!envCanConnector.validateCity(cityName.trim())) {
            throw new IllegalArgumentException(
                    "Invalid city: " + cityName + ".");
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
