/**
 * Weather Network connector.
 *
 * <p>This class exists only to preserve the approved inheritance structure
 * from page 15. It is inactive for Submission 5, which uses only Environment
 * Canada.</p>
 */
public class WeatherNetworkConnector extends WebsiteConnector {

    /**
     * Inactive city validation.
     *
     * @param cityName the city name
     * @return always false
     */
    @Override
    public boolean validateCity(String cityName) {
        return false;
    }

    /**
     * Inactive forecast retrieval.
     *
     * @param cityName the city name
     * @param time the time to check
     * @return a message saying this connector is not used
     */
    @Override
    public String getForecast(String cityName, String time) {
        return "Weather Network is not used in Submission 5.";
    }
}
