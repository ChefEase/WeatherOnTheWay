/**
 * One leg of a trip between two cities.
 *
 * <p>This class follows the RouteSeg/RouteSegment lifeline used in
 * Subm4_solution.pdf pages 5, 12, 13 and 15. The segment holds the city it
 * belongs to, the travel time, and the time-zone change shown in the ADD CITY
 * sequence.</p>
 *
 * <p>Submission 5: the time-zone value is stored only as data. No real
 * time-zone conversion or arrival-time arithmetic is done.</p>
 */
public class RouteSegment {

    private City city;
    private int travelTime;
    private int timeZoneChange;

    /**
     * Creates a route segment for the previous city.
     *
     * <p>This matches the ADD CITY creation
     * {@code RouteSeg(prevCity, travelTime, tzChange)} on page 5.</p>
     *
     * @param city the city this segment is associated with
     * @param travelTime the travel time for this leg
     * @param timeZoneChange the time-zone change for this leg
     */
    public RouteSegment(City city, int travelTime, int timeZoneChange) {
        this.city = city;
        this.travelTime = travelTime;
        this.timeZoneChange = timeZoneChange;
    }

    /**
     * Dummy arrival-time method for Submission 5.
     *
     * <p>Page 12 shows the segment asking the city to set arrival times. This
     * method does that without doing any real travel-time, variability, or
     * time-zone calculation.</p>
     *
     * @param currentTime the current time to display
     * @param percentVariability the variability percentage; not used yet
     */
    public void calculateTime(String currentTime, float percentVariability) {
        if (city != null) {
            city.setArrivalTime(currentTime);
            city.setMaxArrivalTime(currentTime);
        }
    }

    /**
     * Returns the city associated with this segment.
     *
     * @return the city
     */
    public City getCity() {
        return city;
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
        return cityName + " (" + travelTime + " travel time)";
    }
}
