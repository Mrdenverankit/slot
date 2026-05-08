package com.slotsync.ui.panels;

import com.slotsync.dao.UserDAO;
import com.slotsync.model.User;
import com.slotsync.ui.DashboardUI;
import com.slotsync.util.SessionManager;
import com.slotsync.util.UIUtils;

import javax.swing.*;
import java.awt.*;

public class SettingsPanel extends JPanel implements DashboardUI.Refreshable {

    private final UserDAO dao = new UserDAO();
    private final JTextField nameF = new JTextField(20);
    private final JTextField emailF = new JTextField(20);
    private final JTextField mobileF = new JTextField(20);
    private final JPasswordField oldPw = new JPasswordField(20);
    private final JPasswordField newPw = new JPasswordField(20);
    private final JPasswordField cnfPw = new JPasswordField(20);

    public SettingsPanel() {
        setLayout(new BorderLayout());
        setBackground(UIUtils.BG);
        add(UIUtils.sectionTitle("Settings"), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
        refresh();
    }

    private JPanel buildContent() {
        JPanel forms = new JPanel(new GridLayout(1, 2, 16, 0));
        forms.setBackground(UIUtils.BG);
        forms.add(buildProfileForm());
        forms.add(buildPasswordForm());
        return forms;
    }

    private JPanel buildProfileForm() {
        JPanel profile = new JPanel(new GridBagLayout());
        profile.setBackground(UIUtils.CARD_BG);
        profile.setBorder(BorderFactory.createTitledBorder("Update Profile"));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(6, 8, 6, 8);
        int r = 0;
        addField(profile, g, r++, "Name:", nameF);
        addField(profile, g, r++, "Email:", emailF);
        addField(profile, g, r++, "Mobile:", mobileF);
        JButton saveProfile = UIUtils.flatButton("SAVE PROFILE", UIUtils.PRIMARY);
        saveProfile.addActionListener(e -> doProfile());
        g.gridy = r;
        g.gridx = 1;
        profile.add(saveProfile, g);
        return profile;
    }

    private JPanel buildPasswordForm() {
        JPanel pw = new JPanel(new GridBagLayout());
        pw.setBackground(UIUtils.CARD_BG);
        pw.setBorder(BorderFactory.createTitledBorder("Change Password"));
        GridBagConstraints g2 = new GridBagConstraints();
        g2.gridx = 0;
        g2.anchor = GridBagConstraints.WEST;
        g2.insets = new Insets(6, 8, 6, 8);
        int r2 = 0;
        addField(pw, g2, r2++, "Current:", oldPw);
        addField(pw, g2, r2++, "New:", newPw);
        addField(pw, g2, r2++, "Confirm:", cnfPw);
        JButton savePw = UIUtils.flatButton("UPDATE PASSWORD", UIUtils.PRIMARY);
        savePw.addActionListener(e -> doPassword());
        g2.gridy = r2;
        g2.gridx = 1;
        pw.add(savePw, g2);
        return pw;
    }

    private void addField(JPanel p, GridBagConstraints g, int row, String label, JComponent f) {
        g.gridy = row;
        g.gridx = 0;
        p.add(new JLabel(label), g);
        g.gridy = row;
        g.gridx = 1;
        p.add(f, g);
    }

    @Override
    public void refresh() {
        User u = SessionManager.getUser();
        if (u == null) return;
        nameF.setText(u.getName());
        emailF.setText(u.getEmail());
        mobileF.setText(u.getMobile());
    }

    private void doProfile() {
        try {
            User u = SessionManager.getUser();
            u.setName(nameF.getText().trim());
            u.setEmail(emailF.getText().trim());
            u.setMobile(mobileF.getText().trim());
            if (dao.updateProfile(u)) {
                JOptionPane.showMessageDialog(this, "Profile updated.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void doPassword() {
        String o = new String(oldPw.getPassword());
        String n = new String(newPw.getPassword());
        String c = new String(cnfPw.getPassword());
        User u = SessionManager.getUser();
        if (!o.equals(u.getPassword())) {
            JOptionPane.showMessageDialog(this, "Current password is incorrect.");
            return;
        }
        if (n.length() < 6) {
            JOptionPane.showMessageDialog(this, "New password must be at least 6 characters.");
            return;
        }
        if (!n.equals(c)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.");
            return;
        }
        try {
            if (dao.updatePassword(u.getId(), n)) {
                u.setPassword(n);
                oldPw.setText("");
                newPw.setText("");
                cnfPw.setText("");
                JOptionPane.showMessageDialog(this, "Password updated.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}
