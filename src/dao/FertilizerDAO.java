package dao;

import model.Fertilizer;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Fertilizer entities.
 * Handles all CRUD operations for the fertilizers table.
 *
 * @author FarmingAssistant
 * @version 1.0
 */
public class FertilizerDAO {

    private final Connection connection;

    /**
     * Constructs a FertilizerDAO using the shared database connection.
     */
    public FertilizerDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }

    // ─── Read Operations ──────────────────────────────────────────────────────

    /**
     * Retrieves the fertilizer recommendation for a specific crop-soil combination.
     *
     * @param cropName  Name of the crop
     * @param soilType  Type of the soil
     * @return Matching Fertilizer object, or null if not found
     */
    public Fertilizer getFertilizerByCropAndSoil(String cropName, String soilType) {
        String sql = "SELECT * FROM fertilizers WHERE LOWER(crop_name) = LOWER(?) AND LOWER(soil_type) = LOWER(?) LIMIT 1";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, cropName);
            ps.setString(2, soilType);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return mapResultSetToFertilizer(rs);
            }
        } catch (SQLException e) {
            System.err.println("[FertilizerDAO] Error fetching fertilizer: " + e.getMessage());
        }
        return null;
    }

    /**
     * Retrieves all fertilizers for a given crop name.
     *
     * @param cropName  Name of the crop
     * @return List of Fertilizer objects for that crop
     */
    public List<Fertilizer> getFertilizersByCrop(String cropName) {
        List<Fertilizer> results = new ArrayList<>();
        String sql = "SELECT * FROM fertilizers WHERE LOWER(crop_name) = LOWER(?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, cropName);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                results.add(mapResultSetToFertilizer(rs));
            }
        } catch (SQLException e) {
            System.err.println("[FertilizerDAO] Error fetching fertilizers by crop: " + e.getMessage());
        }
        return results;
    }

    /**
     * Retrieves all fertilizer records from the database.
     *
     * @return List of all Fertilizer objects
     */
    public List<Fertilizer> getAllFertilizers() {
        List<Fertilizer> results = new ArrayList<>();
        String sql = "SELECT * FROM fertilizers ORDER BY crop_name";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                results.add(mapResultSetToFertilizer(rs));
            }
        } catch (SQLException e) {
            System.err.println("[FertilizerDAO] Error fetching all fertilizers: " + e.getMessage());
        }
        return results;
    }

    /**
     * Returns all distinct crop names that have fertilizer data.
     *
     * @return Sorted list of crop names
     */
    public List<String> getAvailableCropNames() {
        List<String> names = new ArrayList<>();
        String sql = "SELECT DISTINCT crop_name FROM fertilizers ORDER BY crop_name";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                names.add(rs.getString("crop_name"));
            }
        } catch (SQLException e) {
            System.err.println("[FertilizerDAO] Error fetching crop names: " + e.getMessage());
        }
        return names;
    }

    // ─── Mapping ──────────────────────────────────────────────────────────────

    /**
     * Maps a SQL ResultSet row to a Fertilizer model object.
     *
     * @param rs  Active ResultSet positioned at target row
     * @return    Populated Fertilizer object
     * @throws SQLException if column access fails
     */
    private Fertilizer mapResultSetToFertilizer(ResultSet rs) throws SQLException {
        return new Fertilizer(
            rs.getInt("id"),
            rs.getString("crop_name"),
            rs.getString("soil_type"),
            rs.getString("fertilizer_name"),
            rs.getString("nitrogen_dosage"),
            rs.getString("phosphorus_dosage"),
            rs.getString("potassium_dosage"),
            rs.getString("application_method"),
            rs.getString("application_timing"),
            rs.getString("additional_notes")
        );
    }
}
