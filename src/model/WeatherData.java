package model;

/**
 * Model class representing weather data.
 * Used by the Weather Information Module.
 *
 * @author FarmingAssistant
 * @version 1.0
 */
public class WeatherData {

    // ─── Fields ───────────────────────────────────────────────────────────────
    private String city;
    private double temperature;       // Celsius
    private double feelsLike;         // Apparent temperature
    private double humidity;          // Percentage
    private double windSpeed;         // km/h
    private String weatherCondition;  // Clear, Cloudy, Rainy, etc.
    private String weatherCode;       // WMO code (for API)
    private double uvIndex;           // UV radiation level
    private double rainfall;          // mm/day
    private String farmingAdvice;     // AI-generated advice based on conditions
    private boolean isManualEntry;    // True if user entered manually

    // ─── Constructors ─────────────────────────────────────────────────────────

    /**
     * Full constructor for API-fetched data.
     */
    public WeatherData(String city, double temperature, double feelsLike,
                       double humidity, double windSpeed, String weatherCondition,
                       String weatherCode, double uvIndex, double rainfall) {
        this.city = city;
        this.temperature = temperature;
        this.feelsLike = feelsLike;
        this.humidity = humidity;
        this.windSpeed = windSpeed;
        this.weatherCondition = weatherCondition;
        this.weatherCode = weatherCode;
        this.uvIndex = uvIndex;
        this.rainfall = rainfall;
        this.isManualEntry = false;
        this.farmingAdvice = "";
    }

    /**
     * Simplified constructor for manual entry.
     */
    public WeatherData(String city, double temperature, double humidity, String weatherCondition) {
        this.city = city;
        this.temperature = temperature;
        this.feelsLike = temperature;
        this.humidity = humidity;
        this.windSpeed = 0;
        this.weatherCondition = weatherCondition;
        this.weatherCode = "";
        this.uvIndex = 0;
        this.rainfall = 0;
        this.isManualEntry = true;
        this.farmingAdvice = "";
    }

    // ─── Getters & Setters ────────────────────────────────────────────────────

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) { this.temperature = temperature; }

    public double getFeelsLike() { return feelsLike; }
    public void setFeelsLike(double feelsLike) { this.feelsLike = feelsLike; }

    public double getHumidity() { return humidity; }
    public void setHumidity(double humidity) { this.humidity = humidity; }

    public double getWindSpeed() { return windSpeed; }
    public void setWindSpeed(double windSpeed) { this.windSpeed = windSpeed; }

    public String getWeatherCondition() { return weatherCondition; }
    public void setWeatherCondition(String weatherCondition) { this.weatherCondition = weatherCondition; }

    public String getWeatherCode() { return weatherCode; }
    public void setWeatherCode(String weatherCode) { this.weatherCode = weatherCode; }

    public double getUvIndex() { return uvIndex; }
    public void setUvIndex(double uvIndex) { this.uvIndex = uvIndex; }

    public double getRainfall() { return rainfall; }
    public void setRainfall(double rainfall) { this.rainfall = rainfall; }

    public String getFarmingAdvice() { return farmingAdvice; }
    public void setFarmingAdvice(String farmingAdvice) { this.farmingAdvice = farmingAdvice; }

    public boolean isManualEntry() { return isManualEntry; }
    public void setManualEntry(boolean manualEntry) { isManualEntry = manualEntry; }

    @Override
    public String toString() {
        return "WeatherData{" +
                "city='" + city + '\'' +
                ", temp=" + temperature + "°C" +
                ", humidity=" + humidity + "%" +
                ", condition='" + weatherCondition + '\'' +
                '}';
    }
}
