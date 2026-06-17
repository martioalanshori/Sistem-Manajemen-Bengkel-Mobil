package com.bengkel.view;

import com.bengkel.model.User;
import java.awt.*;
import javax.swing.*;

public class MainFrame extends JFrame {

    private final User user;

    public MainFrame(User user) {
        this.user = user;

        setTitle("Aplikasi Manajemen Bengkel Mobil - Login sebagai: "
                + user.getNama() + " (" + user.getRole() + ")");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Pelanggan", new PelangganPanel());
        tab.addTab("Kendaraan", new KendaraanPanel());
        tab.addTab("Sparepart", new SparepartPanel());
        tab.addTab("Servis", new ServisPanel());

        // Manajemen user hanya untuk admin
        if ("admin".equalsIgnoreCase(user.getRole())) {
            tab.addTab("User", new UserPanel());
        }

        add(tab, BorderLayout.CENTER);
        add(buildTopBar(), BorderLayout.NORTH);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> {
            int c = JOptionPane.showConfirmDialog(this, "Yakin ingin logout?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (c == JOptionPane.YES_OPTION) {
                new LoginFrame().setVisible(true);
                dispose();
            }
        });
        bar.add(new JLabel("Halo, " + user.getNama() + "  "));
        bar.add(btnLogout);
        return bar;
    }
}
