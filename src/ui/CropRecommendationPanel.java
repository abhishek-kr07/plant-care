package ui;

import controller.CropController;
import service.CropService.CropRecommendation;
import model.Crop;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

/**
 * Panel for the Crop Recommendation module.
 * Allows users to select soil type, season, and temperature
 * and view ranked crop recommendations with suitability scores.
 *
 * @author FarmingAssistant
 * @version 1.0
 */
public class CropRecommendationPanel extends JPanel {

    // ─── Controller ───────────────────────────────────────────────────────────
    private final CropController cropController;

    // ─── Input Components ─────────────────────────────────────────────────────
    private JComboBox<String> soilTypeCombo;
    private JComboBox<String> seasonCombo;
    private JSlider          temperatureSlider;
    private JLabel           tempValueLabel;

    // ─── Output Components ────────────────────────────────────────────────────
    private JTable            resultsTable;
    private DefaultTableModel tableModel;
    private JTextArea         detailsArea;
    private JLabel            statusLabel;

    // ─── Constructor ──────────────────────────────────────────────────────────

    /**
     * Constructs the Crop Recommendation Panel.
     */
    public CropRecommendationPanel() {
        this.cropController = new CropController();
        setLayout(new BorderLayout());
        setBackground(UITheme.BACKGROUND);
        initComponents();
    }

    // ─── UI Initialization ────────────────────────────────────────────────────

    /**
     * Builds the entire panel layout.
     */
    private void initComponents() {
        JPanel content = new JPanel(new BorderLayout(UITheme.PADDING_MD, 0));
        content.setBackground(UITheme.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(UITheme.PADDING_LG, UITheme.PADDING_LG, UITheme.PADDING_LG, UITheme.PADDING_LG));

        // ── Page header ────────────────────────────────────────────────────────
        content.add(createHeaderPanel(), BorderLayout.NORTH);

        // ── Center: Input form + Results split ────────────────────────────────
        JPanel mainArea = new JPanel(new GridLayout(1, 2, UITheme.PADDING_LG, 0));
        mainArea.setOpaque(false);
        mainArea.setBorder(BorderFactory.createEmptyBorder(UITheme.PADDING_MD, 0, 0, 0));

        mainArea.add(createInputCard());
        mainArea.add(createResultsCard());

        content.add(mainArea, BorderLayout.CENTER);

        // ── Bottom: Details panel ──────────────────────────────────────────────
        content.add(createDetailsCard(), BorderLayout.SOUTH);

        add(content, BorderLayout.CENTER);
    }

