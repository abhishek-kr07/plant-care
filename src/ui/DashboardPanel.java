package ui;

import controller.CropController;
import controller.DiseaseController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Dashboard Panel — the home screen of the Farming Assistant.
 * Displays:
 *  - Welcome banner with date and quick tip
 *  - Four feature cards with descriptions and navigation buttons
 *  - Statistics row with crop count and disease database count
 *
 * @author FarmingAssistant
 * @version 1.0
 */
public class DashboardPanel extends JPanel {

    private final MainFrame mainFrame;
    private final CropController cropController;
    private final DiseaseController diseaseController;

    /**
     * Constructs the Dashboard Panel.
     *
     * @param mainFrame  Reference to the main frame for navigation
     */
    public DashboardPanel(MainFrame mainFrame) {
        this.mainFrame        = mainFrame;
        this.cropController   = new CropController();
        this.diseaseController = new DiseaseController();

        setLayout(new BorderLayout());
        setBackground(UITheme.BACKGROUND);

        initComponents();
    }

    /**
     * Initializes all dashboard components.
     */
    private void initComponents() {
        // Scroll container
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(UITheme.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(UITheme.PADDING_LG, UITheme.PADDING_LG, UITheme.PADDING_LG, UITheme.PADDING_LG));

        // ── Welcome Banner ─────────────────────────────────────────────────────
        content.add(createWelcomeBanner());
        content.add(Box.createRigidArea(new Dimension(0, UITheme.PADDING_LG)));

        // ── Stats Row ──────────────────────────────────────────────────────────
        content.add(createStatsRow());
        content.add(Box.createRigidArea(new Dimension(0, UITheme.PADDING_LG)));

        // ── Heading ────────────────────────────────────────────────────────────
        JLabel heading = new JLabel("Choose a Module to Get Started");
        heading.setFont(UITheme.FONT_HEADER);
        heading.setForeground(UITheme.PRIMARY);
        heading.setAlignmentX(LEFT_ALIGNMENT);
        content.add(heading);
        content.add(Box.createRigidArea(new Dimension(0, UITheme.PADDING_MD)));

        // ── Feature Cards ──────────────────────────────────────────────────────
        content.add(createFeatureGrid());
        content.add(Box.createRigidArea(new Dimension(0, UITheme.PADDING_LG)));

        // ── Quick Tips ─────────────────────────────────────────────────────────
        content.add(createQuickTipPanel());

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setBackground(UITheme.BACKGROUND);

        add(scroll, BorderLayout.CENTER);
    }

