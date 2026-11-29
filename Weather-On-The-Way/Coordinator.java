/**
 * Minimal Coordinator stub for the current UI step.
 *
 * <p>This class only supports the Create Trip wiring. Trip storage, stops,
 * weather, and arrival calculations are not implemented here.</p>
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
}
