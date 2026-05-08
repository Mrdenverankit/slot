package com.slotsync.util;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Shared UI helpers: color palette, rounded buttons, cards. */
public class UIUtils {

    public static final Color PRIMARY      = new Color(63, 81, 181);
    public static final Color PRIMARY_DARK = new Color(40, 53, 147);
    public static final Color ACCENT       = new Color(255, 87, 34);
    public static final Color BG           = new Color(241, 245, 249);
    public static final Color CARD_BG      = Color.WHITE;
    public static final Color SIDEBAR_BG   = new Color(24, 32, 50);
    public static final Color SIDEBAR_HOVER= new Color(50, 62, 88);
    public static final Color SIDEBAR_ACTIVE = new Color(63, 81, 181);
    public static final Color TEXT_LIGHT   = new Color(230, 235, 245);
    public static final Color TEXT_DARK    = new Color(33, 33, 33);
    public static final Color TEXT_MUTED   = new Color(110, 120, 140);
    public static final Color SUCCESS      = new Color(46, 160, 67);
    public static final Color SUCCESS_DARK = new Color(34, 130, 50);
    public static final Color DANGER       = new Color(220, 53, 69);
    public static final Color DANGER_DARK  = new Color(180, 40, 55);
    public static final Color WARNING      = new Color(255, 152, 0);
    public static final Color INFO         = new Color(3, 169, 244);

    /** Rounded, color-respecting button. Works on any look-and-feel. */
    public static class RoundedButton extends JButton {
        private Color baseColor;
        private Color hoverColor;
        private final int radius;

        public RoundedButton(String text, Color bg, Color hover, int radius) {
            super(text);
            this.baseColor = bg;
            this.hoverColor = hover;
            this.radius = radius;
            setForeground(Color.WHITE);
            setFont(new Font("SansSerif", Font.BOLD, 13));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setBorder(new EmptyBorder(10, 22, 10, 22));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    Color c = baseColor; baseColor = hoverColor; hoverColor = c; repaint();
                }
                public void mouseExited(MouseEvent e) {
                    Color c = hoverColor; hoverColor = baseColor; baseColor = c; repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(baseColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static JButton primaryButton(String text) {
        return new RoundedButton(text, PRIMARY, PRIMARY_DARK, 28);
    }

    public static JButton flatButton(String text, Color bg) {
        Color hover = bg.darker();
        return new RoundedButton(text, bg, hover, 22);
    }

    public static JButton successButton(String text) {
        return new RoundedButton(text, SUCCESS, SUCCESS_DARK, 22);
    }

    public static JButton dangerButton(String text) {
        return new RoundedButton(text, DANGER, DANGER_DARK, 22);
    }

    /** Stat card with colored top accent bar. */
    public static JPanel card(String title, String value, Color accent) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(CARD_BG);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(225, 230, 240)),
                        new EmptyBorder(0, 0, 0, 0))));

        JPanel accentBar = new JPanel();
        accentBar.setBackground(accent);
        accentBar.setPreferredSize(new Dimension(6, 0));
        p.add(accentBar, BorderLayout.WEST);

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(CARD_BG);
        inner.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        titleLabel.setForeground(TEXT_MUTED);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 30));
        valueLabel.setForeground(TEXT_DARK);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        valueLabel.setBorder(new EmptyBorder(6, 0, 0, 0));

        inner.add(titleLabel);
        inner.add(valueLabel);
        p.add(inner, BorderLayout.CENTER);
        return p;
    }

    public static Border padding(int p) {
        return new EmptyBorder(p, p, p, p);
    }

    public static JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 24));
        l.setForeground(TEXT_DARK);
        l.setBorder(new EmptyBorder(0, 0, 18, 0));
        return l;
    }

    /** Field-style input with consistent border + padding. */
    public static void styleField(JComponent c) {
        c.setFont(new Font("SansSerif", Font.PLAIN, 14));
        c.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 215, 225)),
                new EmptyBorder(8, 10, 8, 10)));
    }
}
