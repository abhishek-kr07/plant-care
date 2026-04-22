package ui;

import controller.FertilizerController;
import model.Fertilizer;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Panel for the Fertilizer Suggestion module.
 * Users select a crop and soil type to receive detailed N-P-K fertilizer
 * recommendations with application method and timing.
 *
 * @author FarmingAssistant
 * @version 1.0
 */
public class FertilizerPanel extends JPanel {

    // ─── Controller ───────────────────────────────────────────────────────────
    private final FertilizerController fertilizerController;

    // ─── Input Components ─────────────────────────────────────────────────────
    private JComboBox<String> cropCombo;
    private JComboBox<String> soilCombo;

    // ─── Output Components ────────────────────────────────────────────────────
    private JLabel fertilizerNameLabel;
    private JLabel nLabel, pLabel, kLabel;
    private JLabel methodLabel;
    private JLabel timingLabel;
    private JTextArea notesArea;
    private JPanel   resultCard;
    private JLabel   statusLabel;

    // ─── Constructor ──────────────────────────────────────────────────────────

    /**
     * Constructs the Fertilizer Suggestion Panel.
     */
    public FertilizerPanel() {
        this.fertilizerController = new FertilizerController();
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

        // Center: Input + Output side by side
        JPanel center = new JPanel(new GridLayout(1, 2, UITheme.PADDING_LG, 0));
        center.setOpaque(false);
        center.add(createInputCard());
        center.add(createResultCard());
        content.add(center, BorderLayout.CENTER);

        add(content, BorderLayout.CENTER);
    }

