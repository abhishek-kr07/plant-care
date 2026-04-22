package service;

import dao.CropDAO;
import model.Crop;
import java.util.*;

/**
 * Service class for Crop Recommendation logic.
 * Implements a rule-based AI scoring algorithm to rank and recommend crops
 * based on soil type, season, and temperature inputs.
 *
 * Scoring System:
 *  - Exact soil type match:   +30 points
 *  - Partial soil match:      +15 points
 *  - Exact season match:      +30 points
 *  - Temperature within range:+25 points
 *  - Temperature near range:  +10 points (within ±3°C)
 *
 * @author FarmingAssistant
 * @version 1.0
 */
public class CropService {

    // ─── Dependencies ──────────────────────────────────────────────────────────
    private final CropDAO cropDAO;

    // ─── Score Weights ─────────────────────────────────────────────────────────
    private static final int SOIL_EXACT_MATCH   = 30;
    private static final int SOIL_PARTIAL_MATCH = 15;
    private static final int SEASON_EXACT_MATCH = 30;
    private static final int TEMP_IN_RANGE      = 25;
    private static final int TEMP_NEAR_RANGE    = 10;
    private static final double TEMP_TOLERANCE  = 3.0;  // °C tolerance

    // ─── Constructor ──────────────────────────────────────────────────────────

    /**
     * Default constructor — creates its own DAO instance.
     */
    public CropService() {
        this.cropDAO = new CropDAO();
    }

    // ─── Public API ───────────────────────────────────────────────────────────

    /**
     * Returns recommended crops based on soil type, season, and temperature.
     * Results are sorted by score (descending). Only crops with score >= 30 are included.
     *
     * @param soilType    Selected soil type (e.g., "Loamy", "Sandy", "Clay")
     * @param season      Selected season (e.g., "Kharif", "Rabi", "Zaid")
     * @param temperature User-entered temperature in °C
     * @return List of { Crop, score } pairs as CropRecommendation objects
     */
    public List<CropRecommendation> getRecommendations(String soilType, String season, double temperature) {
        List<Crop> allCrops = cropDAO.getAllCrops();
        List<CropRecommendation> scored = new ArrayList<>();

        for (Crop crop : allCrops) {
            int score = computeScore(crop, soilType, season, temperature);
            if (score >= 30) {
                scored.add(new CropRecommendation(crop, score));
            }
        }

        // Sort by descending score
        scored.sort((a, b) -> Integer.compare(b.getScore(), a.getScore()));

        // Return top 5
        return scored.subList(0, Math.min(5, scored.size()));
    }

    /**
     * Returns a list of all distinct soil types available in the database.
     *
     * @return List of soil type strings
     */
    public List<String> getAvailableSoilTypes() {
        List<String> types = cropDAO.getDistinctSoilTypes();
        if (types.isEmpty()) {
            types = Arrays.asList("Clay", "Loamy", "Sandy", "Black");
        }
        return types;
    }

    /**
     * Returns a list of all distinct seasons available in the database.
     *
     * @return List of season strings
     */
    public List<String> getAvailableSeasons() {
        List<String> seasons = cropDAO.getDistinctSeasons();
        if (seasons.isEmpty()) {
            seasons = Arrays.asList("Kharif", "Rabi", "Zaid");
        }
        return seasons;
    }

    /**
     * Returns total crop count.
     */
    public int getTotalCropCount() {
        return cropDAO.getCropCount();
    }

    // ─── Scoring Logic ────────────────────────────────────────────────────────

    /**
     * Computes an AI relevance score for a crop based on the provided inputs.
     *
     * @param crop        The crop to evaluate
     * @param soilType    User's selected soil type
     * @param season      User's selected season
     * @param temperature User's entered temperature
     * @return Integer score (max 85)
     */
    private int computeScore(Crop crop, String soilType, String season, double temperature) {
        int score = 0;

        // ── Soil matching ─────────────────────────────────────────────────────
        if (crop.getSoilType().equalsIgnoreCase(soilType)) {
            score += SOIL_EXACT_MATCH;
        } else if (isSoilCompatible(crop.getSoilType(), soilType)) {
            score += SOIL_PARTIAL_MATCH;
        }

        // ── Season matching ───────────────────────────────────────────────────
        if (crop.getSeason().equalsIgnoreCase(season)) {
            score += SEASON_EXACT_MATCH;
        }

        // ── Temperature matching ──────────────────────────────────────────────
        if (temperature >= crop.getMinTemperature() && temperature <= crop.getMaxTemperature()) {
            score += TEMP_IN_RANGE;
        } else {
            double distMin = Math.abs(temperature - crop.getMinTemperature());
            double distMax = Math.abs(temperature - crop.getMaxTemperature());
            double nearestBound = Math.min(distMin, distMax);
            if (nearestBound <= TEMP_TOLERANCE) {
                score += TEMP_NEAR_RANGE;
            }
        }

        return score;
    }

    /**
     * Determines if two soil types are partially compatible.
     * E.g., Loamy is compatible with Sandy and Clay.
     *
     * @param cropSoil  Crop's required soil type
     * @param inputSoil User's selected soil type
     * @return true if soils are compatible
     */
    private boolean isSoilCompatible(String cropSoil, String inputSoil) {
        Map<String, List<String>> compat = new HashMap<>();
        compat.put("Loamy", Arrays.asList("Sandy", "Clay"));
        compat.put("Sandy", Arrays.asList("Loamy"));
        compat.put("Clay",  Arrays.asList("Loamy", "Black"));
        compat.put("Black", Arrays.asList("Clay", "Loamy"));

        List<String> compatible = compat.getOrDefault(cropSoil, Collections.emptyList());
        return compatible.stream().anyMatch(s -> s.equalsIgnoreCase(inputSoil));
    }

    // ─── Inner Class: CropRecommendation ──────────────────────────────────────

    /**
     * Holds a crop and its computed recommendation score.
     * Used as the return type for getRecommendations().
     */
    public static class CropRecommendation {
        private final Crop crop;
        private final int score;

        public CropRecommendation(Crop crop, int score) {
            this.crop = crop;
            this.score = score;
        }

        public Crop getCrop() { return crop; }
        public int getScore() { return score; }

        /**
         * Returns the score expressed as a suitability percentage (out of 85 max).
         */
        public int getSuitabilityPercent() {
            return (int) Math.min(100, (score / 85.0) * 100);
        }

        @Override
        public String toString() {
            return crop.getCropName() + " (" + getSuitabilityPercent() + "% match)";
        }
    }
}
