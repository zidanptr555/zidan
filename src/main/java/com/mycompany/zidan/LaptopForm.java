package com.mycompany.zidan;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class LaptopForm extends JFrame {

    private JTextField txtMerk;
    private JTextField txtTipe;
    private JTextField txtHarga;
    private JTextField txtSearch;
    private JTable tableLaptop;
    private DefaultTableModel tableModel;

    private JButton btnSimpan;
    private JButton btnUpdate;
    private JButton btnHapus;
    private JButton btnReset;
    private JButton btnExport;
    private JButton btnLaporan;
    private JButton btnLogout;

    private final LaptopDao laptopDao = new LaptopDao();
    private int selectedLaptopId = -1;
    private String currentUserRole = "ADMIN";

    public LaptopForm() {
        this("ADMIN");
    }

    public LaptopForm(String role) {
        this.currentUserRole = (role != null) ? role.toUpperCase() : "USER";
        initComponents();
        setLocationRelativeTo(null);
        applyRoleAccess();
        loadDataLaptop();
    }

    private void initComponents() {
        setTitle("Sistem Manajemen Laptop - Role: " + currentUserRole);
        setSize(920, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel topContainer = new JPanel(new BorderLayout(5, 5));

        JPanel panelInput = new JPanel(new GridLayout(3, 2, 10, 10));
        panelInput.setBorder(BorderFactory.createTitledBorder("Input / Edit Data Laptop"));

        txtMerk = new JTextField();
        txtTipe = new JTextField();
        txtHarga = new JTextField();

        panelInput.add(new JLabel("Merk Laptop:"));
        panelInput.add(txtMerk);
        panelInput.add(new JLabel("Tipe Laptop:"));
        panelInput.add(txtTipe);
        panelInput.add(new JLabel("Harga (Rp):"));
        panelInput.add(txtHarga);

        JPanel panelSearch = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelSearch.add(new JLabel("Cari Laptop (Merk/Tipe):"));
        txtSearch = new JTextField(20);
        panelSearch.add(txtSearch);

        topContainer.add(panelInput, BorderLayout.CENTER);
        topContainer.add(panelSearch, BorderLayout.SOUTH);

        tableModel = new DefaultTableModel(new String[]{"ID Laptop", "Merk", "Tipe", "Harga"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableLaptop = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tableLaptop);

        JPanel panelButton = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btnSimpan = new JButton("Simpan Baru");
        btnUpdate = new JButton("Update Data");
        btnHapus = new JButton("Hapus");
        btnReset = new JButton("Reset");
        btnExport = new JButton("Export CSV");
        btnLaporan = new JButton("Cetak Laporan");
        btnLogout = new JButton("Logout");

        btnUpdate.setEnabled(false);

        panelButton.add(btnSimpan);
        panelButton.add(btnUpdate);
        panelButton.add(btnHapus);
        panelButton.add(btnReset);
        panelButton.add(btnExport);
        panelButton.add(btnLaporan);
        panelButton.add(btnLogout);

        txtSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                cariData(txtSearch.getText().trim());
            }
        });

        tableLaptop.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tableLaptop.getSelectedRow();
                if (row != -1) {
                    selectedLaptopId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
                    txtMerk.setText(tableModel.getValueAt(row, 1).toString());
                    txtTipe.setText(tableModel.getValueAt(row, 2).toString());
                    txtHarga.setText(tableModel.getValueAt(row, 3).toString());

                    btnSimpan.setEnabled(false);
                    if ("ADMIN".equals(currentUserRole)) {
                        btnUpdate.setEnabled(true);
                    }
                }
            }
        });

        btnSimpan.addActionListener(e -> simpanData());
        btnUpdate.addActionListener(e -> updateData());
        btnHapus.addActionListener(e -> hapusData());
        btnReset.addActionListener(e -> resetForm());
        btnExport.addActionListener(e -> exportToCSV());
        btnLaporan.addActionListener(e -> new FormLaporan().setVisible(true));
        btnLogout.addActionListener(e -> logout());

        add(topContainer, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(panelButton, BorderLayout.SOUTH);
    }

    private void applyRoleAccess() {
        if (!"ADMIN".equals(currentUserRole)) {
            btnHapus.setEnabled(false);
            btnUpdate.setEnabled(false);
            btnLaporan.setEnabled(false);
            btnHapus.setToolTipText("Hanya ADMIN yang dapat menghapus data");
            btnUpdate.setToolTipText("Hanya ADMIN yang dapat mengubah data");
            btnLaporan.setToolTipText("Hanya ADMIN yang dapat mencetak laporan");
        }
    }

    public void loadDataLaptop() {
        tableModel.setRowCount(0);
        List<Object[]> dataList = laptopDao.getAllLaptop();
        for (Object[] row : dataList) {
            tableModel.addRow(row);
        }
    }

    private void cariData(String keyword) {
        tableModel.setRowCount(0);
        List<Object[]> dataList = keyword.isEmpty()
                ? laptopDao.getAllLaptop()
                : laptopDao.searchLaptop(keyword);
        for (Object[] row : dataList) {
            tableModel.addRow(row);
        }
    }

    private void simpanData() {
        String merk = txtMerk.getText().trim();
        String tipe = txtTipe.getText().trim();
        String hargaText = txtHarga.getText().trim();

        if (merk.isEmpty() || tipe.isEmpty() || hargaText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field wajib diisi!");
            return;
        }

        try {
            double harga = Double.parseDouble(hargaText);
            if (laptopDao.insertLaptop(merk, tipe, harga)) {
                JOptionPane.showMessageDialog(this, "Data laptop berhasil disimpan!");
                resetForm();
                loadDataLaptop();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan data!");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Format harga harus berupa angka!");
        }
    }

    private void updateData() {
        if (selectedLaptopId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data laptop dari tabel terlebih dahulu!");
            return;
        }

        String merk = txtMerk.getText().trim();
        String tipe = txtTipe.getText().trim();
        String hargaText = txtHarga.getText().trim();

        if (merk.isEmpty() || tipe.isEmpty() || hargaText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field wajib diisi!");
            return;
        }

        try {
            double harga = Double.parseDouble(hargaText);
            if (laptopDao.updateLaptop(selectedLaptopId, merk, tipe, harga)) {
                JOptionPane.showMessageDialog(this, "Data laptop berhasil diperbarui!");
                resetForm();
                loadDataLaptop();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal memperbarui data!");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Format harga harus berupa angka!");
        }
    }

    private void hapusData() {
        if (selectedLaptopId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data laptop yang akan dihapus!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus data ini?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (laptopDao.deleteLaptop(selectedLaptopId)) {
                JOptionPane.showMessageDialog(this, "Data berhasil dihapus!");
                resetForm();
                loadDataLaptop();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menghapus data!");
            }
        }
    }

    private void resetForm() {
        txtMerk.setText("");
        txtTipe.setText("");
        txtHarga.setText("");
        selectedLaptopId = -1;
        tableLaptop.clearSelection();
        btnSimpan.setEnabled(true);
        btnUpdate.setEnabled(false);
    }

  
    private void exportToCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Simpan Data ke CSV");
        fileChooser.setSelectedFile(new File("Data_Laptop.csv"));

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getName().toLowerCase().endsWith(".csv")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".csv");
            }

            try (FileWriter fw = new FileWriter(fileToSave)) {
                for (int i = 0; i < tableModel.getColumnCount(); i++) {
                    fw.write(tableModel.getColumnName(i) + (i < tableModel.getColumnCount() - 1 ? "," : ""));
                }
                fw.write("\n");

                for (int row = 0; row < tableModel.getRowCount(); row++) {
                    for (int col = 0; col < tableModel.getColumnCount(); col++) {
                        fw.write(tableModel.getValueAt(row, col).toString() + (col < tableModel.getColumnCount() - 1 ? "," : ""));
                    }
                    fw.write("\n");
                }
                JOptionPane.showMessageDialog(this, "Data berhasil diekspor ke:\n" + fileToSave.getAbsolutePath());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Gagal mengekspor CSV: " + ex.getMessage());
            }
        }
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin logout?", "Konfirmasi Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            new LoginForm().setVisible(true);
            this.dispose();
        }
    }
}

