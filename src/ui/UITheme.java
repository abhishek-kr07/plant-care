package ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.geom.*;

/**
 * Centralized UI Theme class for the Farming Assistant application.
 * Defines all colors, fonts, spacing, and reusable UI component factories
 * to ensure a consistent agriculture-themed design throughout the application.
 *
 * Design Palette:
 *  - Primary:    Forest Green (#1B5E20)
 *  - Accent:     Grass Green (#43A047)
 *  - Highlight:  Harvest Gold (#FFB300)
 *  - Background: Light Sage (#F1F8E9)
 *  - Card BG:    White (#FFFFFF)
 *  - Text:       Dark Charcoal (#212121)
 *  - SubText:    Medium Gray (#757575)
 *
 * @author FarmingAssistant
 * @version 1.0
 */
public class UITheme {

    // ─── Color Palette ────────────────────────────────────────────────────────

    /** Primary dark green — used for sidebar, headers */
    public static final Color PRIMARY      = new Color(0x1B5E20);
    /** Medium green — used for buttons, accents */
    public static final Color ACCENT       = new Color(0x388E3C);
    /** Light accent green — hover states */
    public static final Color ACCENT_LIGHT = new Color(0x66BB6A);
    /** Main background color */
    public static final Color BACKGROUND   = new Color(0xF1F8E9);
    /** Card / panel background */
    public static final Color CARD_BG      = Color.WHITE;
    /** Harvest gold — for highlights and indicators */
    public static final Color GOLD         = new Color(0xFFB300);
    /** Warning / heat color */
    public static final Color WARNING      = new Color(0xFF6D00);
    /** Light warning */
    public static final Color WARNING_LIGHT = new Color(0xFFF3E0);
    /** Error / High Severity */
    public static final Color ERROR        = new Color(0xC62828);
    /** Error light background */
    public static final Color ERROR_LIGHT  = new Color(0xFFEBEE);
    /** Success green */
    public static final Color SUCCESS      = new Color(0x2E7D32);
    /** Success light background */
    public static final Color SUCCESS_LIGHT = new Color(0xE8F5E9);
    /** Info blue */
    public static final Color INFO         = new Color(0x0277BD);
    /** Info light background */
    public static final Color INFO_LIGHT   = new Color(0xE1F5FE);
    /** Primary text */
    public static final Color TEXT_PRIMARY  = new Color(0x212121);
    /** Secondary / subtext */
    public static final Color TEXT_SECONDARY = new Color(0x616161);
    /** Light text on dark backgrounds */
    public static final Color TEXT_LIGHT    = Color.WHITE;
    /** Border color */
    public static final Color BORDER        = new Color(0xDDE8D0);
    /** Sidebar active item bg */
    public static final Color SIDEBAR_ACTIVE = new Color(0x2E7D32);
    /** Sidebar hover */
    public static final Color SIDEBAR_HOVER  = new Color(0x255625);

    // ─── Fonts ─────────────────────────────────────────────────────────────────

    public static final Font FONT_TITLE     = new Font("Segoe UI", Font.BOLD,   26);
    public static final Font FONT_HEADER    = new Font("Segoe UI", Font.BOLD,   18);
    public static final Font FONT_SUBHEADER = new Font("Segoe UI", Font.BOLD,   14);
    public static final Font FONT_BODY      = new Font("Segoe UI", Font.PLAIN,  13);
    public static final Font FONT_SMALL     = new Font("Segoe UI", Font.PLAIN,  11);
    public static final Font FONT_BUTTON    = new Font("Segoe UI", Font.BOLD,   13);
    public static final Font FONT_LABEL     = new Font("Segoe UI", Font.BOLD,   12);
    public static final Font FONT_MONO      = new Font("Consolas",  Font.PLAIN,  12);

    // ─── Spacing / Sizing ─────────────────────────────────────────────────────

    public static final int PADDING_SM   = 8;
    public static final int PADDING_MD   = 16;
    public static final int PADDING_LG   = 24;
    public static final int CORNER_RADIUS = 12;
    public static final int SIDEBAR_WIDTH = 220;

    // ─── Prevent instantiation ────────────────────────────────────────────────

