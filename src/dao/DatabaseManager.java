package dao;

import java.sql.*;
import java.io.*;

/**
 * Singleton class for managing the SQLite database connection.
 * Handles database initialization, schema creation, and seed data insertion.
 *
 * Pattern: Singleton – only one DB connection is maintained throughout the application lifecycle.
 *
 * @author FarmingAssistant
 * @version 1.0
 */
public class DatabaseManager {

    // ─── Singleton instance ───────────────────────────────────────────────────
    private static DatabaseManager instance;
    private static final String DB_URL = "jdbc:sqlite:farming_assistant.db";
    private Connection connection;

    // ─── Private Constructor ──────────────────────────────────────────────────

    /**
     * Private constructor enforces singleton pattern.
     * Also loads the SQLite JDBC driver and initializes the database.
     */
    private DatabaseManager() {
        try {
            // Load SQLite driver
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(DB_URL);
            connection.setAutoCommit(true);
            System.out.println("[DB] Connected to SQLite database.");
            initializeDatabase();
        } catch (ClassNotFoundException e) {
            System.err.println("[DB ERROR] SQLite JDBC driver not found: " + e.getMessage());
            throw new RuntimeException("Missing SQLite driver. Ensure sqlite-jdbc.jar is in /lib.", e);
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Connection failed: " + e.getMessage());
            throw new RuntimeException("Could not connect to database.", e);
        }
    }

    // ─── Singleton Accessor ───────────────────────────────────────────────────

    /**
     * Returns the single instance of DatabaseManager, creating it if needed.
     *
     * @return DatabaseManager instance
     */
    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    /**
     * Returns the active SQL connection.
     *
     * @return JDBC Connection
     */
    public Connection getConnection() {
        return connection;
    }

    // ─── Database Initialization ──────────────────────────────────────────────

    /**
     * Creates all required tables and seeds them with initial data
     * if they don't already exist.
     */
    private void initializeDatabase() {
        createTables();
        if (isDatabaseEmpty()) {
            System.out.println("[DB] Seeding initial data...");
            seedCrops();
            seedFertilizers();
            seedDiseases();
            System.out.println("[DB] Seed data inserted successfully.");
        }
    }

