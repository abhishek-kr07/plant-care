package service;

import model.WeatherData;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Service class for Weather Information.
 * Uses the Open-Meteo Geocoding API (free, no API key required) to:
 *  1. Resolve city name to latitude/longitude
 *  2. Fetch current weather from Open-Meteo weather API
 *  3. Generate farming advice based on weather conditions
 *
 * Falls back gracefully to manual entry mode if network is unavailable.
 *
 * @author FarmingAssistant
 * @version 1.0
 */
public class WeatherService {

    // ─── API Endpoints ─────────────────────────────────────────────────────────
    private static final String GEOCODING_API  = "https://geocoding-api.open-meteo.com/v1/search?name=%s&count=1&language=en&format=json";
    private static final String WEATHER_API    = "https://api.open-meteo.com/v1/forecast?latitude=%f&longitude=%f&current=temperature_2m,relative_humidity_2m,apparent_temperature,wind_speed_10m,precipitation,weather_code&wind_speed_unit=kmh&timezone=auto";
    private static final int    TIMEOUT_MS     = 5000;  // 5 second timeout

    // ─── WMO Weather Code Descriptions ────────────────────────────────────────
    // Based on: https://open-meteo.com/en/docs#weathervariables
    private static final String[] WMO_CONDITIONS = {
        "Clear Sky", "Mainly Clear", "Partly Cloudy", "Overcast",
        "Fog", "Drizzle", "Moderate Drizzle", "Dense Drizzle",
        "Rain", "Moderate Rain", "Heavy Rain",
        "Snow", "Thunderstorm"
    };

    // ─── Public API ───────────────────────────────────────────────────────────

    /**
     * Fetches live weather data for the given city using Open-Meteo API.
     *
     * @param cityName  Name of the city to fetch weather for
     * @return WeatherData object populated with live data
     * @throws Exception if network is unavailable or city not found
     */
    public WeatherData fetchWeatherForCity(String cityName) throws Exception {
        // Step 1: Geocode the city name
        double[] coords = geocodeCity(cityName);
        if (coords == null) {
            throw new Exception("City '" + cityName + "' not found. Please check the spelling or try a nearby city.");
        }

        double latitude  = coords[0];
        double longitude = coords[1];

        // Step 2: Fetch weather
        return fetchWeatherFromCoords(cityName, latitude, longitude);
    }

    /**
     * Creates a WeatherData object from manual user input.
     * Used as a fallback when the user does not have internet access.
     *
     * @param city         City name (for display)
     * @param temperature  Temperature in Celsius
     * @param humidity     Humidity percentage
     * @param condition    Weather condition description
     * @return WeatherData object with farming advice generated
     */
    public WeatherData createManualWeatherData(String city, double temperature, double humidity, String condition) {
        WeatherData data = new WeatherData(city, temperature, humidity, condition);
        data.setFarmingAdvice(generateFarmingAdvice(data));
        return data;
    }

    // ─── Internal Methods ─────────────────────────────────────────────────────

    /**
     * Calls the Open-Meteo geocoding API to resolve a city name to coordinates.
     *
     * @param cityName  Name of the city
     * @return double[] {latitude, longitude}, or null if not found
     * @throws Exception on network error
     */
    private double[] geocodeCity(String cityName) throws Exception {
        String encoded = URLEncoder.encode(cityName, StandardCharsets.UTF_8);
        String urlStr  = String.format(GEOCODING_API, encoded);

        String response = httpGet(urlStr);

        // Simple JSON parsing (no external library needed)
        if (!response.contains("\"results\"") || response.contains("\"results\":[]")) {
            return null;
        }

        double lat = extractJsonDouble(response, "latitude");
        double lon = extractJsonDouble(response, "longitude");
        return new double[]{lat, lon};
    }

