/**
 * A city used in a trip.
 *
 * <p>A city stores its name, whether the name is valid, the time spent
 * stopped there, and the arrival-time information calculated for it. The
 * arrival values are display strings so the UI can show either an exact time
 * or an arrival range without knowing how the values were produced.</p>
 */
public class City {

    private static final String NOT_CALCULATED = "Not calculated";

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
        this.cityName = cityName == null ? "" : cityName.trim();
        this.isValid = !this.cityName.isEmpty();
        this.stopDuration = 0;
        this.arrivalTime = NOT_CALCULATED;
        this.maxArrivalTime = NOT_CALCULATED;
    }

    /**
     * Validates and stores a city name.
     *
     * <p>A city name is valid when it contains at least one visible
     * character. The name is trimmed before it is stored so that accidental
     * leading and trailing spaces do not create different city names.</p>
     *
     * @param name the city name to validate
     * @return true when the name is not blank
     */
    public boolean validateCity(String name) {
        String trimmed = name == null ? "" : name.trim();

        if (trimmed.isEmpty()) {
            this.isValid = false;
            return false;
        }

        this.cityName = trimmed;
        this.isValid = true;
        return true;
    }

    /**
     * Returns whether this city currently has a valid name.
     *
     * @return true when the city name is valid
     */
    public boolean isValid() {
        return isValid;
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
     * @param duration the stop duration in minutes
     * @throws IllegalArgumentException when the duration is negative
     */
    public void setStop(int duration) {
        if (duration < 0) {
            throw new IllegalArgumentException(
                    "Stop duration cannot be negative.");
        }
        this.stopDuration = duration;
    }

    /**
     * Returns the stop duration used when calculating travel times.
     *
     * @return the stop duration in minutes
     */
    public int getStopDuration() {
        return stopDuration;
    }

    /**
     * Stores the calculated arrival time.
     *
     * @param arrival the arrival time to display
     */
    public void setArrivalTime(String arrival) {
        this.arrivalTime = arrival == null || arrival.trim().isEmpty()
                ? NOT_CALCULATED
                : arrival.trim();
    }

    /**
     * Returns the calculated arrival time.
     *
     * @return the arrival time to display
     */
    public String getArrivalTime() {
        return arrivalTime;
    }

    /**
     * Stores the latest arrival time in the variability range.
     *
     * @param maxTime the maximum arrival time to display
     */
    public void setMaxArrivalTime(String maxTime) {
        this.maxArrivalTime = maxTime == null || maxTime.trim().isEmpty()
                ? NOT_CALCULATED
                : maxTime.trim();
    }

    /**
     * Returns the latest arrival time in the variability range.
     *
     * @return the maximum arrival time to display
     */
    public String getMaxArrivalTime() {
        return maxArrivalTime;
    }

    @Override
    public String toString() {
        return cityName;
    }
}
