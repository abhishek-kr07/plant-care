package model;

/**
 * Model class representing a Fertilizer recommendation entity.
 * Contains all nutrient and application details for a specific crop-soil combination.
 *
 * @author FarmingAssistant
 * @version 1.0
 */
public class Fertilizer {

    // ─── Fields ───────────────────────────────────────────────────────────────
    private int id;
    private String cropName;
    private String soilType;
    private String fertilizerName;
    private String nitrogenDosage;    // N dosage (kg/ha)
    private String phosphorusDosage; // P dosage (kg/ha)
    private String potassiumDosage;  // K dosage (kg/ha)
    private String applicationMethod;
    private String applicationTiming;
    private String additionalNotes;

    // ─── Constructors ─────────────────────────────────────────────────────────

    /**
     * Full constructor used when loading from database.
     */
    public Fertilizer(int id, String cropName, String soilType, String fertilizerName,
                      String nitrogenDosage, String phosphorusDosage, String potassiumDosage,
                      String applicationMethod, String applicationTiming, String additionalNotes) {
        this.id = id;
        this.cropName = cropName;
        this.soilType = soilType;
        this.fertilizerName = fertilizerName;
        this.nitrogenDosage = nitrogenDosage;
        this.phosphorusDosage = phosphorusDosage;
        this.potassiumDosage = potassiumDosage;
        this.applicationMethod = applicationMethod;
        this.applicationTiming = applicationTiming;
        this.additionalNotes = additionalNotes;
    }

    /**
     * Constructor without ID (for inserting new records).
     */
    public Fertilizer(String cropName, String soilType, String fertilizerName,
                      String nitrogenDosage, String phosphorusDosage, String potassiumDosage,
                      String applicationMethod, String applicationTiming, String additionalNotes) {
        this(-1, cropName, soilType, fertilizerName,
                nitrogenDosage, phosphorusDosage, potassiumDosage,
                applicationMethod, applicationTiming, additionalNotes);
    }

    // ─── Getters & Setters ────────────────────────────────────────────────────

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCropName() { return cropName; }
    public void setCropName(String cropName) { this.cropName = cropName; }

    public String getSoilType() { return soilType; }
    public void setSoilType(String soilType) { this.soilType = soilType; }

    public String getFertilizerName() { return fertilizerName; }
    public void setFertilizerName(String fertilizerName) { this.fertilizerName = fertilizerName; }

    public String getNitrogenDosage() { return nitrogenDosage; }
    public void setNitrogenDosage(String nitrogenDosage) { this.nitrogenDosage = nitrogenDosage; }

    public String getPhosphorusDosage() { return phosphorusDosage; }
    public void setPhosphorusDosage(String phosphorusDosage) { this.phosphorusDosage = phosphorusDosage; }

    public String getPotassiumDosage() { return potassiumDosage; }
    public void setPotassiumDosage(String potassiumDosage) { this.potassiumDosage = potassiumDosage; }

    public String getApplicationMethod() { return applicationMethod; }
    public void setApplicationMethod(String applicationMethod) { this.applicationMethod = applicationMethod; }

    public String getApplicationTiming() { return applicationTiming; }
    public void setApplicationTiming(String applicationTiming) { this.applicationTiming = applicationTiming; }

    public String getAdditionalNotes() { return additionalNotes; }
    public void setAdditionalNotes(String additionalNotes) { this.additionalNotes = additionalNotes; }

    // ─── Utility ──────────────────────────────────────────────────────────────

    @Override
    public String toString() {
        return "Fertilizer{" +
                "cropName='" + cropName + '\'' +
                ", fertilizerName='" + fertilizerName + '\'' +
                ", N=" + nitrogenDosage +
                ", P=" + phosphorusDosage +
                ", K=" + potassiumDosage +
                '}';
    }
}
