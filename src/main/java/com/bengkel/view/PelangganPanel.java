package com.bengkel.view;

import com.bengkel.dao.PelangganDAO;
import com.bengkel.model.Pelanggan;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class PelangganPanel extends JPanel {

    private final PelangganDAO dao = new PelangganDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Nama", "Alamat", "Telepon"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    private final JTextField txtNama = new JTextField(20);
    private final JTextField txtAlamat = new JTextField(20);
    private final JTextField txtTelepon = new JTextField(20);
    private int selectedId = -1;

    public PelangganPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buildForm(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                selectedId = (int) model.getValueAt(row, 0);
                txtNama.setText((String) model.getValueAt(row, 1));
                txtAlamat.setText((String) model.getValueAt(row, 2));
                txtTelepon.setText((String) model.getValueAt(row, 3));
            }
        });

        loadData();
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Data Pelanggan"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Nama"), g);
        g.gridx = 1; form.add(txtNama, g);
        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Alamat"), g);
        g.gridx = 1; form.add(txtAlamat, g);
        g.gridx = 0; g.gridy = 2; form.add(new JLabel("Telepon"), g);
        g.gridx = 1; form.add(txtTelepon, g);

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
        g.gridx = 0; g.gridy = 3; g.gridwidth = 2; form.add(buttons, g);

        return form;
    }

    private void loadData() {
        model.setRowCount(0);
        List<Pelanggan> list = dao.getAll();
        for (Pelanggan p : list) {
            model.addRow(new Object[]{p.getId(), p.getNama(), p.getAlamat(), p.getTelepon()});
        }
    }

    private boolean validasi() {
        if (txtNama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama wajib diisi.");
            return false;
        }
        return true;
    }

    private Pelanggan ambilDariForm() {
        Pelanggan p = new Pelanggan();
        p.setId(selectedId);
        p.setNama(txtNama.getText().trim());
        p.setAlamat(txtAlamat.getText().trim());
        p.setTelepon(txtTelepon.getText().trim());
        return p;
    }

    private void tambah() {
        if (!validasi()) return;
        if (dao.insert(ambilDariForm())) {
            JOptionPane.showMessageDialog(this, "Data berhasil ditambahkan.");
            bersih();
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menambahkan data.");
        }
    }

    private void ubah() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan diubah dulu.");
            return;
        }
        if (!validasi()) return;
        if (dao.update(ambilDariForm())) {
            JOptionPane.showMessageDialog(this, "Data berhasil diubah.");
            bersih();
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal mengubah data.");
        }
    }

    private void hapus() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan dihapus dulu.");
            return;
        }
        int c = JOptionPane.showConfirmDialog(this,
                "Hapus pelanggan ini? Kendaraan miliknya juga akan terhapus.",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) {
            if (dao.delete(selectedId)) {
                JOptionPane.showMessageDialog(this, "Data berhasil dihapus.");
                bersih();
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menghapus data.");
            }
        }
    }

    private void bersih() {
        selectedId = -1;
        txtNama.setText("");
        txtAlamat.setText("");
        txtTelepon.setText("");
        table.clearSelection();
    }
}
