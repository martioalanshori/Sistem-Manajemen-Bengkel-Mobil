package com.bengkel.view;

import com.bengkel.dao.KendaraanDAO;
import com.bengkel.dao.ServisDAO;
import com.bengkel.dao.SparepartDAO;
import com.bengkel.model.DetailServis;
import com.bengkel.model.Kendaraan;
import com.bengkel.model.Servis;
import com.bengkel.model.Sparepart;
import com.bengkel.util.ServisHelper;
import java.awt.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class ServisPanel extends JPanel {

    private final ServisDAO servisDAO = new ServisDAO();
    private final KendaraanDAO kendaraanDAO = new KendaraanDAO();
    private final SparepartDAO sparepartDAO = new SparepartDAO();
    private final NumberFormat rp = NumberFormat.getNumberInstance(new Locale("id", "ID"));

    // --- Form servis ---
    private final JComboBox<Kendaraan> cmbKendaraan = new JComboBox<>();
    private final JTextField txtTanggal = new JTextField(10);
    private final JTextField txtKeluhan = new JTextField(20);
    private final JTextField txtBiayaJasa = new JTextField(10);

    // --- Entry item sparepart ---
    private final JComboBox<Sparepart> cmbSparepart = new JComboBox<>();
    private final JTextField txtQty = new JTextField(5);

    // --- Tabel item sementara ---
    private final DefaultTableModel itemModel = new DefaultTableModel(
            new String[]{"Sparepart", "Harga", "Qty", "Subtotal"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblItem = new JTable(itemModel);
    private final List<DetailServis> currentItems = new ArrayList<>();
    private final JLabel lblTotal = new JLabel("Total: Rp 0");

    // --- Riwayat servis ---
    private final DefaultTableModel riwayatModel = new DefaultTableModel(
            new String[]{"ID", "Tanggal", "No Polisi", "Pelanggan", "Jasa", "Sparepart", "Total", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblRiwayat = new JTable(riwayatModel);

    public ServisPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                buildInputArea(), buildRiwayatArea());
        split.setResizeWeight(0.55);
        add(split, BorderLayout.CENTER);

        txtTanggal.setText(LocalDate.now().toString()); // default hari ini
        txtBiayaJasa.setText("0");
        txtBiayaJasa.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateTotal(); }
            public void removeUpdate(DocumentEvent e) { updateTotal(); }
            public void changedUpdate(DocumentEvent e) { updateTotal(); }
        });

        loadKombo();
        loadRiwayat();
    }

    private JPanel buildInputArea() {
        JPanel wrap = new JPanel(new BorderLayout(8, 8));

        // Form atas
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Transaksi Servis Baru"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 5, 4, 5);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Kendaraan"), g);
        g.gridx = 1; form.add(cmbKendaraan, g);
        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Tanggal (yyyy-MM-dd)"), g);
        g.gridx = 1; form.add(txtTanggal, g);
        g.gridx = 0; g.gridy = 2; form.add(new JLabel("Keluhan"), g);
        g.gridx = 1; form.add(txtKeluhan, g);
        g.gridx = 0; g.gridy = 3; form.add(new JLabel("Biaya Jasa"), g);
        g.gridx = 1; form.add(txtBiayaJasa, g);

        // Entry item sparepart
        JPanel itemEntry = new JPanel(new FlowLayout(FlowLayout.LEFT));
        itemEntry.add(new JLabel("Sparepart:"));
        itemEntry.add(cmbSparepart);
        itemEntry.add(new JLabel("Qty:"));
        itemEntry.add(txtQty);
        JButton btnAddItem = new JButton("Tambah Item");
        JButton btnRemoveItem = new JButton("Hapus Item");
        btnAddItem.addActionListener(e -> tambahItem());
        btnRemoveItem.addActionListener(e -> hapusItem());
        itemEntry.add(btnAddItem);
        itemEntry.add(btnRemoveItem);
        g.gridx = 0; g.gridy = 4; g.gridwidth = 2; form.add(itemEntry, g);

        wrap.add(form, BorderLayout.NORTH);
        wrap.add(new JScrollPane(tblItem), BorderLayout.CENTER);

        // Footer: total + tombol simpan
        JPanel footer = new JPanel(new BorderLayout());
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 16));
        footer.add(lblTotal, BorderLayout.WEST);
        JButton btnSimpan = new JButton("Simpan Servis");
        JButton btnBersih = new JButton("Bersih");
        JButton btnRefresh = new JButton("Refresh Data");
        btnSimpan.addActionListener(e -> simpan());
        btnBersih.addActionListener(e -> bersih());
        btnRefresh.addActionListener(e -> loadKombo());
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.add(btnRefresh); btnPanel.add(btnBersih); btnPanel.add(btnSimpan);
        footer.add(btnPanel, BorderLayout.EAST);
        wrap.add(footer, BorderLayout.SOUTH);

        return wrap;
    }

    private JPanel buildRiwayatArea() {
        JPanel wrap = new JPanel(new BorderLayout(8, 8));
        wrap.setBorder(BorderFactory.createTitledBorder("Riwayat Servis"));
        wrap.add(new JScrollPane(tblRiwayat), BorderLayout.CENTER);

        JButton btnStruk = new JButton("Cetak Struk");
        JButton btnHapus = new JButton("Hapus Servis");
        btnStruk.addActionListener(e -> cetakStruk());
        btnHapus.addActionListener(e -> hapusServis());
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        p.add(btnStruk); p.add(btnHapus);
        wrap.add(p, BorderLayout.SOUTH);
        return wrap;
    }

    private void loadKombo() {
        cmbKendaraan.removeAllItems();
        for (Kendaraan k : kendaraanDAO.getAll()) cmbKendaraan.addItem(k);
        cmbSparepart.removeAllItems();
        for (Sparepart s : sparepartDAO.getAll()) cmbSparepart.addItem(s);
    }

    private void loadRiwayat() {
        riwayatModel.setRowCount(0);
        for (Servis s : servisDAO.getAll()) {
            riwayatModel.addRow(new Object[]{
                    s.getId(), s.getTanggal(), s.getNoPolisi(), s.getNamaPelanggan(),
                    rp.format(s.getBiayaJasa()), rp.format(s.getTotalSparepart()),
                    rp.format(s.getTotal()), s.getStatus()});
        }
    }

    private double getBiayaJasa() {
        try { return Double.parseDouble(txtBiayaJasa.getText().trim()); }
        catch (NumberFormatException e) { return 0; }
    }

    private void tambahItem() {
        Sparepart sp = (Sparepart) cmbSparepart.getSelectedItem();
        if (sp == null) {
            JOptionPane.showMessageDialog(this, "Belum ada sparepart.");
            return;
        }
        int qty;
        try {
            qty = Integer.parseInt(txtQty.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Qty harus angka.");
            return;
        }
        if (qty <= 0) {
            JOptionPane.showMessageDialog(this, "Qty harus lebih dari 0.");
            return;
        }
        // cek stok (termasuk yang sudah masuk keranjang)
        int sudahDipakai = ServisHelper.qtyTerpakai(currentItems, sp.getId());
        if (!ServisHelper.stokCukup(qty, sudahDipakai, sp.getStok())) {
            JOptionPane.showMessageDialog(this,
                    "Stok tidak cukup. Sisa stok " + sp.getNama() + ": " + (sp.getStok() - sudahDipakai));
            return;
        }

        DetailServis d = new DetailServis(sp.getId(), sp.getNama(), sp.getHarga(), qty);
        currentItems.add(d);
        itemModel.addRow(new Object[]{d.getNamaSparepart(), rp.format(d.getHarga()),
                d.getQty(), rp.format(d.getSubtotal())});
        txtQty.setText("");
        updateTotal();
    }

    private void hapusItem() {
        int row = tblItem.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih item yang akan dihapus dulu.");
            return;
        }
        currentItems.remove(row);
        itemModel.removeRow(row);
        updateTotal();
    }

    private void updateTotal() {
        double total = ServisHelper.hitungTotal(currentItems, getBiayaJasa());
        lblTotal.setText("Total: Rp " + rp.format(total));
    }

    private void simpan() {
        if (cmbKendaraan.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Pilih kendaraan dulu (tambahkan data kendaraan jika kosong).");
            return;
        }
        if (txtTanggal.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tanggal wajib diisi (format yyyy-MM-dd).");
            return;
        }

        double totalSparepart = ServisHelper.hitungTotalSparepart(currentItems);

        Kendaraan k = (Kendaraan) cmbKendaraan.getSelectedItem();
        Servis s = new Servis();
        s.setIdKendaraan(k.getId());
        s.setTanggal(txtTanggal.getText().trim());
        s.setKeluhan(txtKeluhan.getText().trim());
        s.setBiayaJasa(getBiayaJasa());
        s.setTotalSparepart(totalSparepart);
        s.setTotal(totalSparepart + getBiayaJasa());
        s.setStatus("Selesai");
        s.setDetail(new ArrayList<>(currentItems));

        if (servisDAO.simpanServis(s)) {
            JOptionPane.showMessageDialog(this, "Servis berhasil disimpan & stok sparepart diperbarui.");
            bersih();
            loadKombo();   // stok berubah
            loadRiwayat();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan servis (transaksi dibatalkan).");
        }
    }

    private void bersih() {
        cmbKendaraan.setSelectedIndex(cmbKendaraan.getItemCount() > 0 ? 0 : -1);
        txtTanggal.setText(LocalDate.now().toString());
        txtKeluhan.setText("");
        txtBiayaJasa.setText("0");
        txtQty.setText("");
        currentItems.clear();
        itemModel.setRowCount(0);
        updateTotal();
    }

    private void cetakStruk() {
        int row = tblRiwayat.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih servis di riwayat dulu.");
            return;
        }
        int id = (int) riwayatModel.getValueAt(row, 0);
        String tanggal = (String) riwayatModel.getValueAt(row, 1);
        String noPol = (String) riwayatModel.getValueAt(row, 2);
        String pelanggan = (String) riwayatModel.getValueAt(row, 3);
        String jasa = (String) riwayatModel.getValueAt(row, 4);
        String total = (String) riwayatModel.getValueAt(row, 6);

        StringBuilder sb = new StringBuilder();
        sb.append("====================================\n");
        sb.append("        BENGKEL MOBIL JAYA\n");
        sb.append("     Jl. Contoh No. 1, Bandung\n");
        sb.append("====================================\n");
        sb.append("No. Servis : ").append(id).append("\n");
        sb.append("Tanggal    : ").append(tanggal).append("\n");
        sb.append("No. Polisi : ").append(noPol).append("\n");
        sb.append("Pelanggan  : ").append(pelanggan).append("\n");
        sb.append("------------------------------------\n");
        sb.append("Sparepart yang dipakai:\n");
        List<DetailServis> detail = servisDAO.getDetail(id);
        if (detail.isEmpty()) {
            sb.append("  (tidak ada)\n");
        } else {
            for (DetailServis d : detail) {
                sb.append(String.format("  %-16s %2dx  Rp %s%n",
                        d.getNamaSparepart(), d.getQty(), rp.format(d.getSubtotal())));
            }
        }
        sb.append("------------------------------------\n");
        sb.append("Biaya Jasa : Rp ").append(jasa).append("\n");
        sb.append("TOTAL      : Rp ").append(total).append("\n");
        sb.append("====================================\n");
        sb.append("      Terima kasih :)\n");

        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JOptionPane.showMessageDialog(this, new JScrollPane(area),
                "Struk Servis #" + id, JOptionPane.PLAIN_MESSAGE);
    }

    private void hapusServis() {
        int row = tblRiwayat.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih servis yang akan dihapus dulu.");
            return;
        }
        int id = (int) riwayatModel.getValueAt(row, 0);
        int c = JOptionPane.showConfirmDialog(this,
                "Hapus servis #" + id + "?\n(Catatan: stok sparepart TIDAK dikembalikan otomatis)",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) {
            if (servisDAO.delete(id)) {
                JOptionPane.showMessageDialog(this, "Servis berhasil dihapus.");
                loadRiwayat();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menghapus servis.");
            }
        }
    }
}
