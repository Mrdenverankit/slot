package com.slotsync.ui.panels;

import com.slotsync.dao.BookingDAO;
import com.slotsync.dao.ServiceDAO;
import com.slotsync.dao.SlotDAO;
import com.slotsync.model.Booking;
import com.slotsync.model.Slot;
import com.slotsync.ui.DashboardUI;
import com.slotsync.util.SessionManager;
import com.slotsync.util.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.util.List;

public class MyBookingsPanel extends JPanel implements DashboardUI.Refreshable {

    private final BookingDAO bookingDAO = new BookingDAO();
    private final SlotDAO    slotDAO    = new SlotDAO();
    private final ServiceDAO serviceDAO = new ServiceDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Service", "Date", "Time", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public MyBookingsPanel() {
        setLayout(new BorderLayout());
        setBackground(UIUtils.BG);
        add(UIUtils.sectionTitle("My Bookings"), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(UIUtils.CARD_BG);
        table.setRowHeight(28);
        center.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setBackground(UIUtils.CARD_BG);
        JButton cancel = UIUtils.dangerButton("✕  CANCEL BOOKING");
        JButton resched = UIUtils.flatButton("↻  RESCHEDULE", UIUtils.PRIMARY);
        JButton refresh = UIUtils.flatButton("⟳  REFRESH", new Color(96, 125, 139));
        cancel.addActionListener(e -> doCancel());
        resched.addActionListener(e -> doReschedule());
        refresh.addActionListener(e -> refresh());
        actions.add(cancel); actions.add(resched); actions.add(refresh);
        center.add(actions, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);
        refresh();
    }

    @Override
    public void refresh() {
        model.setRowCount(0);
        try {
            List<Booking> list = SessionManager.getUser().isAdmin()
                    ? bookingDAO.findAll()
                    : bookingDAO.findByUser(SessionManager.getUser().getId());
            for (Booking b : list) {
                model.addRow(new Object[]{
                        b.getId(), b.getServiceName(),
                        b.getSlotDate(), b.getSlotTime(), b.getStatus()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private int selectedId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a booking.");
            return -1;
        }
        return (int) model.getValueAt(row, 0);
    }

    private void doCancel() {
        int id = selectedId();
        if (id < 0) return;
        if (JOptionPane.showConfirmDialog(this, "Cancel this booking?",
                "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            if (bookingDAO.cancel(id)) refresh();
            else JOptionPane.showMessageDialog(this, "Could not cancel.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void doReschedule() {
        int id = selectedId();
        if (id < 0) return;
        try {
            Booking b = bookingDAO.findById(id);
            if (b == null) return;
            String dateText = JOptionPane.showInputDialog(this,
                    "New date (yyyy-MM-dd):", java.time.LocalDate.now().toString());
            if (dateText == null) return;
            Date date = Date.valueOf(dateText.trim());
            List<Slot> slots = slotDAO.findByServiceAndDate(b.getServiceId(), date);
            if (slots.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No slots on that date.");
                return;
            }
            Slot[] arr = slots.toArray(new Slot[0]);
            Slot pick = (Slot) JOptionPane.showInputDialog(this, "Pick a new slot:",
                    "Reschedule", JOptionPane.PLAIN_MESSAGE, null, arr, arr[0]);
            if (pick == null) return;
            if (!pick.isAvailable()) {
                JOptionPane.showMessageDialog(this, "That slot is full.");
                return;
            }
            if (bookingDAO.reschedule(id, pick.getId())) refresh();
            else JOptionPane.showMessageDialog(this, "Could not reschedule.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}