    /**
     * Creates the module header with title and description.
     */
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, UITheme.PADDING_MD, 0));

        JLabel title = new JLabel("🌱 Crop Recommendation System");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.PRIMARY);

        JLabel desc = new JLabel("Enter soil type, season and current temperature to get AI-ranked crop suggestions.");
        desc.setFont(UITheme.FONT_BODY);
        desc.setForeground(UITheme.TEXT_SECONDARY);

        header.add(title, BorderLayout.NORTH);
        header.add(desc,  BorderLayout.SOUTH);
        return header;
    }

    /**
     * Creates the left input form card.
     */
    private JPanel createInputCard() {
        JPanel card = UITheme.createCard("Input Parameters");
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);

        // Soil type dropdown
        List<String> soils   = cropController.getAvailableSoilTypes();
        soilTypeCombo = UITheme.createStyledComboBox(soils.toArray(new String[0]));
        soilTypeCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        // Season dropdown
        List<String> seasons = cropController.getAvailableSeasons();
        seasonCombo = UITheme.createStyledComboBox(seasons.toArray(new String[0]));
        seasonCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        // Temperature slider
        temperatureSlider = new JSlider(5, 45, 25);
        temperatureSlider.setOpaque(false);
        temperatureSlider.setPaintTicks(true);
        temperatureSlider.setPaintLabels(true);
        temperatureSlider.setMajorTickSpacing(10);
        temperatureSlider.setMinorTickSpacing(5);
        temperatureSlider.setFont(UITheme.FONT_SMALL);
        temperatureSlider.setForeground(UITheme.TEXT_SECONDARY);
        temperatureSlider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        tempValueLabel = new JLabel("Current: 25°C", SwingConstants.CENTER);
        tempValueLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        tempValueLabel.setForeground(UITheme.ACCENT);
        tempValueLabel.setAlignmentX(CENTER_ALIGNMENT);

        temperatureSlider.addChangeListener(e -> {
            int val = temperatureSlider.getValue();
            tempValueLabel.setText("Current: " + val + "°C");
            Color c = val > 35 ? UITheme.ERROR : val < 15 ? UITheme.INFO : UITheme.ACCENT;
            tempValueLabel.setForeground(c);
        });

        // Add rows
        form.add(UITheme.createFormRow("Soil Type", soilTypeCombo));
        form.add(UITheme.createFormRow("Season",    seasonCombo));
        form.add(Box.createRigidArea(new Dimension(0, UITheme.PADDING_MD)));

        JLabel tempLabel = new JLabel("Temperature (°C):");
        tempLabel.setFont(UITheme.FONT_LABEL);
        tempLabel.setForeground(UITheme.TEXT_PRIMARY);
        tempLabel.setAlignmentX(LEFT_ALIGNMENT);
        form.add(tempLabel);
        form.add(Box.createRigidArea(new Dimension(0, 6)));
        form.add(tempValueLabel);
        form.add(temperatureSlider);
        form.add(Box.createRigidArea(new Dimension(0, UITheme.PADDING_LG)));

        // Action buttons
        JButton recommendBtn = UITheme.createPrimaryButton("🔍  Get Recommendations");
        JButton clearBtn     = UITheme.createSecondaryButton("Clear");

        recommendBtn.setAlignmentX(LEFT_ALIGNMENT);
        clearBtn.setAlignmentX(LEFT_ALIGNMENT);

        recommendBtn.addActionListener(e -> performRecommendation());
        clearBtn.addActionListener(e -> clearResults());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        btnRow.setOpaque(false);
        btnRow.add(recommendBtn);
        btnRow.add(Box.createRigidArea(new Dimension(8, 0)));
        btnRow.add(clearBtn);
        form.add(btnRow);

        // Status label
        statusLabel = new JLabel(" ");
        statusLabel.setFont(UITheme.FONT_SMALL);
        statusLabel.setForeground(UITheme.TEXT_SECONDARY);
        statusLabel.setAlignmentX(LEFT_ALIGNMENT);
        form.add(Box.createRigidArea(new Dimension(0, 8)));
        form.add(statusLabel);

        card.add(form, BorderLayout.CENTER);
        return card;
    }

    /**
     * Creates the right results table card.
     */
    private JPanel createResultsCard() {
        JPanel card = UITheme.createCard("Recommended Crops");

        // Table model
        String[] columns = {"Rank", "Crop Name", "Soil Match", "Season", "Suitability"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        resultsTable = new JTable(tableModel);
        resultsTable.setFont(UITheme.FONT_BODY);
        resultsTable.setRowHeight(36);
        resultsTable.getTableHeader().setFont(UITheme.FONT_SUBHEADER);
        resultsTable.getTableHeader().setBackground(UITheme.PRIMARY);
        resultsTable.getTableHeader().setForeground(Color.WHITE);
        resultsTable.setSelectionBackground(UITheme.SUCCESS_LIGHT);
        resultsTable.setSelectionForeground(UITheme.PRIMARY);
        resultsTable.setGridColor(UITheme.BORDER);
        resultsTable.setShowHorizontalLines(true);
        resultsTable.setShowVerticalLines(false);
        resultsTable.setIntercellSpacing(new Dimension(0, 1));
        resultsTable.setFillsViewportHeight(true);

        // Center-align rank column
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        resultsTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        resultsTable.getColumnModel().getColumn(0).setMaxWidth(50);
        resultsTable.getColumnModel().getColumn(4).setCellRenderer(new SuitabilityRenderer());

        // Row selection shows details
        resultsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && resultsTable.getSelectedRow() >= 0) {
                // Details shown from stored data — handled via putClientProperty
                updateDetails(resultsTable.getSelectedRow());
            }
        });

        JScrollPane scrollPane = new JScrollPane(resultsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));
        scrollPane.setBackground(Color.WHITE);

        card.add(scrollPane, BorderLayout.CENTER);

        JLabel hint = new JLabel("Click a row to see detailed information below.");
        hint.setFont(UITheme.FONT_SMALL);
        hint.setForeground(UITheme.TEXT_SECONDARY);
        hint.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
        card.add(hint, BorderLayout.SOUTH);

        return card;
    }

    /**
     * Creates the bottom details panel for selected crop info.
     */
    private JPanel createDetailsCard() {
        JPanel card = UITheme.createCard("Crop Details");
        card.setPreferredSize(new Dimension(0, 180));

        detailsArea = new JTextArea("Select a crop from the table above to view its details.");
        detailsArea.setFont(UITheme.FONT_BODY);
        detailsArea.setForeground(UITheme.TEXT_PRIMARY);
        detailsArea.setEditable(false);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setLineWrap(true);
        detailsArea.setOpaque(false);
        detailsArea.setBackground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(detailsArea);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);

        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    // ─── Actions ──────────────────────────────────────────────────────────────

    /**
     * Executes the crop recommendation logic and populates the results table.
     */
    private void performRecommendation() {
        try {
            String soilType    = (String) soilTypeCombo.getSelectedItem();
            String season      = (String) seasonCombo.getSelectedItem();
            double temperature = temperatureSlider.getValue();

            statusLabel.setText("Analyzing...");
            statusLabel.setForeground(UITheme.INFO);

            List<CropRecommendation> recs = cropController.getRecommendations(soilType, season, temperature);

            tableModel.setRowCount(0);
            resultsTable.putClientProperty("recommendations", recs);

            if (recs.isEmpty()) {
                statusLabel.setText("⚠ No crops found for the selected conditions. Try adjusting the parameters.");
                statusLabel.setForeground(UITheme.WARNING);
                detailsArea.setText("No crops matched the given conditions. Try changing soil type, season, or temperature.");
                return;
            }

            int rank = 1;
            for (CropRecommendation rec : recs) {
                Crop crop = rec.getCrop();
                tableModel.addRow(new Object[]{
                    "#" + rank++,
                    crop.getCropName(),
                    crop.getSoilType(),
                    crop.getSeason(),
                    rec.getSuitabilityPercent()
                });
            }

            statusLabel.setText("✓ Found " + recs.size() + " recommended crop(s) for " + soilType + " soil in " + season + " at " + (int)temperature + "°C.");
            statusLabel.setForeground(UITheme.SUCCESS);

            // Auto-select top result
            if (resultsTable.getRowCount() > 0) {
                resultsTable.setRowSelectionInterval(0, 0);
                updateDetails(0);
            }

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Error", JOptionPane.WARNING_MESSAGE);
            statusLabel.setText("Please check your input.");
            statusLabel.setForeground(UITheme.ERROR);
        }
    }

    /**
     * Updates the details area with the selected crop's full information.
     *
     * @param rowIndex  Row index in the results table
     */
    @SuppressWarnings("unchecked")
    private void updateDetails(int rowIndex) {
        List<CropRecommendation> recs = (List<CropRecommendation>) resultsTable.getClientProperty("recommendations");
        if (recs == null || rowIndex >= recs.size()) return;

        CropRecommendation rec  = recs.get(rowIndex);
        Crop               crop = rec.getCrop();

        String details = String.format(
            "Crop: %s  |  Suitability: %d%%\n\n" +
            "Description:\n%s\n\n" +
            "Ideal Conditions:\n" +
            "  • Soil Type:       %s\n" +
            "  • Season:          %s\n" +
            "  • Temperature:     %.0f°C – %.0f°C\n" +
            "  • Water Requirement: %s\n" +
            "  • Growth Duration: %s",
            crop.getCropName(), rec.getSuitabilityPercent(),
            crop.getDescription(),
            crop.getSoilType(), crop.getSeason(),
            crop.getMinTemperature(), crop.getMaxTemperature(),
            crop.getWaterRequirement(),
            crop.getGrowthDuration()
        );

        detailsArea.setText(details);
        detailsArea.setCaretPosition(0);
    }

    /**
     * Clears all results and resets the form.
     */
    private void clearResults() {
        tableModel.setRowCount(0);
        detailsArea.setText("Select a crop from the table above to view its details.");
        statusLabel.setText(" ");
        soilTypeCombo.setSelectedIndex(0);
        seasonCombo.setSelectedIndex(0);
        temperatureSlider.setValue(25);
    }

    // ─── Custom Table Cell Renderer ───────────────────────────────────────────

    /**
     * Renders the suitability percentage column with color-coded bars.
     */
    private static class SuitabilityRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {

            if (!(value instanceof Integer)) {
                return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            }

            int percent = (Integer) value;
            Color barColor = percent >= 70 ? UITheme.SUCCESS : percent >= 40 ? UITheme.WARNING : UITheme.ERROR;

            JPanel panel = new JPanel(new BorderLayout(4, 0)) {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    int barW = (int) ((getWidth() - 55) * (percent / 100.0));
                    g2.setColor(new Color(0xE0E0E0));
                    g2.fillRoundRect(4, getHeight() / 2 - 5, getWidth() - 58, 10, 6, 6);
                    g2.setColor(barColor);
                    g2.fillRoundRect(4, getHeight() / 2 - 5, barW, 10, 6, 6);
                    g2.dispose();
                }
            };

            panel.setBackground(isSelected ? UITheme.SUCCESS_LIGHT : Color.WHITE);
            panel.setOpaque(true);

            JLabel lbl = new JLabel(percent + "%");
            lbl.setFont(UITheme.FONT_SMALL);
            lbl.setForeground(barColor);
            lbl.setPreferredSize(new Dimension(48, 20));
            lbl.setHorizontalAlignment(SwingConstants.RIGHT);
            panel.add(lbl, BorderLayout.EAST);

            return panel;
        }
    }
}
