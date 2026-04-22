package model;

/**
 * Model class representing a Plant Disease entity.
 * Used by the rule-based AI disease detection system.
 *
 * @author FarmingAssistant
 * @version 1.0
 */
public class Disease {

    // ─── Fields ───────────────────────────────────────────────────────────────
    private int id;
    private String cropName;
    private String diseaseName;
    private String symptoms;          // Comma-separated symptom keywords
    private String cause;             // Fungal, Bacterial, Viral, etc.
    private String severity;          // Low, Medium, High
    private String solution;          // Treatment steps
    private String preventionTips;   // How to prevent recurrence
    private double confidenceScore;  // Computed at runtime, not stored in DB

    // ─── Constructors ─────────────────────────────────────────────────────────

    /**
     * Full constructor (from database).
     */
    public Disease(int id, String cropName, String diseaseName, String symptoms,
                   String cause, String severity, String solution, String preventionTips) {
        this.id = id;
        this.cropName = cropName;
        this.diseaseName = diseaseName;
        this.symptoms = symptoms;
        this.cause = cause;
        this.severity = severity;
        this.solution = solution;
        this.preventionTips = preventionTips;
        this.confidenceScore = 0.0;
    }

    /**
     * Constructor without ID (for inserting new records).
     */
    public Disease(String cropName, String diseaseName, String symptoms,
                   String cause, String severity, String solution, String preventionTips) {
        this(-1, cropName, diseaseName, symptoms, cause, severity, solution, preventionTips);
    }

    // ─── Getters & Setters ────────────────────────────────────────────────────

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCropName() { return cropName; }
    public void setCropName(String cropName) { this.cropName = cropName; }

    public String getDiseaseName() { return diseaseName; }
    public void setDiseaseName(String diseaseName) { this.diseaseName = diseaseName; }

    public String getSymptoms() { return symptoms; }
    public void setSymptoms(String symptoms) { this.symptoms = symptoms; }

    public String getCause() { return cause; }
    public void setCause(String cause) { this.cause = cause; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public String getSolution() { return solution; }
    public void setSolution(String solution) { this.solution = solution; }

    public String getPreventionTips() { return preventionTips; }
    public void setPreventionTips(String preventionTips) { this.preventionTips = preventionTips; }

    public double getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(double confidenceScore) { this.confidenceScore = confidenceScore; }

    /**
     * Returns a formatted confidence percentage string.
     */
    public String getConfidencePercentage() {
        return String.format("%.0f%%", confidenceScore * 100);
    }

    // ─── Utility ──────────────────────────────────────────────────────────────

    @Override
    public String toString() {
        return "Disease{" +
                "cropName='" + cropName + '\'' +
                ", diseaseName='" + diseaseName + '\'' +
                ", severity='" + severity + '\'' +
                ", confidence=" + getConfidencePercentage() +
                '}';
    }
}
