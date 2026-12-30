package com.futsal.view;

import com.futsal.util.DBConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.NumberFormat;
import java.util.Locale;

public class PembayaranForm extends JDialog {
    private JComboBox<BookingItem> cbBooking;
    private JComboBox<String> cbJenisBayar;
    private JTextField txtJumlahBayar;
    private JLabel lblTotalTagihan;
    private JTable tblPembayaran;
    private DefaultTableModel tableModel;

    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));

    public PembayaranForm(Frame parent) {
        super(parent, "Form Pembayaran", true);
        setSize(860, 540);
        setLocationRelativeTo(parent);
        initUI();
        loadBookingAktif();
        loadDataPembayaran();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(16, 16, 16, 16));
        root.setBackground(new Color(241, 245, 249));

        // === PANEL FORM INPUT ===
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(16, 16, 16, 16)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cbBooking = new JComboBox<>();
        cbJenisBayar = new JComboBox<>(new String[]{"DP", "PELUNASAN", "REFUND"});
        txtJumlahBayar = new JTextField();
        lblTotalTagihan = new JLabel("Rp 0");
        lblTotalTagihan.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTotalTagihan.setForeground(new Color(37, 99, 235));

        // Baris 1
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formPanel.add(new JLabel("Pilih Booking:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1;
        formPanel.add(cbBooking, gbc);

        // Baris 2
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(new JLabel("Jenis Bayar:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        formPanel.add(cbJenisBayar, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Total Tagihan:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        formPanel.add(lblTotalTagihan, gbc);

        // Baris 3
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Jumlah Bayar (Rp):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        formPanel.add(txtJumlahBayar, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setOpaque(false);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setFocusPainted(false);

        JButton btnSimpan = new JButton("Simpan Pembayaran");
        btnSimpan.setBackground(new Color(37, 99, 235));
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setFocusPainted(false);

        btnPanel.add(btnRefresh);
        btnPanel.add(btnSimpan);

        gbc.gridx = 2; gbc.gridwidth = 2; gbc.weightx = 1;
        formPanel.add(btnPanel, gbc);

        // === TABEL RIWAYAT PEMBAYARAN ===
        String[] cols = {"ID Bayar", "ID Booking", "Pelanggan", "Lapangan", "Jenis Bayar", "Jumlah Bayar", "Tanggal Bayar"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblPembayaran = new JTable(tableModel);
        tblPembayaran.setRowHeight(26);
        JScrollPane scrollPane = new JScrollPane(tblPembayaran);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Riwayat Pembayaran"));

        root.add(formPanel, BorderLayout.NORTH);
        root.add(scrollPane, BorderLayout.CENTER);
        setContentPane(root);

        // Event Listeners
        cbBooking.addActionListener(e -> updateTagihanDanNominal());
        cbJenisBayar.addActionListener(e -> updateTagihanDanNominal());
        btnSimpan.addActionListener(e -> simpanPembayaran());
        btnRefresh.addActionListener(e -> {
            loadBookingAktif();
            loadDataPembayaran();
        });
    }

    private void loadBookingAktif() {
        cbBooking.removeAllItems();
        String sql = "SELECT b.id_booking, p.nama_pelanggan, l.nama_lapangan, b.tanggal_main, b.total_bayar, b.status_booking "
                   + "FROM booking b "
                   + "JOIN pelanggan p ON b.id_pelanggan = p.id_pelanggan "
                   + "JOIN lapangan l ON b.id_lapangan = l.id_lapangan "
                   + "WHERE b.status_booking IN ('PENDING', 'TERKONFIRMASI') "
                   + "ORDER BY b.id_booking DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                int id = rs.getInt("id_booking");
                String label = "#" + id + " - " + rs.getString("nama_pelanggan")
                        + " (" + rs.getString("nama_lapangan") + ", " + rs.getString("tanggal_main") + ") [" + rs.getString("status_booking") + "]";
                double total = rs.getDouble("total_bayar");
                cbBooking.addItem(new BookingItem(id, label, total));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data booking: " + e.getMessage());
        }
        updateTagihanDanNominal();
    }

    private void updateTagihanDanNominal() {
        BookingItem item = (BookingItem) cbBooking.getSelectedItem();
        if (item == null) {
            lblTotalTagihan.setText("Rp 0");
            txtJumlahBayar.setText("");
            return;
        }
        lblTotalTagihan.setText(rupiah.format(item.totalBayar));
        String jenis = (String) cbJenisBayar.getSelectedItem();
        if ("PELUNASAN".equals(jenis)) {
            txtJumlahBayar.setText(String.valueOf((long) item.totalBayar));
        } else if ("DP".equals(jenis)) {
            txtJumlahBayar.setText(String.valueOf((long) (item.totalBayar / 2)));
        }
    }

    private void simpanPembayaran() {
        BookingItem item = (BookingItem) cbBooking.getSelectedItem();
        if (item == null) {
            JOptionPane.showMessageDialog(this, "Belum ada data booking yang dipilih.");
            return;
        }

        String jenis = (String) cbJenisBayar.getSelectedItem();
        double jumlah;
        try {
            jumlah = Double.parseDouble(txtJumlahBayar.getText().trim());
            if (jumlah <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Masukkan jumlah bayar berupa angka yang valid (lebih dari 0).");
            return;
        }

        String sqlInsert = "INSERT INTO pembayaran (id_booking, jenis_bayar, jumlah_bayar) VALUES (?, ?, ?)";
        String sqlUpdateBooking = "UPDATE booking SET status_booking = 'TERKONFIRMASI' WHERE id_booking = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                ps.setInt(1, item.idBooking);
                ps.setString(2, jenis);
                ps.setDouble(3, jumlah);
                ps.executeUpdate();
            }

            if ("PELUNASAN".equals(jenis) || "DP".equals(jenis)) {
                try (PreparedStatement psUp = conn.prepareStatement(sqlUpdateBooking)) {
                    psUp.setInt(1, item.idBooking);
                    psUp.executeUpdate();
                }
            }

            conn.commit();
            JOptionPane.showMessageDialog(this, "Pembayaran berhasil disimpan!");
            loadBookingAktif();
            loadDataPembayaran();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan pembayaran: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadDataPembayaran() {
        tableModel.setRowCount(0);
        String sql = "SELECT py.id_pembayaran, py.id_booking, p.nama_pelanggan, l.nama_lapangan, "
                   + "py.jenis_bayar, py.jumlah_bayar, py.tanggal_bayar "
                   + "FROM pembayaran py "
                   + "JOIN booking b ON py.id_booking = b.id_booking "
                   + "JOIN pelanggan p ON b.id_pelanggan = p.id_pelanggan "
                   + "JOIN lapangan l ON b.id_lapangan = l.id_lapangan "
                   + "ORDER BY py.id_pembayaran DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("id_pembayaran"),
                        rs.getInt("id_booking"),
                        rs.getString("nama_pelanggan"),
                        rs.getString("nama_lapangan"),
                        rs.getString("jenis_bayar"),
                        rupiah.format(rs.getDouble("jumlah_bayar")),
                        rs.getString("tanggal_bayar")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat riwayat pembayaran: " + e.getMessage());
        }
    }

    private static class BookingItem {
        final int idBooking;
        final String label;
        final double totalBayar;

        BookingItem(int idBooking, String label, double totalBayar) {
            this.idBooking = idBooking;
            this.label = label;
            this.totalBayar = totalBayar;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}