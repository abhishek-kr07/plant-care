package model;

/**
 * Model class representing a Crop entity.
 * Encapsulates all crop-related attributes used for recommendation.
 *
 * @author FarmingAssistant
 * @version 1.0
 */
public class Crop {

    // ─── Fields ───────────────────────────────────────────────────────────────
    private int id;
    private String cropName;
    private String soilType;
    private String season;
    private double minTemperature;
    private double maxTemperature;
    private String description;
    private String waterRequirement;
    private String growthDuration;

    // ─── Constructors ─────────────────────────────────────────────────────────

    /**
     * Full constructor for creating a Crop from database records.
     */
    public Crop(int id, String cropName, String soilType, String season,
                double minTemperature, double maxTemperature,
                String description, String waterRequirement, String growthDuration) {
        this.id = id;
        this.cropName = cropName;
        this.soilType = soilType;
        this.season = season;
        this.minTemperature = minTemperature;
        this.maxTemperature = maxTemperature;
        this.description = description;
        this.waterRequirement = waterRequirement;
        this.growthDuration = growthDuration;
    }

    /**
     * Constructor without ID (for inserting new records).
     */
    public Crop(String cropName, String soilType, String season,
                double minTemperature, double maxTemperature,
                String description, String waterRequirement, String growthDuration) {
        this(-1, cropName, soilType, season,
                minTemperature, maxTemperature, description, waterRequirement, growthDuration);
    }

    // ─── Getters & Setters ────────────────────────────────────────────────────

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCropName() { return cropName; }
    public void setCropName(String cropName) { this.cropName = cropName; }

    public String getSoilType() { return soilType; }
    public void setSoilType(String soilType) { this.soilType = soilType; }

    public String getSeason() { return season; }
    public void setSeason(String season) { this.season = season; }

    public double getMinTemperature() { return minTemperature; }
    public void setMinTemperature(double minTemperature) { this.minTemperature = minTemperature; }

    public double getMaxTemperature() { return maxTemperature; }
    public void setMaxTemperature(double maxTemperature) { this.maxTemperature = maxTemperature; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getWaterRequirement() { return waterRequirement; }
    public void setWaterRequirement(String waterRequirement) { this.waterRequirement = waterRequirement; }

    public String getGrowthDuration() { return growthDuration; }
    public void setGrowthDuration(String growthDuration) { this.growthDuration = growthDuration; }

    // ─── Utility ──────────────────────────────────────────────────────────────

    @Override
    public String toString() {
        return "Crop{" +
                "id=" + id +
                ", cropName='" + cropName + '\'' +
                ", soilType='" + soilType + '\'' +
                ", season='" + season + '\'' +
                ", tempRange=[" + minTemperature + "-" + maxTemperature + "]" +
                '}';
    }
}
