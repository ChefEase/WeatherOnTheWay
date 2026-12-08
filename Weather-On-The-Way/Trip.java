import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * A trip with cities, route segments, and a forecast plan.
 *
 * <p>The trip owns the ordered list of cities, the route segments between
 * those cities, the forecast plan, the trip name, and the previously added
 * city. Travel times are kept in minutes; the convenience overload that
 * accepts hours converts the value before storing it.</p>
 */
public class Trip {

    private static final String TRIP_FILE_EXTENSION = ".txt";

    private ArrayList<City> cities;
    private ArrayList<RouteSegment> routeSegments;
    private ForecastPlan forecastPlan;
    private String tripName;
    private City prevCity;

    /**
     * Creates a new trip with empty collections.
     *
     * @param tripName the name of the trip
     */
    public Trip(String tripName) {
        this.tripName = tripName;
        this.cities = new ArrayList<City>();
        this.routeSegments = new ArrayList<RouteSegment>();
        this.forecastPlan = new ForecastPlan();
        this.prevCity = null;
    }

    /**
     * Adds the starting city of the trip.
     *
     * <p>The origin is the first city in the trip, so it has no incoming
     * route segment. External city validation is handled by the weather
     * connector and Coordinator, not by this method.</p>
     *
     * @param cityName the starting city name
     */
    public void addOrigin(String cityName) {
        City city = new City(cityName);

        // The origin is the first city, so it has no incoming travel segment.
        cities.add(city);
        prevCity = city;
    }

    /**
     * Adds a city and the route segment that leads to it.
     *
     * <p>The segment runs from {@code prevCity} to the new city. An origin
     * must already exist, and the travel time must be positive.</p>
     *
     * @param cityName the city name
     * @param travelTime the travel time for the leg, in minutes
     * @param timeZoneChange the time-zone change for the leg, in hours
     * @throws IllegalStateException when no starting city has been added
     * @throws IllegalArgumentException when the travel time is not positive
     */
    public void addCity(String cityName, int travelTime, int timeZoneChange) {
        if (prevCity == null) {
            throw new IllegalStateException(
                    "A starting city must be added before adding another city.");
        }

        if (travelTime <= 0) {
            throw new IllegalArgumentException(
                    "Travel time must be positive.");
        }

        City city = new City(cityName);

        // The segment departs from the previously added city and arrives at
        // the new city, preserving the departure-city reference.
        routeSegments.add(
                new RouteSegment(prevCity, city, travelTime, timeZoneChange));
        cities.add(city);
        prevCity = city;
    }

    /**
     * Adds a city using a travel time entered in hours.
     *
     * <p>This keeps the existing integer-minute storage while allowing the
     * UI's fractional-hour input (for example {@code 1.5}) to be used without
     * losing information.</p>
     *
     * @param cityName the city name
     * @param travelHours the travel time for the leg, in hours
     * @param timeZoneChange the time-zone change for the leg, in hours
     */
    public void addCity(String cityName, double travelHours,
            int timeZoneChange) {
        if (!Double.isFinite(travelHours) || travelHours <= 0) {
            throw new IllegalArgumentException(
                    "Travel time must be positive.");
        }

        addCity(cityName, (int) Math.round(travelHours * 60.0),
                timeZoneChange);
    }

    /**
     * Records the stop duration for a city that is already part of the trip.
     *
     * <p>A stop is only stored when the city exists and the duration is not
     * negative. Unknown cities and negative durations are rejected without
     * changing the trip. Existing stops can be updated by calling this method
     * again with the same city name.</p>
     *
     * @param cityName the city that has the stop
     * @param duration the stop duration in minutes
     */
    public void addStop(String cityName, int duration) {
        if (duration < 0) {
            // Negative stop durations are rejected.
            return;
        }

        City city = findCity(cityName);

        if (city == null) {
            // Unknown cities are rejected.
            return;
        }

        city.setStop(duration);
    }

    /**
     * Saves the trip to a text file named after the trip.
     *
     * <p>The file uses a simple line-based format: the trip name, the number
     * of cities, then three lines for each city (name, incoming travel time
     * in minutes, and stop duration in minutes). The first city has an
     * incoming travel time of zero.</p>
     *
     * @throws IllegalStateException when the file cannot be written
     */
    public void saveTrip() {
        saveTrip(null);
    }