    /**
     * Creates the module header with title and description.
     */
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("🧪 Fertilizer Suggestion Module");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.PRIMARY);

        JLabel desc = new JLabel("Select your crop and soil type for precise N-P-K fertilizer dosage and application guidance.");
        desc.setFont(UITheme.FONT_BODY);
        desc.setForeground(UITheme.TEXT_SECONDARY);

        header.add(title, BorderLayout.NORTH);
        header.add(desc,  BorderLayout.SOUTH);
        return header;
    }

    /**
     * Creates the left input card.
     */
    private JPanel createInputCard() {
        JPanel card = UITheme.createCard("Select Crop & Soil");
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);

        // Crop dropdown
        List<String> crops = fertilizerController.getAvailableCropNames();
        cropCombo = UITheme.createStyledComboBox(crops.toArray(new String[0]));
        cropCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        // Soil type dropdown
        String[] soils = {"Loamy", "Sandy", "Clay", "Black"};
        soilCombo = UITheme.createStyledComboBox(soils);
        soilCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        form.add(UITheme.createFormRow("Select Crop",      cropCombo));
        form.add(UITheme.createFormRow("Select Soil Type", soilCombo));
        form.add(Box.createRigidArea(new Dimension(0, UITheme.PADDING_LG)));

        // Info box
        JPanel infoBox = new JPanel(new BorderLayout());
        infoBox.setBackground(UITheme.INFO_LIGHT);
        infoBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.INFO, 1, true),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        JLabel infoLabel = new JLabel("<html><b>ℹ How it works:</b><br>" +
            "Our system provides fertilizer recommendations based on:<br>" +
            "• Crop nutrient requirements<br>" +
            "• Soil type and fertility characteristics<br>" +
            "• Standard agricultural dosage guidelines</html>");
        infoLabel.setFont(UITheme.FONT_SMALL);
        infoLabel.setForeground(UITheme.INFO);
        infoBox.add(infoLabel);
        infoBox.setAlignmentX(LEFT_ALIGNMENT);
        infoBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        form.add(infoBox);

        form.add(Box.createRigidArea(new Dimension(0, UITheme.PADDING_LG)));

        // Buttons
        JButton getBtn   = UITheme.createPrimaryButton("🔍  Get Fertilizer Plan");
        JButton clearBtn = UITheme.createSecondaryButton("Clear");

        getBtn.addActionListener(e -> fetchFertilizerRecommendation());
        clearBtn.addActionListener(e -> clearResults());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        btnRow.setOpaque(false);
        btnRow.add(getBtn);
        btnRow.add(Box.createRigidArea(new Dimension(8, 0)));
        btnRow.add(clearBtn);

        form.add(btnRow);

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
     * Creates the right result/output card.
     */
    private JPanel createResultCard() {
        resultCard = UITheme.createCard("Fertilizer Recommendation");

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        // Fertilizer name
        fertilizerNameLabel = new JLabel("─  No data yet  ─");
        fertilizerNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        fertilizerNameLabel.setForeground(UITheme.PRIMARY);
        fertilizerNameLabel.setAlignmentX(LEFT_ALIGNMENT);
        content.add(fertilizerNameLabel);
        content.add(Box.createRigidArea(new Dimension(0, UITheme.PADDING_MD)));

        // NPK row
        JPanel npkPanel = new JPanel(new GridLayout(1, 3, 12, 0));
        npkPanel.setOpaque(false);
        npkPanel.setAlignmentX(LEFT_ALIGNMENT);
        npkPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        nLabel = new JLabel("─");
        pLabel = new JLabel("─");
        kLabel = new JLabel("─");

        npkPanel.add(createNPKTile("Nitrogen (N)", nLabel, new Color(0x1565C0)));
        npkPanel.add(createNPKTile("Phosphorus (P)", pLabel, new Color(0xBF360C)));
        npkPanel.add(createNPKTile("Potassium (K)", kLabel, new Color(0x4E342E)));

        content.add(npkPanel);
        content.add(Box.createRigidArea(new Dimension(0, UITheme.PADDING_MD)));

        // Application details
        JPanel detailsGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        detailsGrid.setOpaque(false);
        detailsGrid.setAlignmentX(LEFT_ALIGNMENT);
        detailsGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        methodLabel = createDetailLabel("─");
        timingLabel = createDetailLabel("─");

        detailsGrid.add(createLabeledField("Application Method", methodLabel));
        detailsGrid.add(createLabeledField("Application Timing", timingLabel));

        content.add(detailsGrid);
        content.add(Box.createRigidArea(new Dimension(0, UITheme.PADDING_MD)));

        // Notes area
        JLabel notesTitle = new JLabel("Additional Notes:");
        notesTitle.setFont(UITheme.FONT_LABEL);
        notesTitle.setForeground(UITheme.TEXT_PRIMARY);
        notesTitle.setAlignmentX(LEFT_ALIGNMENT);
        content.add(notesTitle);
        content.add(Box.createRigidArea(new Dimension(0, 4)));

        notesArea = new JTextArea("Make a selection and click 'Get Fertilizer Plan' to see recommendations.");
        notesArea.setFont(UITheme.FONT_BODY);
        notesArea.setForeground(UITheme.TEXT_SECONDARY);
        notesArea.setEditable(false);
        notesArea.setWrapStyleWord(true);
        notesArea.setLineWrap(true);
        notesArea.setBackground(UITheme.WARNING_LIGHT);
        notesArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1, true),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        notesArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        notesArea.setAlignmentX(LEFT_ALIGNMENT);
        content.add(notesArea);

        resultCard.add(content, BorderLayout.CENTER);
        return resultCard;
    }

    /**
     * Creates an NPK nutrient tile with colored accent.
     */
    private JPanel createNPKTile(String label, JLabel valueLabel, Color color) {
        JPanel tile = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.BACKGROUND);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth(), 4, 6, 6);
                g2.dispose();
            }
        };
        tile.setOpaque(false);
        tile.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        valueLabel.setForeground(color);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel titleLbl = new JLabel(label, SwingConstants.CENTER);
        titleLbl.setFont(UITheme.FONT_SMALL);
        titleLbl.setForeground(UITheme.TEXT_SECONDARY);

        tile.add(valueLabel, BorderLayout.CENTER);
        tile.add(titleLbl,   BorderLayout.SOUTH);

        return tile;
    }

    /**
     * Creates a labeled field panel for method/timing display.
     */
    private JPanel createLabeledField(String title, JLabel valueLabel) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UITheme.FONT_SMALL);
        titleLabel.setForeground(UITheme.TEXT_SECONDARY);

        panel.add(titleLabel,  BorderLayout.NORTH);
        panel.add(valueLabel,  BorderLayout.CENTER);

        return panel;
    }

    /**
     * Creates a value display label.
     */
    private JLabel createDetailLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.FONT_BODY);
        lbl.setForeground(UITheme.PRIMARY);
        return lbl;
    }

    // ─── Actions ──────────────────────────────────────────────────────────────

    /**
     * Fetches and displays the fertilizer recommendation.
     */
    private void fetchFertilizerRecommendation() {
        try {
            String cropName = (String) cropCombo.getSelectedItem();
            String soilType = (String) soilCombo.getSelectedItem();

            Fertilizer f = fertilizerController.getRecommendation(cropName, soilType);

            // Update all output labels
            fertilizerNameLabel.setText("📦  " + f.getFertilizerName());
            nLabel.setText(f.getNitrogenDosage());
            pLabel.setText(f.getPhosphorusDosage());
            kLabel.setText(f.getPotassiumDosage());
            methodLabel.setText(f.getApplicationMethod());
            timingLabel.setText(f.getApplicationTiming());
            notesArea.setText(f.getAdditionalNotes());
            notesArea.setForeground(UITheme.TEXT_PRIMARY);

            statusLabel.setText("✓ Recommendation loaded for " + cropName + " on " + soilType + " soil.");
            statusLabel.setForeground(UITheme.SUCCESS);

            resultCard.repaint();

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Resets all output fields.
     */
    private void clearResults() {
        fertilizerNameLabel.setText("─  No data yet  ─");
        nLabel.setText("─");
        pLabel.setText("─");
        kLabel.setText("─");
        methodLabel.setText("─");
        timingLabel.setText("─");
        notesArea.setText("Make a selection and click 'Get Fertilizer Plan' to see recommendations.");
        notesArea.setForeground(UITheme.TEXT_SECONDARY);
        statusLabel.setText(" ");
        cropCombo.setSelectedIndex(0);
        soilCombo.setSelectedIndex(0);
    }
}
