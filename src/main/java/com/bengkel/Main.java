package com.bengkel;

import com.bengkel.view.LoginFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        // Pakai tampilan native OS supaya lebih rapi
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        // Semua komponen Swing dijalankan di Event Dispatch Thread (best practice)
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
