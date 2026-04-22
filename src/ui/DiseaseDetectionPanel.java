package ui;

import controller.DiseaseController;
import model.Disease;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.List;

/**
 * Panel for the Disease Detection module.
 * Users describe plant symptoms in free text, select the crop type,
 * and the AI engine returns matching diseases with confidence scores.
 *
 * @author FarmingAssistant
 * @version 1.0
 */
public class DiseaseDetectionPanel extends JPanel {

    // ─── Controller ───────────────────────────────────────────────────────────
    private final DiseaseController diseaseController;

    // ─── Input Components ─────────────────────────────────────────────────────
    private JTextArea         symptomInput;
    private JComboBox<String> cropCombo;

    // ─── Output Components ────────────────────────────────────────────────────
    private JPanel   resultsContainer;
    private JLabel   statusLabel;
    private JScrollPane resultsScroll;

    // ─── Constructor ──────────────────────────────────────────────────────────

    /**
     * Constructs the Disease Detection Panel.
     */
    public DiseaseDetectionPanel() {
        this.diseaseController = new DiseaseController();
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

        // Center: Input on left, results on right
        JPanel center = new JPanel(new GridLayout(1, 2, UITheme.PADDING_LG, 0));
        center.setOpaque(false);
        center.add(createInputCard());
        center.add(createResultsCard());
        content.add(center, BorderLayout.CENTER);

        add(content, BorderLayout.CENTER);
    }

