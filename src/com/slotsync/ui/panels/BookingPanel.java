package com.slotsync.ui.panels;

import com.slotsync.dao.BookingDAO;
import com.slotsync.dao.ServiceDAO;
import com.slotsync.dao.SlotDAO;
import com.slotsync.model.Booking;
import com.slotsync.model.Service;
import com.slotsync.model.Slot;
import com.slotsync.ui.DashboardUI;
import com.slotsync.util.SessionManager;
import com.slotsync.util.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class BookingPanel extends JPanel implements DashboardUI.Refreshable {

    private final ServiceDAO serviceDAO = new ServiceDAO();
    private final SlotDAO slotDAO = new SlotDAO();
    private final BookingDAO bookingDAO = new BookingDAO();

    private final JComboBox<String> categoryBox = new JComboBox<>();
    private final JComboBox<Service> serviceBox = new JComboBox<>();
    private final JComboBox<Date> advanceDateBox = new JComboBox<>();
    private final JTextArea notesArea = new JTextArea(3, 30);

    private final JPanel todaySlotsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
    private final JPanel advanceSlotsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
    private final JLabel priceLabel = new JLabel(" ");
    private final JLabel availabilityNoteLabel = new JLabel(" ");
    private final JLabel selectedSlotLabel = new JLabel("Not selected");
    private final JLabel dateHintLabel = new JLabel(" ");

    private Slot selectedSlot;

    public BookingPanel() {
        setLayout(new BorderLayout());
        setBackground(UIUtils.BG);
        add(UIUtils.sectionTitle("Book Appointment"), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
        refresh();
    }

    private JPanel buildContent() {
        JPanel main = new JPanel(new BorderLayout(16, 16));
        main.setBackground(UIUtils.BG);
        main.add(buildPickers(), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setBackground(UIUtils.BG);
        center.add(buildSlotsArea(), BorderLayout.CENTER);

        center.add(buildNotes(), BorderLayout.SOUTH);
        main.add(center, BorderLayout.CENTER);

        main.add(buildConfirmBar(), BorderLayout.SOUTH);
        return main;
    }

    private JPanel buildPickers() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UIUtils.CARD_BG);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 240)),
                new EmptyBorder(16, 18, 16, 18)));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(6, 0, 6, 12);
        g.fill = GridBagConstraints.HORIZONTAL;

        UIUtils.styleField(categoryBox);
        UIUtils.styleField(serviceBox);
        UIUtils.styleField(advanceDateBox);

        categoryBox.addActionListener(e -> {
            resetSelectedSlot();
            loadServices();
        });
        serviceBox.addActionListener(e -> {
            resetSelectedSlot();
            loadAvailableDates();
            refreshPriceCard();
        });
        advanceDateBox.addActionListener(e -> {
            resetSelectedSlot();
            loadSlotsForSelectedDate();
            updateDateHint();
        });

        addRow(form, g, 0, "Service Category:", categoryBox);
        addRow(form, g, 1, "Service:", serviceBox);
        addRow(form, g, 2, "Advance Booking Date:", advanceDateBox);

        JPanel dateTools = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        dateTools.setOpaque(false);
        dateHintLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        dateHintLabel.setForeground(UIUtils.TEXT_MUTED);
        dateTools.add(dateHintLabel);

        g.gridy = 3;
        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        form.add(dateTools, g);

        JButton refreshBtn = UIUtils.flatButton("REFRESH DATES", UIUtils.PRIMARY);
        refreshBtn.addActionListener(e -> {
            resetSelectedSlot();
            loadAvailableDates();
            reloadAllSlots();
        });
        g.gridy = 4;
        g.gridx = 1;
        g.fill = GridBagConstraints.NONE;
        form.add(refreshBtn, g);
        return form;
    }

    private JPanel buildSlotsArea() {
        JPanel wrap = new JPanel(new GridLayout(2, 1, 0, 12));
        wrap.setBackground(UIUtils.BG);
        wrap.add(buildSlotSection("Available TODAY (Same-Day Booking)", UIUtils.ACCENT, todaySlotsPanel));
        wrap.add(buildSlotSection("Advance Booking Slots", UIUtils.PRIMARY, advanceSlotsPanel));
        return wrap;
    }

    private JPanel buildSlotSection(String header, Color accent, JPanel slotPanel) {
        JPanel section = new JPanel(new BorderLayout());
        section.setBackground(UIUtils.CARD_BG);
        section.setBorder(BorderFactory.createLineBorder(new Color(225, 230, 240)));

        JLabel head = new JLabel("  " + header);
        head.setFont(new Font("SansSerif", Font.BOLD, 13));
        head.setForeground(Color.WHITE);
        head.setOpaque(true);
        head.setBackground(accent);
        head.setBorder(new EmptyBorder(8, 10, 8, 10));
        section.add(head, BorderLayout.NORTH);

        slotPanel.setBackground(UIUtils.CARD_BG);
        JScrollPane sp = new JScrollPane(slotPanel,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        sp.setBorder(null);
        section.add(sp, BorderLayout.CENTER);
        return section;
    }

    private JPanel buildNotes() {
        JPanel notes = new JPanel(new BorderLayout(0, 6));
        notes.setBackground(UIUtils.CARD_BG);
        notes.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 240)),
                new EmptyBorder(12, 16, 12, 16)));
        JLabel l = new JLabel("Notes / Special Request:");
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        notes.add(l, BorderLayout.NORTH);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesArea.setRows(2);
        notesArea.setBorder(BorderFactory.createLineBorder(new Color(210, 215, 225)));
        notes.add(new JScrollPane(notesArea), BorderLayout.CENTER);
        return notes;
    }

    private JPanel buildConfirmBar() {
        JPanel bar = new JPanel(new BorderLayout(16, 0));
        bar.setBackground(new Color(245, 247, 252));
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(218, 165, 32), 2),
                new EmptyBorder(14, 18, 14, 18)));

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);

        JLabel sel = new JLabel("Selected slot:");
        sel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sel.setForeground(UIUtils.TEXT_MUTED);
        sel.setAlignmentX(Component.LEFT_ALIGNMENT);
        selectedSlotLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        selectedSlotLabel.setForeground(UIUtils.TEXT_DARK);
        selectedSlotLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        priceLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        priceLabel.setForeground(UIUtils.PRIMARY);
        priceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        availabilityNoteLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
        availabilityNoteLabel.setForeground(new Color(184, 134, 11));
        availabilityNoteLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        info.add(sel);
        info.add(selectedSlotLabel);
        info.add(Box.createRigidArea(new Dimension(0, 6)));
        info.add(priceLabel);
        info.add(availabilityNoteLabel);
        bar.add(info, BorderLayout.CENTER);

        JButton confirm = UIUtils.successButton("CONFIRM BOOKING");
        confirm.setFont(new Font("SansSerif", Font.BOLD, 16));
        confirm.setPreferredSize(new Dimension(260, 60));
        confirm.addActionListener(e -> doBooking());
        JPanel btnWrap = new JPanel(new GridBagLayout());
        btnWrap.setOpaque(false);
        btnWrap.add(confirm);
        bar.add(btnWrap, BorderLayout.EAST);
        return bar;
    }

    private void addRow(JPanel form, GridBagConstraints g, int row, String label, JComponent f) {
        g.gridy = row;
        g.gridx = 0;
        g.weightx = 0;
        form.add(new JLabel(label), g);
        g.gridy = row;
        g.gridx = 1;
        g.weightx = 1;
        form.add(f, g);
    }

    @Override
    public void refresh() {
        try {
            categoryBox.removeAllItems();
            for (String cat : serviceDAO.findAllCategories()) {
                categoryBox.addItem(cat);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void loadServices() {
        serviceBox.removeAllItems();
        String cat = (String) categoryBox.getSelectedItem();
        if (cat == null) {
            loadAvailableDates();
            return;
        }
        try {
            for (Service s : serviceDAO.findActiveByCategory(cat)) {
                serviceBox.addItem(s);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
        loadAvailableDates();
        refreshPriceCard();
    }

    private void loadAvailableDates() {
        advanceDateBox.removeAllItems();
        Service svc = (Service) serviceBox.getSelectedItem();
        if (svc == null) {
            updateDateHint();
            reloadAllSlots();
            return;
        }
        try {
            slotDAO.ensureBookingWindowForService(svc.getId());
            List<Date> dates = slotDAO.findAvailableDatesForService(svc.getId());
            Date today = Date.valueOf(LocalDate.now());
            int added = 0;
            for (Date d : dates) {
                if (d.compareTo(today) > 0) {
                    advanceDateBox.addItem(d);
                    added++;
                    if (added == 10) {
                        break;
                    }
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
        updateDateHint();
        reloadAllSlots();
    }

    private void updateDateHint() {
        Date today = Date.valueOf(LocalDate.now());
        int advanceCount = advanceDateBox.getItemCount();
        Date selectedAdvance = (Date) advanceDateBox.getSelectedItem();
        String selectedText = selectedAdvance == null ? "none selected" : selectedAdvance.toString();
        dateHintLabel.setText("Today available: " + today
                + " | Advance dates: " + advanceCount
                + " | Selected advance: " + selectedText);
    }

    private void reloadAllSlots() {
        loadTodaySlots();
        loadSlotsForSelectedDate();
    }

    private void loadTodaySlots() {
        todaySlotsPanel.removeAll();
        Service svc = (Service) serviceBox.getSelectedItem();
        if (svc == null) {
            todaySlotsPanel.add(new JLabel("Select a service to see today's same-day slots."));
        } else {
            try {
                Date today = Date.valueOf(LocalDate.now());
                List<Slot> slots = slotDAO.findByServiceAndDate(svc.getId(), today);
                Time now = Time.valueOf(LocalTime.now());
                int shown = 0;
                for (Slot s : slots) {
                    boolean past = s.getStartTime().before(now);
                    todaySlotsPanel.add(buildSlotButton(s, past, true));
                    shown++;
                }
                if (shown == 0) {
                    todaySlotsPanel.add(new JLabel("No same-day slots for this service today."));
                }
            } catch (Exception ex) {
                todaySlotsPanel.add(new JLabel("Error: " + ex.getMessage()));
            }
        }
        todaySlotsPanel.revalidate();
        todaySlotsPanel.repaint();
    }

    private void loadSlotsForSelectedDate() {
        advanceSlotsPanel.removeAll();
        Service svc = (Service) serviceBox.getSelectedItem();
        Date date = (Date) advanceDateBox.getSelectedItem();
        if (svc == null || date == null) {
            advanceSlotsPanel.add(new JLabel("Pick an advance date above to see available slots."));
        } else {
            try {
                List<Slot> slots = slotDAO.findByServiceAndDate(svc.getId(), date);
                if (slots.isEmpty()) {
                    advanceSlotsPanel.add(new JLabel("No advance slots on " + date + "."));
                }
                for (Slot s : slots) {
                    advanceSlotsPanel.add(buildSlotButton(s, false, false));
                }
            } catch (Exception ex) {
                advanceSlotsPanel.add(new JLabel("Error: " + ex.getMessage()));
            }
        }
        advanceSlotsPanel.revalidate();
        advanceSlotsPanel.repaint();
    }

    private JButton buildSlotButton(Slot s, boolean past, boolean isToday) {
        int remaining = s.getCapacity() - s.getBookedCount();
        String label = "<html><center><b>" + s.getStartTime().toString().substring(0, 5)
                + " - " + s.getEndTime().toString().substring(0, 5) + "</b><br/>"
                + "<small>" + s.getDate() + "</small><br/>"
                + "<small>" + (past ? "PAST" : remaining <= 0 ? "FULL" : remaining + " left")
                + "</small></center></html>";
        JButton b = new JButton(label);
        b.setPreferredSize(new Dimension(132, 76));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setFont(new Font("SansSerif", Font.PLAIN, 12));

        if (past) {
            b.setBackground(new Color(160, 165, 175));
            b.setEnabled(false);
        } else if (remaining <= 0) {
            b.setBackground(UIUtils.DANGER);
            b.setEnabled(false);
        } else {
            b.setBackground(isToday ? UIUtils.ACCENT : UIUtils.SUCCESS);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.addActionListener(e -> {
                selectedSlot = s;
                clearSlotHighlight();
                b.setBackground(UIUtils.PRIMARY);
                selectedSlotLabel.setText(s.getDate() + "  " + s.getStartTime().toString().substring(0, 5));
                refreshPriceCard();
            });
        }
        return b;
    }

    private void clearSlotHighlight() {
        for (Component c : todaySlotsPanel.getComponents()) {
            if (c instanceof JButton && c.isEnabled()) {
                c.setBackground(UIUtils.ACCENT);
            }
        }
        for (Component c : advanceSlotsPanel.getComponents()) {
            if (c instanceof JButton && c.isEnabled()) {
                c.setBackground(UIUtils.SUCCESS);
            }
        }
    }

    private void refreshPriceCard() {
        Service svc = (Service) serviceBox.getSelectedItem();
        if (svc == null) {
            priceLabel.setText(" ");
            availabilityNoteLabel.setText(" ");
            return;
        }
        priceLabel.setText("Rs. " + svc.getPrice());
        availabilityNoteLabel.setText("Same-day and 10 advance dates available");
    }

    private void resetSelectedSlot() {
        selectedSlot = null;
        selectedSlotLabel.setText("Not selected");
    }

    private void doBooking() {
        Service svc = (Service) serviceBox.getSelectedItem();
        if (svc == null) {
            JOptionPane.showMessageDialog(this, "Please select a service.");
            return;
        }
        if (selectedSlot == null) {
            JOptionPane.showMessageDialog(this, "Please click on an available time slot above.");
            return;
        }
        Booking b = new Booking();
        b.setUserId(SessionManager.getUser().getId());
        b.setServiceId(svc.getId());
        b.setSlotId(selectedSlot.getId());
        b.setNotes(buildBookingNotes());
        b.setStatus("CONFIRMED");
        try {
            if (bookingDAO.create(b)) {
                JOptionPane.showMessageDialog(this,
                        "Booking confirmed for " + svc.getName() + "!\n"
                                + "Date: " + selectedSlot.getDate() + "  Time: "
                                + selectedSlot.getStartTime()
                                + "\n\nA confirmation has been sent to: "
                                + SessionManager.getUser().getEmail()
                                + "\nNeed help? Customer Support: +91 1800-123-4567");
                notesArea.setText("");
                resetSelectedSlot();
                loadAvailableDates();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Slot is no longer available. Please pick another.",
                        "Double-Booking Prevented", JOptionPane.WARNING_MESSAGE);
                loadAvailableDates();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private String buildBookingNotes() {
        String notes = notesArea.getText().trim();
        return notes.length() > 500 ? notes.substring(0, 500) : notes;
    }
}
