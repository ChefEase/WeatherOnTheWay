/**
 * Common parent for the weather website connectors.
 *
 * <p>This preserves the inheritance relationship shown on page 15 of
 * Subm4_solution.pdf. The concrete connectors provide the actual method
 * bodies.</p>
 *
 * <p>Submission 5: no real website connection, scraping, or API key is used.</p>
 */
public abstract class WebsiteConnector {

    /**
     * Checks whether a city name is valid.
     *
     * @param cityName the city name to validate
     * @return true when the connector accepts the city
     */
    public abstract boolean validateCity(String cityName);

    /**
     * Returns forecast information for a city and time.
     *
     * @param cityName the city name
     * @param time the time to check
     * @return the forecast information to display
     */
    public abstract String getForecast(String cityName, String time);
}
