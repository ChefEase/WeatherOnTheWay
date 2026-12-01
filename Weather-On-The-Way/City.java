/**
 * A city used in a trip.
 *
 * <p>This class follows the City lifeline used in Subm4_solution.pdf pages
 * 4, 5, 6, 12 and 13. It stores the city name, its validation state, the stop
 * duration, and the arrival times that the RouteSegment will set later.</p>
 *
 * <p>Submission 5: the methods are intentionally simple/dummy. There is no
 * real weather lookup, arrival-time calculation, time-zone handling, or
 * persistence here.</p>
 */
public class City {

    private String cityName;
    private boolean isValid;
    private int stopDuration;
    private String arrivalTime;
    private String maxArrivalTime;

    /**
     * Creates a city from the name entered by the user.
     *
     * @param cityName the name of the city
     */
    public City(String cityName) {
        this.cityName = cityName;
        this.isValid = cityName != null && !cityName.trim().isEmpty();
        this.stopDuration = 0;
        this.arrivalTime = "Not calculated";
        this.maxArrivalTime = "Not calculated";
    }

    /**
     * Dummy validation for Submission 5.
     *
     * <p>Page 4 validates a city through the weather connectors. For now this
     * simply checks that the name is not blank; no web service is called.</p>
     *
     * @param name the city name to validate
     * @return true when the name is not blank
     */
    public boolean validateCity(String name) {
        this.isValid = name != null && !name.trim().isEmpty();
        return this.isValid;
    }

    /**
     * Returns the city name used by the ADD STOP and forecast sequences.
     *
     * @return the city name
     */
    public String getName() {
        return cityName;
    }

    /**
     * Stores the stop duration for this city.
     *
     * @param duration the stop duration
     */
    public void setStop(int duration) {
        this.stopDuration = duration;
    }

    /**
     * Returns the stop duration used when calculating travel times.
     *
     * @return the stop duration
     */
    public int getStopDuration() {
        return stopDuration;
    }

    /**
     * Stores a dummy arrival time.
     *
     * @param arrival the arrival time to display
     */
    public void setArrivalTime(String arrival) {
        this.arrivalTime = arrival;
    }

    /**
     * Returns the dummy arrival time.
     *
     * @return the arrival time
     */
    public String getArrivalTime() {
        return arrivalTime;
    }

    /**
     * Stores a dummy maximum arrival time.
     *
     * @param maxTime the maximum arrival time to display
     */
    public void setMaxArrivalTime(String maxTime) {
        this.maxArrivalTime = maxTime;
    }

    /**
     * Returns the dummy maximum arrival time.
     *
     * @return the maximum arrival time
     */
    public String getMaxArrivalTime() {
        return maxArrivalTime;
    }

    @Override
    public String toString() {
        return cityName;
    }
}
