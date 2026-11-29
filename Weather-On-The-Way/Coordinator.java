/**
 * Minimal Coordinator stub for the current UI step.
 *
 * <p>This class only supports the Create Trip and Add Stop wiring. Trip
 * storage, stops, weather, and arrival calculations are not implemented
 * here.</p>
 */
public class Coordinator {

    /**
     * Dummy trip initialisation used by the trip-creation UI.
     *
     * @param startCity user-entered starting city
     * @param destCity destination placeholder; not implemented yet
     * @return a dummy response for the UI to display
     */
    public String initTrip(String startCity, String destCity) {
        return "Coordinator received starting city: " + startCity + ".";
    }

    /**
     * Dummy stop addition used by the stops UI.
     *
     * @param stopCity user-entered stop city
     * @param travelHours travel duration to the stop, in hours
     * @param stopMinutes stop duration, in minutes
     * @return a dummy response for the UI to display
     */
    public String addStop(String stopCity, double travelHours, int stopMinutes) {
        return "Coordinator received stop: " + stopCity + " ("
                + travelHours + " h travel, " + stopMinutes + " min stop).";
    }
}
