import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Minimal Coordinator stub for the current UI step.
 *
 * <p>This class supports the Create Trip, Add Destination, Add Stop, and
 * weather-plan request wiring. Trip storage, real travel details, real
 * forecasts, time-zone handling, and arrival calculations are not
 * implemented here.</p>
 *
 * <p><strong>Contract note:</strong> {@code FinalClassDiagram.pdf} does not
 * list any stop method on Coordinator. {@link #addStop(String, int)} follows
 * the older ADD STOP sequence ({@code UI -> Coordinator.addStop(cityName,
 * duration)}) so the UI can be exercised, but it is a temporary dummy and
 * must be replaced by the approved Coordinator/domain methods before real
 * stop data is stored.</p>
 */
public class Coordinator {

    /**
     * Dummy trip initialisation used by the trip-creation UI.
     *
     * @param startCity user-entered starting city
     * @param destCity user-entered destination city
     * @return a dummy response for the UI to display
     */
    public String initTrip(String startCity, String destCity) {
        return "Coordinator received trip: " + startCity + " -> " + destCity + ".";
    }

    /**
     * Dummy destination update used by the final-destination UI.
     *
     * <p>Mirrors the ADD CITY sequence with the time-zone parameter removed,
     * because time zones are out of scope for this submission.</p>
     *
     * @param cityName user-entered destination city
     * @param travelTime travel duration to the destination, in hours
     * @return a dummy response for the UI to display
     */
    public String addCity(String cityName, double travelTime) {
        return "Coordinator received destination: " + cityName
                + " (" + travelTime + " h away).";
    }

    /**
     * Dummy weather-plan request used by the Generate Weather Plan button.
     *
     * <p>Mirrors the REQUEST FORECAST FOR TRIP sequence call
     * {@code getForecast(startTime)}. The returned rows are fixed dummy data;
     * no forecast is generated, no arrival times are calculated, and no API is
     * contacted.</p>
     *
     * @param startTime user-selected departure date and time
     * @return dummy weather-plan rows for the UI to display
     */
    public List<WeatherEntry> getForecast(LocalDateTime startTime) {
        List<WeatherEntry> entries = new ArrayList<>();
        entries.add(new WeatherEntry("Moncton", "10:30 AM", 30));
        entries.add(new WeatherEntry("Halifax", "1:20 PM", 10));
        return entries;
    }

    /**
     * One read-only row in the weather-plan results table.
     *
     * <p>This is a simple transfer type for the current dummy response. It does
     * not calculate, store, or fetch weather data.</p>
     */
    public static final class WeatherEntry {
        private final String cityName;
        private final String arrivalTime;
        private final int rainChancePercent;

        public WeatherEntry(String cityName, String arrivalTime, int rainChancePercent) {
            this.cityName = cityName;
            this.arrivalTime = arrivalTime;
            this.rainChancePercent = rainChancePercent;
        }

        public String getCityName() {
            return cityName;
        }

        public String getArrivalTime() {
            return arrivalTime;
        }

        public int getRainChancePercent() {
            return rainChancePercent;
        }
    }

    /**
     * Dummy stop-duration update used by the stops UI.
     *
     * <p>Mirrors the ADD STOP sequence call
     * {@code addStop(cityName, duration)}. The duration here is the
     * <em>stop</em> duration in minutes, not the travel duration.</p>
     *
     * @param stopCity user-entered stop city
     * @param stopMinutes stop duration, in minutes
     * @return a dummy response for the UI to display
     */
    public String addStop(String stopCity, int stopMinutes) {
        return "Coordinator received stop: " + stopCity
                + " (" + stopMinutes + " min stop).";
    }
}
