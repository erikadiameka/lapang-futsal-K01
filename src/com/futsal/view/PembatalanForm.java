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

public class PembatalanForm extends JDialog {
    private JComboBox<BookingItem> cbBooking;
    private JTextField txtAlasan;
    private JTextField txtRefund;
    private JLabel lblInfoBooking;
    private JTable tblPembatalan;
    private DefaultTableModel tableModel;

    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));

    private static final Color BG_MAIN        = new Color(244, 245, 249);
    private static final Color CARD_BG        = Color.WHITE;
    private static final Color BORDER_SUBTLE  = new Color(226, 229, 241);
    private static final Color TEXT_PRIMARY   = new Color(30, 34, 53);
    private static final Color TEXT_SECONDARY = new Color(100, 116, 139);
    private static final Color DANGER_PRIMARY = new Color(185, 28, 28);
    private static final Color DANGER_HOVER   = new Color(153, 27, 27);

    public PembatalanForm(Frame parent) {
        super(parent, "Transaksi - Pembatalan Booking", true);
        setSize(900, 580);
        setLocationRelativeTo(parent);
        initUI();
        loadBookingAktif();
        loadDataPembatalan();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(BG_MAIN);
        root.setBorder(new EmptyBorder(22, 24, 22, 24));

        // Header
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Pembatalan Booking");
        title.setFont(new Font("Segoe UI", Font.BOLD, 19));
        title.setForeground(TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Proses pembatalan jadwal booking aktif beserta alasan dan nominal refund.");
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
        txtAlasan = new JTextField();
        txtAlasan.setFont(fieldFont);
        txtRefund = new JTextField("0");
        txtRefund.setFont(fieldFont);

        lblInfoBooking = new JLabel("-");
        lblInfoBooking.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblInfoBooking.setForeground(DANGER_PRIMARY);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formCard.add(createLabel("Pilih Booking"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1;
        formCard.add(cbBooking, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formCard.add(createLabel("Total Booking"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        formCard.add(lblInfoBooking, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formCard.add(createLabel("Jumlah Refund (Rp)"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        formCard.add(txtRefund, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formCard.add(createLabel("Alasan Pembatalan"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1;
        formCard.add(txtAlasan, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setOpaque(false);
        JButton btnRefresh = createOutlineButton("Refresh");
        JButton btnBatal   = createDangerButton("Proses Pembatalan", 156);
        btnPanel.add(btnRefresh);
        btnPanel.add(btnBatal);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 4; gbc.weightx = 1;
        formCard.add(btnPanel, gbc);

        JPanel topWrapper = new JPanel(new BorderLayout(0, 14));
        topWrapper.setOpaque(false);
        topWrapper.add(header, BorderLayout.NORTH);
        topWrapper.add(formCard, BorderLayout.CENTER);

        // Tabel
        String[] cols = {"ID Batal", "ID Booking", "Pelanggan", "Lapangan", "Alasan", "Jumlah Refund", "Tanggal Batal"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblPembatalan = new JTable(tableModel);
        styleTable(tblPembatalan);

        JScrollPane scrollPane = new JScrollPane(tblPembatalan);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);

        root.add(topWrapper, BorderLayout.NORTH);
        root.add(scrollPane, BorderLayout.CENTER);
        setContentPane(root);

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
                cbBooking.addItem(new BookingItem(id, label, rs.getDouble("total_bayar")));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat booking aktif: " + e.getMessage());
        }
        updateInfoBooking();
    }

    private void updateInfoBooking() {
        BookingItem item = (BookingItem) cbBooking.getSelectedItem();
        lblInfoBooking.setText(item == null ? "-" : rupiah.format(item.totalBayar));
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
        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin membatalkan booking " + item.label + "?",
                "Konfirmasi Pembatalan", JOptionPane.YES_NO_OPTION);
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
            JOptionPane.showMessageDialog(this, "Pembatalan berhasil diproses.");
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
                        "#" + rs.getInt("id_pembatalan"),
                        "#" + rs.getInt("id_booking"),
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

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(TEXT_PRIMARY);
        return lbl;
    }

    private JButton createDangerButton(String text, int width) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setBackground(DANGER_PRIMARY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setPreferredSize(new Dimension(width, 34));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(DANGER_HOVER); }
            @Override public void mouseExited(MouseEvent e)  { btn.setBackground(DANGER_PRIMARY); }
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