    /**
     * Creates the top welcome banner with gradient background.
     *
     * @return JPanel banner component
     */
    private JPanel createWelcomeBanner() {
        JPanel banner = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                    0, 0, UITheme.PRIMARY,
                    getWidth(), getHeight(), new Color(0x388E3C)
                );
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
                g2.dispose();
            }
        };
        banner.setOpaque(false);
        banner.setBorder(BorderFactory.createEmptyBorder(UITheme.PADDING_LG, UITheme.PADDING_LG + 8, UITheme.PADDING_LG, UITheme.PADDING_LG + 8));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        banner.setAlignmentX(LEFT_ALIGNMENT);

        // Left content
        JPanel leftContent = new JPanel();
        leftContent.setLayout(new BoxLayout(leftContent, BoxLayout.Y_AXIS));
        leftContent.setOpaque(false);

        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy"));
        JLabel dateLabel = new JLabel(date);
        dateLabel.setFont(UITheme.FONT_SMALL);
        dateLabel.setForeground(new Color(255, 255, 255, 180));
        dateLabel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel welcomeLabel = new JLabel("Welcome to AI Farming Assistant");
        welcomeLabel.setFont(UITheme.FONT_TITLE);
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subLabel = new JLabel("Empowering farmers with smart, data-driven agricultural insights");
        subLabel.setFont(UITheme.FONT_BODY);
        subLabel.setForeground(new Color(255, 255, 255, 200));
        subLabel.setAlignmentX(LEFT_ALIGNMENT);

        leftContent.add(dateLabel);
        leftContent.add(Box.createRigidArea(new Dimension(0, 4)));
        leftContent.add(welcomeLabel);
        leftContent.add(Box.createRigidArea(new Dimension(0, 6)));
        leftContent.add(subLabel);

        // Right: large emoji icon
        JLabel iconLabel = new JLabel("🌾", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 60));
        iconLabel.setPreferredSize(new Dimension(100, 80));

        banner.add(leftContent, BorderLayout.CENTER);
        banner.add(iconLabel,   BorderLayout.EAST);

        return banner;
    }

    /**
     * Creates the statistics row showing database counts.
     *
     * @return JPanel with stats tiles
     */
    private JPanel createStatsRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, 12, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        row.setAlignmentX(LEFT_ALIGNMENT);

        int cropCount    = cropController.getTotalCropCount();
        int diseaseCount = diseaseController.getTotalDiseaseCount();

        row.add(UITheme.createInfoTile("Crop Varieties",    String.valueOf(cropCount),    UITheme.ACCENT));
        row.add(UITheme.createInfoTile("Disease Records",   String.valueOf(diseaseCount), UITheme.WARNING));
        row.add(UITheme.createInfoTile("Fertilizer Plans",  "14",                         UITheme.INFO));
        row.add(UITheme.createInfoTile("Seasons Covered",   "3",                          UITheme.GOLD));

        return row;
    }

    /**
     * Creates the 2×2 feature card grid.
     *
     * @return JPanel containing the four module cards
     */
    private JPanel createFeatureGrid() {
        JPanel grid = new JPanel(new GridLayout(2, 2, 16, 16));
        grid.setOpaque(false);
        grid.setAlignmentX(LEFT_ALIGNMENT);

        // Card data: [icon, title, description, card name, color]
        Object[][] features = {
            {"🌱", "Crop Advisor",
             "Get AI-powered crop recommendations based on your soil type, season, and local temperature. Top 5 best-fit crops ranked by suitability score.",
             MainFrame.CARD_CROP, UITheme.SUCCESS},

            {"🧪", "Fertilizer Guide",
             "Receive precise N-P-K fertilizer dosages, application methods and timing for your selected crop and soil combination.",
             MainFrame.CARD_FERTILIZER, UITheme.INFO},

            {"🌤️", "Weather Information",
             "Fetch live weather using Open-Meteo API or enter conditions manually. Get farming-specific advice tailored to current conditions.",
             MainFrame.CARD_WEATHER, UITheme.GOLD},

            {"🔬", "Disease Detector",
             "Describe plant symptoms in plain text. Our AI engine matches them against 15+ diseases with confidence scoring and treatment solutions.",
             MainFrame.CARD_DISEASE, UITheme.WARNING},
        };

        for (Object[] feat : features) {
            grid.add(createFeatureCard(
                (String) feat[0], (String) feat[1], (String) feat[2],
                (String) feat[3], (Color)  feat[4]
            ));
        }

        return grid;
    }

    /**
     * Creates a single clickable feature card.
     *
     * @param icon        Emoji icon string
     * @param title       Card title
     * @param description Card description text
     * @param card        Target card name for navigation
     * @param color       Accent color
     * @return JPanel feature card
     */
    private JPanel createFeatureCard(String icon, String title, String description, String card, Color color) {
        JPanel cardPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 12));
                g2.fill(new RoundRectangle2D.Float(3, 3, getWidth() - 3, getHeight() - 3, 14, 14));
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 3, getHeight() - 3, 14, 14));
                // Top color accent
                g2.setColor(color);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 3, 6, 6, 6));
                g2.dispose();
            }
        };
        cardPanel.setOpaque(false);
        cardPanel.setBorder(BorderFactory.createEmptyBorder(UITheme.PADDING_MD, UITheme.PADDING_MD, UITheme.PADDING_MD, UITheme.PADDING_MD));

        // Content
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        iconLabel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UITheme.FONT_SUBHEADER);
        titleLabel.setForeground(color);
        titleLabel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel descLabel = new JLabel("<html><div style='width:220px;'>" + description + "</div></html>");
        descLabel.setFont(UITheme.FONT_SMALL);
        descLabel.setForeground(UITheme.TEXT_SECONDARY);
        descLabel.setAlignmentX(LEFT_ALIGNMENT);

        content.add(iconLabel);
        content.add(Box.createRigidArea(new Dimension(0, 8)));
        content.add(titleLabel);
        content.add(Box.createRigidArea(new Dimension(0, 6)));
        content.add(descLabel);

        // Button
        JButton openBtn = UITheme.createPrimaryButton("Open Module →");
        openBtn.setAlignmentX(LEFT_ALIGNMENT);
        openBtn.addActionListener(e -> mainFrame.showPanel(card));

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttonRow.setOpaque(false);
        buttonRow.add(openBtn);

        cardPanel.add(content,    BorderLayout.CENTER);
        cardPanel.add(buttonRow,  BorderLayout.SOUTH);

        // Hover highlight
        cardPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                cardPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(color, 2, true),
                    BorderFactory.createEmptyBorder(UITheme.PADDING_MD - 2, UITheme.PADDING_MD - 2, UITheme.PADDING_MD - 2, UITheme.PADDING_MD - 2)
                ));
                cardPanel.repaint();
            }
            @Override
            public void mouseExited(MouseEvent e) {
                cardPanel.setBorder(BorderFactory.createEmptyBorder(UITheme.PADDING_MD, UITheme.PADDING_MD, UITheme.PADDING_MD, UITheme.PADDING_MD));
                cardPanel.repaint();
            }
        });

        return cardPanel;
    }

    /**
     * Creates a tips panel at the bottom of the dashboard.
     *
     * @return JPanel with farming tips
     */
    private JPanel createQuickTipPanel() {
        JPanel panel = UITheme.createCard("💡 Quick Tips for Farmers");
        panel.setAlignmentX(LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        String[] tips = {
            "🌱  Always test your soil before starting a new crop season.",
            "💧  Water crops in the early morning to minimize evaporation losses.",
            "🌡️  Monitor temperature extremes — crops suffer above 40°C and below 5°C.",
            "🔬  Inspect crops weekly for early signs of disease to prevent spread.",
        };

        // Randomly pick a tip per session
        String tip = tips[(int)(Math.random() * tips.length)];

        JLabel tipLabel = new JLabel(tip);
        tipLabel.setFont(UITheme.FONT_BODY);
        tipLabel.setForeground(UITheme.TEXT_PRIMARY);

        panel.add(tipLabel, BorderLayout.CENTER);
        return panel;
    }
}
