package com.slotsync.ui;

import com.slotsync.dao.UserDAO;
import com.slotsync.model.User;
import com.slotsync.util.CaptchaPanel;
import com.slotsync.util.SessionManager;
import com.slotsync.util.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginUI extends JFrame {

    private final JTextField     userField = new JTextField(20);
    private final JPasswordField passField = new JPasswordField(20);
    private final CaptchaPanel captchaPanel = new CaptchaPanel();
    private final UserDAO userDAO = new UserDAO();

    public LoginUI() {
        setTitle("SlotSync — Login");
        setSize(960, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UIUtils.BG);

        add(buildBranding(), BorderLayout.WEST);
        add(buildForm(), BorderLayout.CENTER);
    }

    private JPanel buildBranding() {
        JPanel p = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, UIUtils.PRIMARY,
                        getWidth(), getHeight(), UIUtils.PRIMARY_DARK));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        p.setPreferredSize(new Dimension(420, 0));

        JLabel title = new JLabel("SlotSync");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 46));

        JLabel sub = new JLabel("<html><div style='text-align:center;width:280px;'>"
                + "Multi-service appointment booking,<br/>built for hotels, healthcare, salons,<br/>"
                + "consulting, fitness and more.</div></html>");
        sub.setForeground(new Color(220, 230, 255));
        sub.setFont(new Font("SansSerif", Font.PLAIN, 15));
        sub.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel tag = new JLabel("Default admin: admin / admin123");
        tag.setForeground(new Color(200, 215, 255));
        tag.setFont(new Font("SansSerif", Font.ITALIC, 12));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 0; g.insets = new Insets(0, 0, 12, 0);
        p.add(title, g);
        g.gridy = 1;
        p.add(sub, g);
        g.gridy = 2; g.insets = new Insets(40, 0, 0, 0);
        p.add(tag, g);
        return p;
    }

    private JPanel buildForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UIUtils.BG);
        p.setBorder(new EmptyBorder(40, 60, 40, 60));

        JLabel header = new JLabel("Welcome backk");
        header.setFont(new Font("SansSerif", Font.BOLD, 28));
        JLabel subhead = new JLabel("Sign in to continue");
        subhead.setForeground(UIUtils.TEXT_MUTED);

        JLabel uLabel = new JLabel("Username or Email");
        JLabel pLabel = new JLabel("Password");
        UIUtils.styleField(userField);
        UIUtils.styleField(passField);

        JButton login = UIUtils.primaryButton("LOGIN");
        login.setFont(new Font("SansSerif", Font.BOLD, 14));
        login.setPreferredSize(new Dimension(280, 44));
        login.addActionListener(e -> doLogin());

        JButton register = UIUtils.flatButton("CREATE NEW ACCOUNT", UIUtils.SUCCESS);
        register.setPreferredSize(new Dimension(280, 40));
        register.addActionListener(e -> {
            new RegisterUI().setVisible(true);
            dispose();
        });

        JButton forgot = new JButton("Forgot password?");
        forgot.setBorderPainted(false);
        forgot.setContentAreaFilled(false);
        forgot.setFocusPainted(false);
        forgot.setForeground(UIUtils.TEXT_MUTED);
        forgot.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        forgot.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Please contact your administrator to reset your password.\n\n"
                + "Customer Support: +91 1800-123-4567"));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 0, 4, 0);
        g.gridy = 0; p.add(header, g);
        g.gridy = 1; p.add(subhead, g);
        g.gridy = 2; g.insets = new Insets(22, 0, 4, 0); p.add(uLabel, g);
        g.gridy = 3; g.insets = new Insets(0, 0, 12, 0); p.add(userField, g);
        g.gridy = 4; p.add(pLabel, g);
        g.gridy = 5; p.add(passField, g);
        g.gridy = 6; g.insets = new Insets(8, 0, 10, 0); p.add(captchaPanel, g);
        g.gridy = 7; g.insets = new Insets(20, 0, 8, 0); p.add(login, g);
        g.gridy = 8; g.insets = new Insets(8, 0, 4, 0); p.add(register, g);
        g.gridy = 9; g.insets = new Insets(8, 0, 0, 0); p.add(forgot, g);
        return p;
    }

    private void doLogin() {
        String u = userField.getText().trim();
        String pw = new String(passField.getPassword());
        if (u.isEmpty() || pw.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!captchaPanel.isSolved()) {
            JOptionPane.showMessageDialog(this, "Captcha answer is incorrect. Please try the new captcha.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            captchaPanel.refreshChallenge();
            return;
        }
        try {
            User user = userDAO.authenticate(u, pw);
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Invalid credentials.",
                        "Login Failed", JOptionPane.ERROR_MESSAGE);
                return;
            }
            SessionManager.setUser(user);
            new DashboardUI().setVisible(true);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
