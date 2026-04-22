# 🌾 AI Farming Assistant — Java Desktop Application

A complete, professional AI-based farming assistant built in Java using Swing GUI, MVC architecture, and SQLite database. Designed as a Final Year College Project.

---

## 📋 Features

| Module | Description |
|---|---|
| 🌱 **Crop Advisor** | Rule-based AI recommends top 5 crops by soil type, season & temperature with suitability % |
| 🧪 **Fertilizer Guide** | Precise N-P-K dosages, application method & timing per crop-soil combination |
| 🌤️ **Weather Info** | Live weather via Open-Meteo API OR manual entry + AI farming advice |
| 🔬 **Disease Detector** | Keyword-matching AI detects diseases with confidence scores, treatment & prevention |
| 🏠 **Dashboard** | Central hub with stats, feature cards, and live clock |

---

## 🏗️ Project Structure

```
FarmingAssistant/
├── src/
│   ├── main/Main.java              # Entry point
│   ├── model/                      # Domain models (Crop, Fertilizer, Disease, WeatherData)
│   ├── dao/                        # Database access (DatabaseManager, CropDAO, etc.)
│   ├── service/                    # AI business logic (CropService, DiseaseService, etc.)
│   ├── controller/                 # MVC controllers
│   └── ui/                         # Swing GUI panels
├── lib/sqlite-jdbc.jar             # SQLite JDBC driver
├── schema.sql                      # Database schema reference
├── farming_assistant.db            # Auto-created SQLite database
├── run.bat                         # Windows build & run script
└── README.md
```

---

## 🚀 How to Run

### Prerequisites
- **Java 17+** (Download from [adoptium.net](https://adoptium.net/))
- **sqlite-jdbc.jar** in the `/lib` folder (included or auto-downloaded)

### Windows (Easiest)
```batch
cd FarmingAssistant
run.bat
```
The script will:
1. Check Java is installed
2. Auto-download SQLite driver if missing
3. Compile all source files
4. Launch the application

### Manual Compilation
```bash
# Compile
javac -encoding UTF-8 -cp "lib/sqlite-jdbc.jar" -sourcepath "src" -d "out" src/main/Main.java

# Run
java -cp "out;lib/sqlite-jdbc.jar" main.Main
```

> **Note:** On Mac/Linux use `:` instead of `;` in the classpath.

---

## 🗄️ Database

SQLite database is **automatically created** as `farming_assistant.db` on first run.  
Pre-seeded with:
- **18 crop** records (Kharif, Rabi, Zaid seasons)
- **14 fertilizer** plans with N-P-K dosages
- **15 disease** entries with symptoms, treatment, and prevention

See `schema.sql` for the full database schema.

---

## 🤖 AI Logic

### Crop Recommendation (Scoring Algorithm)
```
Score = Soil Match (30pts) + Season Match (30pts) + Temp In Range (25pts)
       [+ Soil Compatibility (15pts)] [+ Temp Near Range (10pts)]

Max Score = 85 → Converted to Suitability %
Threshold: Score >= 30 to appear in results
```

### Disease Detection (Keyword Matching)
```
1. Tokenize user symptoms → keyword set
2. For each disease: count matched symptom keywords
3. Confidence = matchedKeywords / totalDiseaseKeywords
4. Return top 3 diseases with confidence >= 15%
```

### Weather Advice (Rule-Based)
```
IF temp > 38°C → Heat stress advice
IF humidity > 85% → Fungal disease risk warning
IF rainfall > 10mm → Delay fertilizer application
...etc.
```

---

## 🧪 Test Cases

| Module | Input | Expected |
|---|---|---|
| Crop | Loamy + Kharif + 28°C | Rice, Maize, Tomato, Soybean, Sugarcane |
| Crop | Sandy + Rabi + 15°C | Mustard, Barley, Groundnut |
| Fertilizer | Rice + Clay | Urea + DAP, N=120kg/ha, P=60kg/ha |
| Fertilizer | Wheat + Loamy | NPK 20-20-0, N=100kg/ha |
| Disease | "yellow leaves, brown spots" → Tomato | Early Blight (Fungal) ~Medium |
| Disease | "rust, yellow pustules" → Wheat | Wheat Rust (High severity) |
| Weather | City: "Delhi" | Live temp, humidity, wind + advice |
| Weather | Manual: 38°C, 90% | Heat + Fungal disease warnings |

---

## 🎨 Design

- **Colors:** Forest Green (#1B5E20), Harvest Gold (#FFB300), Light Sage (#F1F8E9)
- **Typography:** Segoe UI (system font)
- **Layout:** Sidebar navigation + CardLayout content area
- **Components:** Custom-painted rounded cards, gradient buttons, severity badges

---

## 📐 Architecture: MVC

```
UI (View)          Controller          Service (AI)         DAO              DB
─────────          ──────────          ────────────         ───              ──
CropPanel  ──→  CropController  ──→  CropService  ──→  CropDAO  ──→  SQLite
DiseasePanel ─→ DiseaseController ─→ DiseaseService ─→ DiseaseDAO ─→ SQLite
WeatherPanel ─→ WeatherController ─→ WeatherService ─→ (API)
```

---

## 📦 Dependencies

| Library | Version | Purpose |
|---|---|---|
| `sqlite-jdbc` | 3.45.1.0 | SQLite database connectivity |
| Java Swing | JDK built-in | GUI framework |
| Open-Meteo API | Free REST | Live weather data |

---

## 👨‍💻 Author

**AI Farming Assistant — Final Year Project**  
Built with Java 17+, Swing, SQLite, Open-Meteo API  
MVC Architecture + OOP Principles

---

*This application auto-creates the database and seeds all required data on first launch. No setup required beyond Java and the SQLite JDBC driver.*
