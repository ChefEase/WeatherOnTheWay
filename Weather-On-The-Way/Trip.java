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
 * and the add methods store the trip's cities, route segments, and stops.
 * Saving/loading, reversing, variability ranges, and real time-zone conversion
 * remain for later work.</p>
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
        City origin = new City(cityName);
        cities.add(origin);
        prevCity = origin;
    }

    /**
     * Adds a city and the route segment leading to it.
     *
     * <p>This matches the ADD CITY operation from page 5. The new segment
     * belongs to the previous city, as required by the arrival-time
     * calculation.</p>
     *
     * @param cityName the city name
     * @param travelTime the travel time for the leg
     * @param timeZoneChange the time-zone change for the leg
     */
    public void addCity(String cityName, int travelTime, int timeZoneChange) {
        City city = new City(cityName);
        cities.add(city);

        if (prevCity != null) {
            routeSegments.add(new RouteSegment(prevCity, travelTime,
                    timeZoneChange));
        }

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
     * Dummy version of the SAVE TRIP operation from page 7.
     */
    public void saveTrip() {
        // Submission 5 dummy: no file storage yet.
    }

    /**
     * Dummy version of the LOAD TRIP operation from page 8.
     *
     * @param scanner the scanner that would read the saved trip
     * @return dummy trip information for the UI
     */
    public String load(Scanner scanner) {
        // Submission 5 dummy: no file loading yet.
        return "Trip information is not loaded yet.";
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
        LocalDateTime currentTime = parseStartTime(startTime);

        if (cities.isEmpty()) {
            return;
        }

        City origin = cities.get(0);
        String start = DISPLAY_FORMAT.format(currentTime);
        origin.setArrivalTime(start);
        origin.setMaxArrivalTime(start);

        for (int i = 0; i < routeSegments.size(); i++) {
            RouteSegment segment = routeSegments.get(i);

            if (segment == null) {
                continue;
            }

            if (i + 1 < cities.size()) {
                segment.setNextCity(cities.get(i + 1));
            }

            currentTime = segment.calculateTime(currentTime,
                    percentVariability);
        }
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
     * Dummy version of the GET FORECAST operation from page 13.
     *
     * @param websiteConnector the weather connector that would be used
     */
    public void getForecast(WebsiteConnector websiteConnector) {
        // Submission 5 dummy: no actual forecast retrieval yet.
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
