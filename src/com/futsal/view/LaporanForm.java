package com.futsal.view;

import com.futsal.util.DBConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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

    private static final Color BG_MAIN        = new Color(244, 245, 249);
    private static final Color CARD_BG        = Color.WHITE;
    private static final Color BORDER_SUBTLE  = new Color(226, 229, 241);
    private static final Color TEXT_PRIMARY   = new Color(30, 34, 53);
    private static final Color TEXT_SECONDARY = new Color(100, 116, 139);
    private static final Color ACCENT_PRIMARY = new Color(59, 91, 219);
    private static final Color ACCENT_HOVER   = new Color(47, 75, 191);

    public LaporanForm(Frame parent) {
        super(parent, "Laporan Transaksi & Pendapatan", true);
        setSize(980, 640);
        setLocationRelativeTo(parent);
        initUI();
        loadLaporan();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(BG_MAIN);
        root.setBorder(new EmptyBorder(22, 24, 22, 24));

        // Header
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Laporan Transaksi");
        title.setFont(new Font("Segoe UI", Font.BOLD, 19));
        title.setForeground(TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Rekapitulasi booking, total pendapatan, refund, dan cetak laporan.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(TEXT_SECONDARY);

        header.add(title);
        header.add(Box.createRigidArea(new Dimension(0, 2)));
        header.add(subtitle);

        // Filter Card
        JPanel filterCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filterCard.setBackground(CARD_BG);
        filterCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
                new EmptyBorder(4, 10, 4, 10)
        ));

        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 13);
        cbStatus = new JComboBox<>(new String[]{"SEMUA", "PENDING", "TERKONFIRMASI", "SELESAI", "BATAL"});
        cbStatus.setFont(fieldFont);
        txtDari = new JTextField(10);
        txtDari.setFont(fieldFont);
        txtSampai = new JTextField(10);
        txtSampai.setFont(fieldFont);

        JButton btnFilter = createPrimaryButton("Tampilkan", 104);
        JButton btnReset  = createOutlineButton("Reset", 76);
        JButton btnCetak  = createOutlineButton("Cetak PDF", 100);

        filterCard.add(createLabel("Status:"));
        filterCard.add(cbStatus);
        filterCard.add(createLabel("Dari:"));
        filterCard.add(txtDari);
        filterCard.add(createLabel("Sampai:"));
        filterCard.add(txtSampai);
        filterCard.add(btnFilter);
        filterCard.add(btnReset);
        filterCard.add(btnCetak);

        // Kartu Ringkasan
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 14, 0));
        statsPanel.setOpaque(false);

        lblTotalTransaksi = new JLabel("0 Transaksi");
        lblTotalPendapatan = new JLabel("Rp 0");
        lblTotalRefund = new JLabel("Rp 0");

        statsPanel.add(createStatCard("Total Transaksi", lblTotalTransaksi));
        statsPanel.add(createStatCard("Total Pendapatan (Non-Batal)", lblTotalPendapatan));
        statsPanel.add(createStatCard("Total Refund (Batal)", lblTotalRefund));

        JPanel topWrapper = new JPanel(new BorderLayout(0, 14));
        topWrapper.setOpaque(false);
        JPanel topControls = new JPanel(new BorderLayout(0, 12));
        topControls.setOpaque(false);
        topControls.add(filterCard, BorderLayout.NORTH);
        topControls.add(statsPanel, BorderLayout.CENTER);

        topWrapper.add(header, BorderLayout.NORTH);
        topWrapper.add(topControls, BorderLayout.CENTER);

        // Tabel
        String[] cols = {"ID", "Pelanggan", "Lapangan", "Tanggal Main", "Jam", "Durasi", "Total Bayar", "Status", "Refund"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblLaporan = new JTable(tableModel);
        styleTable(tblLaporan);
        tblLaporan.getColumnModel().getColumn(7).setCellRenderer(new StatusBadgeRenderer());

        JScrollPane scrollPane = new JScrollPane(tblLaporan);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);

        root.add(topWrapper, BorderLayout.NORTH);
        root.add(scrollPane, BorderLayout.CENTER);
        setContentPane(root);

        btnFilter.addActionListener(e -> loadLaporan());
        btnReset.addActionListener(e -> {
            cbStatus.setSelectedIndex(0);
            txtDari.setText("");
            txtSampai.setText("");
            loadLaporan();
        });
        btnCetak.addActionListener(e -> cetakLaporan());
    }

    private JPanel createStatCard(String title, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
                new EmptyBorder(14, 18, 14, 18)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTitle.setForeground(TEXT_SECONDARY);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        valueLabel.setForeground(TEXT_PRIMARY);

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

        if (!"SEMUA".equals(status)) sql.append("AND b.status_booking = ? ");
        if (!dari.isEmpty()) sql.append("AND b.tanggal_main >= ? ");
        if (!sampai.isEmpty()) sql.append("AND b.tanggal_main <= ? ");
        sql.append("ORDER BY b.id_booking DESC");

        int totalTransaksi = 0;
        double totalPendapatan = 0;
        double totalRefund = 0;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (!"SEMUA".equals(status)) ps.setString(idx++, status);
            if (!dari.isEmpty()) ps.setString(idx++, dari);
            if (!sampai.isEmpty()) ps.setString(idx++, sampai);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String stBooking = rs.getString("status_booking");
                    double bayar = rs.getDouble("total_bayar");
                    double refund = rs.getDouble("refund");

                    totalTransaksi++;
                    if (!"BATAL".equals(stBooking)) totalPendapatan += bayar;
                    totalRefund += refund;

                    String jam = rs.getString("jam_mulai") + " - " + rs.getString("jam_selesai");
                    tableModel.addRow(new Object[]{
                            "#" + rs.getInt("id_booking"),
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
                    new MessageFormat("Laporan Transaksi Penyewaan — FUTSAL ARENA"),
                    new MessageFormat("Halaman {0}")
            );
            if (complete) {
                JOptionPane.showMessageDialog(this, "Laporan berhasil dikirim ke printer.");
            }
        } catch (PrinterException e) {
            JOptionPane.showMessageDialog(this, "Gagal mencetak laporan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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
        btn.setPreferredSize(new Dimension(width, 32));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(ACCENT_HOVER); }
            @Override public void mouseExited(MouseEvent e)  { btn.setBackground(ACCENT_PRIMARY); }
        });
        return btn;
    }

    private JButton createOutlineButton(String text, int width) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.setForeground(TEXT_PRIMARY);
        btn.setBackground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createLineBorder(new Color(214, 220, 236), 1));
        btn.setPreferredSize(new Dimension(width, 32));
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
}
