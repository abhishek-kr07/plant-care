package ui;

import controller.CropController;
import controller.DiseaseController;
import dao.DatabaseManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Main application window for the AI Farming Assistant.
 * Implements a split-panel layout with:
 *  - Left: Navigation sidebar with module buttons
 *  - Right: Content area showing the selected module panel
 *
 * Architecture: Acts as the root View in the MVC pattern.
 * Uses a CardLayout to switch between module panels without reloading.
 *
 * @author FarmingAssistant
 * @version 1.0
 */
public class MainFrame extends JFrame {

    // ─── Panel Card Names ──────────────────────────────────────────────────────
    public static final String CARD_DASHBOARD = "DASHBOARD";
    public static final String CARD_CROP      = "CROP";
    public static final String CARD_FERTILIZER= "FERTILIZER";
    public static final String CARD_WEATHER   = "WEATHER";
    public static final String CARD_DISEASE   = "DISEASE";

    // ─── UI Components ────────────────────────────────────────────────────────
    private JPanel contentArea;
    private CardLayout cardLayout;
    private JButton[] navButtons;
    private JLabel clockLabel;
    private String currentCard = CARD_DASHBOARD;

    // ─── Module Panels ────────────────────────────────────────────────────────
    private DashboardPanel     dashboardPanel;
    private CropRecommendationPanel cropPanel;
    private FertilizerPanel    fertilizerPanel;
    private WeatherPanel       weatherPanel;
    private DiseaseDetectionPanel diseasePanel;

    // ─── Constructor ──────────────────────────────────────────────────────────

    /**
     * Initializes the main application frame.
     * Sets up window properties, sidebar, and content panels.
     */
    public MainFrame() {
        super("🌾 AI Farming Assistant — Smart Agriculture Platform");

        // Window setup
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 780);
        setMinimumSize(new Dimension(960, 640));
        setLocationRelativeTo(null);  // Center on screen

        // Shutdown hook to close DB cleanly
        Runtime.getRuntime().addShutdownHook(new Thread(() -> DatabaseManager.getInstance().close()));

        // Build UI
        initComponents();
        startClock();

        // Show dashboard by default
        showPanel(CARD_DASHBOARD);

