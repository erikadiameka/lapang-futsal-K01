package com.futsal.view;

import com.futsal.util.DBConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.NumberFormat;
import java.util.Locale;

public class PembatalanForm extends JDialog {
    private JComboBox<BookingItem> cbBooking;
    private JTextField txtAlasan;
    private JTextField txtRefund;
    private JLabel lblInfoBooking;
    private JTable tblPembatalan;
    private DefaultTableModel tableModel;

    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));

    public PembatalanForm(Frame parent) {
        super(parent, "Form Pembatalan Booking", true);
        setSize(880, 540);
        setLocationRelativeTo(parent);
        initUI();
        loadBookingAktif();
        loadDataPembatalan();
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
        txtAlasan = new JTextField();
        txtRefund = new JTextField("0");
        lblInfoBooking = new JLabel("-");
        lblInfoBooking.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblInfoBooking.setForeground(new Color(220, 38, 38));

        // Baris 1
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formPanel.add(new JLabel("Pilih Booking:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1;
        formPanel.add(cbBooking, gbc);

        // Baris 2
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(new JLabel("Total Booking:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        formPanel.add(lblInfoBooking, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Jumlah Refund (Rp):"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        formPanel.add(txtRefund, gbc);

        // Baris 3
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Alasan Pembatalan:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1;
        formPanel.add(txtAlasan, gbc);

        // Baris 4: Tombol
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setOpaque(false);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setFocusPainted(false);

        JButton btnBatal = new JButton("Proses Pembatalan");
        btnBatal.setBackground(new Color(220, 38, 38));
        btnBatal.setForeground(Color.WHITE);
        btnBatal.setFocusPainted(false);

        btnPanel.add(btnRefresh);
        btnPanel.add(btnBatal);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 4; gbc.weightx = 1;
        formPanel.add(btnPanel, gbc);

        // === TABEL RIWAYAT PEMBATALAN ===
        String[] cols = {"ID Batal", "ID Booking", "Pelanggan", "Lapangan", "Alasan", "Jumlah Refund", "Tanggal Batal"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblPembatalan = new JTable(tableModel);
        tblPembatalan.setRowHeight(26);
        JScrollPane scrollPane = new JScrollPane(tblPembatalan);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Riwayat Pembatalan"));

        root.add(formPanel, BorderLayout.NORTH);
        root.add(scrollPane, BorderLayout.CENTER);
        setContentPane(root);

        // Event Listeners
        cbBooking.addActionListener(e -> updateInfoBooking());
        btnBatal.addActionListener(e -> prosesPembatalan());
        btnRefresh.addActionListener(e -> {
            loadBookingAktif();
            loadDataPembatalan();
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
            JOptionPane.showMessageDialog(this, "Gagal memuat booking aktif: " + e.getMessage());
        }
        updateInfoBooking();
    }

    private void updateInfoBooking() {
        BookingItem item = (BookingItem) cbBooking.getSelectedItem();
        if (item == null) {
            lblInfoBooking.setText("-");
            return;
        }
        lblInfoBooking.setText(rupiah.format(item.totalBayar));
    }

    private void prosesPembatalan() {
        BookingItem item = (BookingItem) cbBooking.getSelectedItem();
        if (item == null) {
            JOptionPane.showMessageDialog(this, "Tidak ada booking aktif yang dipilih.");
            return;
        }

        String alasan = txtAlasan.getText().trim();
        if (alasan.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Alasan pembatalan wajib diisi.");
            return;
        }

        double refund;
        try {
            refund = Double.parseDouble(txtRefund.getText().trim());
            if (refund < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah refund harus berupa angka (minimal 0).");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin membatalkan booking " + item.label + "?",
                "Konfirmasi Pembatalan",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) return;

        String sqlInsert = "INSERT INTO pembatalan (id_booking, alasan, jumlah_refund) VALUES (?, ?, ?)";
        String sqlUpdateBooking = "UPDATE booking SET status_booking = 'BATAL' WHERE id_booking = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                ps.setInt(1, item.idBooking);
                ps.setString(2, alasan);
                ps.setDouble(3, refund);
                ps.executeUpdate();
            }
            try (PreparedStatement psUp = conn.prepareStatement(sqlUpdateBooking)) {
                psUp.setInt(1, item.idBooking);
                psUp.executeUpdate();
            }
            conn.commit();

            JOptionPane.showMessageDialog(this, "Pembatalan berhasil diproses!");
            txtAlasan.setText("");
            txtRefund.setText("0");
            loadBookingAktif();
            loadDataPembatalan();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memproses pembatalan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadDataPembatalan() {
        tableModel.setRowCount(0);
        String sql = "SELECT pb.id_pembatalan, pb.id_booking, p.nama_pelanggan, l.nama_lapangan, "
                   + "pb.alasan, pb.jumlah_refund, pb.tanggal_batal "
                   + "FROM pembatalan pb "
                   + "JOIN booking b ON pb.id_booking = b.id_booking "
                   + "JOIN pelanggan p ON b.id_pelanggan = p.id_pelanggan "
                   + "JOIN lapangan l ON b.id_lapangan = l.id_lapangan "
                   + "ORDER BY pb.id_pembatalan DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("id_pembatalan"),
                        rs.getInt("id_booking"),
                        rs.getString("nama_pelanggan"),
                        rs.getString("nama_lapangan"),
                        rs.getString("alasan"),
                        rupiah.format(rs.getDouble("jumlah_refund")),
                        rs.getString("tanggal_batal")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat riwayat pembatalan: " + e.getMessage());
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
