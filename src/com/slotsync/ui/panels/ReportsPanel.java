package com.slotsync.ui.panels;

import com.slotsync.dao.BookingDAO;
import com.slotsync.ui.DashboardUI;
import com.slotsync.util.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.util.Map;

public class ReportsPanel extends JPanel implements DashboardUI.Refreshable {

    private final BookingDAO bookingDAO = new BookingDAO();
    private final DefaultTableModel popular = new DefaultTableModel(new String[]{"Service", "Bookings"}, 0);
    private final DefaultTableModel daily   = new DefaultTableModel(new String[]{"Date", "Bookings"}, 0);
    private final JLabel revenueLabel = new JLabel();
    private final JTable popTable = new JTable(popular);
    private final JTable dayTable = new JTable(daily);

    public ReportsPanel() {
        setLayout(new BorderLayout());
        setBackground(UIUtils.BG);
        add(UIUtils.sectionTitle("Reports & Analytics"), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
        refresh();
    }

    private JPanel buildContent() {
        JPanel main = new JPanel(new BorderLayout(12, 12));
        main.setBackground(UIUtils.BG);

        revenueLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        revenueLabel.setBorder(new EmptyBorder(0, 0, 12, 0));
        main.add(revenueLabel, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, 2, 12, 0));
        grid.setBackground(UIUtils.BG);

        JPanel popPanel = new JPanel(new BorderLayout());
        popPanel.setBorder(BorderFactory.createTitledBorder("Most Popular Services"));
        popPanel.add(new JScrollPane(popTable), BorderLayout.CENTER);

        JPanel dayPanel = new JPanel(new BorderLayout());
        dayPanel.setBorder(BorderFactory.createTitledBorder("Bookings (Last 14 days)"));
        dayPanel.add(new JScrollPane(dayTable), BorderLayout.CENTER);

        grid.add(popPanel);
        grid.add(dayPanel);
        main.add(grid, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setBackground(UIUtils.BG);
        JButton refresh = UIUtils.flatButton("⟳  REFRESH", UIUtils.PRIMARY);
        JButton export = UIUtils.successButton("⬇  EXPORT CSV");
        refresh.addActionListener(e -> refresh());
        export.addActionListener(e -> exportCSV());
        actions.add(refresh); actions.add(export);
        main.add(actions, BorderLayout.SOUTH);
        return main;
    }

    @Override
    public void refresh() {
        try {
            popular.setRowCount(0);
            for (Map.Entry<String, Integer> e : bookingDAO.popularServices(10).entrySet()) {
                popular.addRow(new Object[]{e.getKey(), e.getValue()});
            }
            daily.setRowCount(0);
            for (Map.Entry<String, Integer> e : bookingDAO.bookingsByDay(14).entrySet()) {
                daily.addRow(new Object[]{e.getKey(), e.getValue()});
            }
            BigDecimal rev = bookingDAO.totalRevenue();
            revenueLabel.setText("Total Revenue: Rs. " + rev.toPlainString());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void exportCSV() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File("slotsync_report.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (PrintWriter pw = new PrintWriter(new FileWriter(fc.getSelectedFile()))) {
            pw.println("Most Popular Services");
            pw.println("Service,Bookings");
            for (int i = 0; i < popular.getRowCount(); i++) {
                pw.println(popular.getValueAt(i, 0) + "," + popular.getValueAt(i, 1));
            }
            pw.println();
            pw.println("Bookings by Day");
            pw.println("Date,Bookings");
            for (int i = 0; i < daily.getRowCount(); i++) {
                pw.println(daily.getValueAt(i, 0) + "," + daily.getValueAt(i, 1));
            }
            JOptionPane.showMessageDialog(this, "Saved to " + fc.getSelectedFile().getAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}
