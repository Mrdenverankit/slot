package com.slotsync.ui.panels;

import com.slotsync.dao.ServiceDAO;
import com.slotsync.dao.SlotDAO;
import com.slotsync.model.Service;
import com.slotsync.model.Slot;
import com.slotsync.ui.DashboardUI;
import com.slotsync.util.SessionManager;
import com.slotsync.util.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.sql.Time;
import java.util.HashMap;
import java.util.Map;

public class SlotManagementPanel extends JPanel implements DashboardUI.Refreshable {

    private final SlotDAO slotDAO = new SlotDAO();
    private final ServiceDAO serviceDAO = new ServiceDAO();

    private final JComboBox<Service> serviceBox = new JComboBox<>();
    private final JTextField dateF = new JTextField(10);
    private final JTextField startF = new JTextField(6);
    private final JTextField endF = new JTextField(6);
    private final JTextField capF = new JTextField(4);

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Service", "Date", "Start", "End", "Capacity", "Booked"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final Map<Integer, String> serviceNames = new HashMap<>();

    public SlotManagementPanel() {
        setLayout(new BorderLayout());
        setBackground(UIUtils.BG);
        add(UIUtils.sectionTitle("Manage Slots"), BorderLayout.NORTH);

        if (!SessionManager.getUser().isAdmin() && !SessionManager.getUser().isStaff()) {
            JLabel l = new JLabel("Only Admin/Staff can manage slots.");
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

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        form.setBackground(UIUtils.CARD_BG);
        form.setBorder(BorderFactory.createTitledBorder("Create Slot"));
        form.add(new JLabel("Service:"));
        form.add(serviceBox);
        form.add(new JLabel("Date:"));
        form.add(dateF);
        form.add(new JLabel("Start:"));
        form.add(startF);
        form.add(new JLabel("End:"));
        form.add(endF);
        form.add(new JLabel("Capacity:"));
        form.add(capF);

        JButton add = UIUtils.successButton("ADD SLOT");
        add.addActionListener(e -> doAdd());
        form.add(add);

        JButton gen = UIUtils.flatButton("AUTO-GENERATE 10 ADVANCE DAYS", UIUtils.ACCENT);
        gen.addActionListener(e -> doGenerate());
        form.add(gen);

        dateF.setText(java.time.LocalDate.now().toString());
        startF.setText("09:00:00");
        endF.setText("09:30:00");
        capF.setText("1");

        table.setRowHeight(26);
        JPanel tbl = new JPanel(new BorderLayout());
        tbl.setBorder(new EmptyBorder(12, 0, 0, 0));
        tbl.setBackground(UIUtils.BG);
        tbl.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setBackground(UIUtils.BG);
        JButton del = UIUtils.dangerButton("DELETE SELECTED");
        JButton refr = UIUtils.flatButton("REFRESH", new Color(96, 125, 139));
        del.addActionListener(e -> doDelete());
        refr.addActionListener(e -> refresh());
        actions.add(del);
        actions.add(refr);
        tbl.add(actions, BorderLayout.SOUTH);

        main.add(form, BorderLayout.NORTH);
        main.add(tbl, BorderLayout.CENTER);
        return main;
    }

    @Override
    public void refresh() {
        try {
            serviceBox.removeAllItems();
            serviceNames.clear();
            for (Service s : serviceDAO.findAll()) {
                serviceBox.addItem(s);
                serviceNames.put(s.getId(), s.getName());
            }

            model.setRowCount(0);
            for (Slot s : slotDAO.findAll()) {
                model.addRow(new Object[]{
                        s.getId(),
                        serviceNames.getOrDefault(s.getServiceId(), "#" + s.getServiceId()),
                        s.getDate(), s.getStartTime(), s.getEndTime(),
                        s.getCapacity(), s.getBookedCount()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void doAdd() {
        Service svc = (Service) serviceBox.getSelectedItem();
        if (svc == null) {
            JOptionPane.showMessageDialog(this, "Pick a service first.");
            return;
        }
        try {
            Slot s = new Slot();
            s.setServiceId(svc.getId());
            s.setDate(Date.valueOf(dateF.getText().trim()));
            s.setStartTime(Time.valueOf(startF.getText().trim()));
            s.setEndTime(Time.valueOf(endF.getText().trim()));
            s.setCapacity(Integer.parseInt(capF.getText().trim()));
            slotDAO.insert(s);
            refresh();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage());
        }
    }

    private void doGenerate() {
        Service svc = (Service) serviceBox.getSelectedItem();
        if (svc == null) {
            JOptionPane.showMessageDialog(this, "Pick a service first.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this,
                "Auto-generate same-day slots plus 10 advance booking dates\n"
                        + "for service: " + svc.getName() + "?",
                "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }

        Time[][] times = {
                {Time.valueOf("09:00:00"), Time.valueOf("09:30:00")},
                {Time.valueOf("11:00:00"), Time.valueOf("11:30:00")},
                {Time.valueOf("14:00:00"), Time.valueOf("14:30:00")},
                {Time.valueOf("16:00:00"), Time.valueOf("16:30:00")},
                {Time.valueOf("18:00:00"), Time.valueOf("18:30:00")},
                {Time.valueOf("20:00:00"), Time.valueOf("20:30:00")}
        };
        int created = 0;
        try {
            for (int d = 0; d <= 10; d++) {
                Date date = Date.valueOf(java.time.LocalDate.now().plusDays(d));
                int timeIndex = 0;
                for (Time[] tt : times) {
                    Slot s = new Slot();
                    s.setServiceId(svc.getId());
                    s.setDate(date);
                    s.setStartTime(tt[0]);
                    s.setEndTime(tt[1]);
                    s.setCapacity(2 + ((d + timeIndex) % 3));
                    if (slotDAO.insert(s)) {
                        created++;
                    }
                    timeIndex++;
                }
            }
            refresh();
            JOptionPane.showMessageDialog(this, "Created " + created + " new same-day and advance slots.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void doDelete() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a slot.");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Delete slot #" + id + "?",
                "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            slotDAO.delete(id);
            refresh();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}
