package controller;

import model.WeatherData;
import service.WeatherService;

/**
 * Controller class for the Weather Information module.
 * Handles user input, delegates API calls to WeatherService,
 * and catches network errors to provide meaningful messages.
 *
 * @author FarmingAssistant
 * @version 1.0
 */
public class WeatherController {

    private final WeatherService weatherService;

    /**
     * Constructs a WeatherController with its own service instance.
     */
    public WeatherController() {
        this.weatherService = new WeatherService();
    }

    /**
     * Fetches live weather data for the given city name.
     *
     * @param cityName  Name of the city to look up
     * @return WeatherData object with live data and farming advice
     * @throws Exception if network is unavailable or city not found
     */
    public WeatherData fetchWeather(String cityName) throws Exception {
        if (cityName == null || cityName.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter a city name.");
        }

        return weatherService.fetchWeatherForCity(cityName.trim());
    }

    /**
     * Creates weather data from manual user input (offline mode).
     *
     * @param city         City name for display
     * @param temperature  Temperature in Celsius
     * @param humidity     Humidity percentage
     * @param condition    Weather condition description
     * @return WeatherData object with generated farming advice
     * @throws IllegalArgumentException if values are out of range
     */
    public WeatherData createManualWeather(String city, double temperature, double humidity, String condition) {
        if (city == null || city.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter a location name.");
        }
        if (temperature < -30 || temperature > 60) {
            throw new IllegalArgumentException("Temperature must be between -30°C and 60°C.");
        }
        if (humidity < 0 || humidity > 100) {
            throw new IllegalArgumentException("Humidity must be between 0% and 100%.");
        }

        return weatherService.createManualWeatherData(city.trim(), temperature, humidity, condition);
    }
}
