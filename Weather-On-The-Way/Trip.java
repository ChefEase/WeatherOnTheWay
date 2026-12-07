import java.util.ArrayList;
import java.util.Scanner;

/**
 * A trip with cities, route segments, and a forecast plan.
 *
 * <p>This class follows the Trip details on page 16 of
 * Subm4_solution.pdf and the Trip lifeline used on pages 3 to 14. It keeps
 * the required collections, the forecast plan, the trip name, and the
 * previous city.</p>
 *
 * <p>Submission 5: the operational methods are deliberately dummy methods.
 * There is no real city management, saving/loading, arrival-time calculation,
 * reversing, variability handling, or time-zone logic yet.</p>
 */
public class Trip {

    private ArrayList<City> cities;
    private ArrayList<RouteSegment> routeSegments;
    private ForecastPlan forecastPlan;
    private String tripName;
    private City prevCity;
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
        this.startCity = null;
        this.destCity = null;
    }

    /**
     * Adds the starting city to this trip.
     *
     * @param cityName the starting city name
     */
    public void addOrigin(String cityName) {
        startCity = new City(cityName);
        cities.add(startCity);
        prevCity = startCity;
    }

    /**
     * Adds an intermediate city or the destination, together with the travel
     * time from the previous city.
     *
     * @param cityName the city name
     * @param travelTime the travel time for the leg, in minutes
     * @param timeZoneChange the time-zone change for the leg
     */
    public void addCity(String cityName, int travelTime, int timeZoneChange) {
        City city = new City(cityName);
        cities.add(city);

        if (prevCity != null) {
            routeSegments.add(new RouteSegment(city, travelTime, timeZoneChange));
        }

        destCity = city;
        prevCity = city;
    }

    /**
     * Stores a stop duration on a city already in this trip.
     *
     * @param cityName the city that has the stop
     * @param duration the stop duration in minutes
     */
    public void addStop(String cityName, int duration) {
        City city = findCity(cityName);
        if (city != null) {
            city.setStop(duration);
        }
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

    private City findCity(String cityName) {
        if (cityName == null) {
            return null;
        }
        for (City city : cities) {
            if (cityName.equalsIgnoreCase(city.getName())) {
                return city;
            }
        }
        return null;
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
     * Dummy version of the CALCULATE TIMES operation from page 12.
     *
     * @param startTime the trip start time
     * @param percentVariability the variability percentage
     */
    public void calculateTimes(String startTime, float percentVariability) {
        // Submission 5 dummy: no arrival-time or variability calculation yet.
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
