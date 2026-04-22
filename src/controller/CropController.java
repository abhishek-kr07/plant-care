package controller;

import service.CropService;
import service.CropService.CropRecommendation;
import java.util.List;

/**
 * Controller class for the Crop Recommendation module.
 * Bridges the CropRecommendationPanel (View) and CropService (Model/Service).
 * Handles input validation and delegates business logic to the service layer.
 *
 * @author FarmingAssistant
 * @version 1.0
 */
public class CropController {

    private final CropService cropService;

    /**
     * Constructs a CropController with its own service instance.
     */
    public CropController() {
        this.cropService = new CropService();
    }

    /**
     * Returns crop recommendations for the given inputs.
     *
     * @param soilType    Selected soil type
     * @param season      Selected season
     * @param temperature Temperature value from slider
     * @return List of CropRecommendation results (sorted by score)
     * @throws IllegalArgumentException if temperature is out of range
     */
    public List<CropRecommendation> getRecommendations(String soilType, String season, double temperature) {
        // Input validation
        if (soilType == null || soilType.isBlank()) {
            throw new IllegalArgumentException("Please select a soil type.");
        }
        if (season == null || season.isBlank()) {
            throw new IllegalArgumentException("Please select a season.");
        }
        if (temperature < -10 || temperature > 60) {
            throw new IllegalArgumentException("Temperature must be between -10°C and 60°C.");
        }

        return cropService.getRecommendations(soilType, season, temperature);
    }

    /**
     * Returns all available soil types from the database.
     */
    public List<String> getAvailableSoilTypes() {
        return cropService.getAvailableSoilTypes();
    }

    /**
     * Returns all available seasons from the database.
     */
    public List<String> getAvailableSeasons() {
        return cropService.getAvailableSeasons();
    }

    /**
     * Returns total crop count for dashboard display.
     */
    public int getTotalCropCount() {
        return cropService.getTotalCropCount();
    }
}
