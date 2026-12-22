package com.futsal.view;

import com.futsal.dao.LapanganDAO;
import com.futsal.dao.impl.LapanganDAOImpl;
import com.futsal.model.Lapangan;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class LapanganForm extends JDialog {
    private final LapanganDAO lapanganDAO = new LapanganDAOImpl();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField txtId = new JTextField(5);
    private final JTextField txtNama = new JTextField(20);
    private final JComboBox<String> cbJenisRumput = new JComboBox<>(new String[]{"Sintetis", "Vinyl", "Interlock", "Parquet"});

    public LapanganForm(Frame parent) {
        super(parent, "Data Master - Lapangan", true);
        setSize(650, 420);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        // Panel Form Input
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Lapangan"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtId.setEditable(false);

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1; formPanel.add(txtId, gbc);

        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Nama Lapangan:"), gbc);
        gbc.gridx = 1; formPanel.add(txtNama, gbc);

        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(new JLabel("Jenis Rumput:"), gbc);
        gbc.gridx = 1; formPanel.add(cbJenisRumput, gbc);

        // Panel Tombol
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnSimpan = new JButton("Simpan");
        JButton btnUpdate = new JButton("Update");
        JButton btnHapus = new JButton("Hapus");
        JButton btnReset = new JButton("Reset");

        btnPanel.add(btnSimpan);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnHapus);
        btnPanel.add(btnReset);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        formPanel.add(btnPanel, gbc);

        add(formPanel, BorderLayout.NORTH);

        // Tabel Data
        tableModel = new DefaultTableModel(new String[]{"ID", "Nama Lapangan", "Jenis Rumput"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Event klik baris tabel
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                txtId.setText(tableModel.getValueAt(row, 0).toString());
                txtNama.setText(tableModel.getValueAt(row, 1).toString());
                cbJenisRumput.setSelectedItem(tableModel.getValueAt(row, 2).toString());
            }
        });

        // Aksi tombol
        btnSimpan.addActionListener(e -> simpanData());
        btnUpdate.addActionListener(e -> updateData());
        btnHapus.addActionListener(e -> hapusData());
        btnReset.addActionListener(e -> resetForm());

        loadData();
    }

    private void loadData() {
        tableModel.setRowCount(0);
        List<Lapangan> list = lapanganDAO.getAll();
        for (Lapangan l : list) {
            tableModel.addRow(new Object[]{l.getIdLapangan(), l.getNamaLapangan(), l.getJenisRumput()});
        }
    }

    private void simpanData() {
        String nama = txtNama.getText().trim();
        String jenis = cbJenisRumput.getSelectedItem().toString();
        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama lapangan wajib diisi!");
            return;
        }
        Lapangan l = new Lapangan();
        l.setNamaLapangan(nama);
        l.setJenisRumput(jenis);
        lapanganDAO.insert(l);
        loadData();
        resetForm();
        JOptionPane.showMessageDialog(this, "Lapangan berhasil ditambahkan.");
    }

    private void updateData() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data lapangan di tabel dulu!");
            return;
        }
        Lapangan l = new Lapangan();
        l.setIdLapangan(Integer.parseInt(txtId.getText()));
        l.setNamaLapangan(txtNama.getText().trim());
        l.setJenisRumput(cbJenisRumput.getSelectedItem().toString());
        lapanganDAO.update(l);
        loadData();
        resetForm();
        JOptionPane.showMessageDialog(this, "Data lapangan berhasil diperbarui.");
    }

    private void hapusData() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data lapangan yang mau dihapus!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Yakin hapus lapangan ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            lapanganDAO.delete(Integer.parseInt(txtId.getText()));
            loadData();
            resetForm();
        }
    }

    private void resetForm() {
        txtId.setText("");
        txtNama.setText("");
        cbJenisRumput.setSelectedIndex(0);
        table.clearSelection();
    }
}
