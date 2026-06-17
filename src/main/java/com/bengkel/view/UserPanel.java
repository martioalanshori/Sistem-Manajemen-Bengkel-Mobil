package com.bengkel.view;

import com.bengkel.dao.UserDAO;
import com.bengkel.model.User;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class UserPanel extends JPanel {

    private final UserDAO dao = new UserDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Username", "Nama", "Role"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    private final JTextField txtUsername = new JTextField(15);
    private final JPasswordField txtPassword = new JPasswordField(15);
    private final JTextField txtNama = new JTextField(15);
    private final JComboBox<String> cmbRole = new JComboBox<>(new String[]{"kasir", "admin"});
    private int selectedId = -1;

    public UserPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buildForm(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                selectedId = (int) model.getValueAt(row, 0);
                txtUsername.setText((String) model.getValueAt(row, 1));
                txtNama.setText((String) model.getValueAt(row, 2));
                cmbRole.setSelectedItem(model.getValueAt(row, 3));
                txtPassword.setText("");
            }
        });

        loadData();
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Data User"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Username"), g);
        g.gridx = 1; form.add(txtUsername, g);
        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Password"), g);
        g.gridx = 1; form.add(txtPassword, g);
        g.gridx = 0; g.gridy = 2; form.add(new JLabel("Nama"), g);
        g.gridx = 1; form.add(txtNama, g);
        g.gridx = 0; g.gridy = 3; form.add(new JLabel("Role"), g);
        g.gridx = 1; form.add(cmbRole, g);

        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersih = new JButton("Bersih");
        btnTambah.addActionListener(e -> tambah());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnBersih.addActionListener(e -> bersih());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(btnTambah); buttons.add(btnUbah);
        buttons.add(btnHapus); buttons.add(btnBersih);
        g.gridx = 0; g.gridy = 4; g.gridwidth = 2; form.add(buttons, g);

        return form;
    }

    private void loadData() {
        model.setRowCount(0);
        List<User> list = dao.getAll();
        for (User u : list) {
            model.addRow(new Object[]{u.getId(), u.getUsername(), u.getNama(), u.getRole()});
        }
    }

    private User ambilDariForm() {
        User u = new User();
        u.setId(selectedId);
        u.setUsername(txtUsername.getText().trim());
        u.setPassword(new String(txtPassword.getPassword()));
        u.setNama(txtNama.getText().trim());
        u.setRole((String) cmbRole.getSelectedItem());
        return u;
    }

    private void tambah() {
        if (txtUsername.getText().trim().isEmpty()
                || new String(txtPassword.getPassword()).isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi.");
            return;
        }
        if (dao.insert(ambilDariForm())) {
            JOptionPane.showMessageDialog(this, "User berhasil ditambahkan.");
            bersih(); loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal (username mungkin sudah dipakai).");
        }
    }

    private void ubah() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih user yang akan diubah dulu.");
            return;
        }
        if (new String(txtPassword.getPassword()).isEmpty()) {
            JOptionPane.showMessageDialog(this, "Isi ulang password untuk menyimpan perubahan.");
            return;
        }
        if (dao.update(ambilDariForm())) {
            JOptionPane.showMessageDialog(this, "User berhasil diubah.");
            bersih(); loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal mengubah user.");
        }
    }

    private void hapus() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih user yang akan dihapus dulu.");
            return;
        }
        int c = JOptionPane.showConfirmDialog(this, "Hapus user ini?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) {
            if (dao.delete(selectedId)) {
                JOptionPane.showMessageDialog(this, "User berhasil dihapus.");
                bersih(); loadData();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menghapus user.");
            }
        }
    }

    private void bersih() {
        selectedId = -1;
        txtUsername.setText("");
        txtPassword.setText("");
        txtNama.setText("");
        cmbRole.setSelectedIndex(0);
        table.clearSelection();
    }
}