        setVisible(true);
    }

    // ─── UI Initialization ────────────────────────────────────────────────────

    /**
     * Creates and assembles all main UI components.
     */
    private void initComponents() {
        setLayout(new BorderLayout());

        // Top header bar
        add(createTopBar(), BorderLayout.NORTH);

        // Main content area (sidebar + panels)
        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        mainSplit.setDividerSize(0);
        mainSplit.setBorder(null);
        mainSplit.setEnabled(false);  // Non-resizable split

        // ── Sidebar ────────────────────────────────────────────────────────────
        mainSplit.setLeftComponent(createSidebar());

        // ── Content panels ─────────────────────────────────────────────────────
        cardLayout  = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(UITheme.BACKGROUND);

        // Initialize all panels
        dashboardPanel  = new DashboardPanel(this);
        cropPanel       = new CropRecommendationPanel();
        fertilizerPanel = new FertilizerPanel();
        weatherPanel    = new WeatherPanel();
        diseasePanel    = new DiseaseDetectionPanel();

        contentArea.add(dashboardPanel,  CARD_DASHBOARD);
        contentArea.add(cropPanel,       CARD_CROP);
        contentArea.add(fertilizerPanel, CARD_FERTILIZER);
        contentArea.add(weatherPanel,    CARD_WEATHER);
        contentArea.add(diseasePanel,    CARD_DISEASE);

        mainSplit.setRightComponent(contentArea);

        add(mainSplit, BorderLayout.CENTER);
    }

    /**
     * Creates the top application header bar.
     *
     * @return JPanel header component
     */
    private JPanel createTopBar() {
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                    0, 0, UITheme.PRIMARY,
                    getWidth(), 0, new Color(0x2E7D32)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        bar.setPreferredSize(new Dimension(0, 60));
        bar.setBorder(BorderFactory.createEmptyBorder(0, UITheme.PADDING_LG, 0, UITheme.PADDING_LG));

        // App icon and title
        JPanel titlePanel = new JPanel(new BorderLayout(10, 0));
        titlePanel.setOpaque(false);

        JLabel iconLabel = new JLabel("🌾");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        iconLabel.setForeground(UITheme.GOLD);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        JLabel appTitle = new JLabel("AI Farming Assistant");
        appTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        appTitle.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Smart Agriculture Platform");
        subtitle.setFont(UITheme.FONT_SMALL);
        subtitle.setForeground(new Color(255, 255, 255, 180));

        textPanel.add(appTitle);
        textPanel.add(subtitle);
        titlePanel.add(iconLabel, BorderLayout.WEST);
        titlePanel.add(textPanel, BorderLayout.CENTER);

        // Version and clock on right
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        rightPanel.setOpaque(false);

        JLabel version = new JLabel("v1.0  |");
        version.setFont(UITheme.FONT_SMALL);
        version.setForeground(new Color(255, 255, 255, 150));

        clockLabel = new JLabel("--:-- --");
        clockLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        clockLabel.setForeground(UITheme.GOLD);

        rightPanel.add(version);
        rightPanel.add(clockLabel);

        bar.add(titlePanel, BorderLayout.WEST);
        bar.add(rightPanel, BorderLayout.EAST);

        return bar;
    }

    /**
     * Creates the left navigation sidebar.
     *
     * @return JPanel sidebar component
     */
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(0x1B5E20),
                    0, getHeight(), new Color(0x145214)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(UITheme.SIDEBAR_WIDTH, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(UITheme.PADDING_LG, 0, UITheme.PADDING_LG, 0));

        // Navigation items: [card name, icon, label]
        Object[][] navItems = {
            {CARD_DASHBOARD,  "🏠", "Dashboard"},
            {CARD_CROP,       "🌱", "Crop Advisor"},
            {CARD_FERTILIZER, "🧪", "Fertilizer Guide"},
            {CARD_WEATHER,    "🌤️", "Weather Info"},
            {CARD_DISEASE,    "🔬", "Disease Detector"},
        };

        navButtons = new JButton[navItems.length];

        for (int i = 0; i < navItems.length; i++) {
            final String card  = (String) navItems[i][0];
            final String icon  = (String) navItems[i][1];
            final String label = (String) navItems[i][2];

            JButton btn = createNavButton(icon + "  " + label, card);
            navButtons[i] = btn;
            sidebar.add(btn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 4)));
        }

        // Separator
        sidebar.add(Box.createVerticalGlue());

        // Footer info
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(UITheme.PADDING_MD, UITheme.PADDING_MD, 0, UITheme.PADDING_MD));

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(255, 255, 255, 40));
        footer.add(sep, BorderLayout.NORTH);

        JLabel footerText = new JLabel("<html><center>AI Farming Assistant<br>Final Year Project</center></html>", SwingConstants.CENTER);
        footerText.setFont(UITheme.FONT_SMALL);
        footerText.setForeground(new Color(255, 255, 255, 100));
        footerText.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        footer.add(footerText, BorderLayout.CENTER);

        sidebar.add(footer);

        return sidebar;
    }

    /**
     * Creates a single navigation button for the sidebar.
     *
     * @param text  Button text (icon + label)
     * @param card  Card name this button activates
     * @return Styled JButton
     */
    private JButton createNavButton(String text, String card) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (card.equals(currentCard)) {
                    g2.setColor(UITheme.SIDEBAR_ACTIVE);
                    g2.fill(new RoundRectangle2D.Float(8, 0, getWidth() - 16, getHeight(), 8, 8));
                    // Active indicator
                    g2.setColor(UITheme.GOLD);
                    g2.fill(new RoundRectangle2D.Float(getWidth() - 14, getHeight() / 2 - 12, 4, 24, 4, 4));
                } else if (getModel().isRollover()) {
                    g2.setColor(UITheme.SIDEBAR_HOVER);
                    g2.fill(new RoundRectangle2D.Float(8, 0, getWidth() - 16, getHeight(), 8, 8));
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setFont(UITheme.FONT_BODY);
        btn.setForeground(Color.WHITE);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(12, UITheme.PADDING_MD, 12, UITheme.PADDING_MD));
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(UITheme.SIDEBAR_WIDTH, 50));

        btn.addActionListener(e -> showPanel(card));

        return btn;
    }

    // ─── Panel Navigation ─────────────────────────────────────────────────────

    /**
     * Switches the content area to the specified panel card.
     *
     * @param cardName  Name of the panel to show
     */
    public void showPanel(String cardName) {
        currentCard = cardName;
        cardLayout.show(contentArea, cardName);

        // Repaint all nav buttons to update active state
        for (JButton btn : navButtons) {
            btn.repaint();
        }
    }

    // ─── Clock Update ─────────────────────────────────────────────────────────

    /**
     * Starts a background timer that updates the clock label every second.
     */
    private void startClock() {
        Timer timer = new Timer(1000, e -> {
            String time = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("hh:mm a  |  dd MMM yyyy"));
            clockLabel.setText(time);
        });
        timer.setInitialDelay(0);
        timer.start();
    }
}
