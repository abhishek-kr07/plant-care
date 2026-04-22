@echo off
REM ═══════════════════════════════════════════════════════════════════
REM  AI Farming Assistant — Build & Run Script (Windows)
REM  Run this file from the FarmingAssistant folder 
REM ═══════════════════════════════════════════════════════════════════

title AI Farming Assistant

echo.
echo  ╔══════════════════════════════════════════════╗
echo  ║     AI Farming Assistant — Launcher          ║
echo  ╚══════════════════════════════════════════════╝
echo.

REM Check Java is installed
where java >nul 2>nul
if %errorlevel% neq 0 (
    echo [ERROR] Java is not installed or not in PATH.
    echo         Download from: https://adoptium.net/
    pause
    exit /b 1
)

REM Check sqlite jar exists
if not exist "lib\sqlite-jdbc.jar" (
    echo [ERROR] sqlite-jdbc.jar not found in lib\ folder.
    echo [INFO]  Attempting to download using PowerShell...
    powershell -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.36.0.3/sqlite-jdbc-3.36.0.3.jar' -OutFile 'lib\sqlite-jdbc.jar'" 2>nul
    if not exist "lib\sqlite-jdbc.jar" (
        echo [ERROR] Download failed. Please manually download sqlite-jdbc.jar from:
        echo         https://github.com/xerial/sqlite-jdbc/releases
        echo         and place it in the lib\ folder.
        pause
        exit /b 1
    )
    echo [INFO]  sqlite-jdbc.jar downloaded successfully!
)

REM Create output directory
if not exist "out" mkdir out

REM ── Compile ────────────────────────────────────────────────────────
echo [INFO]  Compiling source files...

javac -encoding UTF-8 -cp "lib\sqlite-jdbc.jar" -sourcepath "src" -d "out" ^
  src\model\Crop.java ^
  src\model\Fertilizer.java ^
  src\model\Disease.java ^
  src\model\WeatherData.java ^
  src\dao\DatabaseManager.java ^
  src\dao\CropDAO.java ^
  src\dao\FertilizerDAO.java ^
  src\dao\DiseaseDAO.java ^
  src\service\CropService.java ^
  src\service\FertilizerService.java ^
  src\service\DiseaseService.java ^
  src\service\WeatherService.java ^
  src\controller\CropController.java ^
  src\controller\FertilizerController.java ^
  src\controller\DiseaseController.java ^
  src\controller\WeatherController.java ^
  src\ui\UITheme.java ^
  src\ui\DashboardPanel.java ^
  src\ui\CropRecommendationPanel.java ^
  src\ui\FertilizerPanel.java ^
  src\ui\WeatherPanel.java ^
  src\ui\DiseaseDetectionPanel.java ^
  src\ui\MainFrame.java ^
  src\main\Main.java

if %errorlevel% neq 0 (
    echo [ERROR]  Compilation failed. Please check the error messages above.
    pause
    exit /b 1
)

echo [OK]    Compilation successful!
echo.
echo [INFO]  Launching AI Farming Assistant...
echo.

REM ── Run ────────────────────────────────────────────────────────────
java -cp "out;lib\sqlite-jdbc.jar" main.Main

if %errorlevel% neq 0 (
    echo [ERROR]  Application exited with error code %errorlevel%
    pause
)
