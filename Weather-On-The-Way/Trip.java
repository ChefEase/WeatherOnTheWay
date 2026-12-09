import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Scanner;

/**
 * A trip with cities, route segments, and a forecast plan.
 *
 * <p>This class follows the Trip details on page 16 of
 * Subm4_solution.pdf and the Trip lifeline used on pages 3 to 14. It keeps
 * the required collections, the forecast plan, the trip name, and the
 * previous city.</p>
 *
 * <p>Submission 6: arrival times are calculated by {@link #calculateTimes},
 * the add methods store the trip's cities, route segments, and stops, and
 * {@link #saveTrip()} / {@link #load(Scanner)} persist the trip as text.
 * Reversing, variability ranges, and real time-zone conversion remain for
 * later work.</p>
 */
public class Trip {

    private static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);

    private static final DateTimeFormatter[] DATE_TIME_FORMATS = {
        DateTimeFormatter.ISO_LOCAL_DATE_TIME,
        DateTimeFormatter.ofPattern("yyyy-MM-dd H:mm", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("yyyy-MM-dd H:mm:ss", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("yyyy-MM-dd h:mm a", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("yyyy-MM-dd h:mm:ss a", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("d MMMM yyyy H:mm", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("d MMMM yyyy h:mm a", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("d MMM yyyy H:mm", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("d MMM yyyy h:mm a", Locale.ENGLISH)
    };

    private static final DateTimeFormatter[] TIME_FORMATS = {
        DateTimeFormatter.ofPattern("H:mm", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("H:mm:ss", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("h:mm:ss a", Locale.ENGLISH)
    };

    private ArrayList<City> cities;
    private ArrayList<RouteSegment> routeSegments;
    private ForecastPlan forecastPlan;
    private String tripName;
    private City prevCity;
    private String lastStartTime;
    private City startCity;
    private City destCity;

    /**
     * Creates a new trip with empty collections.
     *
     * <p>This matches the page 3 creation {@code Trip(name)}.</p>
     *
     * @param tripName the name of the trip
     */
    public Trip(String tripName) {
        this.tripName = tripName;
        this.cities = new ArrayList<City>();
        this.routeSegments = new ArrayList<RouteSegment>();
        this.forecastPlan = new ForecastPlan();
        this.prevCity = null;
        this.lastStartTime = null;
        this.startCity = null;
        this.destCity = null;
    }

    /**
     * Adds the starting city to this trip.
     *
     * <p>This matches the ADD ORIGIN CITY operation from page 4. The city is
     * expected to be validated by the caller.</p>
     *
     * @param cityName the starting city name
     */
    public void addOrigin(String cityName) {
        startCity = new City(cityName);
        cities.add(startCity);
        prevCity = startCity;
    }

    /**
     * Adds a city and the route segment leading to it.
     *
     * <p>This matches the ADD CITY operation from page 5. The new segment
     * belongs to the previous city, as required by the arrival-time
     * calculation.</p>
     *
     * @param cityName the city name
     * @param travelTime the travel time for the leg, in minutes
     * @param timeZoneChange the time-zone change for the leg
     */
    public void addCity(String cityName, int travelTime, int timeZoneChange) {
        City city = new City(cityName);
        cities.add(city);

        if (prevCity != null) {
            routeSegments.add(new RouteSegment(prevCity, travelTime,
                    timeZoneChange));
        }

        destCity = city;
        prevCity = city;
    }

    /**
     * Stores a stop duration on an existing city.
     *
     * <p>This matches the ADD STOP operation from page 6. The city name is
     * matched without regard to case or surrounding spaces.</p>
     *
     * @param cityName the city that has the stop
     * @param duration the stop duration in minutes
     * @return true when the city was found and updated, false otherwise
     */
    public boolean addStop(String cityName, int duration) {
        City city = findCity(cityName);

        if (city == null) {
            return false;
        }

        city.setStop(duration);
        return true;
    }

    /**
     * Returns the cities in the order they were entered.
     *
     * @return a copy of the ordered city list
     */
    public ArrayList<City> getCities() {
        return new ArrayList<City>(cities);
    }

    /**
     * Returns the route segments in the order they were entered.
     *
     * @return a copy of the ordered segment list
     */
    public ArrayList<RouteSegment> getRouteSegments() {
        return new ArrayList<RouteSegment>(routeSegments);
    }

    /**
     * Finds a city in this trip by name.
     *
     * @param cityName the name to look for
     * @return the matching city, or null when it is not in this trip
     */
    public City findCity(String cityName) {
        if (cityName == null) {
            return null;
        }

        String wanted = cityName.trim();

        for (City city : cities) {
            if (city.getName() != null
                    && city.getName().trim().equalsIgnoreCase(wanted)) {
                return city;
            }
        }

        return null;
    }

    /**
     * Returns the trip name.
     *
     * @return the trip name
     */
    public String getTripName() {
        return tripName;
    }

    /**
     * Returns a city by position.
     *
     * @param index the zero-based position in the trip
     * @return the city
     * @throws IndexOutOfBoundsException when the index is out of range
     */
    public City getCity(int index) {
        return cities.get(index);
    }

    /**
     * Returns a route segment by position.
     *
     * @param index the zero-based position in the trip
     * @return the route segment
     * @throws IndexOutOfBoundsException when the index is out of range
     */
    public RouteSegment getRouteSegment(int index) {
        return routeSegments.get(index);
    }

    /**
     * Returns how many cities are in this trip.
     *
     * @return the city count
     */
    public int getCityCount() {
        return cities.size();
    }

    /**
     * Returns how many route segments are in this trip.
     *
     * @return the route-segment count
     */
    public int getRouteSegmentCount() {
        return routeSegments.size();
    }

    /**
     * Returns the total driving time for this trip.
     *
     * @return the sum of all route-segment travel times, in minutes
     */
    public int getTotalTravelTime() {
        int total = 0;

        for (RouteSegment segment : routeSegments) {
            total += segment.getTravelTime();
        }

        return total;
    }

    /**
     * Returns the total stopping time for this trip.
     *
     * @return the sum of all city stop durations, in minutes
     */
    public int getTotalStopTime() {
        int total = 0;

        for (City city : cities) {
            total += city.getStopDuration();
        }

        return total;
    }

    /**
     * Returns the file name used for a trip.
     *
     * <p>The trip name is the agreed file-name contract. Characters that are
     * unsafe in a file name are replaced, and a {@code .txt} extension is
     * added when it is missing.</p>
     *
     * @param tripName the trip name
     * @return a safe file name ending in {@code .txt}
     */
    public static String fileNameFor(String tripName) {
        String base = tripName == null ? "" : tripName.trim();

        if (base.isEmpty()) {
            base = "trip";
        }

        base = base.replaceAll("[^A-Za-z0-9._-]", "_");

        if (!base.toLowerCase(Locale.ENGLISH).endsWith(".txt")) {
            base = base + ".txt";
        }

        return base;
    }

    /**
     * Saves this trip to a text file named after the trip.
     *
     * <p>This matches the SAVE TRIP operation from page 7. The file stores the
     * trip name, the origin, and each following city with the travel time
     * leading to it and its stop duration.</p>
     *
     * @throws IllegalStateException when the trip has no cities or the file
     *         cannot be written
     */
    public void saveTrip() {
        if (cities.isEmpty()) {
            throw new IllegalStateException(
                    "The trip has no cities to save.");
        }

        File file = new File(fileNameFor(tripName));

        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.println("tripName=" + escape(tripName));
            writer.println("origin=" + escape(cities.get(0).getName()));
            writer.println("stop=" + cities.get(0).getStopDuration());

            for (int i = 1; i < cities.size(); i++) {
                City city = cities.get(i);
                int travel = i - 1 < routeSegments.size()
                        ? routeSegments.get(i - 1).getTravelTime()
                        : 0;

                writer.println("city=" + escape(city.getName()));
                writer.println("travel=" + travel);
                writer.println("stop=" + city.getStopDuration());
            }

            if (writer.checkError()) {
                throw new IOException("The file could not be written.");
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Could not save trip \""
                    + tripName + "\" to " + file.getName() + ": "
                    + ex.getMessage(), ex);
        }
    }

    /**
     * Reconstructs this trip from a saved text file.
     *
     * <p>This matches the LOAD TRIP operation from page 8. The file is parsed
     * completely before this trip is changed, so a missing or invalid file
     * leaves the existing trip untouched.</p>
     *
     * @param scanner the scanner that reads the saved trip
     * @return a summary of the loaded trip
     * @throws IllegalArgumentException when the file is missing required data
     *         or contains invalid values
     */
    public String load(Scanner scanner) {
        if (scanner == null) {
            throw new IllegalArgumentException(
                    "A scanner is required to load a trip.");
        }

        String loadedName = null;
        String originName = null;
        int originStop = 0;
        boolean originStopSeen = false;
        ArrayList<String> cityNames = new ArrayList<String>();
        ArrayList<Integer> travelTimes = new ArrayList<Integer>();
        ArrayList<Integer> stopDurations = new ArrayList<Integer>();
        int lineNumber = 0;

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            lineNumber++;

            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }

            int equals = line.indexOf('=');

            if (equals <= 0) {
                throw invalidLine(lineNumber, "expected key=value");
            }

            String key = line.substring(0, equals).trim()
                    .toLowerCase(Locale.ENGLISH);
            String value = unescape(line.substring(equals + 1).trim());

            if ("tripname".equals(key)) {
                if (loadedName != null) {
                    throw invalidLine(lineNumber, "duplicate tripName");
                }
                loadedName = value;
            } else if ("origin".equals(key)) {
                if (originName != null) {
                    throw invalidLine(lineNumber, "duplicate origin");
                }
                originName = value;
            } else if ("city".equals(key)) {
                if (value.isEmpty()) {
                    throw invalidLine(lineNumber, "city name is empty");
                }
                cityNames.add(value);
                travelTimes.add(Integer.valueOf(-1));
                stopDurations.add(Integer.valueOf(0));
            } else if ("travel".equals(key)) {
                if (cityNames.isEmpty()) {
                    throw invalidLine(lineNumber,
                            "travel must follow a city");
                }

                int index = cityNames.size() - 1;

                if (travelTimes.get(index).intValue() != -1) {
                    throw invalidLine(lineNumber,
                            "duplicate travel for \"" + cityNames.get(index)
                            + "\"");
                }

                travelTimes.set(index,
                        Integer.valueOf(parseMinutes(value, lineNumber,
                                "travel")));
            } else if ("stop".equals(key)) {
                int duration = parseMinutes(value, lineNumber, "stop");

                if (cityNames.isEmpty()) {
                    if (originStopSeen) {
                        throw invalidLine(lineNumber,
                                "duplicate stop for the origin");
                    }
                    originStop = duration;
                    originStopSeen = true;
                } else {
                    stopDurations.set(cityNames.size() - 1,
                            Integer.valueOf(duration));
                }
            } else {
                throw invalidLine(lineNumber,
                        "unknown key \"" + key + "\"");
            }
        }

        if (originName == null || originName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Invalid trip file: the origin city is missing.");
        }

        for (int i = 0; i < cityNames.size(); i++) {
            if (travelTimes.get(i).intValue() == -1) {
                throw new IllegalArgumentException(
                        "Invalid trip file: travel time is missing for \""
                        + cityNames.get(i) + "\".");
            }
        }

        ArrayList<City> loadedCities = new ArrayList<City>();
        ArrayList<RouteSegment> loadedSegments =
                new ArrayList<RouteSegment>();

        City origin = new City(originName);
        origin.setStop(originStop);
        loadedCities.add(origin);

        City previous = origin;

        for (int i = 0; i < cityNames.size(); i++) {
            City city = new City(cityNames.get(i));
            city.setStop(stopDurations.get(i).intValue());
            loadedCities.add(city);
            loadedSegments.add(new RouteSegment(previous,
                    travelTimes.get(i).intValue(), 0));
            previous = city;
        }

        if (loadedName == null || loadedName.trim().isEmpty()) {
            loadedName = tripName;
        }
        if (loadedName == null || loadedName.trim().isEmpty()) {
            loadedName = "Unnamed trip";
        }

        tripName = loadedName;
        cities = loadedCities;
        routeSegments = loadedSegments;
        prevCity = previous;
        forecastPlan = new ForecastPlan();
        lastStartTime = null;

        return "Loaded trip \"" + tripName + "\": " + cities.size()
                + " cities, " + routeSegments.size() + " route segments, "
                + getTotalTravelTime() + " minutes driving, "
                + getTotalStopTime() + " minutes stopping.";
    }

    /**
     * Parses a non-negative whole number of minutes.
     *
     * @param value the text to parse
     * @param lineNumber the line being read, used in error messages
     * @param field the field name, used in error messages
     * @return the parsed number
     * @throws IllegalArgumentException when the value is not a whole number
     *         or is negative
     */
    private int parseMinutes(String value, int lineNumber, String field) {
        try {
            int minutes = Integer.parseInt(value);

            if (minutes < 0) {
                throw invalidLine(lineNumber,
                        field + " cannot be negative");
            }

            return minutes;
        } catch (NumberFormatException ex) {
            throw invalidLine(lineNumber,
                    field + " must be a whole number");
        }
    }

    /**
     * Builds a consistent invalid-file exception.
     *
     * @param lineNumber the line being read
     * @param reason the problem
     * @return the exception to throw
     */
    private IllegalArgumentException invalidLine(int lineNumber,
            String reason) {
        return new IllegalArgumentException("Invalid trip file at line "
                + lineNumber + ": " + reason + ".");
    }

    /**
     * Escapes line breaks so a value stays on one line.
     *
     * @param value the value to escape
     * @return the escaped value
     */
    private static String escape(String value) {
        if (value == null) {
            return "";
        }

        return value.replace("\\", "\\\\")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    /**
     * Reverses {@link #escape(String)}.
     *
     * @param value the escaped value
     * @return the original value
     */
    private static String unescape(String value) {
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < value.length(); i++) {
            char current = value.charAt(i);

            if (current == '\\' && i + 1 < value.length()) {
                char next = value.charAt(++i);

                if (next == 'n') {
                    result.append('\n');
                } else if (next == 'r') {
                    result.append('\r');
                } else if (next == '\\') {
                    result.append('\\');
                } else {
                    result.append(next);
                }
            } else {
                result.append(current);
            }
        }

        return result.toString();
    }

    /**
     * Dummy version of the REVERSE TRIP operation from page 9.
     *
     * @return the current trip unchanged
     */
    public Trip reverse() {
        // Submission 5 dummy: reversing is not implemented yet.
        return this;
    }

    /**
     * Calculates the arrival time for every city in the trip.
     *
     * <p>This follows the CALCULATE TIMES sequence diagram on page 12. The
     * trip starts from the user's departure time, records that time on the
     * origin city, and then asks each route segment in turn to add its
     * departure city's stop duration and its own travel duration. Each
     * segment stores the result on the next city and returns the new current
     * time, which is used by the following segment.</p>
     *
     * @param startTime the trip start time, for example {@code "9:00 AM"},
     *        {@code "09:00"}, or an ISO date/time
     * @param percentVariability the variability percentage; arrival
     *        variability is not part of this phase
     * @throws IllegalArgumentException when {@code startTime} is null or
     *         cannot be parsed
     */
    public void calculateTimes(String startTime, float percentVariability) {
        calculateAndStoreTimes(startTime, percentVariability);
    }

    /**
     * Calculates arrival times and builds a forecast plan for every city.
     *
     * <p>This follows the REQUEST FORECAST FOR TRIP sequence. Arrival times are
     * calculated first, then each city's calculated date and time is sent to
     * the weather connector. The number of cities is not fixed: the loop uses
     * the trip's own city list.</p>
     *
     * @param startTime the trip start time
     * @param percentVariability the variability percentage
     * @param connector the weather connector to use
     * @return the completed forecast plan
     * @throws IllegalStateException when the trip has no cities
     * @throws IllegalArgumentException when no connector is supplied or the
     *         start time cannot be parsed
     */
    public ForecastPlan generateForecastPlan(String startTime,
            float percentVariability, WebsiteConnector connector) {
        if (cities.isEmpty()) {
            throw new IllegalStateException(
                    "The trip has no cities to forecast.");
        }
        if (connector == null) {
            throw new IllegalArgumentException(
                    "A weather connector is required.");
        }

        ArrayList<LocalDateTime> arrivals =
                calculateAndStoreTimes(startTime, percentVariability);
        ForecastPlan plan = new ForecastPlan();

        for (int i = 0; i < cities.size(); i++) {
            City city = cities.get(i);
            LocalDateTime arrival = arrivals.get(
                    Math.min(i, arrivals.size() - 1));
            String forecastInfo;

            try {
                forecastInfo = connector.getForecast(city.getName(),
                        arrival.toString());
            } catch (RuntimeException ex) {
                forecastInfo = "Forecast unavailable: " + ex.getMessage();
            }

            plan.addEntry(city.getName(), DISPLAY_FORMAT.format(arrival),
                    forecastInfo);
        }

        forecastPlan = plan;
        return plan;
    }

    /**
     * Calculates the arrival date/time for every city and stores the display
     * time on each city.
     *
     * @param startTime the trip start time
     * @param percentVariability the variability percentage
     * @return the arrival date/time for each city, in trip order
     */
    private ArrayList<LocalDateTime> calculateAndStoreTimes(String startTime,
            float percentVariability) {
        LocalDateTime currentTime = parseStartTime(startTime);
        lastStartTime = startTime;
        ArrayList<LocalDateTime> arrivals = new ArrayList<LocalDateTime>();

        if (cities.isEmpty()) {
            return arrivals;
        }

        arrivals.add(currentTime);

        for (int i = 0; i < routeSegments.size()
                && i + 1 < cities.size(); i++) {
            RouteSegment segment = routeSegments.get(i);

            if (segment == null) {
                arrivals.add(currentTime);
                continue;
            }

            segment.setNextCity(cities.get(i + 1));
            currentTime = segment.calculateTime(currentTime,
                    percentVariability);
            arrivals.add(currentTime);
        }

        while (arrivals.size() < cities.size()) {
            arrivals.add(currentTime);
        }

        for (int i = 0; i < cities.size(); i++) {
            String display = DISPLAY_FORMAT.format(arrivals.get(i));
            cities.get(i).setArrivalTime(display);
            cities.get(i).setMaxArrivalTime(display);
        }

        return arrivals;
    }

    /**
     * Parses the start time supplied by the user.
     *
     * <p>A date/time value keeps its date so midnight rollover is handled
     * correctly. A time-only value is anchored to today, which is sufficient
     * because only the time is displayed.</p>
     *
     * @param startTime the start time text
     * @return the parsed start time
     * @throws IllegalArgumentException when the text is null or unsupported
     */
    private LocalDateTime parseStartTime(String startTime) {
        if (startTime == null || startTime.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "A trip start time is required.");
        }

        String text = startTime.trim();

        for (DateTimeFormatter format : DATE_TIME_FORMATS) {
            try {
                return LocalDateTime.parse(text, format);
            } catch (DateTimeParseException ex) {
                // Try the next supported date/time format.
            }
        }

        for (DateTimeFormatter format : TIME_FORMATS) {
            try {
                LocalTime time = LocalTime.parse(text, format);
                return LocalDateTime.of(LocalDate.now(), time);
            } catch (DateTimeParseException ex) {
                // Try the next supported time format.
            }
        }

        throw new IllegalArgumentException(
                "Unsupported start time format: \"" + startTime + "\"");
    }

    /**
     * Creates a new empty forecast plan.
     *
     * <p>This matches the page 11 call to {@code initForecastPlan()}.</p>
     */
    public void initForecastPlan() {
        forecastPlan = new ForecastPlan();
    }

    /**
     * Builds the forecast plan using the most recently calculated start time.
     *
     * <p>This matches the GET FORECAST operation from page 13. A start time
     * must have been calculated first.</p>
     *
     * @param websiteConnector the weather connector to use
     * @throws IllegalStateException when arrival times have not been
     *         calculated yet
     */
    public void getForecast(WebsiteConnector websiteConnector) {
        if (lastStartTime == null) {
            throw new IllegalStateException(
                    "Calculate the trip times before requesting a forecast.");
        }

        generateForecastPlan(lastStartTime, 0f, websiteConnector);
    }

    /**
     * Returns the display text held by the forecast plan.
     *
     * <p>This matches the page 14 call to {@code prepDisplay()}.</p>
     *
     * @return the forecast display text
     */
    public String prepDisplay() {
        if (forecastPlan == null) {
            forecastPlan = new ForecastPlan();
        }
        return forecastPlan.toString();
    }
}
