package com.futsal.view;

import com.futsal.util.DBConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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

    private static final Color BG_MAIN        = new Color(244, 245, 249);
    private static final Color CARD_BG        = Color.WHITE;
    private static final Color BORDER_SUBTLE  = new Color(226, 229, 241);
    private static final Color TEXT_PRIMARY   = new Color(30, 34, 53);
    private static final Color TEXT_SECONDARY = new Color(100, 116, 139);
    private static final Color ACCENT_PRIMARY = new Color(59, 91, 219);
    private static final Color ACCENT_HOVER   = new Color(47, 75, 191);

    public BookingForm(Frame parent) {
        super(parent, "Transaksi - Booking Lapangan", true);
        setSize(960, 620);
        setLocationRelativeTo(parent);
        initUI();
        loadPelanggan();
        loadLapangan();
        updateTarifDanTotal();
        loadDataBooking();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(BG_MAIN);
        root.setBorder(new EmptyBorder(22, 24, 22, 24));

        // Header
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Booking Lapangan");
        title.setFont(new Font("Segoe UI", Font.BOLD, 19));
        title.setForeground(TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Buat jadwal pemesanan baru dengan perhitungan tarif dan jam selesai otomatis.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(TEXT_SECONDARY);

        header.add(title);
        header.add(Box.createRigidArea(new Dimension(0, 2)));
        header.add(subtitle);

        // Card Form
        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(CARD_BG);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
                new EmptyBorder(18, 20, 18, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 13);
        cbPelanggan = new JComboBox<>();
        cbPelanggan.setFont(fieldFont);
        cbLapangan = new JComboBox<>();
        cbLapangan.setFont(fieldFont);
        cbSesi = new JComboBox<>(new String[]{"SIANG", "MALAM"});
        cbSesi.setFont(fieldFont);
        txtTanggal = new JTextField(LocalDate.now().toString());
        txtTanggal.setFont(fieldFont);
        txtJamMulai = new JTextField("10:00");
        txtJamMulai.setFont(fieldFont);
        spDurasi = new JSpinner(new SpinnerNumberModel(1, 1, 12, 1));
        spDurasi.setFont(fieldFont);

        lblTotal = new JLabel("Rp 0");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblTotal.setForeground(ACCENT_PRIMARY);

        // Baris 1
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formCard.add(createLabel("Pelanggan"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        formCard.add(cbPelanggan, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formCard.add(createLabel("Tanggal (YYYY-MM-DD)"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        formCard.add(txtTanggal, gbc);

        // Baris 2
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formCard.add(createLabel("Lapangan"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        formCard.add(cbLapangan, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formCard.add(createLabel("Jam Mulai (HH:MM)"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        formCard.add(txtJamMulai, gbc);

        // Baris 3
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formCard.add(createLabel("Sesi Tarif"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        formCard.add(cbSesi, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formCard.add(createLabel("Durasi (Jam)"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        formCard.add(spDurasi, gbc);

        // Baris 4: Total & Tombol
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        formCard.add(createLabel("Total Bayar"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        formCard.add(lblTotal, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setOpaque(false);
        JButton btnRefresh = createOutlineButton("Refresh");
        JButton btnSimpan  = createPrimaryButton("Simpan Booking", 140);
        btnPanel.add(btnRefresh);
        btnPanel.add(btnSimpan);

        gbc.gridx = 2; gbc.gridwidth = 2; gbc.weightx = 1;
        formCard.add(btnPanel, gbc);

        JPanel topWrapper = new JPanel(new BorderLayout(0, 14));
        topWrapper.setOpaque(false);
        topWrapper.add(header, BorderLayout.NORTH);
        topWrapper.add(formCard, BorderLayout.CENTER);

        // Tabel
        String[] cols = {"ID", "Pelanggan", "Lapangan", "Tanggal Main", "Jam Mulai", "Jam Selesai", "Durasi", "Total Bayar", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblBooking = new JTable(tableModel);
        styleTable(tblBooking);
        tblBooking.getColumnModel().getColumn(8).setCellRenderer(new StatusBadgeRenderer());

        JScrollPane scrollPane = new JScrollPane(tblBooking);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);

        root.add(topWrapper, BorderLayout.NORTH);
        root.add(scrollPane, BorderLayout.CENTER);
        setContentPane(root);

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
        lblTotal.setText(rupiah.format(hargaPerJam * durasi));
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
            ps.setInt(1, 1);
            ps.setInt(2, pel.id);
            ps.setInt(3, lap.id);
            ps.setString(4, tanggal);
            ps.setString(5, jamMulaiStr);
            ps.setString(6, jamSelesaiStr);
            ps.setInt(7, durasi);
            ps.setDouble(8, total);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Booking berhasil disimpan.");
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
                        "#" + rs.getInt("id_booking"),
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

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(TEXT_PRIMARY);
        return lbl;
    }

    private JButton createPrimaryButton(String text, int width) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setBackground(ACCENT_PRIMARY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setPreferredSize(new Dimension(width, 34));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(ACCENT_HOVER); }
            @Override public void mouseExited(MouseEvent e)  { btn.setBackground(ACCENT_PRIMARY); }
        });
        return btn;
    }

    private JButton createOutlineButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.setForeground(TEXT_PRIMARY);
        btn.setBackground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createLineBorder(new Color(214, 220, 236), 1));
        btn.setPreferredSize(new Dimension(84, 34));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(new Color(241, 245, 255)); }
            @Override public void mouseExited(MouseEvent e)  { btn.setBackground(Color.WHITE); }
        });
        return btn;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(32);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER_SUBTLE);
        table.setSelectionBackground(new Color(238, 242, 255));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setForeground(TEXT_SECONDARY);
        table.getTableHeader().setBackground(new Color(248, 249, 252));
        table.getTableHeader().setPreferredSize(new Dimension(0, 34));
    }

    private static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lbl.setOpaque(true);
            String status = value == null ? "" : value.toString();
            switch (status) {
                case "PENDING":
                    lbl.setBackground(new Color(254, 243, 199));
                    lbl.setForeground(new Color(146, 64, 14));
                    break;
                case "TERKONFIRMASI":
                    lbl.setBackground(new Color(224, 231, 255));
                    lbl.setForeground(new Color(55, 48, 163));
                    break;
                case "SELESAI":
                    lbl.setBackground(new Color(220, 252, 231));
                    lbl.setForeground(new Color(22, 101, 52));
                    break;
                case "BATAL":
                    lbl.setBackground(new Color(254, 226, 226));
                    lbl.setForeground(new Color(153, 27, 27));
                    break;
                default:
                    lbl.setBackground(Color.WHITE);
                    lbl.setForeground(TEXT_PRIMARY);
            }
            return lbl;
        }
    }

    private static class ComboItem {
        final int id;
        final String label;
        ComboItem(int id, String label) { this.id = id; this.label = label; }
        @Override public String toString() { return label; }
    }
}
