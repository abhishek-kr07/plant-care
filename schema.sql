-- ═══════════════════════════════════════════════════════════════
-- AI Farming Assistant — Database Schema
-- Database: SQLite 3
-- ═══════════════════════════════════════════════════════════════

-- ── Crops Table ────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS crops (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    crop_name        TEXT    NOT NULL,           -- Name of the crop
    soil_type        TEXT    NOT NULL,           -- Required soil type (Loamy, Sandy, Clay, Black)
    season           TEXT    NOT NULL,           -- Growing season (Kharif, Rabi, Zaid)
    min_temp         REAL    NOT NULL,           -- Minimum suitable temperature (°C)
    max_temp         REAL    NOT NULL,           -- Maximum suitable temperature (°C)
    description      TEXT,                       -- Brief crop description
    water_requirement TEXT,                     -- Water requirement (Low/Medium/High)
    growth_duration  TEXT                        -- Typical growing period
);

-- ── Fertilizers Table ──────────────────────────────────────────
CREATE TABLE IF NOT EXISTS fertilizers (
    id                  INTEGER PRIMARY KEY AUTOINCREMENT,
    crop_name           TEXT    NOT NULL,        -- Target crop
    soil_type           TEXT    NOT NULL,        -- Applicable soil type
    fertilizer_name     TEXT    NOT NULL,        -- Name of fertilizer (e.g., Urea + DAP)
    nitrogen_dosage     TEXT,                    -- N dosage in kg/ha
    phosphorus_dosage   TEXT,                    -- P dosage in kg/ha
    potassium_dosage    TEXT,                    -- K dosage in kg/ha
    application_method  TEXT,                   -- How to apply (Broadcast, Drill, etc.)
    application_timing  TEXT,                   -- When to apply
    additional_notes    TEXT                     -- Extra guidance
);

-- ── Diseases Table ─────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS diseases (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    crop_name        TEXT    NOT NULL,           -- Affected crop
    disease_name     TEXT    NOT NULL,           -- Name of disease
    symptoms         TEXT    NOT NULL,           -- Comma-separated symptom keywords
    cause            TEXT,                       -- Causal agent (Fungal, Bacterial, Viral, Insect)
    severity         TEXT    NOT NULL,           -- Severity level: Low, Medium, High
    solution         TEXT    NOT NULL,           -- Treatment/solution
    prevention_tips  TEXT                        -- How to prevent recurrence
);

-- ═══════════════════════════════════════════════════════════════
-- INDEXES (optional for performance)
-- ═══════════════════════════════════════════════════════════════
CREATE INDEX IF NOT EXISTS idx_crops_soil_season ON crops (soil_type, season);
CREATE INDEX IF NOT EXISTS idx_fertilizers_crop  ON fertilizers (crop_name);
CREATE INDEX IF NOT EXISTS idx_diseases_crop     ON diseases (crop_name);
