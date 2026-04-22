package dao;

import model.Crop;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Crop entities.
 * Handles all CRUD operations for the crops table.
 *
 * @author FarmingAssistant
 * @version 1.0
 */
public class CropDAO {

    private final Connection connection;

    /**
     * Constructs a CropDAO using the shared database connection.
     */
    public CropDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }

    // ─── Read Operations ──────────────────────────────────────────────────────

    /**
     * Retrieves all crops from the database.
     *
     * @return List of all Crop objects
     */
    public List<Crop> getAllCrops() {
        List<Crop> crops = new ArrayList<>();
        String sql = "SELECT * FROM crops ORDER BY crop_name";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                crops.add(mapResultSetToCrop(rs));
            }
        } catch (SQLException e) {
            System.err.println("[CropDAO] Error fetching all crops: " + e.getMessage());
        }
        return crops;
    }

    /**
     * Retrieves all distinct soil types from the crops table.
     *
     * @return List of unique soil type strings
     */
    public List<String> getDistinctSoilTypes() {
        List<String> types = new ArrayList<>();
        String sql = "SELECT DISTINCT soil_type FROM crops ORDER BY soil_type";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                types.add(rs.getString("soil_type"));
            }
        } catch (SQLException e) {
            System.err.println("[CropDAO] Error fetching soil types: " + e.getMessage());
        }
        return types;
    }

    /**
     * Retrieves all distinct seasons from the crops table.
     *
     * @return List of unique season strings
     */
    public List<String> getDistinctSeasons() {
        List<String> seasons = new ArrayList<>();
        String sql = "SELECT DISTINCT season FROM crops ORDER BY season";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                seasons.add(rs.getString("season"));
            }
        } catch (SQLException e) {
            System.err.println("[CropDAO] Error fetching seasons: " + e.getMessage());
        }
        return seasons;
    }

    /**
     * Returns crops that match the given soil type and season, with temperature in range.
     * Used as a database-level filter before the service applies AI scoring.
     *
     * @param soilType  Selected soil type
     * @param season    Selected season
     * @param minTemp   Minimum acceptable temperature
     * @param maxTemp   Maximum acceptable temperature
     * @return Filtered list of Crop objects
     */
    public List<Crop> getCropsByFilters(String soilType, String season, double minTemp, double maxTemp) {
        List<Crop> crops = new ArrayList<>();
        String sql = "SELECT * FROM crops WHERE min_temp <= ? AND max_temp >= ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setDouble(1, maxTemp);
            ps.setDouble(2, minTemp);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                crops.add(mapResultSetToCrop(rs));
            }
            rs.close();
        } catch (SQLException e) {
            System.err.println("[CropDAO] Error fetching filtered crops: " + e.getMessage());
        }
        return crops;
    }

    /**
     * Returns all distinct crop names (for use in dropdowns across panels).
     *
     * @return Sorted list of crop name strings
     */
    public List<String> getAllCropNames() {
        List<String> names = new ArrayList<>();
        String sql = "SELECT DISTINCT crop_name FROM crops ORDER BY crop_name";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                names.add(rs.getString("crop_name"));
            }
        } catch (SQLException e) {
            System.err.println("[CropDAO] Error fetching crop names: " + e.getMessage());
        }
        return names;
    }

    /**
     * Returns total number of crops in the database.
     *
     * @return Count of crop records
     */
    public int getCropCount() {
        String sql = "SELECT COUNT(*) FROM crops";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.getInt(1);
        } catch (SQLException e) {
            return 0;
        }
    }

    // ─── Mapping ──────────────────────────────────────────────────────────────

    /**
     * Maps a SQL ResultSet row to a Crop model object.
     *
     * @param rs  Active ResultSet positioned at target row
     * @return    Populated Crop object
     * @throws SQLException if column access fails
     */
    private Crop mapResultSetToCrop(ResultSet rs) throws SQLException {
        return new Crop(
            rs.getInt("id"),
            rs.getString("crop_name"),
            rs.getString("soil_type"),
            rs.getString("season"),
            rs.getDouble("min_temp"),
            rs.getDouble("max_temp"),
            rs.getString("description"),
            rs.getString("water_requirement"),
            rs.getString("growth_duration")
        );
    }
}
