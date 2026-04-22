package ui;

import controller.WeatherController;
import model.WeatherData;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

/**
 * Panel for the Weather Information module.
 * Supports two modes:
 *  1. API Mode: Fetches live weather from Open-Meteo API by city name
 *  2. Manual Mode: User enters temperature, humidity, and condition
 *
 * Displays weather data in a card layout with:
 *  - Temperature, humidity, wind speed
 *  - Condition icon and description
 *  - AI-generated farming advice
 *
 * @author FarmingAssistant
 * @version 1.0
 */
public class WeatherPanel extends JPanel {

    // ─── Controller ───────────────────────────────────────────────────────────
    private final WeatherController weatherController;

    // ─── Mode toggle ──────────────────────────────────────────────────────────
    private JRadioButton apiModeBtn;
    private JRadioButton manualModeBtn;

    // ─── API Mode inputs ──────────────────────────────────────────────────────
    private JTextField cityField;

    // ─── Manual Mode inputs ───────────────────────────────────────────────────
    private JTextField manualCityField;
    private JSpinner   manualTempSpinner;
    private JSpinner   manualHumiditySpinner;
    private JComboBox<String> conditionCombo;

    // ─── Output ───────────────────────────────────────────────────────────────
    private JLabel cityLabel;
    private JLabel tempLabel;
    private JLabel feelsLikeLabel;
    private JLabel humidityLabel;
    private JLabel windLabel;
    private JLabel conditionLabel;
    private JTextArea adviceArea;
    private JLabel statusLabel;
    private JPanel inputPanel;   // CardLayout panel for API vs Manual inputs

    private static final String API_MODE    = "API";
    private static final String MANUAL_MODE = "MANUAL";
    private CardLayout inputCardLayout;

    // ─── Constructor ──────────────────────────────────────────────────────────

    /**
     * Constructs the Weather Panel.
     */
    public WeatherPanel() {
        this.weatherController = new WeatherController();
        setLayout(new BorderLayout());
        setBackground(UITheme.BACKGROUND);
        initComponents();
    }

    // ─── UI Initialization ────────────────────────────────────────────────────

    /**
     * Builds the entire panel layout.
     */
    private void initComponents() {
        JPanel content = new JPanel(new BorderLayout(0, UITheme.PADDING_MD));
        content.setBackground(UITheme.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(UITheme.PADDING_LG, UITheme.PADDING_LG, UITheme.PADDING_LG, UITheme.PADDING_LG));

        // Header
        content.add(createHeaderPanel(), BorderLayout.NORTH);

        // Center: Input + Weather display
        JPanel center = new JPanel(new GridLayout(1, 2, UITheme.PADDING_LG, 0));
        center.setOpaque(false);
        center.add(createInputCard());
        center.add(createWeatherDisplayCard());
        content.add(center, BorderLayout.CENTER);

        // Bottom: Farming advice
        content.add(createAdviceCard(), BorderLayout.SOUTH);

        add(content, BorderLayout.CENTER);
    }