    /**
     * Calls the Open-Meteo weather API with latitude and longitude.
     * The API response has a "current_units" block AND a "current" block.
     * We extract the "current" block first so we don't accidentally read
     * unit strings (like "°C") instead of actual numbers.
     *
     * @param city       Display name for the city
     * @param lat        Latitude
     * @param lon        Longitude
     * @return Populated WeatherData object
     * @throws Exception on network error
     */
    private WeatherData fetchWeatherFromCoords(String city, double lat, double lon) throws Exception {
        String urlStr   = String.format(WEATHER_API, lat, lon);
        String response = httpGet(urlStr);

        // ── KEY FIX: Extract only the "current": {...} block ──────────────────
        // The response has "current_units":{...} BEFORE "current":{...}
        // Without this fix, extractJsonDouble finds "temperature_2m" inside
        // current_units where the value is "°C" (a string), returning 0.0.
        String currentBlock = extractJsonBlock(response, "\"current\":");
        if (currentBlock.isEmpty()) {
            // Fallback to full response if block extraction fails
            currentBlock = response;
        }

        double temperature = extractJsonDouble(currentBlock, "temperature_2m");
        double feelsLike   = extractJsonDouble(currentBlock, "apparent_temperature");
        double humidity    = extractJsonDouble(currentBlock, "relative_humidity_2m");
        double windSpeed   = extractJsonDouble(currentBlock, "wind_speed_10m");
        double rainfall    = extractJsonDouble(currentBlock, "precipitation");
        int    wmoCode     = (int) extractJsonDouble(currentBlock, "weather_code");

        String condition = decodeWeatherCode(wmoCode);

        System.out.println("[Weather] " + city + ": " + temperature + "°C, " +
            humidity + "% humidity, condition=" + condition + " (WMO " + wmoCode + ")");

        WeatherData data = new WeatherData(
            city, temperature, feelsLike, humidity, windSpeed,
            condition, String.valueOf(wmoCode), 0, rainfall
        );

        data.setFarmingAdvice(generateFarmingAdvice(data));
        return data;
    }