    /**
     * Saves the trip to the supplied file name.
     *
     * <p>When {@code fileName} is null or blank, the trip name is used as the
     * file name. This lets the Coordinator pass a user-entered file name
     * without changing the existing no-argument save operation.</p>
     *
     * @param fileName the file to write, or null to use the trip name
     * @throws IllegalStateException when the file cannot be written
     */
    public void saveTrip(String fileName) {
        Path path = filePath(fileName);

        try (PrintWriter writer = new PrintWriter(
                Files.newBufferedWriter(path, StandardCharsets.UTF_8))) {
            writer.println(tripName == null ? "" : tripName);
            writer.println(cities.size());

            for (int i = 0; i < cities.size(); i++) {
                City city = cities.get(i);
                int travelTime = 0;

                if (i > 0 && i - 1 < routeSegments.size()) {
                    travelTime = routeSegments.get(i - 1).getTravelTime();
                }

                writer.println(city.getName());
                writer.println(travelTime);
                writer.println(city.getStopDuration());
            }

            if (writer.checkError()) {
                throw new IOException("The file could not be written.");
            }
        } catch (IOException ex) {
            throw new IllegalStateException(
                    "Could not save trip to '" + path + "'.", ex);
        }
    }

    /**
     * Loads a saved trip from the supplied file.
     *
     * <p>This is a convenience overload for the Coordinator. A missing or
     * unreadable file returns an error message and leaves the current trip
     * unchanged.</p>
     *
     * @param fileName the saved file to read
     * @return a short message describing the result
     */
    public String load(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return "No trip file name supplied.";
        }

        Path path = Paths.get(fileName.trim());

        if (!Files.exists(path)) {
            Path withExtension = filePath(fileName);

            if (Files.exists(withExtension)) {
                path = withExtension;
            } else {
                return "Trip file not found: " + path.getFileName() + ".";
            }
        }

