package com.bengkel.view;

import com.bengkel.dao.KendaraanDAO;
import com.bengkel.dao.PelangganDAO;
import com.bengkel.model.Kendaraan;
import com.bengkel.model.Pelanggan;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class KendaraanPanel extends JPanel {

    private final KendaraanDAO dao = new KendaraanDAO();
    private final PelangganDAO pelangganDAO = new PelangganDAO();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Pemilik", "No Polisi", "Merk", "Tipe", "Tahun", "Warna"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    private final JComboBox<Pelanggan> cmbPelanggan = new JComboBox<>();
    private final JTextField txtNoPolisi = new JTextField(15);
    private final JTextField txtMerk = new JTextField(15);
    private final JTextField txtTipe = new JTextField(15);
    private final JTextField txtTahun = new JTextField(15);
    private final JTextField txtWarna = new JTextField(15);
    private int selectedId = -1;

    public KendaraanPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buildForm(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton btnRefresh = new JButton("Refresh Daftar Pelanggan");
        btnRefresh.addActionListener(e -> loadPelanggan());
        add(btnRefresh, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                selectedId = (int) model.getValueAt(row, 0);
                txtNoPolisi.setText((String) model.getValueAt(row, 2));
                txtMerk.setText((String) model.getValueAt(row, 3));
                txtTipe.setText((String) model.getValueAt(row, 4));
                txtTahun.setText(String.valueOf(model.getValueAt(row, 5)));
                txtWarna.setText((String) model.getValueAt(row, 6));
                selectComboByName((String) model.getValueAt(row, 1));
            }
        });

        loadPelanggan();
        loadData();
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Data Kendaraan"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 5, 4, 5);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Pemilik"), g);
        g.gridx = 1; form.add(cmbPelanggan, g);
        g.gridx = 0; g.gridy = 1; form.add(new JLabel("No Polisi"), g);
        g.gridx = 1; form.add(txtNoPolisi, g);
        g.gridx = 0; g.gridy = 2; form.add(new JLabel("Merk"), g);
        g.gridx = 1; form.add(txtMerk, g);
        g.gridx = 0; g.gridy = 3; form.add(new JLabel("Tipe"), g);
        g.gridx = 1; form.add(txtTipe, g);
        g.gridx = 0; g.gridy = 4; form.add(new JLabel("Tahun"), g);
        g.gridx = 1; form.add(txtTahun, g);
        g.gridx = 0; g.gridy = 5; form.add(new JLabel("Warna"), g);
        g.gridx = 1; form.add(txtWarna, g);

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
        g.gridx = 0; g.gridy = 6; g.gridwidth = 2; form.add(buttons, g);

        return form;
    }

    private void loadPelanggan() {
        cmbPelanggan.removeAllItems();
        for (Pelanggan p : pelangganDAO.getAll()) {
            cmbPelanggan.addItem(p);
        }
    }

    private void selectComboByName(String nama) {
        for (int i = 0; i < cmbPelanggan.getItemCount(); i++) {
            if (cmbPelanggan.getItemAt(i).getNama().equals(nama)) {
                cmbPelanggan.setSelectedIndex(i);
                return;
            }
        }
    }

    private void loadData() {
        model.setRowCount(0);
        List<Kendaraan> list = dao.getAll();
        for (Kendaraan k : list) {
            model.addRow(new Object[]{k.getId(), k.getNamaPelanggan(), k.getNoPolisi(),
                    k.getMerk(), k.getTipe(), k.getTahun(), k.getWarna()});
        }
    }

    private Kendaraan ambilDariForm() {
        Pelanggan p = (Pelanggan) cmbPelanggan.getSelectedItem();
        Kendaraan k = new Kendaraan();
        k.setId(selectedId);
        k.setIdPelanggan(p.getId());
        k.setNoPolisi(txtNoPolisi.getText().trim());
        k.setMerk(txtMerk.getText().trim());
        k.setTipe(txtTipe.getText().trim());
        k.setWarna(txtWarna.getText().trim());
        try {
            k.setTahun(Integer.parseInt(txtTahun.getText().trim()));
        } catch (NumberFormatException ex) {
            k.setTahun(0);
        }
        return k;
    }

    private boolean validasi() {
        if (cmbPelanggan.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Belum ada pelanggan. Tambahkan pelanggan dulu.");
            return false;
        }
        if (txtNoPolisi.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No Polisi wajib diisi.");
            return false;
        }
        return true;
    }

    private void tambah() {
        if (!validasi()) return;
        if (dao.insert(ambilDariForm())) {
            JOptionPane.showMessageDialog(this, "Kendaraan berhasil ditambahkan.");
            bersih(); loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menambahkan kendaraan.");
        }
    }

    private void ubah() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan diubah dulu.");
            return;
        }
        if (!validasi()) return;
        if (dao.update(ambilDariForm())) {
            JOptionPane.showMessageDialog(this, "Kendaraan berhasil diubah.");
            bersih(); loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal mengubah kendaraan.");
        }
    }

    private void hapus() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan dihapus dulu.");
            return;
        }
        int c = JOptionPane.showConfirmDialog(this, "Hapus kendaraan ini?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) {
            if (dao.delete(selectedId)) {
                JOptionPane.showMessageDialog(this, "Kendaraan berhasil dihapus.");
                bersih(); loadData();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menghapus (mungkin masih dipakai di data servis).");
            }
        }
    }

    private void bersih() {
        selectedId = -1;
        txtNoPolisi.setText("");
        txtMerk.setText("");
        txtTipe.setText("");
        txtTahun.setText("");
        txtWarna.setText("");
        table.clearSelection();
    }
}
