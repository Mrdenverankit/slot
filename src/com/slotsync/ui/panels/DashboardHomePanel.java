package com.slotsync.ui.panels;

import com.slotsync.dao.BookingDAO;
import com.slotsync.dao.ServiceDAO;
import com.slotsync.dao.SlotDAO;
import com.slotsync.ui.DashboardUI;
import com.slotsync.util.UIUtils;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;

public class DashboardHomePanel extends JPanel implements DashboardUI.Refreshable {

    private final BookingDAO bookingDAO = new BookingDAO();
    private final ServiceDAO serviceDAO = new ServiceDAO();
    private final SlotDAO slotDAO = new SlotDAO();
    private final JPanel cardsContainer = new JPanel(new GridLayout(2, 3, 16, 16));

    public DashboardHomePanel() {
        setLayout(new BorderLayout());
        setBackground(UIUtils.BG);
        cardsContainer.setBackground(UIUtils.BG);

        JPanel topWrap = new JPanel(new BorderLayout());
        topWrap.setBackground(UIUtils.BG);
        JLabel title = UIUtils.sectionTitle("Dashboard");
        JLabel subtitle = new JLabel("Live overview of your booking system");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(UIUtils.TEXT_MUTED);
        subtitle.setBorder(new javax.swing.border.EmptyBorder(0, 0, 18, 0));
        topWrap.add(title, BorderLayout.NORTH);
        topWrap.add(subtitle, BorderLayout.CENTER);

        add(topWrap, BorderLayout.NORTH);

        JPanel cardsWrap = new JPanel(new BorderLayout());
        cardsWrap.setBackground(UIUtils.BG);
        cardsWrap.add(cardsContainer, BorderLayout.NORTH);
        add(cardsWrap, BorderLayout.CENTER);
        refresh();
    }

    @Override
    public void refresh() {
        cardsContainer.removeAll();
        try {
            int total = bookingDAO.countAll();
            int today = bookingDAO.countToday();
            int slots = slotDAO.countActiveSlots();
            int services = serviceDAO.countActive();
            int pending = bookingDAO.countPending();
            BigDecimal revenue = bookingDAO.totalRevenue();

            cardsContainer.add(UIUtils.card("Total Appointments", String.valueOf(total),    UIUtils.PRIMARY));
            cardsContainer.add(UIUtils.card("Today's Bookings",   String.valueOf(today),    UIUtils.SUCCESS));
            cardsContainer.add(UIUtils.card("Active Slots",       String.valueOf(slots),    UIUtils.ACCENT));
            cardsContainer.add(UIUtils.card("Available Services", String.valueOf(services), new Color(0, 150, 136)));
            cardsContainer.add(UIUtils.card("Pending Requests",   String.valueOf(pending),  UIUtils.WARNING));
            cardsContainer.add(UIUtils.card("Revenue",            "Rs. " + revenue.toPlainString(), new Color(156, 39, 176)));
        } catch (Exception e) {
            cardsContainer.add(new JLabel("Error: " + e.getMessage()));
        }
        cardsContainer.revalidate();
        cardsContainer.repaint();
    }
}