    /**
     * Extracts the JSON object that starts after the given key marker.
     * For example, extractJsonBlock(json, "\"current\":") returns the content
     * of the "current" object: {"time":"...", "temperature_2m":38.5, ...}
     *
     * @param json    Full JSON response string
     * @param marker  Key marker to locate (e.g. "\"current\":")
     * @return The JSON object string starting from '{', or empty string if not found
     */
    private String extractJsonBlock(String json, String marker) {
        int markerIdx = json.indexOf(marker);
        if (markerIdx == -1) return "";

        // Find the opening brace '{'
        int start = json.indexOf('{', markerIdx + marker.length());
        if (start == -1) return "";

        // Walk forward counting braces to find the matching closing '}'
        int depth = 0;
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '{') depth++;
            else if (c == '}') {
                depth--;
                if (depth == 0) {
                    return json.substring(start, i + 1);
                }
            }
        }
        return "";
    }

    /**
     * Performs an HTTP GET request and returns the response body as a string.
     *
     * @param urlString  Full URL to request
     * @return Response body text
     * @throws Exception on IO or HTTP error
     */
    private String httpGet(String urlString) throws Exception {
        URI uri = new URI(urlString);
        HttpURLConnection conn = (HttpURLConnection) uri.toURL().openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(TIMEOUT_MS);
        conn.setReadTimeout(TIMEOUT_MS);
        conn.setRequestProperty("User-Agent", "FarmingAssistant/1.0");

        int status = conn.getResponseCode();
        if (status != 200) {
            throw new Exception("HTTP Error: " + status);
        }

        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(conn.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        conn.disconnect();
        return sb.toString();
    }

    /**
     * Extracts a numeric value from a JSON string by key name.
     * Searches only within the provided json substring (ideally a specific block).
     *
     * @param json  JSON string to search within
     * @param key   Key whose numeric value to extract
     * @return Parsed double value, or 0.0 if not found or not a number
     */
    private double extractJsonDouble(String json, String key) {
        String search = "\"" + key + "\":";
        int idx = json.indexOf(search);
        if (idx == -1) return 0.0;

        // Start right after the colon
        int start = idx + search.length();

        // Skip any whitespace
        while (start < json.length() && Character.isWhitespace(json.charAt(start))) start++;

        // If the value starts with a quote, it's a string — not a number
        if (start < json.length() && json.charAt(start) == '"') return 0.0;

        // Read the number (including optional leading minus and decimal point)
        int end = start;
        if (end < json.length() && json.charAt(end) == '-') end++;
        while (end < json.length() && (Character.isDigit(json.charAt(end)) || json.charAt(end) == '.')) {
            end++;
        }

        if (end == start) return 0.0;  // No digits found

        try {
            return Double.parseDouble(json.substring(start, end));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    /**
     * Converts a WMO weather code to a human-readable condition string.
     *
     * @param code  WMO weather interpretation code
     * @return Human-readable weather condition
     */
    private String decodeWeatherCode(int code) {
        if (code == 0)                    return "Clear Sky";
        if (code == 1)                    return "Mainly Clear";
        if (code == 2)                    return "Partly Cloudy";
        if (code == 3)                    return "Overcast";
        if (code >= 45 && code <= 48)     return "Foggy";
        if (code >= 51 && code <= 57)     return "Drizzle";
        if (code >= 61 && code <= 65)     return "Rain";
        if (code >= 71 && code <= 77)     return "Snow";
        if (code >= 80 && code <= 82)     return "Rain Showers";
        if (code >= 95 && code <= 99)     return "Thunderstorm";
        return "Mixed Conditions";
    }

    // ─── Farming Advice Generator ─────────────────────────────────────────────

    /**
     * Generates farming-specific advice based on weather conditions.
     * This is the core AI logic of the Weather Module.
     *
     * @param data  WeatherData with current conditions
     * @return Multi-line farming advice string
     */
    public String generateFarmingAdvice(WeatherData data) {
        StringBuilder advice = new StringBuilder();
        double temp     = data.getTemperature();
        double humidity = data.getHumidity();
        double rainfall = data.getRainfall();
        String condition = data.getWeatherCondition().toLowerCase();

        // ── Temperature-based advice ──────────────────────────────────────────
        if (temp > 38) {
            advice.append("🌡️ HEAT STRESS: Temperatures are critically high. Irrigate crops in early morning or evening to prevent heat damage. Cover seedlings if possible.\n\n");
        } else if (temp > 30) {
            advice.append("☀️ WARM CONDITIONS: Good for warm-season crops like Maize, Cotton, and Groundnut. Ensure adequate irrigation.\n\n");
        } else if (temp >= 18 && temp <= 30) {
            advice.append("✅ IDEAL TEMPERATURE: Excellent growing conditions for most crops. Monitor soil moisture regularly.\n\n");
        } else if (temp < 10) {
            advice.append("❄️ COLD ALERT: Risk of frost damage. Cover tender plants. Avoid irrigation at night. Delay sowing.\n\n");
        } else {
            advice.append("🌤️ COOL CONDITIONS: Suitable for Rabi crops like Wheat, Mustard, and Barley.\n\n");
        }

        // ── Humidity-based advice ─────────────────────────────────────────────
        if (humidity > 85) {
            advice.append("💧 HIGH HUMIDITY: High risk of fungal diseases (blight, rust, mildew). Apply preventive fungicide. Improve field drainage and air circulation.\n\n");
        } else if (humidity > 65) {
            advice.append("🌫️ MODERATE HUMIDITY: Watch for early signs of fungal diseases. Consider foliar fungicide spray as a precaution.\n\n");
        } else {
            advice.append("💨 LOW HUMIDITY: Increase irrigation frequency. Drought-tolerant crops like Bajra and Jowar are well-suited for these conditions.\n\n");
        }

        // ── Rainfall-based advice ──────────────────────────────────────────────
        if (rainfall > 10) {
            advice.append("🌧️ HEAVY RAINFALL: Delay fertilizer application to avoid runoff. Check field drainage. Postpone harvesting until fields dry.\n\n");
        } else if (rainfall > 2) {
            advice.append("🌦️ LIGHT RAIN: Good natural irrigation. Reduce supplemental watering. Good time for basal fertilizer application after rain stops.\n\n");
        }

        // ── Condition-based advice ─────────────────────────────────────────────
        if (condition.contains("thunder")) {
            advice.append("⛈️ THUNDERSTORM WARNING: Stay off the field. Secure farm equipment. Check for crop lodging after the storm.\n\n");
        } else if (condition.contains("fog")) {
            advice.append("🌁 FOG CONDITIONS: Spray operations are ineffective in fog. Wait for clearer conditions. Risk of aphid and whitefly activity.\n\n");
        } else if (condition.contains("clear")) {
            advice.append("🌞 CLEAR SKY: Excellent conditions for field operations — spraying, harvesting, and land preparation.\n\n");
        }

        if (advice.length() == 0) {
            advice.append("🌾 GENERAL ADVICE: Monitor your crops daily. Maintain proper irrigation and pest management schedules.");
        }

        return advice.toString().trim();
    }
}
