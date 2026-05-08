package com.slotsync.ui;

import com.slotsync.model.User;
import com.slotsync.ui.panels.*;
import com.slotsync.util.SessionManager;
import com.slotsync.util.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class DashboardUI extends JFrame {

    private final JPanel cardsPanel = new JPanel(new CardLayout());
    private final JPanel sidebar = new JPanel();
    private final JLabel clockLabel = new JLabel();
    private final List<MenuItem> menuItems = new ArrayList<>();
    private MenuItem activeItem;

    public DashboardUI() {
        User u = SessionManager.getUser();
        setTitle("SlotSync - " + u.getName() + " (" + u.getRole() + ")");
        setSize(1320, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UIUtils.BG);

        add(buildSidebar(), BorderLayout.WEST);
        add(buildTopBar(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);

        startClock();
        showCard("dashboard");
    }

    private JPanel buildSidebar() {
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UIUtils.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBorder(new EmptyBorder(24, 0, 24, 0));

        JLabel brand = new JLabel("  SlotSync");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("SansSerif", Font.BOLD, 22));
        brand.setBorder(new EmptyBorder(0, 18, 6, 0));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(brand);

        JLabel tag = new JLabel("  Booking System");
        tag.setForeground(new Color(140, 155, 180));
        tag.setFont(new Font("SansSerif", Font.PLAIN, 11));
        tag.setBorder(new EmptyBorder(0, 18, 22, 0));
        tag.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(tag);

        addMenuItem("Dashboard", "dashboard");
        addMenuItem("Book Appointment", "book");
        addMenuItem("My Bookings", "mybookings");
        addMenuItem("Manage Slots", "slots");
        addMenuItem("Services", "services");
        if (SessionManager.getUser().isAdmin()) {
            addMenuItem("Users", "users");
        }
        addMenuItem("Reports & Analytics", "reports");
        addMenuItem("Help & Support", "support");
        addMenuItem("Settings", "settings");

        sidebar.add(Box.createVerticalGlue());

        JPanel support = new JPanel();
        support.setLayout(new BoxLayout(support, BoxLayout.Y_AXIS));
        support.setBackground(UIUtils.SIDEBAR_HOVER);
        support.setBorder(new EmptyBorder(12, 18, 12, 18));
        support.setAlignmentX(Component.LEFT_ALIGNMENT);
        support.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        JLabel sTitle = new JLabel("Customer Support");
        sTitle.setForeground(new Color(200, 215, 255));
        sTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        JLabel sNum = new JLabel("+91 1800-123-4567");
        sNum.setForeground(Color.WHITE);
        sNum.setFont(new Font("SansSerif", Font.BOLD, 13));
        support.add(sTitle);
        support.add(sNum);
        sidebar.add(support);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));

        MenuItem logout = new MenuItem("Logout", null);
        logout.label.setForeground(new Color(255, 180, 180));
        logout.label.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                SessionManager.logout();
                new LoginUI().setVisible(true);
                dispose();
            }
        });
        sidebar.add(logout.label);
        return sidebar;
    }

    private void addMenuItem(String text, String card) {
        MenuItem item = new MenuItem(text, card);
        item.label.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { showCard(card); }
        });
        menuItems.add(item);
        sidebar.add(item.label);
    }

    private class MenuItem {
        final JLabel label;
        final String card;
        boolean active;

        MenuItem(String text, String card) {
            this.card = card;
            label = new JLabel("  " + text);
            label.setForeground(UIUtils.TEXT_LIGHT);
            label.setFont(new Font("SansSerif", Font.PLAIN, 14));
            label.setBorder(new EmptyBorder(12, 18, 12, 18));
            label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            label.setAlignmentX(Component.LEFT_ALIGNMENT);
            label.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            label.setOpaque(true);
            label.setBackground(UIUtils.SIDEBAR_BG);
            label.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    if (!active) label.setBackground(UIUtils.SIDEBAR_HOVER);
                }

                public void mouseExited(MouseEvent e) {
                    if (!active) label.setBackground(UIUtils.SIDEBAR_BG);
                }
            });
        }

        void setActive(boolean a) {
            this.active = a;
            label.setBackground(a ? UIUtils.SIDEBAR_ACTIVE : UIUtils.SIDEBAR_BG);
            label.setFont(new Font("SansSerif", a ? Font.BOLD : Font.PLAIN, 14));
        }
    }

    private JPanel buildTopBar() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(225, 230, 240)),
                new EmptyBorder(14, 24, 14, 24)));

        User u = SessionManager.getUser();
        JLabel welcome = new JLabel("Welcome, " + u.getName());
        welcome.setFont(new Font("SansSerif", Font.BOLD, 17));
        welcome.setForeground(UIUtils.TEXT_DARK);
        JLabel role = new JLabel("  -  " + u.getRole());
        role.setFont(new Font("SansSerif", Font.PLAIN, 12));
        role.setForeground(UIUtils.PRIMARY);
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        left.add(welcome);
        left.add(role);
        p.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        right.setOpaque(false);

        JLabel support = new JLabel("Support: +91 1800-123-4567");
        support.setFont(new Font("SansSerif", Font.BOLD, 12));
        support.setForeground(UIUtils.PRIMARY);
        support.setOpaque(true);
        support.setBackground(new Color(232, 236, 248));
        support.setBorder(new EmptyBorder(6, 12, 6, 12));
        right.add(support);

        clockLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        clockLabel.setForeground(UIUtils.TEXT_MUTED);
        right.add(clockLabel);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    private JPanel buildContent() {
        cardsPanel.setBackground(UIUtils.BG);
        cardsPanel.setBorder(new EmptyBorder(20, 24, 20, 24));

        cardsPanel.add(new DashboardHomePanel(), "dashboard");
        cardsPanel.add(new BookingPanel(), "book");
        cardsPanel.add(new MyBookingsPanel(), "mybookings");
        cardsPanel.add(new SlotManagementPanel(), "slots");
        cardsPanel.add(new ServicesPanel(), "services");
        cardsPanel.add(new UsersPanel(), "users");
        cardsPanel.add(new ReportsPanel(), "reports");
        cardsPanel.add(new SupportPanel(), "support");
        cardsPanel.add(new SettingsPanel(), "settings");
        return cardsPanel;
    }

    private void showCard(String name) {
        ((CardLayout) cardsPanel.getLayout()).show(cardsPanel, name);
        for (MenuItem mi : menuItems) {
            mi.setActive(name.equals(mi.card));
            if (name.equals(mi.card)) activeItem = mi;
        }
        for (Component c : cardsPanel.getComponents()) {
            if (c.isVisible() && c instanceof Refreshable) {
                ((Refreshable) c).refresh();
            }
        }
    }

    private void startClock() {
        Timer t = new Timer(1000, e -> clockLabel.setText(
                new SimpleDateFormat("EEE, dd MMM yyyy  HH:mm:ss").format(new Date())));
        t.start();
        clockLabel.setText(new SimpleDateFormat("EEE, dd MMM yyyy  HH:mm:ss").format(new Date()));
    }

    public interface Refreshable {
        void refresh();
    }
}
