import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/**
 * One leg of a trip between two cities.
 *
 * <p>A route segment owns the travel information for one journey: the city
 * the leg departs from, the city it reaches, the travel time, and the
 * time-zone change. The travel time is stored in minutes. Times are displayed
 * with the same short format used by the UI (for example
 * {@code 10:30 AM}).</p>
 */
public class RouteSegment {

    private static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("h:mm a", Locale.US);

    private static final DateTimeFormatter[] INPUT_FORMATS = {
        DateTimeFormatter.ofPattern("h:mm a", Locale.US),
        DateTimeFormatter.ofPattern("h:mma", Locale.US),
        DateTimeFormatter.ofPattern("h:mm:ss a", Locale.US),
        DateTimeFormatter.ofPattern("h:mm:ssa", Locale.US),
        DateTimeFormatter.ofPattern("h a", Locale.US),
        DateTimeFormatter.ofPattern("ha", Locale.US),
        DateTimeFormatter.ofPattern("H:mm", Locale.US),
        DateTimeFormatter.ofPattern("H:mm:ss", Locale.US)
    };

    private City city;
    private City destinationCity;
    private int travelTime;
    private int timeZoneChange;

    /**
     * Creates a route segment for the supplied city.
     *
     * <p>The supplied city is the departure city for the leg. When only this
     * constructor is used, arrival calculations still target that same city
     * so older callers keep working.</p>
     *
     * @param city the departure city of this segment
     * @param travelTime the travel time for this leg, in minutes
     * @param timeZoneChange the time-zone change for this leg, in hours
     */
    public RouteSegment(City city, int travelTime, int timeZoneChange) {
        this(city, null, travelTime, timeZoneChange);
    }

    /**
     * Creates a route segment that connects two cities.
     *
     * @param departureCity the city the leg departs from
     * @param destinationCity the city reached by the leg
     * @param travelTime the travel time for this leg, in minutes
     * @param timeZoneChange the time-zone change for this leg, in hours
     */
    public RouteSegment(City departureCity, City destinationCity,
            int travelTime, int timeZoneChange) {
        if (travelTime < 0) {
            throw new IllegalArgumentException(
                    "Travel time cannot be negative.");
        }
        this.city = departureCity;
        this.destinationCity = destinationCity;
        this.travelTime = travelTime;
        this.timeZoneChange = timeZoneChange;
    }

    /**
     * Calculates and stores the arrival times for this segment.
     *
     * <p>The normal arrival is the current time plus the travel time. The
     * maximum arrival adds the variability percentage of the travel time.
     * Stop durations are handled by {@link Trip} after this method returns,
     * because a stop delays the next leg rather than the arrival at the city
     * where the stop happens.</p>
     *
     * @param currentTime the departure time from the previous city
     * @param percentVariability the variability percentage; values below zero
     *        are treated as zero
     */
    public void calculateTime(String currentTime, float percentVariability) {
        LocalTime departure = parseTime(currentTime);
        City arrivalCity = getDestinationCity();

        if (arrivalCity == null) {
            return;
        }

        if (departure == null) {
            arrivalCity.setArrivalTime(currentTime);
            arrivalCity.setMaxArrivalTime(currentTime);
            return;
        }

        float variability = Math.max(0f, percentVariability);
        int bufferMinutes = Math.round(travelTime * (variability / 100f));

        LocalTime arrival = departure.plusMinutes(travelTime);
        LocalTime maxArrival = arrival.plusMinutes(bufferMinutes);

        arrivalCity.setArrivalTime(formatTime(arrival));
        arrivalCity.setMaxArrivalTime(formatTime(maxArrival));
    }

    /**
     * Parses a time entered in any of the formats accepted by the UI.
     *
     * @param value the time text
     * @return the parsed time, or null when the text cannot be parsed
     */
    static LocalTime parseTime(String value) {
        if (value == null) {
            return null;
        }

        String text = value.trim();
        if (text.isEmpty()) {
            return null;
        }

        for (DateTimeFormatter format : INPUT_FORMATS) {
            try {
                return LocalTime.parse(text.toUpperCase(Locale.US), format);
            } catch (DateTimeParseException ex) {
                // Try the next accepted format.
            }
        }

        return null;
    }

    /**
     * Formats a time for display in the UI.
     *
     * @param time the time to format
     * @return the formatted time
     */
    static String formatTime(LocalTime time) {
        return DISPLAY_FORMAT.format(time);
    }

    /**
     * Returns the city the leg departs from.
     *
     * @return the departure city
     */
    public City getCity() {
        return city;
    }

    /**
     * Returns the city reached by this segment.
     *
     * @return the destination city, or the departure city when this segment
     *         was created without a separate destination
     */
    public City getDestinationCity() {
        return destinationCity == null ? city : destinationCity;
    }

    /**
     * Returns the stored travel time.
     *
     * @return the travel time in minutes
     */
    public int getTravelTime() {
        return travelTime;
    }

    /**
     * Returns the stored time-zone change.
     *
     * @return the time-zone change in hours
     */
    public int getTimeZoneChange() {
        return timeZoneChange;
    }

    @Override
    public String toString() {
        String cityName = city == null ? "Unknown city" : city.getName();

        if (destinationCity != null && destinationCity != city) {
            return cityName + " \u2192 " + destinationCity.getName()
                    + " (" + travelTime + " min travel, "
                    + timeZoneChange + " h time-zone change)";
        }

        return cityName + " (" + travelTime + " min travel, "
                + timeZoneChange + " h time-zone change)";
    }
}