    /**
     * Creates the module header with title and description.
     */
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("🔬 Disease Detection System");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.PRIMARY);

        JLabel desc = new JLabel("<html>Describe the symptoms you observe on your plants. Our AI will identify likely diseases with confidence scores and provide treatment solutions.</html>");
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
        JPanel card = UITheme.createCard("Symptom Description");
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);

        // Crop selection
        List<String> cropNames = diseaseController.getAvailableCropNames();
        cropCombo = UITheme.createStyledComboBox(cropNames.toArray(new String[0]));
        cropCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        form.add(UITheme.createFormRow("Crop Type", cropCombo));
        form.add(Box.createRigidArea(new Dimension(0, UITheme.PADDING_MD)));

        // Symptom text area
        JLabel symptomLabel = new JLabel("Describe what you see on the plant:");
        symptomLabel.setFont(UITheme.FONT_LABEL);
        symptomLabel.setForeground(UITheme.TEXT_PRIMARY);
        symptomLabel.setAlignmentX(LEFT_ALIGNMENT);
        form.add(symptomLabel);
        form.add(Box.createRigidArea(new Dimension(0, 6)));

        symptomInput = new JTextArea(8, 20);
        symptomInput.setFont(UITheme.FONT_BODY);
        symptomInput.setForeground(UITheme.TEXT_PRIMARY);
        symptomInput.setLineWrap(true);
        symptomInput.setWrapStyleWord(true);
        symptomInput.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        symptomInput.setBackground(Color.WHITE);

        JScrollPane symptomScroll = new JScrollPane(symptomInput);
        symptomScroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));
        symptomScroll.setAlignmentX(LEFT_ALIGNMENT);
        form.add(symptomScroll);
        form.add(Box.createRigidArea(new Dimension(0, 4)));

        // Hint text
        JLabel hint = new JLabel("Example: yellow leaves, brown spots, wilting, white powdery coating");
        hint.setFont(UITheme.FONT_SMALL);
        hint.setForeground(UITheme.TEXT_SECONDARY);
        hint.setAlignmentX(LEFT_ALIGNMENT);
        form.add(hint);
        form.add(Box.createRigidArea(new Dimension(0, UITheme.PADDING_MD)));

        // Quick symptom chips
        form.add(createSymptomChips());
        form.add(Box.createRigidArea(new Dimension(0, UITheme.PADDING_MD)));

        // Buttons
        JButton detectBtn = UITheme.createPrimaryButton("🔬  Detect Disease");
        JButton clearBtn  = UITheme.createSecondaryButton("Clear");

        detectBtn.addActionListener(e -> performDetection());
        clearBtn.addActionListener(e -> clearAll());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        btnRow.setOpaque(false);
        btnRow.add(detectBtn);
        btnRow.add(Box.createRigidArea(new Dimension(8, 0)));
        btnRow.add(clearBtn);
        form.add(btnRow);

        statusLabel = new JLabel(" ");
        statusLabel.setFont(UITheme.FONT_SMALL);
        statusLabel.setForeground(UITheme.TEXT_SECONDARY);
        statusLabel.setAlignmentX(LEFT_ALIGNMENT);
        form.add(Box.createRigidArea(new Dimension(0, 6)));
        form.add(statusLabel);

        card.add(form, BorderLayout.CENTER);
        return card;
    }

    /**
     * Creates quick-tap symptom chip buttons for common symptom keywords.
     */
    private JPanel createSymptomChips() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        panel.setOpaque(false);
        panel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel label = new JLabel("Quick add:");
        label.setFont(UITheme.FONT_SMALL);
        label.setForeground(UITheme.TEXT_SECONDARY);
        panel.add(label);

        String[] chips = {"yellow leaves", "brown spots", "wilting", "white powder", "rust", "holes", "curling", "rotting"};
        for (String chip : chips) {
            JButton chipBtn = new JButton(chip) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(getModel().isRollover() ? UITheme.ACCENT_LIGHT : UITheme.SUCCESS_LIGHT);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            chipBtn.setFont(UITheme.FONT_SMALL);
            chipBtn.setForeground(UITheme.PRIMARY);
            chipBtn.setOpaque(false);
            chipBtn.setContentAreaFilled(false);
            chipBtn.setBorderPainted(false);
            chipBtn.setFocusPainted(false);
            chipBtn.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
            chipBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            chipBtn.addActionListener(e -> {
                String current = symptomInput.getText().trim();
                if (!current.isEmpty() && !current.endsWith(",")) current += ", ";
                symptomInput.setText(current + chip);
                symptomInput.requestFocus();
            });
            panel.add(chipBtn);
        }

        return panel;
    }

    /**
     * Creates the right results display card.
     */
    private JPanel createResultsCard() {
        JPanel card = UITheme.createCard("Detection Results");

        // Placeholder
        JLabel placeholder = new JLabel("<html><center><font size='5'>🔬</font><br><br>Enter symptoms and click<br>'Detect Disease' to get results</center></html>", SwingConstants.CENTER);
        placeholder.setFont(UITheme.FONT_BODY);
        placeholder.setForeground(UITheme.TEXT_SECONDARY);

        resultsContainer = new JPanel();
        resultsContainer.setLayout(new BoxLayout(resultsContainer, BoxLayout.Y_AXIS));
        resultsContainer.setOpaque(false);
        resultsContainer.add(placeholder);

        resultsScroll = new JScrollPane(resultsContainer);
        resultsScroll.setBorder(null);
        resultsScroll.setOpaque(false);
        resultsScroll.getViewport().setOpaque(false);
        resultsScroll.getVerticalScrollBar().setUnitIncrement(16);

        card.add(resultsScroll, BorderLayout.CENTER);
        return card;
    }

    // ─── Actions ──────────────────────────────────────────────────────────────

    /**
     * Executes the disease detection AI and populates the results panel.
     */
    private void performDetection() {
        try {
            String symptoms = symptomInput.getText().trim();
            String crop     = (String) cropCombo.getSelectedItem();

            List<Disease> results = diseaseController.detectDiseases(symptoms, crop);

            resultsContainer.removeAll();

            if (results.isEmpty()) {
                JLabel noMatch = new JLabel("<html><center>No matching diseases found.<br><br>" +
                    "<b>Suggestions:</b><br>" +
                    "• Describe symptoms in more detail<br>" +
                    "• Try 'All Crops' to search across all crops<br>" +
                    "• Use keywords like: yellow, brown, spots, wilting, rust, powder</center></html>",
                    SwingConstants.CENTER);
                noMatch.setFont(UITheme.FONT_BODY);
                noMatch.setForeground(UITheme.TEXT_SECONDARY);
                resultsContainer.add(noMatch);

                statusLabel.setText("⚠ No matches found. Try different keywords.");
                statusLabel.setForeground(UITheme.WARNING);
            } else {
                for (Disease disease : results) {
                    resultsContainer.add(createDiseaseResultCard(disease));
                    resultsContainer.add(Box.createRigidArea(new Dimension(0, UITheme.PADDING_MD)));
                }

                String crop2 = crop.equalsIgnoreCase("All Crops") ? "any crop" : crop;
                statusLabel.setText("✓ Found " + results.size() + " match(es) for symptoms in " + crop2 + ".");
                statusLabel.setForeground(UITheme.SUCCESS);
            }

            resultsContainer.revalidate();
            resultsContainer.repaint();

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Creates a single disease result card with confidence score, severity badge,
     * solution, and prevention tips.
     *
     * @param disease  Disease object with confidence score set
     * @return JPanel disease result card
     */
    private JPanel createDiseaseResultCard(Disease disease) {
        JPanel card = new JPanel(new BorderLayout(0, UITheme.PADDING_SM)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 10));
                g2.fill(new RoundRectangle2D.Float(2, 2, getWidth() - 2, getHeight() - 2, 12, 12));
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 2, getHeight() - 2, 12, 12));
                // Left severity color bar
                Color sColor = disease.getSeverity().equalsIgnoreCase("High")   ? UITheme.ERROR
                             : disease.getSeverity().equalsIgnoreCase("Medium")  ? UITheme.WARNING
                             : UITheme.SUCCESS;
                g2.setColor(sColor);
                g2.fillRoundRect(0, 0, 5, getHeight() - 2, 4, 4);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        card.setAlignmentX(LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));

        // ── Header row ────────────────────────────────────────────────────────
        JPanel headerRow = new JPanel(new BorderLayout(8, 0));
        headerRow.setOpaque(false);

        JLabel nameLabel = new JLabel(disease.getDiseaseName());
        nameLabel.setFont(UITheme.FONT_SUBHEADER);
        nameLabel.setForeground(UITheme.PRIMARY);

        JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        badgeRow.setOpaque(false);

        // Confidence percentage badge
        JLabel confLabel = new JLabel("Match: " + disease.getConfidencePercentage());
        confLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        confLabel.setForeground(UITheme.INFO);
        confLabel.setBackground(UITheme.INFO_LIGHT);
        confLabel.setOpaque(true);
        confLabel.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));

        badgeRow.add(confLabel);
        badgeRow.add(UITheme.createSeverityBadge(disease.getSeverity()));

        headerRow.add(nameLabel, BorderLayout.WEST);
        headerRow.add(badgeRow,  BorderLayout.EAST);
        card.add(headerRow, BorderLayout.NORTH);

        // ── Body ──────────────────────────────────────────────────────────────
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);

        // Crop + cause row
        JLabel metaLabel = new JLabel("Crop: " + disease.getCropName() + "  |  Cause: " + disease.getCause());
        metaLabel.setFont(UITheme.FONT_SMALL);
        metaLabel.setForeground(UITheme.TEXT_SECONDARY);
        metaLabel.setAlignmentX(LEFT_ALIGNMENT);
        body.add(metaLabel);
        body.add(Box.createRigidArea(new Dimension(0, 8)));

        // Solution
        JLabel solutionTitle = new JLabel("💊 Treatment:");
        solutionTitle.setFont(UITheme.FONT_LABEL);
        solutionTitle.setForeground(UITheme.TEXT_PRIMARY);
        solutionTitle.setAlignmentX(LEFT_ALIGNMENT);
        body.add(solutionTitle);

        JTextArea solutionText = new JTextArea(disease.getSolution());
        solutionText.setFont(UITheme.FONT_BODY);
        solutionText.setForeground(UITheme.TEXT_PRIMARY);
        solutionText.setEditable(false);
        solutionText.setWrapStyleWord(true);
        solutionText.setLineWrap(true);
        solutionText.setOpaque(false);
        solutionText.setAlignmentX(LEFT_ALIGNMENT);
        body.add(solutionText);
        body.add(Box.createRigidArea(new Dimension(0, 6)));

        // Prevention tips
        JLabel prevTitle = new JLabel("🛡️ Prevention:");
        prevTitle.setFont(UITheme.FONT_LABEL);
        prevTitle.setForeground(UITheme.TEXT_PRIMARY);
        prevTitle.setAlignmentX(LEFT_ALIGNMENT);
        body.add(prevTitle);

        JTextArea prevText = new JTextArea(disease.getPreventionTips());
        prevText.setFont(UITheme.FONT_SMALL);
        prevText.setForeground(UITheme.TEXT_SECONDARY);
        prevText.setEditable(false);
        prevText.setWrapStyleWord(true);
        prevText.setLineWrap(true);
        prevText.setOpaque(false);
        prevText.setAlignmentX(LEFT_ALIGNMENT);
        body.add(prevText);

        // Suitability bar
        int pct = (int)(disease.getConfidenceScore() * 100);
        body.add(Box.createRigidArea(new Dimension(0, 6)));
        body.add(UITheme.createProgressBar(pct, "Confidence"));

        card.add(body, BorderLayout.CENTER);
        return card;
    }

    /**
     * Clears all inputs and results.
     */
    private void clearAll() {
        symptomInput.setText("");
        cropCombo.setSelectedIndex(0);
        resultsContainer.removeAll();

        JLabel placeholder = new JLabel("<html><center><font size='5'>🔬</font><br><br>Enter symptoms and click<br>'Detect Disease' to get results</center></html>", SwingConstants.CENTER);
        placeholder.setFont(UITheme.FONT_BODY);
        placeholder.setForeground(UITheme.TEXT_SECONDARY);
        resultsContainer.add(placeholder);

        resultsContainer.revalidate();
        resultsContainer.repaint();
        statusLabel.setText(" ");
    }
}
