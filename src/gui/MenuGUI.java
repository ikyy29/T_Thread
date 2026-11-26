package gui;

import dao.MenuDAO;
import model.Menu;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MenuGUI extends JFrame {

    private JTextField tfNama  = new JTextField(15);
    private JComboBox<String> cbKategori = new JComboBox<>(new String[]{"Kopi", "Non-Kopi", "Makanan", "Snack"});
    private JTextField tfHarga = new JTextField(10);
    private JTextField tfStok  = new JTextField(5);

    private JButton btnTambah  = new JButton("Tambah");
    private JButton btnUpdate  = new JButton("Update");
    private JButton btnHapus   = new JButton("Hapus");
    private JButton btnRefresh = new JButton("Refresh");

    private JLabel lblStatus = new JLabel("Siap");

    private DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Nama", "Kategori", "Harga", "Stok"}, 0);
    private JTable table = new JTable(model);

    private MenuDAO dao = new MenuDAO();

    public MenuGUI() {
        super("Caffe Upnormal");

        // ----- Panel input -----
        JPanel panelInput = new JPanel(new GridLayout(4, 2, 5, 5));
        panelInput.add(new JLabel("Nama Menu"));
        panelInput.add(tfNama);
        panelInput.add(new JLabel("Kategori"));
        panelInput.add(cbKategori);
        panelInput.add(new JLabel("Harga"));
        panelInput.add(tfHarga);
        panelInput.add(new JLabel("Stok"));
        panelInput.add(tfStok);

        // ----- Panel tombol + label status -----
        JPanel panelBawah = new JPanel();
        panelBawah.add(btnTambah);
        panelBawah.add(btnUpdate);
        panelBawah.add(btnHapus);
        panelBawah.add(btnRefresh);
        panelBawah.add(lblStatus);

        // ----- Layout -----
        add(panelInput, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(panelBawah, BorderLayout.SOUTH);

        // ----- Event tombol -----
        btnTambah.addActionListener(e -> tambahMenu());
        btnUpdate.addActionListener(e -> updateMenu());
        btnHapus.addActionListener(e -> hapusMenu());
        btnRefresh.addActionListener(e -> loadData("Data dimuat"));

        // klik baris tabel -> data masuk ke form
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                tfNama.setText(model.getValueAt(row, 1).toString());
                cbKategori.setSelectedItem(model.getValueAt(row, 2).toString());
                tfHarga.setText(model.getValueAt(row, 3).toString());
                tfStok.setText(model.getValueAt(row, 4).toString());
            }
        });

        setSize(600, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        loadData("Data dimuat");
    }

    // ================== LOAD DATA ==================
    private void loadData(String pesanSelesai) {
        setTombol(false);
        lblStatus.setText("Loading...");

        new Thread(() -> {                                  // DB di thread lain
            try {
                List<Menu> list = dao.getAll();

                SwingUtilities.invokeLater(() -> {          // kembali ke GUI
                    model.setRowCount(0);
                    for (Menu m : list) {
                        model.addRow(new Object[]{m.getId(), m.getNama(), m.getKategori(), m.getHarga(), m.getStok()});
                    }
                    lblStatus.setText(pesanSelesai);
                    setTombol(true);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> tampilError(ex));
            }
        }).start();
    }

    // ================== TAMBAH ==================
    private void tambahMenu() {
        Menu m = bacaForm(0);
        if (m == null) return;

        setTombol(false);                                   // 1. disable tombol
        lblStatus.setText("Saving...");                     // 2. tampilkan "Saving..."

        new Thread(() -> {                                  // 3. DB di thread lain
            try {
                Thread.sleep(1000);                         // jeda agar "Saving..." terlihat
                dao.insert(m);

                SwingUtilities.invokeLater(() -> {          // 4. update GUI lewat invokeLater
                    kosongkanForm();
                    loadData("Menu berhasil ditambah");
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> tampilError(ex));
            }
        }).start();
    }

    // ================== UPDATE ==================
    private void updateMenu() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data di tabel dulu");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        Menu m = bacaForm(id);
        if (m == null) return;

        setTombol(false);
        lblStatus.setText("Saving...");

        new Thread(() -> {
            try {
                Thread.sleep(1000);
                dao.update(m);

                SwingUtilities.invokeLater(() -> {
                    kosongkanForm();
                    loadData("Menu berhasil diupdate");
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> tampilError(ex));
            }
        }).start();
    }

    // ================== HAPUS ==================
    private void hapusMenu() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data di tabel dulu");
            return;
        }
        int id = (int) model.getValueAt(row, 0);

        int jawab = JOptionPane.showConfirmDialog(this, "Yakin hapus data ini?", "Hapus", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) return;

        setTombol(false);
        lblStatus.setText("Saving...");

        new Thread(() -> {
            try {
                Thread.sleep(1000);
                dao.delete(id);

                SwingUtilities.invokeLater(() -> {
                    kosongkanForm();
                    loadData("Menu berhasil dihapus");
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> tampilError(ex));
            }
        }).start();
    }

    // ================== HELPER ==================
    private Menu bacaForm(int id) {
        try {
            String nama = tfNama.getText().trim();
            String kategori = cbKategori.getSelectedItem().toString();
            int harga = Integer.parseInt(tfHarga.getText().trim());
            int stok = Integer.parseInt(tfStok.getText().trim());

            if (nama.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama tidak boleh kosong");
                return null;
            }
            return new Menu(id, nama, kategori, harga, stok);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Harga dan stok harus angka");
            return null;
        }
    }

    private void setTombol(boolean aktif) {
        btnTambah.setEnabled(aktif);
        btnUpdate.setEnabled(aktif);
        btnHapus.setEnabled(aktif);
        btnRefresh.setEnabled(aktif);
    }

    private void kosongkanForm() {
        tfNama.setText("");
        tfHarga.setText("");
        tfStok.setText("");
        cbKategori.setSelectedIndex(0);
        table.clearSelection();
    }

    private void tampilError(Exception ex) {
        lblStatus.setText("Gagal");
        setTombol(true);
        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
    }
}