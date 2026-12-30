package com.futsal.view;

import com.futsal.util.DBConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.print.PrinterException;
import java.sql.*;
import java.text.MessageFormat;
import java.text.NumberFormat;
import java.util.Locale;

public class LaporanForm extends JDialog {
    private JComboBox<String> cbStatus;
    private JTextField txtDari;
    private JTextField txtSampai;
    private JLabel lblTotalTransaksi;
    private JLabel lblTotalPendapatan;
    private JLabel lblTotalRefund;
    private JTable tblLaporan;
    private DefaultTableModel tableModel;

    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));

    public LaporanForm(Frame parent) {
        super(parent, "Laporan Transaksi & Pendapatan", true);
        setSize(960, 600);
        setLocationRelativeTo(parent);
        initUI();
        loadLaporan();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(16, 16, 16, 16));
        root.setBackground(new Color(241, 245, 249));

        // === PANEL ATAS: FILTER + RINGKASAN ===
        JPanel topPanel = new JPanel(new BorderLayout(0, 12));
        topPanel.setOpaque(false);

        // Baris Filter
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(6, 10, 6, 10)
        ));

        cbStatus = new JComboBox<>(new String[]{"SEMUA", "PENDING", "TERKONFIRMASI", "SELESAI", "BATAL"});
        txtDari = new JTextField(10);
        txtSampai = new JTextField(10);

        JButton btnFilter = new JButton("Tampilkan");
        btnFilter.setBackground(new Color(37, 99, 235));
        btnFilter.setForeground(Color.WHITE);
        btnFilter.setFocusPainted(false);

        JButton btnReset = new JButton("Reset");
        btnReset.setFocusPainted(false);

        JButton btnCetak = new JButton("Cetak Laporan");
        btnCetak.setBackground(new Color(22, 163, 74));
        btnCetak.setForeground(Color.WHITE);
        btnCetak.setFocusPainted(false);

        filterPanel.add(new JLabel("Status:"));
        filterPanel.add(cbStatus);
        filterPanel.add(new JLabel("Dari (YYYY-MM-DD):"));
        filterPanel.add(txtDari);
        filterPanel.add(new JLabel("Sampai:"));
        filterPanel.add(txtSampai);
        filterPanel.add(btnFilter);
        filterPanel.add(btnReset);
        filterPanel.add(btnCetak);

        // Baris Kartu Ringkasan
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 12, 0));
        statsPanel.setOpaque(false);

        lblTotalTransaksi = new JLabel("0 Transaksi");
        lblTotalPendapatan = new JLabel("Rp 0");
        lblTotalRefund = new JLabel("Rp 0");

        statsPanel.add(createStatCard("Total Transaksi", lblTotalTransaksi, new Color(71, 85, 105)));
        statsPanel.add(createStatCard("Total Pendapatan (Non-Batal)", lblTotalPendapatan, new Color(22, 163, 74)));
        statsPanel.add(createStatCard("Total Refund (Batal)", lblTotalRefund, new Color(220, 38, 38)));

        topPanel.add(filterPanel, BorderLayout.NORTH);
        topPanel.add(statsPanel, BorderLayout.CENTER);

        // === TABEL LAPORAN ===
        String[] cols = {"ID", "Pelanggan", "Lapangan", "Tanggal Main", "Jam", "Durasi", "Total Bayar", "Status", "Refund"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblLaporan = new JTable(tableModel);
        tblLaporan.setRowHeight(26);
        JScrollPane scrollPane = new JScrollPane(tblLaporan);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Rekap Transaksi Booking"));

        root.add(topPanel, BorderLayout.NORTH);
        root.add(scrollPane, BorderLayout.CENTER);
        setContentPane(root);

        // Event Listeners
        btnFilter.addActionListener(e -> loadLaporan());
        btnReset.addActionListener(e -> {
            cbStatus.setSelectedIndex(0);
            txtDari.setText("");
            txtSampai.setText("");
            loadLaporan();
        });
        btnCetak.addActionListener(e -> cetakLaporan());
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(226, 232, 240)),
                        new EmptyBorder(12, 16, 12, 16)
                )
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTitle.setForeground(new Color(100, 116, 139));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        valueLabel.setForeground(new Color(15, 23, 42));

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private void loadLaporan() {
        tableModel.setRowCount(0);
        String status = (String) cbStatus.getSelectedItem();
        String dari = txtDari.getText().trim();
        String sampai = txtSampai.getText().trim();

        StringBuilder sql = new StringBuilder(
                "SELECT b.id_booking, p.nama_pelanggan, l.nama_lapangan, b.tanggal_main, "
                + "b.jam_mulai, b.jam_selesai, b.durasi_jam, b.total_bayar, b.status_booking, "
                + "COALESCE(pb.jumlah_refund, 0) AS refund "
                + "FROM booking b "
                + "JOIN pelanggan p ON b.id_pelanggan = p.id_pelanggan "
                + "JOIN lapangan l ON b.id_lapangan = l.id_lapangan "
                + "LEFT JOIN pembatalan pb ON b.id_booking = pb.id_booking "
                + "WHERE 1=1 "
        );

        if (!"SEMUA".equals(status)) {
            sql.append("AND b.status_booking = ? ");
        }
        if (!dari.isEmpty()) {
            sql.append("AND b.tanggal_main >= ? ");
        }
        if (!sampai.isEmpty()) {
            sql.append("AND b.tanggal_main <= ? ");
        }
        sql.append("ORDER BY b.id_booking DESC");

        int totalTransaksi = 0;
        double totalPendapatan = 0;
        double totalRefund = 0;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (!"SEMUA".equals(status)) {
                ps.setString(idx++, status);
            }
            if (!dari.isEmpty()) {
                ps.setString(idx++, dari);
            }
            if (!sampai.isEmpty()) {
                ps.setString(idx++, sampai);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String stBooking = rs.getString("status_booking");
                    double bayar = rs.getDouble("total_bayar");
                    double refund = rs.getDouble("refund");

                    totalTransaksi++;
                    if (!"BATAL".equals(stBooking)) {
                        totalPendapatan += bayar;
                    }
                    totalRefund += refund;

                    String jam = rs.getString("jam_mulai") + " - " + rs.getString("jam_selesai");
                    tableModel.addRow(new Object[]{
                            rs.getInt("id_booking"),
                            rs.getString("nama_pelanggan"),
                            rs.getString("nama_lapangan"),
                            rs.getString("tanggal_main"),
                            jam,
                            rs.getInt("durasi_jam") + " jam",
                            rupiah.format(bayar),
                            stBooking,
                            rupiah.format(refund)
                    });
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat laporan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }

        lblTotalTransaksi.setText(totalTransaksi + " Transaksi");
        lblTotalPendapatan.setText(rupiah.format(totalPendapatan));
        lblTotalRefund.setText(rupiah.format(totalRefund));
    }

    private void cetakLaporan() {
        try {
            boolean complete = tblLaporan.print(
                    JTable.PrintMode.FIT_WIDTH,
                    new MessageFormat("Laporan Transaksi Penyewaan Lapangan Futsal K01"),
                    new MessageFormat("Halaman {0}")
            );
            if (complete) {
                JOptionPane.showMessageDialog(this, "Laporan berhasil dikirim ke printer!");
            }
        } catch (PrinterException e) {
            JOptionPane.showMessageDialog(this, "Gagal mencetak laporan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}