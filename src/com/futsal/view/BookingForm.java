package com.futsal.view;

import com.futsal.util.DBConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class BookingForm extends JDialog {
    private JComboBox<ComboItem> cbPelanggan;
    private JComboBox<ComboItem> cbLapangan;
    private JComboBox<String> cbSesi;
    private JTextField txtTanggal;
    private JTextField txtJamMulai;
    private JSpinner spDurasi;
    private JLabel lblTotal;
    private JTable tblBooking;
    private DefaultTableModel tableModel;

    private double hargaPerJam = 0;
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));

    public BookingForm(Frame parent) {
        super(parent, "Form Booking Lapangan", true);
        setSize(900, 560);
        setLocationRelativeTo(parent);
        initUI();
        loadPelanggan();
        loadLapangan();
        updateTarifDanTotal();
        loadDataBooking();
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

        cbPelanggan = new JComboBox<>();
        cbLapangan = new JComboBox<>();
        cbSesi = new JComboBox<>(new String[]{"SIANG", "MALAM"});
        txtTanggal = new JTextField(LocalDate.now().toString());
        txtJamMulai = new JTextField("10:00");
        spDurasi = new JSpinner(new SpinnerNumberModel(1, 1, 12, 1));

        lblTotal = new JLabel("Rp 0");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotal.setForeground(new Color(22, 163, 74));

        // Baris 1
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formPanel.add(new JLabel("Pelanggan:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        formPanel.add(cbPelanggan, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Tanggal (YYYY-MM-DD):"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        formPanel.add(txtTanggal, gbc);

        // Baris 2
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(new JLabel("Lapangan:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        formPanel.add(cbLapangan, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Jam Mulai (HH:MM):"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        formPanel.add(txtJamMulai, gbc);

        // Baris 3
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Sesi Tarif:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        formPanel.add(cbSesi, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Durasi (Jam):"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        formPanel.add(spDurasi, gbc);

        // Baris 4: Total & Tombol
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        formPanel.add(new JLabel("Total Bayar:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        formPanel.add(lblTotal, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setOpaque(false);
        JButton btnSimpan = new JButton("Simpan Booking");
        btnSimpan.setBackground(new Color(22, 163, 74));
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setFocusPainted(false);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setFocusPainted(false);

        btnPanel.add(btnRefresh);
        btnPanel.add(btnSimpan);

        gbc.gridx = 2; gbc.gridwidth = 2; gbc.weightx = 1;
        formPanel.add(btnPanel, gbc);

        // === TABEL DAFTAR BOOKING ===
        String[] cols = {"ID", "Pelanggan", "Lapangan", "Tanggal Main", "Jam Mulai", "Jam Selesai", "Durasi", "Total Bayar", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblBooking = new JTable(tableModel);
        tblBooking.setRowHeight(26);
        JScrollPane scrollPane = new JScrollPane(tblBooking);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Daftar Booking"));

        root.add(formPanel, BorderLayout.NORTH);
        root.add(scrollPane, BorderLayout.CENTER);
        setContentPane(root);

        // Event Listeners
        cbLapangan.addActionListener(e -> updateTarifDanTotal());
        cbSesi.addActionListener(e -> updateTarifDanTotal());
        spDurasi.addChangeListener(e -> updateTotalLabel());
        btnSimpan.addActionListener(e -> simpanBooking());
        btnRefresh.addActionListener(e -> loadDataBooking());
    }

    private void loadPelanggan() {
        cbPelanggan.removeAllItems();
        String sql = "SELECT id_pelanggan, nama_pelanggan FROM pelanggan ORDER BY nama_pelanggan";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                cbPelanggan.addItem(new ComboItem(rs.getInt("id_pelanggan"), rs.getString("nama_pelanggan")));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat pelanggan: " + e.getMessage());
        }
    }

    private void loadLapangan() {
        cbLapangan.removeAllItems();
        String sql = "SELECT id_lapangan, nama_lapangan FROM lapangan ORDER BY id_lapangan";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                cbLapangan.addItem(new ComboItem(rs.getInt("id_lapangan"), rs.getString("nama_lapangan")));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat lapangan: " + e.getMessage());
        }
    }

    private void updateTarifDanTotal() {
        ComboItem lap = (ComboItem) cbLapangan.getSelectedItem();
        String sesi = (String) cbSesi.getSelectedItem();
        if (lap == null || sesi == null) return;

        String sql = "SELECT harga_per_jam FROM tarif WHERE id_lapangan = ? AND jenis_sesi = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, lap.id);
            ps.setString(2, sesi);
            try (ResultSet rs = ps.executeQuery()) {
                hargaPerJam = rs.next() ? rs.getDouble("harga_per_jam") : 0;
            }
        } catch (SQLException e) {
            hargaPerJam = 0;
        }
        updateTotalLabel();
    }

    private void updateTotalLabel() {
        int durasi = (Integer) spDurasi.getValue();
        double total = hargaPerJam * durasi;
        lblTotal.setText(rupiah.format(total));
    }

    private void simpanBooking() {
        ComboItem pel = (ComboItem) cbPelanggan.getSelectedItem();
        ComboItem lap = (ComboItem) cbLapangan.getSelectedItem();
        if (pel == null || lap == null) {
            JOptionPane.showMessageDialog(this, "Pilih pelanggan dan lapangan terlebih dahulu.");
            return;
        }

        String tanggal = txtTanggal.getText().trim();
        String jamMulaiStr = txtJamMulai.getText().trim();
        int durasi = (Integer) spDurasi.getValue();
        double total = hargaPerJam * durasi;

        // Hitung jam_selesai otomatis dari jam_mulai + durasi
        String jamSelesaiStr;
        try {
            LocalTime mulai = LocalTime.parse(jamMulaiStr, DateTimeFormatter.ofPattern("H:mm"));
            LocalTime selesai = mulai.plusHours(durasi);
            jamMulaiStr = mulai.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            jamSelesaiStr = selesai.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Format Jam Mulai harus HH:MM (contoh: 10:00).");
            return;
        }

        String sql = "INSERT INTO booking (id_pengguna, id_pelanggan, id_lapangan, tanggal_main, jam_mulai, jam_selesai, durasi_jam, total_bayar, status_booking) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'PENDING')";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, 1); // ID pengguna admin default
            ps.setInt(2, pel.id);
            ps.setInt(3, lap.id);
            ps.setString(4, tanggal);
            ps.setString(5, jamMulaiStr);
            ps.setString(6, jamSelesaiStr);
            ps.setInt(7, durasi);
            ps.setDouble(8, total);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Booking berhasil disimpan!");
            loadDataBooking();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan booking: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadDataBooking() {
        tableModel.setRowCount(0);
        String sql = "SELECT b.id_booking, p.nama_pelanggan, l.nama_lapangan, b.tanggal_main, "
                   + "b.jam_mulai, b.jam_selesai, b.durasi_jam, b.total_bayar, b.status_booking "
                   + "FROM booking b "
                   + "JOIN pelanggan p ON b.id_pelanggan = p.id_pelanggan "
                   + "JOIN lapangan l ON b.id_lapangan = l.id_lapangan "
                   + "ORDER BY b.id_booking DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("id_booking"),
                        rs.getString("nama_pelanggan"),
                        rs.getString("nama_lapangan"),
                        rs.getString("tanggal_main"),
                        rs.getString("jam_mulai"),
                        rs.getString("jam_selesai"),
                        rs.getInt("durasi_jam") + " jam",
                        rupiah.format(rs.getDouble("total_bayar")),
                        rs.getString("status_booking")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat daftar booking: " + e.getMessage());
        }
    }

    private static class ComboItem {
        final int id;
        final String label;

        ComboItem(int id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}
