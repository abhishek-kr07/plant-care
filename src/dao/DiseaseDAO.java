package dao;

import model.Disease;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Disease entities.
 * Handles all read operations for the diseases table.
 *
 * @author FarmingAssistant
 * @version 1.0
 */
public class DiseaseDAO {

    private final Connection connection;

    /**
     * Constructs a DiseaseDAO using the shared database connection.
     */
    public DiseaseDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }

    // ─── Read Operations ──────────────────────────────────────────────────────

    /**
     * Retrieves all diseases from the database.
     *
     * @return List of all Disease objects
     */
    public List<Disease> getAllDiseases() {
        List<Disease> diseases = new ArrayList<>();
        String sql = "SELECT * FROM diseases ORDER BY crop_name, disease_name";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                diseases.add(mapResultSetToDisease(rs));
            }
        } catch (SQLException e) {
            System.err.println("[DiseaseDAO] Error fetching all diseases: " + e.getMessage());
        }
        return diseases;
    }

    /**
     * Retrieves all diseases for a specific crop name.
     *
     * @param cropName  Name of the crop to filter by
     * @return List of Disease objects for that crop
     */
    public List<Disease> getDiseasesByCrop(String cropName) {
        List<Disease> diseases = new ArrayList<>();
        String sql = "SELECT * FROM diseases WHERE LOWER(crop_name) = LOWER(?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, cropName);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                diseases.add(mapResultSetToDisease(rs));
            }
        } catch (SQLException e) {
            System.err.println("[DiseaseDAO] Error fetching diseases by crop: " + e.getMessage());
        }
        return diseases;
    }

    /**
     * Returns all diseases when no specific crop is selected (search across all).
     * Optionally filtered by crop if cropName is not "All Crops".
     *
     * @param cropName  Crop name or "All Crops" for full search
     * @return Appropriate disease list for symptom matching
     */
    public List<Disease> getDiseasesForDetection(String cropName) {
        if (cropName == null || cropName.equalsIgnoreCase("All Crops")) {
            return getAllDiseases();
        }
        return getDiseasesByCrop(cropName);
    }

    /**
     * Returns all distinct crop names that have disease records.
     *
     * @return Sorted list of crop name strings
     */
    public List<String> getAvailableCropNames() {
        List<String> names = new ArrayList<>();
        names.add("All Crops");  // Always first option
        String sql = "SELECT DISTINCT crop_name FROM diseases ORDER BY crop_name";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                names.add(rs.getString("crop_name"));
            }
        } catch (SQLException e) {
            System.err.println("[DiseaseDAO] Error fetching crop names: " + e.getMessage());
        }
        return names;
    }

    /**
     * Returns total number of disease entries in the database.
     *
     * @return Count of disease records
     */
    public int getDiseaseCount() {
        String sql = "SELECT COUNT(*) FROM diseases";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.getInt(1);
        } catch (SQLException e) {
            return 0;
        }
    }

    // ─── Mapping ──────────────────────────────────────────────────────────────

    /**
     * Maps a SQL ResultSet row to a Disease model object.
     *
     * @param rs  Active ResultSet positioned at target row
     * @return    Populated Disease object
     * @throws SQLException if column access fails
     */
    private Disease mapResultSetToDisease(ResultSet rs) throws SQLException {
        return new Disease(
            rs.getInt("id"),
            rs.getString("crop_name"),
            rs.getString("disease_name"),
            rs.getString("symptoms"),
            rs.getString("cause"),
            rs.getString("severity"),
            rs.getString("solution"),
            rs.getString("prevention_tips")
        );
    }
}
