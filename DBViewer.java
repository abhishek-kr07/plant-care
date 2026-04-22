import java.sql.*;

/**
 * Standalone utility to view and insert data into farming_assistant.db
 * Usage:
 *   java -cp "out;lib/sqlite-jdbc.jar" DBViewer view
 *   java -cp "out;lib/sqlite-jdbc.jar" DBViewer insert-crop
 *   java -cp "out;lib/sqlite-jdbc.jar" DBViewer insert-disease
 */
public class DBViewer {
    static final String DB = "jdbc:sqlite:farming_assistant.db";

    public static void main(String[] args) throws Exception {
        Class.forName("org.sqlite.JDBC");

        if (args.length == 0 || args[0].equals("view")) {
            viewAll();
        } else if (args[0].equals("insert-crop")) {
            insertSampleCrop();
        } else if (args[0].equals("insert-disease")) {
            insertSampleDisease();
        } else if (args[0].equals("insert-fertilizer")) {
            insertSampleFertilizer();
        }
    }

    static void viewAll() throws Exception {
        try (Connection con = DriverManager.getConnection(DB)) {
            System.out.println("\n╔══════════════════════════════════════════════════════════════════╗");
            System.out.println("║               FARMING ASSISTANT — DATABASE VIEWER                ║");
            System.out.println("╚══════════════════════════════════════════════════════════════════╝\n");

            // CROPS
            printTable(con, "CROPS",
                "SELECT id, crop_name, soil_type, season, min_temp||'–'||max_temp||'°C' AS temp_range, water_requirement, growth_duration FROM crops ORDER BY id",
                new String[]{"ID", "Crop Name", "Soil Type", "Season", "Temp Range", "Water", "Duration"});

            // FERTILIZERS
            printTable(con, "FERTILIZERS",
                "SELECT id, crop_name, soil_type, fertilizer_name, nitrogen_dosage AS N, phosphorus_dosage AS P, potassium_dosage AS K FROM fertilizers ORDER BY id",
                new String[]{"ID", "Crop", "Soil", "Fertilizer", "N", "P", "K"});

            // DISEASES
            printTable(con, "DISEASES",
                "SELECT id, crop_name, disease_name, cause, severity FROM diseases ORDER BY id",
                new String[]{"ID", "Crop", "Disease Name", "Cause", "Severity"});
        }
    }

    static void printTable(Connection con, String title, String sql, String[] headers) throws Exception {
        System.out.println("┌─── " + title + " ─────────────────────────────────────────────────────────┐");
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            // Print header
            StringBuilder hdr = new StringBuilder("│ ");
            for (String h : headers) hdr.append(pad(h, 18)).append(" │ ");
            System.out.println(hdr);
            System.out.println("│" + "─".repeat(hdr.length() - 1) + "│");
            // Print rows
            int count = 0;
            while (rs.next()) {
                StringBuilder row = new StringBuilder("│ ");
                for (int i = 1; i <= headers.length; i++) {
                    String val = rs.getString(i);
                    row.append(pad(val == null ? "─" : val, 18)).append(" │ ");
                }
                System.out.println(row);
                count++;
            }
            System.out.println("└── Total: " + count + " records " + "─".repeat(50) + "┘\n");
        }
    }

    static String pad(String s, int width) {
        if (s == null) s = "";
        if (s.length() > width) s = s.substring(0, width - 1) + "…";
        return String.format("%-" + width + "s", s);
    }

    // ─── INSERT SAMPLE CROP ────────────────────────────────────────────────────
    static void insertSampleCrop() throws Exception {
        // ✏️ CHANGE THESE VALUES to insert your own crop:
        String cropName        = "Banana";
        String soilType        = "Loamy";        // Loamy | Sandy | Clay | Black
        String season          = "Kharif";       // Kharif | Rabi | Zaid
        double minTemp         = 20.0;
        double maxTemp         = 35.0;
        String description     = "Tropical fruit crop, requires warm humid conditions.";
        String waterRequirement= "High (1200-2200mm)";
        String growthDuration  = "10-12 months";

        String sql = "INSERT INTO crops (crop_name,soil_type,season,min_temp,max_temp,description,water_requirement,growth_duration) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection con = DriverManager.getConnection(DB);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cropName); ps.setString(2, soilType); ps.setString(3, season);
            ps.setDouble(4, minTemp);  ps.setDouble(5, maxTemp);  ps.setString(6, description);
            ps.setString(7, waterRequirement); ps.setString(8, growthDuration);
            ps.executeUpdate();
            System.out.println("[OK] Crop inserted: " + cropName);
        }
    }

    // ─── INSERT SAMPLE DISEASE ─────────────────────────────────────────────────
    static void insertSampleDisease() throws Exception {
        // ✏️ CHANGE THESE VALUES to insert your own disease:
        String cropName      = "Banana";
        String diseaseName   = "Panama Wilt";
        String symptoms      = "yellowing leaves,wilting,browning inside stem,plant death";
        String cause         = "Fungal (Fusarium oxysporum)";
        String severity      = "High";   // Low | Medium | High
        String solution      = "No chemical cure. Remove infected plants. Treat soil with Trichoderma. Plant resistant varieties.";
        String preventionTips= "Use disease-free planting material. Avoid water logging. Long crop rotation.";

        String sql = "INSERT INTO diseases (crop_name,disease_name,symptoms,cause,severity,solution,prevention_tips) VALUES (?,?,?,?,?,?,?)";
        try (Connection con = DriverManager.getConnection(DB);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cropName); ps.setString(2, diseaseName); ps.setString(3, symptoms);
            ps.setString(4, cause);    ps.setString(5, severity);    ps.setString(6, solution);
            ps.setString(7, preventionTips);
            ps.executeUpdate();
            System.out.println("[OK] Disease inserted: " + diseaseName);
        }
    }

    // ─── INSERT SAMPLE FERTILIZER ──────────────────────────────────────────────
    static void insertSampleFertilizer() throws Exception {
        // ✏️ CHANGE THESE VALUES to insert your own fertilizer record:
        String cropName          = "Banana";
        String soilType          = "Loamy";
        String fertilizerName    = "NPK 10-10-10 + Organic";
        String nitrogenDosage    = "200 kg/ha";
        String phosphorusDosage  = "60 kg/ha";
        String potassiumDosage   = "300 kg/ha";
        String applicationMethod = "Ring placement / Drip fertigation";
        String applicationTiming = "Monthly doses over 10-12 months";
        String additionalNotes   = "Bananas are heavy potassium feeders. Apply FYM 15 t/ha as base. Foliar spray of Boron improves fruit quality.";

        String sql = "INSERT INTO fertilizers (crop_name,soil_type,fertilizer_name,nitrogen_dosage,phosphorus_dosage,potassium_dosage,application_method,application_timing,additional_notes) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection con = DriverManager.getConnection(DB);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cropName);         ps.setString(2, soilType);
            ps.setString(3, fertilizerName);   ps.setString(4, nitrogenDosage);
            ps.setString(5, phosphorusDosage); ps.setString(6, potassiumDosage);
            ps.setString(7, applicationMethod);ps.setString(8, applicationTiming);
            ps.setString(9, additionalNotes);
            ps.executeUpdate();
            System.out.println("[OK] Fertilizer inserted: " + fertilizerName + " for " + cropName);
        }
    }
}
