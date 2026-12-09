/**
 * Environment Canada connector.
 *
 * <p>This is the only active weather connector for Submission 5. Each method
 * returns a simple hardcoded response; there is no real website connection,
 * scraping, API key, or validation.</p>
 */
public class EnvCanConnector extends WebsiteConnector {

    /**
     * Dummy city validation.
     *
     * <p>Every city is accepted for Submission 5.</p>
     *
     * @param cityName the city name
     * @return always true
     */
    @Override
    public boolean validateCity(String cityName) {
        return true;
    }

    /**
     * Returns hardcoded forecast information.
     *
     * <p>The required Submission 5 cities are included here. No real weather
     * data is retrieved.</p>
     *
     * @param cityName the city name
     * @param time the time to check
     * @return a hardcoded forecast string
     */
    @Override
    public String getForecast(String cityName, String time) {
        if ("Saint John".equalsIgnoreCase(cityName)) {
            return "10% chance of rain";
        }
        if ("Moncton".equalsIgnoreCase(cityName)) {
            return "30% chance of rain";
        }
        if ("Halifax".equalsIgnoreCase(cityName)) {
            return "60% chance of rain";
        }
        return "0% chance of rain";
    }
}