    private UITheme() {}

    // ─── Global Setup ─────────────────────────────────────────────────────────

    /**
     * Applies the Nimbus Look and Feel and sets global Swing defaults.
     * Should be called ONCE at application startup.
     */
    public static void applyLookAndFeel() {
        try {
            // Try Nimbus for modern look
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // Fall back to system L&F
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
        }

        // Global defaults
        UIManager.put("Panel.background",         BACKGROUND);
        UIManager.put("Label.font",               FONT_BODY);
        UIManager.put("Button.font",              FONT_BUTTON);
        UIManager.put("ComboBox.font",            FONT_BODY);
        UIManager.put("TextArea.font",            FONT_BODY);
        UIManager.put("TextField.font",           FONT_BODY);
        UIManager.put("Table.font",               FONT_BODY);
        UIManager.put("TableHeader.font",         FONT_SUBHEADER);
        UIManager.put("ToolTip.font",             FONT_SMALL);
        UIManager.put("OptionPane.messageFont",   FONT_BODY);
    }

    // ─── Component Factories ──────────────────────────────────────────────────

    /**
     * Creates a styled action button with green background.
     *
     * @param text  Button label text
     * @return Styled JButton
     */
    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                    0, 0, ACCENT,
                    0, getHeight(), new Color(0x2E7D32)
                );
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BUTTON);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 24, 10, 24));

        // Hover effect
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(ACCENT_LIGHT);
                btn.repaint();
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(ACCENT);
                btn.repaint();
            }
        });

        return btn;
    }

    /**
     * Creates a secondary outlined button.
     *
     * @param text  Button label text
     * @return Styled JButton with border
     */
    public static JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BUTTON);
        btn.setForeground(ACCENT);
        btn.setBackground(Color.WHITE);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ACCENT, 2, true),
            BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(new Color(0xE8F5E9));
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(Color.WHITE);
            }
        });

        return btn;
    }

    /**
     * Creates a styled JComboBox with consistent fonts and border.
     *
     * @param items  Items to populate the combo box
     * @return Styled JComboBox
     */
    public static JComboBox<String> createStyledComboBox(String[] items) {
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setFont(FONT_BODY);
        combo.setBackground(Color.WHITE);
        combo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        combo.setPreferredSize(new Dimension(200, 36));
        return combo;
    }

    /**
     * Creates a styled text field.
     *
     * @param placeholder  Placeholder text to show when empty
     * @return Styled JTextField
     */
    public static JTextField createStyledTextField(String placeholder) {
        JTextField field = new JTextField(placeholder);
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_SECONDARY);
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        field.setPreferredSize(new Dimension(250, 38));

        // Clear placeholder behavior
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(TEXT_PRIMARY);
                }
            }
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(TEXT_SECONDARY);
                }
            }
        });

        return field;
    }

    /**
     * Creates a styled card panel with rounded corners and shadow effect.
     *
     * @param title  Optional card title (null to skip)
     * @return JPanel styled as a card
     */
    public static JPanel createCard(String title) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Shadow
                g2.setColor(new Color(0, 0, 0, 15));
                g2.fill(new RoundRectangle2D.Float(3, 3, getWidth() - 3, getHeight() - 3, CORNER_RADIUS, CORNER_RADIUS));
                // Card fill
                g2.setColor(CARD_BG);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 3, getHeight() - 3, CORNER_RADIUS, CORNER_RADIUS));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(PADDING_MD, PADDING_MD, PADDING_MD, PADDING_MD));

        if (title != null && !title.isEmpty()) {
            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(FONT_SUBHEADER);
            titleLabel.setForeground(PRIMARY);
            titleLabel.setBorder(BorderFactory.createMatteBorder(0, 3, 0, 0, ACCENT));
            titleLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 3, 0, 0, ACCENT),
                BorderFactory.createEmptyBorder(0, 8, 0, 0)
            ));

            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setOpaque(false);
            headerPanel.add(titleLabel, BorderLayout.CENTER);
            headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, PADDING_MD, 0));
            card.add(headerPanel, BorderLayout.NORTH);
        }

        return card;
    }

    /**
     * Creates a horizontal separator with label.
     *
     * @param label  Text to show on the separator
     * @return JPanel with separator
     */
    public static JPanel createSectionSeparator(String label) {
        JPanel panel = new JPanel(new BorderLayout(8, 0));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(PADDING_SM, 0, PADDING_SM, 0));

        JSeparator left = new JSeparator();
        left.setForeground(BORDER);

        JLabel lbl = new JLabel(" " + label + " ");
        lbl.setFont(FONT_SMALL);
        lbl.setForeground(TEXT_SECONDARY);

        JSeparator right = new JSeparator();
        right.setForeground(BORDER);

        panel.add(left,  BorderLayout.WEST);
        panel.add(lbl,   BorderLayout.CENTER);
        panel.add(right, BorderLayout.EAST);

        return panel;
    }

    /**
     * Creates a severity badge label (colored pill shape).
     *
     * @param severity  "Low", "Medium", or "High"
     * @return Styled JLabel badge
     */
    public static JLabel createSeverityBadge(String severity) {
        JLabel badge = new JLabel(" " + severity.toUpperCase() + " ", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setOpaque(false);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 11));

        switch (severity.toLowerCase()) {
            case "high"   -> { badge.setBackground(ERROR); badge.setForeground(Color.WHITE); }
            case "medium" -> { badge.setBackground(WARNING); badge.setForeground(Color.WHITE); }
            default       -> { badge.setBackground(SUCCESS); badge.setForeground(Color.WHITE); }
        }

        badge.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        return badge;
    }

    /**
     * Creates a percentage progress bar for suitability display.
     *
     * @param percent  Value 0-100
     * @param label    Label text
     * @return JPanel with progress bar and label
     */
    public static JPanel createProgressBar(int percent, String label) {
        JPanel panel = new JPanel(new BorderLayout(6, 0));
        panel.setOpaque(false);

        JLabel lbl = new JLabel(label);
        lbl.setFont(FONT_SMALL);
        lbl.setForeground(TEXT_SECONDARY);
        lbl.setPreferredSize(new Dimension(100, 18));

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(percent);
        bar.setStringPainted(true);
        bar.setString(percent + "%");
        bar.setFont(FONT_SMALL);
        bar.setForeground(percent >= 70 ? SUCCESS : percent >= 40 ? WARNING : ERROR);
        bar.setBackground(new Color(0xE0E0E0));
        bar.setBorderPainted(false);
        bar.setPreferredSize(new Dimension(180, 18));

        panel.add(lbl, BorderLayout.WEST);
        panel.add(bar, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Creates a form row with a label and a component side by side.
     *
     * @param labelText  Text for the label
     * @param component  Input component to pair with label
     * @return JPanel row
     */
    public static JPanel createFormRow(String labelText, JComponent component) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));

        JLabel label = new JLabel(labelText + ":");
        label.setFont(FONT_LABEL);
        label.setForeground(TEXT_PRIMARY);
        label.setPreferredSize(new Dimension(160, 36));

        row.add(label,     BorderLayout.WEST);
        row.add(component, BorderLayout.CENTER);

        return row;
    }

    /**
     * Creates a styled info tile for dashboard cards.
     *
     * @param title  Tile title
     * @param value  Numeric or text value to display
     * @param color  Tile accent color
     * @return JPanel tile
     */
    public static JPanel createInfoTile(String title, String value, Color color) {
        JPanel tile = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 10));
                g2.fill(new RoundRectangle2D.Float(2, 2, getWidth() - 2, getHeight() - 2, 14, 14));
                g2.setColor(CARD_BG);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 2, getHeight() - 2, 14, 14));
                // Color top accent bar
                g2.setColor(color);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 2, 5, 6, 6));
                g2.dispose();
            }
        };
        tile.setOpaque(false);
        tile.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel valueLabel = new JLabel(value, SwingConstants.CENTER);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLabel.setForeground(color);

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(FONT_SMALL);
        titleLabel.setForeground(TEXT_SECONDARY);

        tile.add(valueLabel, BorderLayout.CENTER);
        tile.add(titleLabel, BorderLayout.SOUTH);

        return tile;
    }
}
