package service;

import dao.DiseaseDAO;
import model.Disease;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service class for Disease Detection logic.
 * Implements a rule-based AI system that matches user-described symptoms
 * against a database of known crop diseases using keyword tokenization and scoring.
 *
 * Algorithm:
 *  1. Tokenize user symptom input into individual keywords
 *  2. For each disease in scope, count how many keywords appear in the symptom list
 *  3. Calculate confidence = matchedKeywords / totalDiseaseKeywords
 *  4. Return all diseases with confidence >= threshold, sorted by confidence
 *
 * @author FarmingAssistant
 * @version 1.0
 */
public class DiseaseService {

    // ─── Dependencies ──────────────────────────────────────────────────────────
    private final DiseaseDAO diseaseDAO;

    // ─── Thresholds ───────────────────────────────────────────────────────────
    private static final double MIN_CONFIDENCE_THRESHOLD = 0.15;  // Minimum 15% match
    private static final int    MAX_RESULTS              = 3;      // Return top 3 matches

    // ─── Constructor ──────────────────────────────────────────────────────────

    /**
     * Default constructor — creates its own DAO instance.
     */
    public DiseaseService() {
        this.diseaseDAO = new DiseaseDAO();
    }

    // ─── Public API ───────────────────────────────────────────────────────────

    /**
     * Detects likely diseases based on symptom description and crop type.
     * Returns a list of matching Disease objects with confidence scores set.
     *
     * @param symptomInput  Free-text description of observed symptoms
     * @param cropName      Crop name to narrow the search, or "All Crops"
     * @return List of Disease objects (with confidenceScore set), sorted best-first
     */
    public List<Disease> detectDiseases(String symptomInput, String cropName) {
        if (symptomInput == null || symptomInput.trim().isEmpty()) {
            return Collections.emptyList();
        }

        // Get candidate diseases
        List<Disease> candidates = diseaseDAO.getDiseasesForDetection(cropName);

        // Tokenize the user's input
        Set<String> inputKeywords = tokenizeInput(symptomInput);

        // Score each disease
        List<Disease> scored = new ArrayList<>();
        for (Disease disease : candidates) {
            double confidence = computeConfidence(disease, inputKeywords);
            if (confidence >= MIN_CONFIDENCE_THRESHOLD) {
                disease.setConfidenceScore(confidence);
                scored.add(disease);
            }
        }

        // Sort by descending confidence
        scored.sort((a, b) -> Double.compare(b.getConfidenceScore(), a.getConfidenceScore()));

        return scored.subList(0, Math.min(MAX_RESULTS, scored.size()));
    }

    /**
     * Returns all available crop names for use in detection dropdown.
     *
     * @return List of crop names (including "All Crops" as first item)
     */
    public List<String> getAvailableCropNames() {
        return diseaseDAO.getAvailableCropNames();
    }

    /**
     * Returns total disease count.
     */
    public int getTotalDiseaseCount() {
        return diseaseDAO.getDiseaseCount();
    }

    // ─── AI Scoring Logic ─────────────────────────────────────────────────────

    /**
     * Computes confidence score for a disease given a set of input keywords.
     * Confidence = (number of disease keywords found in input) / (total disease keywords)
     *
     * @param disease       The disease to evaluate
     * @param inputKeywords Set of tokenized input keywords
     * @return Confidence value between 0.0 and 1.0
     */
    private double computeConfidence(Disease disease, Set<String> inputKeywords) {
        // Tokenize the disease's symptom list
        String[] diseaseSymptoms = disease.getSymptoms().split(",");
        if (diseaseSymptoms.length == 0) return 0.0;

        int matchCount = 0;
        for (String symptom : diseaseSymptoms) {
            String[] symptomTokens = symptom.trim().toLowerCase().split("\\s+");
            for (String token : symptomTokens) {
                if (token.length() >= 3 && inputKeywords.contains(token)) {
                    matchCount++;
                    break;  // Count each symptom phrase once even if multiple words match
                }
            }
        }

        return (double) matchCount / diseaseSymptoms.length;
    }

    /**
     * Tokenizes a free-text symptom input string into a set of lowercase keywords.
     * Removes common stop words for better matching accuracy.
     *
     * @param input  Raw symptom description from user
     * @return Set of meaningful keyword tokens
     */
    private Set<String> tokenizeInput(String input) {
        Set<String> stopWords = Set.of(
            "the", "are", "and", "is", "on", "in", "with", "of", "my", "its",
            "i", "see", "have", "has", "looks", "look", "like", "some", "also",
            "there", "it", "a", "an", "very", "quite", "becoming", "turning"
        );

        return Arrays.stream(input.toLowerCase().split("[\\s,;.!?-]+"))
            .filter(w -> w.length() >= 3)
            .filter(w -> !stopWords.contains(w))
            .collect(Collectors.toSet());
    }
}
