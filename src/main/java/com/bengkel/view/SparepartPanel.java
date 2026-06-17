package com.bengkel.view;

import com.bengkel.dao.SparepartDAO;
import com.bengkel.model.Sparepart;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class SparepartPanel extends JPanel {

    private final SparepartDAO dao = new SparepartDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Nama", "Harga", "Stok"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    private final JTextField txtNama = new JTextField(20);
    private final JTextField txtHarga = new JTextField(20);
    private final JTextField txtStok = new JTextField(20);
    private int selectedId = -1;

    public SparepartPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buildForm(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                selectedId = (int) model.getValueAt(row, 0);
                txtNama.setText((String) model.getValueAt(row, 1));
                txtHarga.setText(String.valueOf(model.getValueAt(row, 2)));
                txtStok.setText(String.valueOf(model.getValueAt(row, 3)));
            }
        });

        loadData();
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Data Sparepart"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Nama"), g);
        g.gridx = 1; form.add(txtNama, g);
        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Harga"), g);
        g.gridx = 1; form.add(txtHarga, g);
        g.gridx = 0; g.gridy = 2; form.add(new JLabel("Stok"), g);
        g.gridx = 1; form.add(txtStok, g);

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
        List<Sparepart> list = dao.getAll();
        for (Sparepart s : list) {
            model.addRow(new Object[]{s.getId(), s.getNama(), s.getHarga(), s.getStok()});
        }
    }

    private Sparepart ambilDariForm() {
        Sparepart s = new Sparepart();
        s.setId(selectedId);
        s.setNama(txtNama.getText().trim());
        try { s.setHarga(Double.parseDouble(txtHarga.getText().trim())); }
        catch (NumberFormatException ex) { s.setHarga(0); }
        try { s.setStok(Integer.parseInt(txtStok.getText().trim())); }
        catch (NumberFormatException ex) { s.setStok(0); }
        return s;
    }

    private boolean validasi() {
        if (txtNama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama sparepart wajib diisi.");
            return false;
        }
        return true;
    }

    private void tambah() {
        if (!validasi()) return;
        if (dao.insert(ambilDariForm())) {
            JOptionPane.showMessageDialog(this, "Sparepart berhasil ditambahkan.");
            bersih(); loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menambahkan sparepart.");
        }
    }

    private void ubah() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan diubah dulu.");
            return;
        }
        if (!validasi()) return;
        if (dao.update(ambilDariForm())) {
            JOptionPane.showMessageDialog(this, "Sparepart berhasil diubah.");
            bersih(); loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal mengubah sparepart.");
        }
    }

    private void hapus() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan dihapus dulu.");
            return;
        }
        int c = JOptionPane.showConfirmDialog(this, "Hapus sparepart ini?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) {
            if (dao.delete(selectedId)) {
                JOptionPane.showMessageDialog(this, "Sparepart berhasil dihapus.");
                bersih(); loadData();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menghapus (mungkin masih dipakai di data servis).");
            }
        }
    }

    private void bersih() {
        selectedId = -1;
        txtNama.setText("");
        txtHarga.setText("");
        txtStok.setText("");
        table.clearSelection();
    }
}
