package controller;

import model.Fertilizer;
import service.FertilizerService;
import java.util.List;

/**
 * Controller class for the Fertilizer Suggestion module.
 * Validates inputs and delegates recommendation logic to FertilizerService.
 *
 * @author FarmingAssistant
 * @version 1.0
 */
public class FertilizerController {

    private final FertilizerService fertilizerService;

    /**
     * Constructs a FertilizerController with its own service instance.
     */
    public FertilizerController() {
        this.fertilizerService = new FertilizerService();
    }

    /**
     * Returns a fertilizer recommendation for the given crop and soil type.
     *
     * @param cropName  Selected crop name
     * @param soilType  Selected soil type
     * @return Fertilizer recommendation (never null)
     * @throws IllegalArgumentException if inputs are invalid
     */
    public Fertilizer getRecommendation(String cropName, String soilType) {
        if (cropName == null || cropName.isBlank()) {
            throw new IllegalArgumentException("Please select a crop.");
        }
        if (soilType == null || soilType.isBlank()) {
            throw new IllegalArgumentException("Please select a soil type.");
        }

        return fertilizerService.getRecommendation(cropName, soilType);
    }

    /**
     * Returns all available crop names for the dropdown.
     */
    public List<String> getAvailableCropNames() {
        return fertilizerService.getAvailableCropNames();
    }
}
