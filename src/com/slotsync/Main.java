package com.slotsync;

import com.slotsync.ui.LoginUI;

import javax.swing.*;

/** Application entry point. */
public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new LoginUI().setVisible(true));
    }
}
