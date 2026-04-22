package service;

import dao.FertilizerDAO;
import model.Fertilizer;
import java.util.List;

/**
 * Service class for Fertilizer Recommendation logic.
 * Provides intelligent fertilizer suggestions based on crop and soil type.
 * Also provides general fallback recommendations when no exact match is found.
 *
 * @author FarmingAssistant
 * @version 1.0
 */
public class FertilizerService {

    // ─── Dependencies ──────────────────────────────────────────────────────────
    private final FertilizerDAO fertilizerDAO;

    // ─── Constructor ──────────────────────────────────────────────────────────

    /**
     * Default constructor — creates its own DAO instance.
     */
    public FertilizerService() {
        this.fertilizerDAO = new FertilizerDAO();
    }

    // ─── Public API ───────────────────────────────────────────────────────────

    /**
     * Returns the best fertilizer recommendation for the given crop and soil type.
     * If an exact match exists, that is returned.
     * If no exact match, the first record for that crop is returned as a general guide.
     * If no record at all, a generic recommendation is returned.
     *
     * @param cropName  Name of the crop
     * @param soilType  Type of the soil
     * @return Fertilizer recommendation (never null)
     */
    public Fertilizer getRecommendation(String cropName, String soilType) {
        // Try exact crop + soil match
        Fertilizer exact = fertilizerDAO.getFertilizerByCropAndSoil(cropName, soilType);
        if (exact != null) {
            return exact;
        }

        // Fallback: any record for that crop
        List<Fertilizer> byCrop = fertilizerDAO.getFertilizersByCrop(cropName);
        if (!byCrop.isEmpty()) {
            Fertilizer fallback = byCrop.get(0);
            // Annotate notes to indicate this is a general recommendation
            fallback.setAdditionalNotes(
                "[General recommendation for " + soilType + " soil] " + fallback.getAdditionalNotes()
            );
            return fallback;
        }

        // Ultimate fallback: generic balanced fertilizer advice
        return createGenericRecommendation(cropName, soilType);
    }

    /**
     * Returns a list of all crop names that have fertilizer data.
     *
     * @return Sorted list of crop name strings
     */
    public List<String> getAvailableCropNames() {
        return fertilizerDAO.getAvailableCropNames();
    }

    // ─── Utility Methods ──────────────────────────────────────────────────────

    /**
     * Creates a generic fertilizer recommendation when no specific data exists.
     * Based on general agricultural best practices.
     *
     * @param cropName  Name of the crop
     * @param soilType  Soil type selected
     * @return Generic Fertilizer object
     */
    private Fertilizer createGenericRecommendation(String cropName, String soilType) {
        String notes = getGenericSoilNote(soilType);

        return new Fertilizer(
            cropName,
            soilType,
            "General NPK Blend",
            "60-80 kg/ha",
            "40-60 kg/ha",
            "30-40 kg/ha",
            "Broadcast or band placement",
            "At sowing as basal dose + top dress at vegetative stage",
            "General recommendation: " + notes +
            " Always conduct soil testing for precise recommendations."
        );
    }

    /**
     * Returns soil-type specific advisory notes for generic recommendations.
     *
     * @param soilType  The soil type
     * @return Advisory string for the soil type
     */
    private String getGenericSoilNote(String soilType) {
        return switch (soilType.toLowerCase()) {
            case "sandy" -> "Sandy soils have low nutrient retention. Apply in split doses and use organic matter to improve water holding capacity.";
            case "clay"  -> "Clay soils retain nutrients well. Reduce potassium dose. Improve drainage before application.";
            case "black" -> "Black soils are naturally fertile. Focus on phosphorus and zinc supplements. Good moisture retention.";
            case "loamy" -> "Loamy soils are ideal for most crops. Standard NPK doses apply. Add organic matter annually.";
            default      -> "Follow standard NPK ratios for your crop. Conduct a soil test for accurate dosing.";
        };
    }
}
