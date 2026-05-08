package com.slotsync.util;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.concurrent.ThreadLocalRandom;

public class CaptchaPanel extends JPanel {

    private final JLabel challengeLabel = new JLabel();
    private final JTextField answerField = new JTextField(8);
    private int expectedAnswer;

    public CaptchaPanel() {
        setLayout(new BorderLayout(8, 4));
        setBackground(UIUtils.BG);

        JLabel label = new JLabel("Captcha");
        label.setFont(new Font("SansSerif", Font.PLAIN, 13));
        label.setForeground(UIUtils.TEXT_DARK);
        add(label, BorderLayout.NORTH);

        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);

        challengeLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        challengeLabel.setForeground(UIUtils.PRIMARY_DARK);
        challengeLabel.setOpaque(true);
        challengeLabel.setBackground(new Color(232, 236, 255));
        challengeLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(190, 200, 235)),
                new EmptyBorder(8, 10, 8, 10)));
        row.add(challengeLabel, BorderLayout.WEST);

        UIUtils.styleField(answerField);
        row.add(answerField, BorderLayout.CENTER);

        JButton refresh = UIUtils.flatButton("NEW", new Color(96, 125, 139));
        refresh.setPreferredSize(new Dimension(82, 38));
        refresh.addActionListener(e -> refreshChallenge());
        row.add(refresh, BorderLayout.EAST);

        add(row, BorderLayout.CENTER);
        refreshChallenge();
    }

    public boolean isSolved() {
        try {
            return Integer.parseInt(answerField.getText().trim()) == expectedAnswer;
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    public void refreshChallenge() {
        int a = ThreadLocalRandom.current().nextInt(2, 10);
        int b = ThreadLocalRandom.current().nextInt(2, 10);
        expectedAnswer = a + b;
        challengeLabel.setText("  " + a + " + " + b + " = ?  ");
        answerField.setText("");
    }
}
