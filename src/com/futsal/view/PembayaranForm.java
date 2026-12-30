package com.futsal.view;

import com.futsal.util.DBConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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

    private static final Color BG_MAIN        = new Color(244, 245, 249);
    private static final Color CARD_BG        = Color.WHITE;
    private static final Color BORDER_SUBTLE  = new Color(226, 229, 241);
    private static final Color TEXT_PRIMARY   = new Color(30, 34, 53);
    private static final Color TEXT_SECONDARY = new Color(100, 116, 139);
    private static final Color ACCENT_PRIMARY = new Color(59, 91, 219);
    private static final Color ACCENT_HOVER   = new Color(47, 75, 191);

    public PembayaranForm(Frame parent) {
        super(parent, "Transaksi - Pembayaran", true);
        setSize(900, 580);
        setLocationRelativeTo(parent);
        initUI();
        loadBookingAktif();
        loadDataPembayaran();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(BG_MAIN);
        root.setBorder(new EmptyBorder(22, 24, 22, 24));

        // Header
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Pembayaran");
        title.setFont(new Font("Segoe UI", Font.BOLD, 19));
        title.setForeground(TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Catat pembayaran DP, pelunasan, atau refund dengan update status booking otomatis.");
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
        cbBooking = new JComboBox<>();
        cbBooking.setFont(fieldFont);
        cbJenisBayar = new JComboBox<>(new String[]{"DP", "PELUNASAN", "REFUND"});
        cbJenisBayar.setFont(fieldFont);
        txtJumlahBayar = new JTextField();
        txtJumlahBayar.setFont(fieldFont);

        lblTotalTagihan = new JLabel("Rp 0");
        lblTotalTagihan.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotalTagihan.setForeground(ACCENT_PRIMARY);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formCard.add(createLabel("Pilih Booking"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1;
        formCard.add(cbBooking, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formCard.add(createLabel("Jenis Bayar"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        formCard.add(cbJenisBayar, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formCard.add(createLabel("Total Tagihan"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        formCard.add(lblTotalTagihan, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formCard.add(createLabel("Jumlah Bayar (Rp)"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        formCard.add(txtJumlahBayar, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setOpaque(false);
        JButton btnRefresh = createOutlineButton("Refresh");
        JButton btnSimpan  = createPrimaryButton("Simpan Pembayaran", 156);
        btnPanel.add(btnRefresh);
        btnPanel.add(btnSimpan);

        gbc.gridx = 2; gbc.gridwidth = 2; gbc.weightx = 1;
        formCard.add(btnPanel, gbc);

        JPanel topWrapper = new JPanel(new BorderLayout(0, 14));
        topWrapper.setOpaque(false);
        topWrapper.add(header, BorderLayout.NORTH);
        topWrapper.add(formCard, BorderLayout.CENTER);

        // Tabel
        String[] cols = {"ID Bayar", "ID Booking", "Pelanggan", "Lapangan", "Jenis Bayar", "Jumlah Bayar", "Tanggal Bayar"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblPembayaran = new JTable(tableModel);
        styleTable(tblPembayaran);

        JScrollPane scrollPane = new JScrollPane(tblPembayaran);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);

        root.add(topWrapper, BorderLayout.NORTH);
        root.add(scrollPane, BorderLayout.CENTER);
        setContentPane(root);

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
                cbBooking.addItem(new BookingItem(id, label, rs.getDouble("total_bayar")));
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
            JOptionPane.showMessageDialog(this, "Pembayaran berhasil disimpan.");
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
                        "#" + rs.getInt("id_pembayaran"),
                        "#" + rs.getInt("id_booking"),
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

    private static class BookingItem {
        final int idBooking;
        final String label;
        final double totalBayar;
        BookingItem(int idBooking, String label, double totalBayar) {
            this.idBooking = idBooking; this.label = label; this.totalBayar = totalBayar;
        }
        @Override public String toString() { return label; }
    }
}