    /**
     * Executes DDL statements to create all application tables.
     */
    private void createTables() {
        String createCrops = """
                CREATE TABLE IF NOT EXISTS crops (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    crop_name TEXT NOT NULL,
                    soil_type TEXT NOT NULL,
                    season TEXT NOT NULL,
                    min_temp REAL NOT NULL,
                    max_temp REAL NOT NULL,
                    description TEXT,
                    water_requirement TEXT,
                    growth_duration TEXT
                );
                """;

        String createFertilizers = """
                CREATE TABLE IF NOT EXISTS fertilizers (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    crop_name TEXT NOT NULL,
                    soil_type TEXT NOT NULL,
                    fertilizer_name TEXT NOT NULL,
                    nitrogen_dosage TEXT,
                    phosphorus_dosage TEXT,
                    potassium_dosage TEXT,
                    application_method TEXT,
                    application_timing TEXT,
                    additional_notes TEXT
                );
                """;

        String createDiseases = """
                CREATE TABLE IF NOT EXISTS diseases (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    crop_name TEXT NOT NULL,
                    disease_name TEXT NOT NULL,
                    symptoms TEXT NOT NULL,
                    cause TEXT,
                    severity TEXT NOT NULL,
                    solution TEXT NOT NULL,
                    prevention_tips TEXT
                );
                """;

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createCrops);
            stmt.execute(createFertilizers);
            stmt.execute(createDiseases);
            System.out.println("[DB] Tables created (or already exist).");
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Table creation failed: " + e.getMessage());
        }
    }

    /**
     * Checks if the crops table is empty to avoid duplicate seeding.
     */
    private boolean isDatabaseEmpty() {
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM crops")) {
            return rs.getInt(1) == 0;
        } catch (SQLException e) {
            return true;
        }
    }

    // ─── Seed Data ────────────────────────────────────────────────────────────

    /**
     * Seeds 18 crop records covering all major Indian crops.
     */
    private void seedCrops() {
        String sql = "INSERT INTO crops (crop_name, soil_type, season, min_temp, max_temp, description, water_requirement, growth_duration) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        Object[][] crops = {
            // Kharif crops
            {"Rice",     "Clay",   "Kharif", 20.0, 35.0, "Staple grain crop requiring high water. Grows in waterlogged conditions.", "High (1200-2000mm)", "90-120 days"},
            {"Maize",    "Loamy",  "Kharif", 18.0, 32.0, "Versatile cereal crop used for food, feed, and industrial purposes.", "Medium (600-900mm)",  "70-90 days"},
            {"Cotton",   "Black",  "Kharif", 21.0, 35.0, "Cash crop used for textile production. Requires warm, dry climate.",   "Medium (700-1200mm)", "150-180 days"},
            {"Soybean",  "Loamy",  "Kharif", 20.0, 30.0, "Oil and protein-rich legume. Fixes nitrogen in the soil.",             "Medium (600-800mm)",  "90-120 days"},
            {"Groundnut","Sandy",  "Kharif", 20.0, 35.0, "Oil-seed crop grown in light soils. Highly nutritious.",               "Low (500-700mm)",     "90-120 days"},
            {"Sugarcane","Loamy",  "Kharif", 20.0, 38.0, "Cash crop for sugar production. Requires long growing season.",        "High (1500-2500mm)",  "10-12 months"},
            {"Bajra",    "Sandy",  "Kharif", 25.0, 40.0, "Drought-tolerant millet grown in hot, arid regions.",                  "Low (300-500mm)",     "60-90 days"},
            {"Jowar",    "Loamy",  "Kharif", 22.0, 38.0, "Drought-resistant sorghum crop, staple food in Deccan region.",        "Low (400-600mm)",     "90-120 days"},
            // Rabi crops
            {"Wheat",    "Loamy",  "Rabi",   10.0, 22.0, "Key cereal crop grown in cool, dry weather. Second most grown in India.", "Medium (400-500mm)", "100-130 days"},
            {"Mustard",  "Sandy",  "Rabi",   10.0, 25.0, "Oil-seed Rabi crop, used for oil and as green vegetable.",             "Low (250-400mm)",     "90-110 days"},
            {"Chickpea", "Black",  "Rabi",   10.0, 25.0, "Protein-rich pulse crop, also improves soil health.",                  "Low (350-500mm)",     "90-110 days"},
            {"Barley",   "Sandy",  "Rabi",   8.0,  20.0, "Hardy cereal crop suitable for cooler and drier conditions.",          "Low (300-400mm)",     "90-110 days"},
            {"Pea",      "Loamy",  "Rabi",   7.0,  18.0, "Cool-season vegetable/pulse crop high in protein.",                    "Medium (400-600mm)",  "70-100 days"},
            {"Lentil",   "Clay",   "Rabi",   7.0,  22.0, "Pulse crop rich in protein and iron, improves soil fertility.",        "Low (300-400mm)",     "90-110 days"},
            // Zaid crops
            {"Watermelon","Sandy", "Zaid",   24.0, 38.0, "Summer fruit crop requiring long warm days.",                          "Medium (600-800mm)",  "80-110 days"},
            {"Cucumber",  "Loamy", "Zaid",   22.0, 35.0, "Summer vegetable crop requiring warm conditions.",                     "Medium (500-700mm)",  "50-70 days"},
            {"Muskmelon", "Sandy", "Zaid",   25.0, 40.0, "Summer fruit crop, requires hot dry weather.",                         "Low (500-700mm)",     "75-100 days"},
            {"Tomato",    "Loamy", "Kharif", 18.0, 32.0, "Popular vegetable crop grown across seasons in India.",               "Medium (600-800mm)",  "60-90 days"},
        };

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (Object[] crop : crops) {
                ps.setString(1, (String) crop[0]);
                ps.setString(2, (String) crop[1]);
                ps.setString(3, (String) crop[2]);
                ps.setDouble(4, (Double) crop[3]);
                ps.setDouble(5, (Double) crop[4]);
                ps.setString(6, (String) crop[5]);
                ps.setString(7, (String) crop[6]);
                ps.setString(8, (String) crop[7]);
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Crop seeding failed: " + e.getMessage());
        }
    }

    /**
     * Seeds 14 fertilizer records with crop-soil specific recommendations.
     */
    private void seedFertilizers() {
        String sql = "INSERT INTO fertilizers (crop_name, soil_type, fertilizer_name, nitrogen_dosage, phosphorus_dosage, potassium_dosage, application_method, application_timing, additional_notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Object[][] fertilizers = {
            {"Rice",      "Clay",   "Urea + DAP",          "120 kg/ha", "60 kg/ha",  "40 kg/ha",  "Broadcast",        "Basal + Top dress after 30 days", "Apply in split doses. Avoid waterlogging after urea."},
            {"Wheat",     "Loamy",  "NPK 20-20-0",         "100 kg/ha", "50 kg/ha",  "40 kg/ha",  "Drill/Furrow",     "At sowing + at tillering stage",  "Zinc sulfate 25 kg/ha beneficial on deficient soils."},
            {"Maize",     "Loamy",  "NPK Complex",         "120 kg/ha", "60 kg/ha",  "60 kg/ha",  "Side dressing",    "Basal + 30 DAS + 60 DAS",         "Use FYM 10-15 t/ha as base. Avoid excessive N."},
            {"Cotton",    "Black",  "Urea + SSP + MOP",    "80 kg/ha",  "40 kg/ha",  "40 kg/ha",  "Band placement",   "Basal + split up to 90 DAS",      "Foliar spray of micronutrients at flowering. Boron recommended."},
            {"Soybean",   "Loamy",  "SSP + MOP",           "20 kg/ha",  "80 kg/ha",  "40 kg/ha",  "Broadcast",        "At sowing",                       "Being a legume, apply rhizobium inoculant."},
            {"Groundnut", "Sandy",  "Gypsum + NPK",        "20 kg/ha",  "60 kg/ha",  "60 kg/ha",  "Broadcast",        "Basal before sowing",             "Apply Gypsum 400 kg/ha at pegging stage."},
            {"Chickpea",  "Black",  "SSP + Rhizobium",     "20 kg/ha",  "50 kg/ha",  "20 kg/ha",  "Furrow placement", "At sowing",                       "Treat seeds with Rhizobium + PSB before sowing."},
            {"Mustard",   "Sandy",  "Urea + DAP",          "60 kg/ha",  "40 kg/ha",  "30 kg/ha",  "Broadcast",        "Basal + top dress at flowering",  "Sulphur application at 30-40 kg/ha improves oil content."},
            {"Tomato",    "Loamy",  "NPK 19-19-19",        "150 kg/ha", "75 kg/ha",  "75 kg/ha",  "Drip fertigation", "Weekly during vegetative stage",  "Use calcium nitrate to prevent blossom end rot."},
            {"Sugarcane", "Loamy",  "Urea + SSP + MOP",    "150 kg/ha", "80 kg/ha",  "80 kg/ha",  "Band placement",   "Basal + 60 DAS + 120 DAS",        "Apply FYM 25 t/ha in furrows before planting."},
            {"Barley",    "Sandy",  "Urea + DAP",          "60 kg/ha",  "30 kg/ha",  "20 kg/ha",  "Broadcast",        "Basal + at tillering",            "Avoid excessive nitrogen to prevent lodging."},
            {"Bajra",     "Sandy",  "Urea + SSP",          "60 kg/ha",  "30 kg/ha",  "20 kg/ha",  "Side dressing",    "Basal + 25 DAS",                  "Zinc deficiency common; apply ZnSO4 10 kg/ha."},
            {"Watermelon","Sandy",  "NPK Complex",         "80 kg/ha",  "60 kg/ha",  "60 kg/ha",  "Furrow irrigation","Before sowing + at fruit set",    "Foliar spray of boron and calcium at flowering."},
            {"Pea",       "Loamy",  "SSP + MOP",           "20 kg/ha",  "60 kg/ha",  "40 kg/ha",  "Broadcast",        "At sowing",                       "Apply seed treatment with Rhizobium culture."},
        };

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (Object[] f : fertilizers) {
                ps.setString(1, (String) f[0]);
                ps.setString(2, (String) f[1]);
                ps.setString(3, (String) f[2]);
                ps.setString(4, (String) f[3]);
                ps.setString(5, (String) f[4]);
                ps.setString(6, (String) f[5]);
                ps.setString(7, (String) f[6]);
                ps.setString(8, (String) f[7]);
                ps.setString(9, (String) f[8]);
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Fertilizer seeding failed: " + e.getMessage());
        }
    }

    /**
     * Seeds 15 disease records with symptoms, causes, and treatment solutions.
     */
    private void seedDiseases() {
        String sql = "INSERT INTO diseases (crop_name, disease_name, symptoms, cause, severity, solution, prevention_tips) VALUES (?, ?, ?, ?, ?, ?, ?)";

        Object[][] diseases = {
            {"Rice",      "Rice Blast",            "gray lesions,diamond shaped spots,necrosis,burnt appearance",                                          "Fungal (Magnaporthe oryzae)",    "High",   "Apply Tricyclazole 75 WP at 0.6 g/L. Drain water and dry the field temporarily.",                                            "Use resistant varieties. Balanced N fertilization. Remove infected debris."},
            {"Rice",      "Brown Spot",             "brown oval spots,yellow halo,leaf blight",                                                            "Fungal (Helminthosporium oryzae)","Medium", "Spray Mancozeb 75 WP at 2.5 g/L or Edifenphos 50 EC.",                                                                     "Treat seeds before sowing. Apply balanced potassium fertilizer."},
            {"Wheat",     "Wheat Rust",             "orange rust,yellow pustules,yellow stripe,rusty powder on leaves",                                    "Fungal (Puccinia spp.)",         "High",   "Apply Propiconazole 25 EC at 0.1% or Mancozeb 75 WP. Spray at first sign of infection.",                                   "Grow resistant varieties. Apply fungicide before monsoon."},
            {"Wheat",     "Powdery Mildew",         "white powdery coating,gray powdery spots,dusty appearance",                                           "Fungal (Blumeria graminis)",      "Medium", "Apply Triadimefon 25 WP at 0.1% or Propiconazole. Remove infected leaves.",                                                 "Ensure good air circulation. Reduce humidity. Avoid overhead irrigation."},
            {"Maize",     "Maize Leaf Blight",      "gray lesions,leaf blight,yellowing,tan lesions",                                                      "Fungal (Helminthosporium turcicum)","Medium","Spray Mancozeb 75 WP at 2.0 g/L. Use resistant hybrids.",                                                                "Rotate with non-host crops. Remove infected crop debris."},
            {"Cotton",    "Cotton Bollworm",        "holes in bollworms,damaged bolls,caterpillar,worm inside boll,boll damage",                           "Insect (Helicoverpa armigera)",  "High",   "Apply Spinosad 45 SC at 0.3 ml/L or Emamectin Benzoate. Use pheromone traps.",                                             "Set pheromone traps at 5/acre. Spray neem oil as preventive."},
            {"Cotton",    "Cotton Leaf Curl Virus", "curling leaves,rolling leaves,thickening veins,yellow mosaic,stunted growth",                         "Viral (Cotton Leaf Curl Virus)", "High",   "No direct cure. Remove infected plants. Control whitefly vector with Imidacloprid.",                                       "Use virus-resistant varieties. Control whitefly population early."},
            {"Tomato",    "Early Blight",           "brown spots,concentric rings,yellow halo,lower leaf browning,target spots",                           "Fungal (Alternaria solani)",     "Medium", "Apply Mancozeb 75 WP at 2.5 g/L or Chlorothalonil. Remove infected leaves.",                                               "Avoid overhead irrigation. Stake plants for air circulation."},
            {"Tomato",    "Late Blight",            "water soaked lesions,dark brown blotches,white mold,wilting,fruit rot",                               "Fungal (Phytophthora infestans)","High",   "Spray Metalaxyl + Mancozeb or Copper Oxychloride at first symptom. Remove infected parts.",                                 "Avoid planting near potato fields. Use resistant varieties."},
            {"Tomato",    "Bacterial Wilt",         "sudden wilting,drooping,vascular browning,milky ooze from stem",                                      "Bacterial (Ralstonia solanacearum)","High","No effective chemical cure. Remove infected plants. Apply lime to soil.",                                                 "Avoid water logging. Use resistant varieties. Crop rotation."},
            {"Groundnut", "Tikka Disease",          "circular brown spots,yellow halo,late leaf spot,early leaf spot",                                     "Fungal (Cercospora spp.)",       "Medium", "Spray Mancozeb 75 WP at 2.5 g/L at 30-35 DAS. Repeat at 15-day interval.",                                               "Use certified seeds. Remove infected leaves."},
            {"Potato",    "Potato Late Blight",     "water soaked,dark lesions,white downy growth,tuber rot,brown patches",                                "Fungal (Phytophthora infestans)","High",   "Spray Ridomil Gold MZ or Metalaxyl + Mancozeb. Harvest promptly.",                                                          "Avoid overhead irrigation. Use disease-free seed tubers."},
            {"Sugarcane", "Red Rot",                "red rot inside stalk,drying leaves,red discoloration,rotting stem",                                   "Fungal (Colletotrichum falcatum)","High",  "Soak setts in carbendazim (0.1%). Remove infected stalks.",                                                                 "Use disease-free setts. Treat with hot water (50°C, 2 hours)."},
            {"Mustard",   "White Rust",             "white pustules,white blister,chalky spots on leaves",                                                 "Fungal (Albugo candida)",        "Medium", "Spray Metalaxyl + Mancozeb at 0.25% at early infection.",                                                                   "Select resistant varieties. Crop rotation with non-cruciferous crops."},
            {"Chickpea",  "Fusarium Wilt",          "yellowing,wilting,drooping,brown discoloration,sudden wilting",                                       "Fungal (Fusarium oxysporum)",    "High",   "Seed treatment with Carbendazim 2g/kg. Soil treatment with Trichoderma viride.",                                           "Use wilt-resistant varieties. Long crop rotation."},
        };

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (Object[] d : diseases) {
                ps.setString(1, (String) d[0]);
                ps.setString(2, (String) d[1]);
                ps.setString(3, (String) d[2]);
                ps.setString(4, (String) d[3]);
                ps.setString(5, (String) d[4]);
                ps.setString(6, (String) d[5]);
                ps.setString(7, (String) d[6]);
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Disease seeding failed: " + e.getMessage());
        }
    }

    // ─── Lifecycle ────────────────────────────────────────────────────────────

    /**
     * Closes the database connection safely.
     * Should be called on application exit.
     */
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Close failed: " + e.getMessage());
        }
    }
}
