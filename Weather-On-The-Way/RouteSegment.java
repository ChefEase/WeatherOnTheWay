import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/**
 * One leg of a trip between two cities.
 *
 * <p>This class follows the RouteSeg/RouteSegment lifeline used in
 * Subm4_solution.pdf pages 5, 12, 13 and 15. The segment holds the departure
 * city, the destination city, the travel time, and the time-zone change shown
 * in the ADD CITY sequence.</p>
 *
 * <p>Submission 6: {@link #calculateTime(LocalDateTime, float)} adds the
 * departure city's stop duration and the leg's travel duration, stores the
 * resulting arrival time on the destination city, and returns the new current
 * time. The time-zone change is still stored only as data.</p>
 */
public class RouteSegment {

    private static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);

    private City city;
    private City nextCity;
    private int travelTime;
    private int timeZoneChange;

    /**
     * Creates a route segment for the previous city.
     *
     * <p>This matches the ADD CITY creation
     * {@code RouteSeg(prevCity, travelTime, tzChange)} on page 5.</p>
     *
     * @param city the city this segment departs from
     * @param travelTime the travel time for this leg
     * @param timeZoneChange the time-zone change for this leg
     */
    public RouteSegment(City city, int travelTime, int timeZoneChange) {
        this.city = city;
        this.nextCity = null;
        this.travelTime = travelTime;
        this.timeZoneChange = timeZoneChange;
    }

    /**
     * Calculates the arrival time for this leg.
     *
     * <p>The calculation follows the CALCULATE TIMES sequence diagram: the
     * departure city's stop duration is added first, then the travel duration
     * of this segment. The result is stored on the destination city, not on
     * the departure city. Because {@link LocalDateTime} is immutable, the new
     * value is returned to the caller so the trip can continue from it.</p>
     *
     * @param currentTime the time the traveller is ready to leave the
     *        departure city
     * @param percentVariability the variability percentage; arrival
     *        variability is not part of this phase
     * @return the arrival time at the destination city
     * @throws IllegalArgumentException when {@code currentTime} is null
     */
    public LocalDateTime calculateTime(LocalDateTime currentTime,
            float percentVariability) {
        if (currentTime == null) {
            throw new IllegalArgumentException(
                    "A current time is required to calculate an arrival.");
        }

        LocalDateTime arrival = currentTime;

        if (city != null && city.getStopDuration() > 0) {
            arrival = arrival.plusMinutes(city.getStopDuration());
        }

        if (travelTime > 0) {
            arrival = arrival.plusMinutes(travelTime);
        }

        if (nextCity != null) {
            String displayTime = DISPLAY_FORMAT.format(arrival);
            nextCity.setArrivalTime(displayTime);
            nextCity.setMaxArrivalTime(displayTime);
        }

        return arrival;
    }

    /**
     * Convenience version of {@link #calculateTime(LocalDateTime, float)} for
     * callers that hold the current time as text.
     *
     * @param currentTime the current time, as {@code H:mm} or {@code h:mm a}
     * @param percentVariability the variability percentage
     * @throws IllegalArgumentException when the time cannot be parsed
     */
    public void calculateTime(String currentTime, float percentVariability) {
        calculateTime(parseTime(currentTime), percentVariability);
    }

    /**
     * Parses a time used by the convenience method above.
     *
     * @param value the time text
     * @return the parsed time
     * @throws IllegalArgumentException when the text is null or unsupported
     */
    private LocalDateTime parseTime(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "A current time is required to calculate an arrival.");
        }

        String text = value.trim();
        DateTimeFormatter[] formats = {
            DateTimeFormatter.ofPattern("H:mm", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("H:mm:ss", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("h:mm:ss a", Locale.ENGLISH)
        };

        for (DateTimeFormatter format : formats) {
            try {
                return LocalDateTime.of(java.time.LocalDate.now(),
                        java.time.LocalTime.parse(text, format));
            } catch (DateTimeParseException ex) {
                // Try the next supported format.
            }
        }

        throw new IllegalArgumentException(
                "Unsupported time format: \"" + value + "\"");
    }

    /**
     * Returns the departure city associated with this segment.
     *
     * @return the departure city
     */
    public City getCity() {
        return city;
    }

    /**
     * Returns the destination city that receives the arrival time.
     *
     * @return the destination city, or null when it has not been set
     */
    public City getNextCity() {
        return nextCity;
    }

    /**
     * Sets the destination city that receives the arrival time.
     *
     * @param nextCity the destination city
     */
    public void setNextCity(City nextCity) {
        this.nextCity = nextCity;
    }

    /**
     * Returns the stored travel time.
     *
     * @return the travel time
     */
    public int getTravelTime() {
        return travelTime;
    }

    /**
     * Returns the stored time-zone change.
     *
     * @return the time-zone change
     */
    public int getTimeZoneChange() {
        return timeZoneChange;
    }

    @Override
    public String toString() {
        String cityName = city == null ? "Unknown city" : city.getName();
        String destination = nextCity == null ? "?" : nextCity.getName();
        return cityName + " -> " + destination + " (" + travelTime
                + " travel time)";
    }
}
