/**
 * Minimal Coordinator stub for the current UI step.
 *
 * <p>This class supports the Create Trip wiring and the Add Stop sequence.
 * Trip storage, travel details, weather, and arrival calculations are not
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
