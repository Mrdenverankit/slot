package com.slotsync.ui.panels;

import com.slotsync.dao.SupportQueryDAO;
import com.slotsync.model.SupportQuery;
import com.slotsync.ui.DashboardUI;
import com.slotsync.util.SessionManager;
import com.slotsync.util.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.Desktop;
import java.net.URI;

/** Help & Support: customers can submit queries; admin can reply. */
public class SupportPanel extends JPanel implements DashboardUI.Refreshable {

    private static final String SUPPORT_EMAIL = "support@slotsync.local";
    private static final String SUPPORT_PHONE = "+91 1800-123-4567";

    private final SupportQueryDAO dao = new SupportQueryDAO();

    private final JTextField subjectField = new JTextField();
    private final JTextArea  messageArea  = new JTextArea(5, 30);

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "From", "Subject", "Status", "Submitted"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public SupportPanel() {
        setLayout(new BorderLayout());
        setBackground(UIUtils.BG);
        add(UIUtils.sectionTitle("Help & Support"), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
        refresh();
    }

    private JPanel buildContent() {
        JPanel main = new JPanel(new BorderLayout(0, 14));
        main.setBackground(UIUtils.BG);
        main.add(buildContactStrip(), BorderLayout.NORTH);
        main.add(buildSplit(), BorderLayout.CENTER);
        return main;
    }

    private JPanel buildContactStrip() {
        JPanel strip = new JPanel(new GridLayout(1, 3, 12, 0));
        strip.setOpaque(false);
        strip.add(infoCard("☎  Phone Support", SUPPORT_PHONE,
                "Mon–Sat, 9am to 9pm IST", UIUtils.PRIMARY));
        strip.add(infoCard("✉  Email Us", SUPPORT_EMAIL,
                "Replies within 24 hours", UIUtils.SUCCESS));
        strip.add(infoCard("💬  Live Chat", "Coming Soon",
                "Queue support for all users", UIUtils.INFO));
        return strip;
    }

    private JPanel infoCard(String title, String value, String sub, Color accent) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UIUtils.CARD_BG);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 240)),
                new EmptyBorder(0, 0, 0, 0)));
        JPanel bar = new JPanel(); bar.setBackground(accent);
        bar.setPreferredSize(new Dimension(5, 0));
        p.add(bar, BorderLayout.WEST);

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(UIUtils.CARD_BG);
        inner.setBorder(new EmptyBorder(12, 14, 12, 14));
        JLabel t = new JLabel(title);
        t.setFont(new Font("SansSerif", Font.PLAIN, 12));
        t.setForeground(UIUtils.TEXT_MUTED);
        JLabel v = new JLabel(value);
        v.setFont(new Font("SansSerif", Font.BOLD, 16));
        v.setForeground(UIUtils.TEXT_DARK);
        JLabel s = new JLabel(sub);
        s.setFont(new Font("SansSerif", Font.PLAIN, 11));
        s.setForeground(UIUtils.TEXT_MUTED);
        inner.add(t); inner.add(v); inner.add(s);
        p.add(inner, BorderLayout.CENTER);
        return p;
    }

    private JSplitPane buildSplit() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                buildForm(), buildList());
        split.setResizeWeight(0.45);
        split.setBorder(null);
        split.setOpaque(false);
        return split;
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new BorderLayout(0, 8));
        form.setBackground(UIUtils.CARD_BG);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 240)),
                new EmptyBorder(16, 18, 16, 18)));

        JLabel head = new JLabel("Send us a message");
        head.setFont(new Font("SansSerif", Font.BOLD, 16));
        form.add(head, BorderLayout.NORTH);

        JPanel mid = new JPanel();
        mid.setLayout(new BoxLayout(mid, BoxLayout.Y_AXIS));
        mid.setBackground(UIUtils.CARD_BG);

        UIUtils.styleField(subjectField);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        messageArea.setBorder(BorderFactory.createLineBorder(new Color(210, 215, 225)));

        JLabel l1 = new JLabel("Subject");
        l1.setBorder(new EmptyBorder(8, 0, 4, 0));
        JLabel l2 = new JLabel("Message");
        l2.setBorder(new EmptyBorder(10, 0, 4, 0));

        mid.add(l1);
        mid.add(subjectField);
        mid.add(l2);
        mid.add(new JScrollPane(messageArea));
        form.add(mid, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btns.setBackground(UIUtils.CARD_BG);
        JButton send = UIUtils.successButton("✉  SUBMIT QUERY");
        send.addActionListener(e -> doSubmit());
        JButton mail = UIUtils.flatButton("📧  OPEN EMAIL CLIENT", UIUtils.PRIMARY);
        mail.addActionListener(e -> doMailto());
        btns.add(send); btns.add(mail);
        form.add(btns, BorderLayout.SOUTH);
        return form;
    }

    private JPanel buildList() {
        JPanel wrap = new JPanel(new BorderLayout(0, 6));
        wrap.setBackground(UIUtils.CARD_BG);
        wrap.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 240)),
                new EmptyBorder(12, 12, 12, 12)));

        boolean admin = SessionManager.getUser().isAdmin();
        JLabel head = new JLabel(admin ? "All customer queries (Admin view)" : "My past queries");
        head.setFont(new Font("SansSerif", Font.BOLD, 14));
        wrap.add(head, BorderLayout.NORTH);

        table.setRowHeight(26);
        wrap.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setBackground(UIUtils.CARD_BG);
        JButton view = UIUtils.flatButton("👁  VIEW", UIUtils.PRIMARY);
        view.addActionListener(e -> doView());
        actions.add(view);
        if (admin) {
            JButton reply = UIUtils.successButton("✎  REPLY");
            reply.addActionListener(e -> doReply());
            JButton del   = UIUtils.dangerButton("🗑  DELETE");
            del.addActionListener(e -> doDelete());
            actions.add(reply);
            actions.add(del);
        }
        JButton refr = UIUtils.flatButton("⟳  REFRESH", new Color(96, 125, 139));
        refr.addActionListener(e -> refresh());
        actions.add(refr);
        wrap.add(actions, BorderLayout.SOUTH);
        return wrap;
    }

    @Override
    public void refresh() {
        model.setRowCount(0);
        try {
            java.util.List<SupportQuery> list = SessionManager.getUser().isAdmin()
                    ? dao.findAll()
                    : dao.findByUser(SessionManager.getUser().getId());
            for (SupportQuery q : list) {
                model.addRow(new Object[]{
                        q.getId(),
                        q.getUserName() == null ? "—" : q.getUserName(),
                        q.getSubject(),
                        q.getStatus(),
                        q.getCreatedAt() == null ? "" : q.getCreatedAt().toString().substring(0, 16)
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void doSubmit() {
        String subject = subjectField.getText().trim();
        String msg = messageArea.getText().trim();
        if (subject.isEmpty() || msg.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in subject and message.");
            return;
        }
        SupportQuery q = new SupportQuery();
        q.setUserId(SessionManager.getUser().getId());
        q.setSubject(subject);
        q.setMessage(msg);
        try {
            if (dao.create(q)) {
                JOptionPane.showMessageDialog(this,
                        "Thank you! Your query has been submitted.\n\n"
                        + "Reference will be sent to: " + SessionManager.getUser().getEmail()
                        + "\n\nWe usually reply within 24 hours.\n"
                        + "Urgent issues: " + SUPPORT_PHONE);
                subjectField.setText("");
                messageArea.setText("");
                refresh();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void doMailto() {
        String subject = subjectField.getText().trim();
        String body = messageArea.getText().trim();
        try {
            String uri = "mailto:" + SUPPORT_EMAIL
                    + "?subject=" + java.net.URLEncoder.encode(subject, "UTF-8")
                    + "&body=" + java.net.URLEncoder.encode(body, "UTF-8");
            if (Desktop.isDesktopSupported()
                    && Desktop.getDesktop().isSupported(Desktop.Action.MAIL)) {
                Desktop.getDesktop().mail(new URI(uri));
            } else {
                JOptionPane.showMessageDialog(this,
                        "Email client unavailable on this system.\n"
                        + "Please email us directly at " + SUPPORT_EMAIL);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not open email client.\nPlease email " + SUPPORT_EMAIL);
        }
    }

    private SupportQuery selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pick a query first.");
            return null;
        }
        int id = (int) model.getValueAt(row, 0);
        try {
            for (SupportQuery q : SessionManager.getUser().isAdmin()
                    ? dao.findAll()
                    : dao.findByUser(SessionManager.getUser().getId())) {
                if (q.getId() == id) return q;
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
        return null;
    }

    private void doView() {
        SupportQuery q = selected(); if (q == null) return;
        StringBuilder sb = new StringBuilder();
        sb.append("From: ").append(q.getUserName())
          .append(" <").append(q.getUserEmail() == null ? "" : q.getUserEmail()).append(">\n");
        sb.append("Subject: ").append(q.getSubject()).append("\n");
        sb.append("Submitted: ").append(q.getCreatedAt()).append("\n");
        sb.append("Status: ").append(q.getStatus()).append("\n\n");
        sb.append("Message:\n").append(q.getMessage()).append("\n\n");
        if (q.getReply() != null && !q.getReply().isEmpty()) {
            sb.append("--- SUPPORT REPLY (").append(q.getRepliedAt()).append(") ---\n");
            sb.append(q.getReply());
        } else {
            sb.append("(No reply yet)");
        }
        JTextArea ta = new JTextArea(sb.toString(), 18, 60);
        ta.setEditable(false);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        JOptionPane.showMessageDialog(this, new JScrollPane(ta), "Query #" + q.getId(),
                JOptionPane.PLAIN_MESSAGE);
    }

    private void doReply() {
        SupportQuery q = selected(); if (q == null) return;
        JTextArea reply = new JTextArea(q.getReply() == null ? "" : q.getReply(), 6, 50);
        reply.setLineWrap(true); reply.setWrapStyleWord(true);
        int ok = JOptionPane.showConfirmDialog(this, new JScrollPane(reply),
                "Reply to #" + q.getId(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;
        try {
            if (dao.reply(q.getId(), reply.getText().trim())) {
                JOptionPane.showMessageDialog(this,
                        "Reply sent.\nA notification email would be sent to "
                        + q.getUserEmail());
                refresh();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void doDelete() {
        SupportQuery q = selected(); if (q == null) return;
        if (JOptionPane.showConfirmDialog(this, "Delete query #" + q.getId() + "?",
                "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try { dao.delete(q.getId()); refresh(); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }
}
