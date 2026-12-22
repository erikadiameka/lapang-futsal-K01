package com.futsal.view;

import com.futsal.dao.PelangganDAO;
import com.futsal.dao.impl.PelangganDAOImpl;
import com.futsal.model.Pelanggan;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PelangganForm extends JDialog {
    private final PelangganDAO pelangganDAO = new PelangganDAOImpl();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField txtId = new JTextField(5);
    private final JTextField txtNama = new JTextField(20);
    private final JTextField txtNoHp = new JTextField(15);

    public PelangganForm(Frame parent) {
        super(parent, "Data Master - Pelanggan", true);
        setSize(650, 420);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        // Panel Form Input
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Pelanggan"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtId.setEditable(false);

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1; formPanel.add(txtId, gbc);

        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Nama Pelanggan:"), gbc);
        gbc.gridx = 1; formPanel.add(txtNama, gbc);

        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(new JLabel("No. HP:"), gbc);
        gbc.gridx = 1; formPanel.add(txtNoHp, gbc);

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
        tableModel = new DefaultTableModel(new String[]{"ID", "Nama Pelanggan", "No. HP"}, 0) {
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
                txtNoHp.setText(tableModel.getValueAt(row, 2).toString());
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
        List<Pelanggan> list = pelangganDAO.getAll();
        for (Pelanggan p : list) {
            tableModel.addRow(new Object[]{p.getIdPelanggan(), p.getNamaPelanggan(), p.getNoHp()});
        }
    }

    private void simpanData() {
        String nama = txtNama.getText().trim();
        String noHp = txtNoHp.getText().trim();
        if (nama.isEmpty() || noHp.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama dan No. HP wajib diisi!");
            return;
        }
        Pelanggan p = new Pelanggan();
        p.setNamaPelanggan(nama);
        p.setNoHp(noHp);
        pelangganDAO.insert(p);
        loadData();
        resetForm();
        JOptionPane.showMessageDialog(this, "Pelanggan berhasil ditambahkan.");
    }

    private void updateData() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data pelanggan di tabel dulu!");
            return;
        }
        Pelanggan p = new Pelanggan();
        p.setIdPelanggan(Integer.parseInt(txtId.getText()));
        p.setNamaPelanggan(txtNama.getText().trim());
        p.setNoHp(txtNoHp.getText().trim());
        pelangganDAO.update(p);
        loadData();
        resetForm();
        JOptionPane.showMessageDialog(this, "Data pelanggan berhasil diperbarui.");
    }

    private void hapusData() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data pelanggan yang mau dihapus!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Yakin hapus pelanggan ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            pelangganDAO.delete(Integer.parseInt(txtId.getText()));
            loadData();
            resetForm();
        }
    }

    private void resetForm() {
        txtId.setText("");
        txtNama.setText("");
        txtNoHp.setText("");
        table.clearSelection();
    }
}