    /**
     * Creates the module header.
     */
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("🌤️ Weather Information Module");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.PRIMARY);

        JLabel desc = new JLabel("Fetch live weather data or enter manually to receive farming-specific advice.");
        desc.setFont(UITheme.FONT_BODY);
        desc.setForeground(UITheme.TEXT_SECONDARY);

        header.add(title, BorderLayout.NORTH);
        header.add(desc,  BorderLayout.SOUTH);
        return header;
    }

    /**
     * Creates the input card with mode toggle and fields.
     */
    private JPanel createInputCard() {
        JPanel card = UITheme.createCard("Weather Lookup");
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);

        // ── Mode toggle buttons ────────────────────────────────────────────────
        JPanel modeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        modeRow.setOpaque(false);
        modeRow.setAlignmentX(LEFT_ALIGNMENT);

        ButtonGroup modeGroup = new ButtonGroup();
        apiModeBtn    = new JRadioButton("🌐 Live (API)");
        manualModeBtn = new JRadioButton("✏️ Manual Entry");

        styleRadioButton(apiModeBtn);
        styleRadioButton(manualModeBtn);
        apiModeBtn.setSelected(true);

        modeGroup.add(apiModeBtn);
        modeGroup.add(manualModeBtn);

        ActionListener modeListener = e -> {
            inputCardLayout.show(inputPanel, apiModeBtn.isSelected() ? API_MODE : MANUAL_MODE);
        };
        apiModeBtn.addActionListener(modeListener);
        manualModeBtn.addActionListener(modeListener);

        modeRow.add(apiModeBtn);
        modeRow.add(Box.createRigidArea(new Dimension(12, 0)));
        modeRow.add(manualModeBtn);
        form.add(modeRow);
        form.add(Box.createRigidArea(new Dimension(0, UITheme.PADDING_MD)));

        // ── Mode-specific input panels ─────────────────────────────────────────
        inputCardLayout = new CardLayout();
        inputPanel = new JPanel(inputCardLayout);
        inputPanel.setOpaque(false);
        inputPanel.setAlignmentX(LEFT_ALIGNMENT);
        inputPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        inputPanel.add(createApiInputPanel(),    API_MODE);
        inputPanel.add(createManualInputPanel(), MANUAL_MODE);

        form.add(inputPanel);
        form.add(Box.createRigidArea(new Dimension(0, UITheme.PADDING_MD)));

        // ── Fetch button ──────────────────────────────────────────────────────
        JButton fetchBtn = UITheme.createPrimaryButton("🔍  Get Weather & Advice");
        JButton clearBtn = UITheme.createSecondaryButton("Clear");

        fetchBtn.setAlignmentX(LEFT_ALIGNMENT);
        clearBtn.setAlignmentX(LEFT_ALIGNMENT);

        fetchBtn.addActionListener(e -> fetchWeather());
        clearBtn.addActionListener(e -> clearResults());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        btnRow.setOpaque(false);
        btnRow.add(fetchBtn);
        btnRow.add(Box.createRigidArea(new Dimension(8, 0)));
        btnRow.add(clearBtn);
        form.add(btnRow);

        // ── Status ────────────────────────────────────────────────────────────
        statusLabel = new JLabel(" ");
        statusLabel.setFont(UITheme.FONT_SMALL);
        statusLabel.setForeground(UITheme.TEXT_SECONDARY);
        statusLabel.setAlignmentX(LEFT_ALIGNMENT);
        form.add(Box.createRigidArea(new Dimension(0, 8)));
        form.add(statusLabel);

        // ── Info note ─────────────────────────────────────────────────────────
        form.add(Box.createVerticalGlue());
        JPanel noteBox = new JPanel(new BorderLayout());
        noteBox.setBackground(UITheme.INFO_LIGHT);
        noteBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.INFO, 1, true),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        JLabel note = new JLabel("<html><b>ℹ API Note:</b> Uses Open-Meteo (free, no key). Requires internet.<br>Use Manual mode if offline.</html>");
        note.setFont(UITheme.FONT_SMALL);
        note.setForeground(UITheme.INFO);
        noteBox.add(note);
        noteBox.setAlignmentX(LEFT_ALIGNMENT);
        noteBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        form.add(noteBox);

        card.add(form, BorderLayout.CENTER);
        return card;
    }

    /**
     * Creates the API mode input fields.
     */
    private JPanel createApiInputPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        cityField = UITheme.createStyledTextField("Enter city name (e.g. Mumbai)");
        cityField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        panel.add(UITheme.createFormRow("City Name", cityField));

        // Allow pressing Enter to trigger fetch
        cityField.addActionListener(e -> fetchWeather());

        return panel;
    }

    /**
     * Creates the Manual mode input fields.
     */
    private JPanel createManualInputPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        manualCityField = UITheme.createStyledTextField("Location name (optional)");
        manualCityField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        manualTempSpinner     = new JSpinner(new SpinnerNumberModel(28, -30, 60, 0.5));
        manualHumiditySpinner = new JSpinner(new SpinnerNumberModel(60, 0, 100, 1));
        manualTempSpinner.setFont(UITheme.FONT_BODY);
        manualHumiditySpinner.setFont(UITheme.FONT_BODY);

        String[] conditions = {"Clear Sky", "Partly Cloudy", "Overcast", "Rainy", "Drizzle", "Thunderstorm", "Foggy", "Windy"};
        conditionCombo = UITheme.createStyledComboBox(conditions);
        conditionCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        panel.add(UITheme.createFormRow("Location",    manualCityField));
        panel.add(UITheme.createFormRow("Temp (°C)",   manualTempSpinner));
        panel.add(UITheme.createFormRow("Humidity (%)", manualHumiditySpinner));
        panel.add(UITheme.createFormRow("Condition",   conditionCombo));

        return panel;
    }

    /**
     * Creates the weather display card with all weather metrics.
     */
    private JPanel createWeatherDisplayCard() {
        JPanel card = UITheme.createCard("Current Weather");
        JPanel display = new JPanel(new GridBagLayout());
        display.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        // City name
        conditionLabel = new JLabel("─  No data loaded  ─");
        conditionLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        conditionLabel.setForeground(UITheme.PRIMARY);

        cityLabel = new JLabel("─");
        cityLabel.setFont(UITheme.FONT_SUBHEADER);
        cityLabel.setForeground(UITheme.TEXT_PRIMARY);

        tempLabel = new JLabel("─");
        tempLabel.setFont(new Font("Segoe UI", Font.BOLD, 52));
        tempLabel.setForeground(UITheme.ACCENT);

        feelsLikeLabel  = makeWeatherMetricLabel();
        humidityLabel   = makeWeatherMetricLabel();
        windLabel       = makeWeatherMetricLabel();

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        display.add(cityLabel, gbc);

        gbc.gridy = 1;
        display.add(conditionLabel, gbc);

        gbc.gridy = 2; gbc.gridwidth = 1;
        display.add(tempLabel, gbc);

        gbc.gridx = 1;
        JPanel metricsPanel = new JPanel(new GridLayout(3, 1, 0, 6));
        metricsPanel.setOpaque(false);
        metricsPanel.add(createMetricRow("🌡️ Feels Like:",  feelsLikeLabel));
        metricsPanel.add(createMetricRow("💧 Humidity:",    humidityLabel));
        metricsPanel.add(createMetricRow("💨 Wind Speed:",  windLabel));
        display.add(metricsPanel, gbc);

        card.add(display, BorderLayout.CENTER);
        return card;
    }

    /**
     * Creates the bottom farming advice card.
     */
    private JPanel createAdviceCard() {
        JPanel card = UITheme.createCard("🌾 AI Farming Advice");
        card.setPreferredSize(new Dimension(0, 220));

        adviceArea = new JTextArea("Fetch weather data to receive farming-specific advice based on current conditions.");
        adviceArea.setFont(UITheme.FONT_BODY);
        adviceArea.setForeground(UITheme.TEXT_PRIMARY);
        adviceArea.setEditable(false);
        adviceArea.setWrapStyleWord(true);
        adviceArea.setLineWrap(true);
        adviceArea.setOpaque(false);

        JScrollPane scroll = new JScrollPane(adviceArea);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);

        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    // ─── Helper Builders ──────────────────────────────────────────────────────

    private JLabel makeWeatherMetricLabel() {
        JLabel lbl = new JLabel("─");
        lbl.setFont(UITheme.FONT_BODY);
        lbl.setForeground(UITheme.PRIMARY);
        return lbl;
    }

    private JPanel createMetricRow(String title, JLabel value) {
        JPanel row = new JPanel(new BorderLayout(6, 0));
        row.setOpaque(false);

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(UITheme.FONT_SMALL);
        titleLbl.setForeground(UITheme.TEXT_SECONDARY);
        titleLbl.setPreferredSize(new Dimension(100, 20));

        row.add(titleLbl, BorderLayout.WEST);
        row.add(value,    BorderLayout.CENTER);
        return row;
    }

    private void styleRadioButton(JRadioButton btn) {
        btn.setFont(UITheme.FONT_BODY);
        btn.setOpaque(false);
        btn.setForeground(UITheme.TEXT_PRIMARY);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    // ─── Actions ──────────────────────────────────────────────────────────────

    /**
     * Fetches weather data based on the current mode (API or Manual).
     */
    private void fetchWeather() {
        statusLabel.setText("Loading...");
        statusLabel.setForeground(UITheme.INFO);

        // Run in background thread to avoid freezing Swing
        SwingWorker<WeatherData, Void> worker = new SwingWorker<>() {
            @Override
            protected WeatherData doInBackground() throws Exception {
                if (apiModeBtn.isSelected()) {
                    String city = cityField.getText().trim();
                    if (city.equals("Enter city name (e.g. Mumbai)") || city.isEmpty()) {
                        throw new IllegalArgumentException("Please enter a city name.");
                    }
                    return weatherController.fetchWeather(city);
                } else {
                    String city    = manualCityField.getText().trim();
                    if (city.equals("Location name (optional)") || city.isEmpty()) city = "My Location";
                    double temp    = ((Number) manualTempSpinner.getValue()).doubleValue();
                    double humidity= ((Number) manualHumiditySpinner.getValue()).doubleValue();
                    String cond    = (String) conditionCombo.getSelectedItem();
                    return weatherController.createManualWeather(city, temp, humidity, cond);
                }
            }

            @Override
            protected void done() {
                try {
                    WeatherData data = get();
                    displayWeatherData(data);
                    statusLabel.setText("✓ Weather data loaded for " + data.getCity() +
                        (data.isManualEntry() ? " (manual entry)" : " (live data)"));
                    statusLabel.setForeground(UITheme.SUCCESS);
                } catch (Exception ex) {
                    String msg = ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
                    statusLabel.setText("⚠ " + msg);
                    statusLabel.setForeground(UITheme.ERROR);
                    JOptionPane.showMessageDialog(WeatherPanel.this,
                        "Could not load weather:\n" + msg, "Weather Error",
                        JOptionPane.WARNING_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    /**
     * Populates all weather display fields from a WeatherData object.
     *
     * @param data  WeatherData to display
     */
    private void displayWeatherData(WeatherData data) {
        cityLabel.setText("📍 " + data.getCity());
        conditionLabel.setText(getWeatherEmoji(data.getWeatherCondition()) + "  " + data.getWeatherCondition());
        tempLabel.setText(String.format("%.1f°C", data.getTemperature()));

        // Color-code temp
        Color tempColor = data.getTemperature() > 35 ? UITheme.ERROR
                        : data.getTemperature() < 15 ? UITheme.INFO
                        : UITheme.ACCENT;
        tempLabel.setForeground(tempColor);

        feelsLikeLabel.setText(String.format("%.1f°C", data.getFeelsLike()));
        humidityLabel.setText(String.format("%.0f%%", data.getHumidity()));
        windLabel.setText(data.getWindSpeed() > 0
            ? String.format("%.1f km/h", data.getWindSpeed())
            : "N/A");

        adviceArea.setText(data.getFarmingAdvice());
        adviceArea.setCaretPosition(0);
    }

    /**
     * Returns a weather emoji for the given condition string.
     */
    private String getWeatherEmoji(String condition) {
        if (condition == null) return "🌈";
        return switch (condition.toLowerCase()) {
            case "clear sky", "mainly clear" -> "☀️";
            case "partly cloudy"             -> "⛅";
            case "overcast"                  -> "☁️";
            case "rainy", "rain", "rain showers" -> "🌧️";
            case "drizzle"                   -> "🌦️";
            case "thunderstorm"              -> "⛈️";
            case "foggy"                     -> "🌁";
            case "snow"                      -> "❄️";
            case "windy"                     -> "💨";
            default                          -> "🌤️";
        };
    }

    /**
     * Clears all weather display fields.
     */
    private void clearResults() {
        cityLabel.setText("─");
        conditionLabel.setText("─  No data loaded  ─");
        tempLabel.setText("─");
        tempLabel.setForeground(UITheme.ACCENT);
        feelsLikeLabel.setText("─");
        humidityLabel.setText("─");
        windLabel.setText("─");
        adviceArea.setText("Fetch weather data to receive farming-specific advice based on current conditions.");
        statusLabel.setText(" ");
        cityField.setText("Enter city name (e.g. Mumbai)");
        cityField.setForeground(UITheme.TEXT_SECONDARY);
    }
}
