package com.slotsync.ui.panels;

import com.slotsync.dao.UserDAO;
import com.slotsync.model.User;
import com.slotsync.ui.DashboardUI;
import com.slotsync.util.SessionManager;
import com.slotsync.util.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class UsersPanel extends JPanel implements DashboardUI.Refreshable {

    private final UserDAO dao = new UserDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Username", "Email", "Mobile", "Role"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public UsersPanel() {
        setLayout(new BorderLayout());
        setBackground(UIUtils.BG);
        add(UIUtils.sectionTitle("Users"), BorderLayout.NORTH);

        if (!SessionManager.getUser().isAdmin()) {
            JLabel l = new JLabel("Admin access required.");
            l.setBorder(new EmptyBorder(20, 0, 0, 0));
            add(l, BorderLayout.CENTER);
            return;
        }

        add(buildContent(), BorderLayout.CENTER);
        refresh();
    }

    private JPanel buildContent() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(UIUtils.BG);
        table.setRowHeight(26);
        main.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setBackground(UIUtils.BG);
        JButton add = UIUtils.successButton("➕  ADD USER");
        JButton role = UIUtils.flatButton("⚒  CHANGE ROLE", UIUtils.PRIMARY);
        JButton del = UIUtils.dangerButton("🗑  DELETE");
        add.addActionListener(e -> doAdd());
        role.addActionListener(e -> doRole());
        del.addActionListener(e -> doDelete());
        actions.add(add); actions.add(role); actions.add(del);
        main.add(actions, BorderLayout.SOUTH);
        return main;
    }

    @Override
    public void refresh() {
        if (!SessionManager.getUser().isAdmin()) return;
        model.setRowCount(0);
        try {
            for (User u : dao.findAll()) {
                model.addRow(new Object[]{
                        u.getId(), u.getName(), u.getUsername(),
                        u.getEmail(), u.getMobile(), u.getRole()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void doAdd() {
        JTextField name = new JTextField();
        JTextField user = new JTextField();
        JTextField email = new JTextField();
        JTextField mobile = new JTextField();
        JPasswordField pw = new JPasswordField();
        JComboBox<String> role = new JComboBox<>(new String[]{"USER", "STAFF", "ADMIN"});

        JPanel p = new JPanel(new GridLayout(0, 2, 8, 8));
        p.add(new JLabel("Name:")); p.add(name);
        p.add(new JLabel("Username:")); p.add(user);
        p.add(new JLabel("Email:")); p.add(email);
        p.add(new JLabel("Mobile:")); p.add(mobile);
        p.add(new JLabel("Password:")); p.add(pw);
        p.add(new JLabel("Role:")); p.add(role);

        if (JOptionPane.showConfirmDialog(this, p, "Add User",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            User u = new User(0, name.getText().trim(), user.getText().trim(),
                    email.getText().trim(), mobile.getText().trim(),
                    new String(pw.getPassword()), (String) role.getSelectedItem());
            dao.register(u);
            refresh();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void doRole() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a user."); return; }
        int id = (int) model.getValueAt(row, 0);
        String r = (String) JOptionPane.showInputDialog(this, "New role:",
                "Change Role", JOptionPane.PLAIN_MESSAGE, null,
                new String[]{"USER", "STAFF", "ADMIN"}, model.getValueAt(row, 5));
        if (r == null) return;
        try { dao.updateRole(id, r); refresh(); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    private void doDelete() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a user."); return; }
        int id = (int) model.getValueAt(row, 0);
        if (id == SessionManager.getUser().getId()) {
            JOptionPane.showMessageDialog(this, "You cannot delete yourself.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Delete user #" + id + "?",
                "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try { dao.delete(id); refresh(); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }
}