        try (Scanner scanner = new Scanner(path,
                StandardCharsets.UTF_8.name())) {
            return load(scanner);
        } catch (IOException ex) {
            return "Could not load trip from '" + path.getFileName() + "'.";
        }
    }

    /**
     * Loads a saved trip from the supplied scanner.
     *
     * <p>The scanner is left open for the caller to close. If the data is
     * incomplete, the current trip is left unchanged.</p>
     *
     * @param scanner the scanner that reads the saved trip
     * @return a short message describing the result
     */
    public String load(Scanner scanner) {
        if (scanner == null) {
            return "No trip information to load.";
        }

        List<String> lines = new ArrayList<String>();

        while (scanner.hasNextLine()) {
            lines.add(scanner.nextLine());
        }

        String firstLine = null;

        for (String line : lines) {
            if (line == null) {
                continue;
            }

            String trimmed = line.trim();

            if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                firstLine = line;
                break;
            }
        }

        if (firstLine == null) {
            return "No trip information to load.";
        }

        if (firstLine.indexOf('\t') >= 0) {
            return loadLegacy(lines);
        }

        return loadSimple(lines);
    }

    /**
     * Loads the older tab-separated trip format.
     *
     * @param lines the saved lines
     * @return a short message describing the result
     */
    private String loadLegacy(List<String> lines) {
        ArrayList<City> loadedCities = new ArrayList<City>();
        ArrayList<RouteSegment> loadedSegments = new ArrayList<RouteSegment>();
        String loadedName = tripName;
        boolean foundData = false;

        for (String line : lines) {
            if (line == null || line.trim().isEmpty()
                    || line.trim().startsWith("#")) {
                continue;
            }

            String[] parts = line.split("\t", -1);
            String recordType = parts[0].trim().toUpperCase();

            if ("WEATHER_ON_THE_WAY".equals(recordType)) {
                foundData = true;
            } else if ("NAME".equals(recordType) && parts.length >= 2) {
                loadedName = unescape(parts[1]);
                foundData = true;
            } else if ("CITY".equals(recordType) && parts.length >= 2) {
                City city = new City(unescape(parts[1]));

                if (city.isValid()) {
                    if (parts.length >= 3) {
                        try {
                            city.setStop(Integer.parseInt(parts[2].trim()));
                        } catch (NumberFormatException ex) {
                            city.setStop(0);
                        }
                    }
                    if (parts.length >= 4) {
                        city.setArrivalTime(unescape(parts[3]));
                    }
                    if (parts.length >= 5) {
                        city.setMaxArrivalTime(unescape(parts[4]));
                    }
                    loadedCities.add(city);
                }
                foundData = true;
            } else if ("SEGMENT".equals(recordType) && parts.length >= 4) {
                City destination = findCity(loadedCities,
                        unescape(parts[1]));

                if (destination != null) {
                    try {
                        int travelTime = Integer.parseInt(parts[2].trim());
                        int timeZoneChange = Integer.parseInt(parts[3].trim());
                        int destinationIndex = loadedCities.indexOf(destination);
                        City departure = destinationIndex > 0
                                ? loadedCities.get(destinationIndex - 1)
                                : null;
                        loadedSegments.add(new RouteSegment(departure,
                                destination, travelTime, timeZoneChange));
                    } catch (NumberFormatException ex) {
                        // Ignore a malformed segment and keep the valid data.
                    }
                }
                foundData = true;
            }
        }

        if (!foundData) {
            return "No trip information to load.";
        }

        return applyLoaded(loadedCities, loadedSegments, loadedName);
    }

    /**
     * Loads the simple line-based trip format.
     *
     * <p>The format is the trip name, the number of cities, then the city
     * name, incoming travel time, and stop duration for each city.</p>
     *
     * @param lines the saved lines
     * @return a short message describing the result
     */
    private String loadSimple(List<String> lines) {
        ArrayList<String> values = new ArrayList<String>();

        for (String line : lines) {
            if (line == null || line.trim().isEmpty()
                    || line.trim().startsWith("#")) {
                continue;
            }
            values.add(line);
        }

        if (values.size() < 2) {
            return "No trip information to load.";
        }

        String loadedName = values.get(0).trim();
        int cityCount;

        try {
            cityCount = Integer.parseInt(values.get(1).trim());
        } catch (NumberFormatException ex) {
            return "No trip information to load.";
        }

        if (cityCount <= 0 || values.size() < 2 + cityCount * 3) {
            return "No trip information to load.";
        }

        ArrayList<City> loadedCities = new ArrayList<City>();
        ArrayList<RouteSegment> loadedSegments = new ArrayList<RouteSegment>();
        int index = 2;

        for (int i = 0; i < cityCount; i++) {
            String cityName = values.get(index++).trim();
            City city = new City(cityName);

            if (!city.isValid()) {
                return "No trip information to load.";
            }

            int travelTime;
            int stopDuration;

            try {
                travelTime = Integer.parseInt(values.get(index++).trim());
                stopDuration = Integer.parseInt(values.get(index++).trim());
            } catch (NumberFormatException ex) {
                return "No trip information to load.";
            }

            if (travelTime < 0 || stopDuration < 0) {
                return "No trip information to load.";
            }

            city.setStop(stopDuration);

            if (!loadedCities.isEmpty()) {
                City departure = loadedCities.get(loadedCities.size() - 1);
                loadedSegments.add(new RouteSegment(departure, city,
                        travelTime, 0));
            }

            loadedCities.add(city);
        }

        return applyLoaded(loadedCities, loadedSegments, loadedName);
    }

    /**
     * Replaces the current trip with the loaded data.
     *
     * <p>The current trip is only replaced when the loaded data is complete:
     * at least one city and exactly one incoming segment for every city after
     * the origin. A failed load leaves the existing trip unchanged.</p>
     *
     * @param loadedCities the loaded cities
     * @param loadedSegments the loaded route segments
     * @param loadedName the loaded trip name
     * @return a short message describing the result
     */
    private String applyLoaded(List<City> loadedCities,
            List<RouteSegment> loadedSegments, String loadedName) {
        if (loadedCities.isEmpty()
                || loadedSegments.size() != loadedCities.size() - 1) {
            return "No trip information to load.";
        }

        cities = new ArrayList<City>(loadedCities);
        routeSegments = new ArrayList<RouteSegment>(loadedSegments);
        tripName = loadedName;
        forecastPlan = new ForecastPlan();
        prevCity = cities.get(cities.size() - 1);

        return "Loaded trip '" + tripName + "' with "
                + cities.size() + " cities.";
    }

    /**
     * Creates a new trip that travels through the cities in reverse order.
     *
     * <p>The original trip is not modified. Stop durations are copied and the
     * time-zone changes are negated for the return direction.</p>
     *
     * @return the reversed trip
     */
    public Trip reverse() {
        Trip reversed = new Trip(tripName);

        for (int i = cities.size() - 1; i >= 0; i--) {
            City original = cities.get(i);
            City copy = new City(original.getName());
            copy.setStop(original.getStopDuration());
            reversed.cities.add(copy);
        }

        int segmentCount = routeSegments.size();
        for (int i = segmentCount - 1; i >= 0; i--) {
            RouteSegment original = routeSegments.get(i);
            int reversedIndex = segmentCount - 1 - i;
            int destinationIndex = reversedIndex + 1;

            if (destinationIndex < reversed.cities.size()) {
                City departure = reversed.cities.get(destinationIndex - 1);
                City destination = reversed.cities.get(destinationIndex);
                reversed.routeSegments.add(new RouteSegment(departure,
                        destination, original.getTravelTime(),
                        -original.getTimeZoneChange()));
            }
        }

        if (!reversed.cities.isEmpty()) {
            reversed.prevCity =
                    reversed.cities.get(reversed.cities.size() - 1);
        }

        return reversed;
    }

    /**
     * Calculates every arrival time in the trip.
     *
     * <p>The first city arrives at the start time. Each following segment adds
     * its travel time and time-zone change, then the destination city's stop
     * duration delays the next departure. The maximum arrival time includes
     * the requested variability percentage.</p>
     *
     * @param startTime the trip start time, for example {@code 9:00 AM}
     * @param percentVariability the variability percentage
     */
    public void calculateTimes(String startTime, float percentVariability) {
        if (cities.isEmpty()) {
            return;
        }

        LocalTime currentTime = RouteSegment.parseTime(startTime);

        if (currentTime == null) {
            for (City city : cities) {
                city.setArrivalTime(startTime);
                city.setMaxArrivalTime(startTime);
            }
            return;
        }

        cities.get(0).setArrivalTime(RouteSegment.formatTime(currentTime));
        cities.get(0).setMaxArrivalTime(RouteSegment.formatTime(currentTime));

        for (RouteSegment segment : routeSegments) {
            segment.calculateTime(RouteSegment.formatTime(currentTime),
                    percentVariability);

            City destination = segment.getDestinationCity();
            int stopDuration = destination == null
                    ? 0
                    : destination.getStopDuration();

            currentTime = currentTime
                    .plusMinutes(segment.getTravelTime() + stopDuration)
                    .plusHours(segment.getTimeZoneChange());
        }
    }

    /**
     * Creates a new empty forecast plan.
     */
    public void initForecastPlan() {
        forecastPlan = new ForecastPlan();
    }

    /**
     * Retrieves forecast information for every city after the origin.
     *
     * @param websiteConnector the weather connector to use; may be null
     */
    public void getForecast(WebsiteConnector websiteConnector) {
        forecastPlan = new ForecastPlan();

        for (int i = 1; i < cities.size(); i++) {
            City city = cities.get(i);
            String arrival = city.getArrivalTime();
            String maxArrival = city.getMaxArrivalTime();
            String time = arrival;

            if (maxArrival != null
                    && !maxArrival.equals(arrival)
                    && !"Not calculated".equals(maxArrival)) {
                time = arrival + " to " + maxArrival;
            }

            String forecastInfo;

            if (websiteConnector == null) {
                forecastInfo = "No forecast available";
            } else {
                try {
                    forecastInfo = websiteConnector.getForecast(
                            city.getName(), arrival);
                } catch (RuntimeException ex) {
                    forecastInfo = "No forecast available";
                }
            }

            forecastPlan.addEntry(city.getName(), time, forecastInfo);
        }
    }

    /**
     * Returns the display text held by the forecast plan.
     *
     * @return the forecast display text
     */
    public String prepDisplay() {
        if (forecastPlan == null) {
            forecastPlan = new ForecastPlan();
        }
        return forecastPlan.toString();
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
     * Returns the cities in travel order.
     *
     * @return a copy of the city list
     */
    public List<City> getCities() {
        return new ArrayList<City>(cities);
    }

    /**
     * Returns the route segments in travel order.
     *
     * @return a copy of the route-segment list
     */
    public List<RouteSegment> getRouteSegments() {
        return new ArrayList<RouteSegment>(routeSegments);
    }

    /**
     * Returns the current forecast plan.
     *
     * @return the forecast plan
     */
    public ForecastPlan getForecastPlan() {
        return forecastPlan;
    }

    private City findCity(String cityName) {
        return findCity(cities, cityName);
    }

    private static City findCity(List<City> source, String cityName) {
        if (cityName == null) {
            return null;
        }

        String wanted = cityName.trim();

        for (City city : source) {
            if (city.getName().equalsIgnoreCase(wanted)) {
                return city;
            }
        }

        return null;
    }

    private Path filePath() {
        return filePath(null);
    }

    private Path filePath(String fileName) {
        if (fileName != null && !fileName.trim().isEmpty()) {
            Path path = Paths.get(fileName.trim());
            Path name = path.getFileName();

            if (name != null && !name.toString().contains(".")) {
                path = path.resolveSibling(
                        name.toString() + TRIP_FILE_EXTENSION);
            }

            return path;
        }

        String name = tripName == null ? "" : tripName.trim();

        if (name.isEmpty()) {
            name = "trip";
        }

        name = name.replaceAll("[\\\\/:*?\"<>|]", "_");
        return Paths.get(name + TRIP_FILE_EXTENSION);
    }

    private static String unescape(String value) {
        if (value == null) {
            return "";
        }

        StringBuilder result = new StringBuilder();
        boolean escaped = false;

        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);

            if (!escaped && character == '\\') {
                escaped = true;
                continue;
            }

            if (escaped) {
                switch (character) {
                    case 't':
                        result.append('\t');
                        break;
                    case 'r':
                        result.append('\r');
                        break;
                    case 'n':
                        result.append('\n');
                        break;
                    case '\\':
                        result.append('\\');
                        break;
                    default:
                        result.append(character);
                        break;
                }
                escaped = false;
            } else {
                result.append(character);
            }
        }

        if (escaped) {
            result.append('\\');
        }

        return result.toString();
    }
}
