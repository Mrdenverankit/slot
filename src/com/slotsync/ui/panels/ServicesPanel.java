package com.slotsync.ui.panels;

import com.slotsync.dao.ServiceDAO;
import com.slotsync.model.Service;
import com.slotsync.ui.DashboardUI;
import com.slotsync.util.SessionManager;
import com.slotsync.util.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;

public class ServicesPanel extends JPanel implements DashboardUI.Refreshable {

    private final ServiceDAO dao = new ServiceDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Category", "Duration (min)", "Price", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextField searchField = new JTextField(20);

    public ServicesPanel() {
        setLayout(new BorderLayout());
        setBackground(UIUtils.BG);
        add(UIUtils.sectionTitle("Services"), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
        refresh();
    }

    private JPanel buildContent() {
        JPanel main = new JPanel(new BorderLayout(0, 12));
        main.setBackground(UIUtils.BG);

        // Top: search bar
        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setBackground(UIUtils.CARD_BG);
        top.setBorder(new EmptyBorder(12, 16, 12, 16));
        JLabel searchLbl = new JLabel("Search:");
        searchLbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        UIUtils.styleField(searchField);
        JButton search = UIUtils.flatButton("FILTER", UIUtils.PRIMARY);
        search.addActionListener(e -> refresh());
        JPanel topL = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        topL.setOpaque(false);
        topL.add(searchLbl); topL.add(searchField); topL.add(search);
        top.add(topL, BorderLayout.WEST);
        main.add(top, BorderLayout.NORTH);

        // Center: table inside a card
        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(UIUtils.CARD_BG);
        tableCard.setBorder(BorderFactory.createLineBorder(new Color(225, 230, 240)));
        table.setRowHeight(30);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.getTableHeader().setBackground(new Color(245, 247, 252));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);
        main.add(tableCard, BorderLayout.CENTER);

        // Bottom: actions
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        actions.setBackground(UIUtils.BG);

        boolean canEdit = SessionManager.getUser().isAdmin() || SessionManager.getUser().isStaff();
        JButton add  = UIUtils.successButton("➕  ADD SERVICE");
        JButton edit = UIUtils.flatButton  ("✎  EDIT",   UIUtils.PRIMARY);
        JButton del  = UIUtils.dangerButton("🗑  DELETE");
        JButton refr = UIUtils.flatButton  ("↻  REFRESH", new Color(96, 125, 139));

        add.addActionListener(e -> openDialog(null));
        edit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a service first."); return; }
            try {
                Service s = dao.findById((int) model.getValueAt(row, 0));
                openDialog(s);
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });
        del.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a service first."); return; }
            int id = (int) model.getValueAt(row, 0);
            if (JOptionPane.showConfirmDialog(this, "Delete service #" + id + "?",
                    "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            try { dao.delete(id); refresh(); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });
        refr.addActionListener(e -> refresh());

        if (!canEdit) {
            JLabel note = new JLabel("View-only — Admin/Staff access required to add, edit, or delete services.");
            note.setForeground(UIUtils.WARNING);
            note.setFont(new Font("SansSerif", Font.ITALIC, 12));
            actions.add(note);
            actions.add(refr);
        } else {
            actions.add(add); actions.add(edit); actions.add(del); actions.add(refr);
        }
        main.add(actions, BorderLayout.SOUTH);
        return main;
    }

    @Override
    public void refresh() {
        model.setRowCount(0);
        String q = searchField.getText().trim().toLowerCase();
        try {
            for (Service s : dao.findAll()) {
                if (!q.isEmpty()
                        && !s.getName().toLowerCase().contains(q)
                        && !s.getCategory().toLowerCase().contains(q)) continue;
                model.addRow(new Object[]{
                        s.getId(), s.getName(), s.getCategory(),
                        s.getDurationMinutes(), s.getPrice(), s.getStatus()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void openDialog(Service existing) {
        JTextField name = new JTextField(existing == null ? "" : existing.getName());
        JTextField cat  = new JTextField(existing == null ? "" : existing.getCategory());
        JTextField dur  = new JTextField(existing == null ? "30" : String.valueOf(existing.getDurationMinutes()));
        JTextField price= new JTextField(existing == null ? "0" : existing.getPrice().toPlainString());
        JComboBox<String> status = new JComboBox<>(new String[]{"ACTIVE", "INACTIVE"});
        if (existing != null) status.setSelectedItem(existing.getStatus());
        UIUtils.styleField(name); UIUtils.styleField(cat);
        UIUtils.styleField(dur);  UIUtils.styleField(price);

        JPanel p = new JPanel(new GridLayout(0, 2, 10, 10));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));
        p.add(new JLabel("Name:"));     p.add(name);
        p.add(new JLabel("Category:")); p.add(cat);
        p.add(new JLabel("Duration:")); p.add(dur);
        p.add(new JLabel("Price:"));    p.add(price);
        p.add(new JLabel("Status:"));   p.add(status);

        int ok = JOptionPane.showConfirmDialog(this, p,
                existing == null ? "Add Service" : "Edit Service",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;

        try {
            Service s = existing == null ? new Service() : existing;
            s.setName(name.getText().trim());
            s.setCategory(cat.getText().trim());
            s.setDurationMinutes(Integer.parseInt(dur.getText().trim()));
            s.setPrice(new BigDecimal(price.getText().trim()));
            s.setStatus((String) status.getSelectedItem());
            if (existing == null) {
                if (dao.insert(s)) JOptionPane.showMessageDialog(this, "Service added successfully!");
            } else {
                if (dao.update(s)) JOptionPane.showMessageDialog(this, "Service updated.");
            }
            refresh();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage());
        }
    }
}
