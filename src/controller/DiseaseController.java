package controller;

import model.Disease;
import service.DiseaseService;
import java.util.List;

/**
 * Controller class for the Disease Detection module.
 * Validates user inputs and delegates symptom matching to DiseaseService.
 *
 * @author FarmingAssistant
 * @version 1.0
 */
public class DiseaseController {

    private final DiseaseService diseaseService;

    /**
     * Constructs a DiseaseController with its own service instance.
     */
    public DiseaseController() {
        this.diseaseService = new DiseaseService();
    }

    /**
     * Detects diseases matching the described symptoms.
     *
     * @param symptomInput  Free-text symptom description
     * @param cropName      Crop name or "All Crops"
     * @return List of Disease objects with confidence scores
     * @throws IllegalArgumentException if symptom input is too short
     */
    public List<Disease> detectDiseases(String symptomInput, String cropName) {
        if (symptomInput == null || symptomInput.trim().length() < 3) {
            throw new IllegalArgumentException("Please describe at least one symptom (e.g., 'yellow leaves').");
        }

        return diseaseService.detectDiseases(symptomInput, cropName);
    }

    /**
     * Returns all available crop names for the dropdown.
     */
    public List<String> getAvailableCropNames() {
        return diseaseService.getAvailableCropNames();
    }

    /**
     * Returns total disease count for dashboard display.
     */
    public int getTotalDiseaseCount() {
        return diseaseService.getTotalDiseaseCount();
    }
}
