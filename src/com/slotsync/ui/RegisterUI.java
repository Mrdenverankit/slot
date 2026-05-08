package com.slotsync.ui;

import com.slotsync.dao.UserDAO;
import com.slotsync.model.User;
import com.slotsync.util.CaptchaPanel;
import com.slotsync.util.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.regex.Pattern;

public class RegisterUI extends JFrame {

    private final JTextField nameField    = new JTextField(20);
    private final JTextField userField    = new JTextField(20);
    private final JTextField emailField   = new JTextField(20);
    private final JTextField mobileField  = new JTextField(20);
    private final JPasswordField passField    = new JPasswordField(20);
    private final JPasswordField confirmField = new JPasswordField(20);
    private final JComboBox<String> roleBox = new JComboBox<>(new String[]{"USER", "STAFF", "ADMIN"});
    private final CaptchaPanel captchaPanel = new CaptchaPanel();
    private final UserDAO userDAO = new UserDAO();

    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    public RegisterUI() {
        setTitle("SlotSync — Register");
        setSize(560, 820);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UIUtils.BG);
        add(buildHeader(), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new GridBagLayout()) {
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
        header.setPreferredSize(new Dimension(0, 110));
        JLabel title = new JLabel("Create Your Account");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        header.add(title);
        return header;
    }

    private JPanel buildForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UIUtils.BG);
        p.setBorder(new EmptyBorder(24, 60, 30, 60));

        UIUtils.styleField(nameField);
        UIUtils.styleField(userField);
        UIUtils.styleField(emailField);
        UIUtils.styleField(mobileField);
        UIUtils.styleField(passField);
        UIUtils.styleField(confirmField);

        JButton submit = UIUtils.primaryButton("REGISTER");
        submit.setPreferredSize(new Dimension(0, 42));
        submit.addActionListener(e -> doRegister());

        JButton back = UIUtils.flatButton("BACK TO LOGIN", new Color(96, 125, 139));
        back.setPreferredSize(new Dimension(0, 38));
        back.addActionListener(e -> {
            new LoginUI().setVisible(true);
            dispose();
        });

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 0, 4, 0);
        int row = 0;
        addField(p, g, row++, "Full Name",        nameField);
        addField(p, g, row++, "Username",         userField);
        addField(p, g, row++, "Email",            emailField);
        addField(p, g, row++, "Mobile Number",    mobileField);
        addField(p, g, row++, "Password",         passField);
        addField(p, g, row++, "Confirm Password", confirmField);
        addField(p, g, row++, "Role",             roleBox);
        g.gridy = row++;
        g.insets = new Insets(6, 0, 6, 0);
        p.add(captchaPanel, g);

        g.gridy = row++; g.insets = new Insets(18, 0, 6, 0);
        p.add(submit, g);
        g.gridy = row;   g.insets = new Insets(8, 0, 0, 0);
        p.add(back, g);
        return p;
    }

    private void addField(JPanel p, GridBagConstraints g, int row, String label, JComponent field) {
        JPanel row1 = new JPanel(new BorderLayout(0, 4));
        row1.setBackground(UIUtils.BG);
        JLabel l = new JLabel(label);
        l.setFont(new Font("SansSerif", Font.PLAIN, 13));
        l.setForeground(UIUtils.TEXT_DARK);
        row1.add(l, BorderLayout.NORTH);
        row1.add(field, BorderLayout.CENTER);
        g.gridy = row; g.insets = new Insets(6, 0, 6, 0);
        p.add(row1, g);
    }

    private void doRegister() {
        String name = nameField.getText().trim();
        String username = userField.getText().trim();
        String email = emailField.getText().trim();
        String mobile = mobileField.getText().trim();
        String pw = new String(passField.getPassword());
        String pw2 = new String(confirmField.getPassword());
        String role = (String) roleBox.getSelectedItem();

        if (name.isEmpty() || username.isEmpty() || email.isEmpty()
                || mobile.isEmpty() || pw.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!EMAIL.matcher(email).matches()) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!mobile.matches("\\d{7,15}")) {
            JOptionPane.showMessageDialog(this, "Mobile number must be 7-15 digits.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (pw.length() < 4) {
            JOptionPane.showMessageDialog(this, "Password must be at least 4 characters.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!pw.equals(pw2)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!captchaPanel.isSolved()) {
            JOptionPane.showMessageDialog(this, "Captcha answer is incorrect. Please try the new captcha.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            captchaPanel.refreshChallenge();
            return;
        }

        User u = new User(0, name, username, email, mobile, pw, role);
        try {
            if (userDAO.register(u)) {
                JOptionPane.showMessageDialog(this, "Account created. Please log in.");
                new LoginUI().setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Registration failed.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
