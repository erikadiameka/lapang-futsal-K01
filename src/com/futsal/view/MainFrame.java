package com.futsal.view;

import com.futsal.model.Pengguna;
import com.futsal.util.DBConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class MainFrame extends JFrame {
    private final Pengguna user;
    private DefaultTableModel recentModel;
    private JTable tblRecent;

    // Palet Midnight Indigo
    private static final Color SIDEBAR_BG     = new Color(30, 34, 53);      // #1E2235
    private static final Color SIDEBAR_HOVER  = new Color(43, 48, 74);      // #2B304A
    private static final Color SIDEBAR_TEXT   = new Color(226, 232, 240);
    private static final Color SIDEBAR_MUTED  = new Color(138, 148, 173);

    private static final Color BG_MAIN        = new Color(244, 245, 249);   // #F4F5F9
    private static final Color CARD_BG        = Color.WHITE;
    private static final Color BORDER_SUBTLE  = new Color(226, 229, 241);   // #E2E5F1

    private static final Color TEXT_PRIMARY   = new Color(30, 34, 53);
    private static final Color TEXT_SECONDARY = new Color(100, 116, 139);
    private static final Color ACCENT_PRIMARY = new Color(59, 91, 219);     // #3B5BDB
    private static final Color ACCENT_HOVER   = new Color(47, 75, 191);
    private static final Color BADGE_BG       = new Color(226, 232, 255);

    public MainFrame(Pengguna user) {
        this.user = user;
        setTitle("FUTSAL ARENA — Manajemen Penyewaan (" + user.getRole() + ")");
        setSize(1100, 700);
        setMinimumSize(new Dimension(960, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initUI();
        loadRecentBookings();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_MAIN);

        // === SIDEBAR KIRI ===
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(236, 0));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(24, 16, 20, 16));

        JLabel brand = new JLabel("FUTSAL ARENA");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 18));
        brand.setForeground(Color.WHITE);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subBrand = new JLabel("Manajemen Penyewaan");
        subBrand.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subBrand.setForeground(SIDEBAR_MUTED);
        subBrand.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(brand);
        sidebar.add(Box.createRigidArea(new Dimension(0, 2)));
        sidebar.add(subBrand);
        sidebar.add(Box.createRigidArea(new Dimension(0, 28)));

        sidebar.add(createSectionLabel("DATA MASTER"));
        sidebar.add(createNavButton("Data Lapangan", () -> {
            new LapanganForm(this).setVisible(true);
            loadRecentBookings();
        }));
        sidebar.add(createNavButton("Data Pelanggan", () -> {
            new PelangganForm(this).setVisible(true);
            loadRecentBookings();
        }));
        sidebar.add(Box.createRigidArea(new Dimension(0, 18)));

        sidebar.add(createSectionLabel("TRANSAKSI"));
        sidebar.add(createNavButton("Booking Lapangan", () -> {
            new BookingForm(this).setVisible(true);
            loadRecentBookings();
        }));
        sidebar.add(createNavButton("Pembayaran", () -> {
            new PembayaranForm(this).setVisible(true);
            loadRecentBookings();
        }));
        sidebar.add(createNavButton("Pembatalan", () -> {
            new PembatalanForm(this).setVisible(true);
            loadRecentBookings();
        }));
        sidebar.add(Box.createRigidArea(new Dimension(0, 18)));

        sidebar.add(createSectionLabel("LAPORAN"));
        sidebar.add(createNavButton("Laporan Transaksi", () -> new LaporanForm(this).setVisible(true)));

        sidebar.add(Box.createVerticalGlue());

        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setForeground(new Color(49, 55, 82));
        sidebar.add(sep);
        sidebar.add(Box.createRigidArea(new Dimension(0, 12)));

        JButton btnLogout = createNavButton("Keluar (Logout)", () -> {
            int confirm = JOptionPane.showConfirmDialog(
                    this, "Keluar dari sesi " + user.getNamaLengkap() + "?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new LoginForm().setVisible(true);
            }
        });
        btnLogout.setForeground(new Color(203, 213, 225));
        sidebar.add(btnLogout);

        // === AREA UTAMA (KANAN) ===
        JPanel mainArea = new JPanel(new BorderLayout(0, 20));
        mainArea.setBackground(BG_MAIN);
        mainArea.setBorder(new EmptyBorder(28, 32, 26, 32));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel greetPanel = new JPanel();
        greetPanel.setOpaque(false);
        greetPanel.setLayout(new BoxLayout(greetPanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Selamat datang, " + user.getNamaLengkap());
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Ringkasan operasional lapangan, jadwal booking, dan transaksi.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(TEXT_SECONDARY);

        greetPanel.add(title);
        greetPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        greetPanel.add(subtitle);

        // Badge Role + Tanggal Hari Ini
        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 6));
        rightHeader.setOpaque(false);

        JLabel roleBadge = new JLabel(user.getRole());
        roleBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        roleBadge.setForeground(ACCENT_PRIMARY);
        roleBadge.setOpaque(true);
        roleBadge.setBackground(BADGE_BG);
        roleBadge.setBorder(new EmptyBorder(5, 12, 5, 12));

        String tglHariIni = LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", Locale.of("id", "ID")));
        JLabel lblDate = new JLabel(tglHariIni);
        lblDate.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDate.setForeground(TEXT_SECONDARY);

        rightHeader.add(roleBadge);
        rightHeader.add(lblDate);

        header.add(greetPanel, BorderLayout.WEST);
        header.add(rightHeader, BorderLayout.EAST);

        // Konten Tengah
        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setOpaque(false);

        // Bagian Atas: Kartu Ringkasan + Akses Cepat
        JPanel topSection = new JPanel();
        topSection.setOpaque(false);
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));

        JPanel cardsGrid = new JPanel(new GridLayout(1, 3, 18, 0));
        cardsGrid.setOpaque(false);
        cardsGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));

        cardsGrid.add(createStatCard("Total Lapangan", "3 Unit", "Sintetis, Vinyl & Matras"));
        cardsGrid.add(createStatCard("Tarif Sewa", "Mulai Rp 90.000 / jam", "Sesi Siang & Malam"));
        cardsGrid.add(createStatCard("Status Database", "Terhubung", "MySQL • db_futsal"));

        topSection.add(cardsGrid);
        topSection.add(Box.createRigidArea(new Dimension(0, 18)));

        // Panel Akses Cepat
        JPanel quickPanel = new JPanel(new BorderLayout(0, 12));
        quickPanel.setBackground(CARD_BG);
        quickPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
                new EmptyBorder(18, 22, 20, 22)
        ));
        quickPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        JPanel quickHeader = new JPanel();
        quickHeader.setOpaque(false);
        quickHeader.setLayout(new BoxLayout(quickHeader, BoxLayout.Y_AXIS));

        JLabel quickTitle = new JLabel("Akses Cepat");
        quickTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        quickTitle.setForeground(TEXT_PRIMARY);

        JLabel quickSub = new JLabel("Transaksi & Laporan");
        quickSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        quickSub.setForeground(TEXT_SECONDARY);

        quickHeader.add(quickTitle);
        quickHeader.add(quickSub);

        JPanel quickButtons = new JPanel(new GridLayout(1, 4, 14, 0));
        quickButtons.setOpaque(false);

        quickButtons.add(createPrimaryAction("+ Booking Baru", () -> {
            new BookingForm(this).setVisible(true);
            loadRecentBookings();
        }));
        quickButtons.add(createOutlineAction("Pembayaran", () -> {
            new PembayaranForm(this).setVisible(true);
            loadRecentBookings();
        }));
        quickButtons.add(createOutlineAction("Pembatalan", () -> {
            new PembatalanForm(this).setVisible(true);
            loadRecentBookings();
        }));
        quickButtons.add(createOutlineAction("Laporan", () -> new LaporanForm(this).setVisible(true)));

        quickPanel.add(quickHeader, BorderLayout.NORTH);
        quickPanel.add(quickButtons, BorderLayout.CENTER);
        topSection.add(quickPanel);

        // === BAGIAN BAWAH: BOOKING TERBARU HARI INI ===
        JPanel recentCard = new JPanel(new BorderLayout(0, 12));
        recentCard.setBackground(CARD_BG);
        recentCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
                new EmptyBorder(18, 22, 18, 22)
        ));

        JPanel recentHeader = new JPanel(new BorderLayout());
        recentHeader.setOpaque(false);

        JPanel recentTitleWrap = new JPanel();
        recentTitleWrap.setOpaque(false);
        recentTitleWrap.setLayout(new BoxLayout(recentTitleWrap, BoxLayout.Y_AXIS));

        JLabel recentTitle = new JLabel("Booking Terbaru");
        recentTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        recentTitle.setForeground(TEXT_PRIMARY);

        JLabel recentSub = new JLabel("Aktivitas Booking Terbaru");
        recentSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        recentSub.setForeground(TEXT_SECONDARY);

        recentTitleWrap.add(recentTitle);
        recentTitleWrap.add(recentSub);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnRefresh.setForeground(ACCENT_PRIMARY);
        btnRefresh.setBackground(Color.WHITE);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
                new EmptyBorder(5, 14, 5, 14)
        ));
        btnRefresh.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnRefresh.addActionListener(e -> loadRecentBookings());

        recentHeader.add(recentTitleWrap, BorderLayout.WEST);
        recentHeader.add(btnRefresh, BorderLayout.EAST);

        String[] cols = {"ID", "Pelanggan", "Lapangan", "Tanggal Main", "Jam", "Status"};
        recentModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblRecent = new JTable(recentModel);
        tblRecent.setRowHeight(36);
        tblRecent.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblRecent.setShowVerticalLines(false);
        tblRecent.setGridColor(BORDER_SUBTLE);
        tblRecent.setSelectionBackground(new Color(238, 242, 255));
        tblRecent.setSelectionForeground(TEXT_PRIMARY);
        tblRecent.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblRecent.getTableHeader().setForeground(TEXT_SECONDARY);
        tblRecent.getTableHeader().setBackground(new Color(248, 249, 252));
        tblRecent.getTableHeader().setPreferredSize(new Dimension(0, 34));

        // Renderer warna status
        tblRecent.getColumnModel().getColumn(5).setCellRenderer(new StatusBadgeRenderer());

        JScrollPane scrollRecent = new JScrollPane(tblRecent);
        scrollRecent.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE, 1));
        scrollRecent.getViewport().setBackground(Color.WHITE);

        recentCard.add(recentHeader, BorderLayout.NORTH);
        recentCard.add(scrollRecent, BorderLayout.CENTER);

        content.add(topSection, BorderLayout.NORTH);
        content.add(recentCard, BorderLayout.CENTER);

        mainArea.add(header, BorderLayout.NORTH);
        mainArea.add(content, BorderLayout.CENTER);

        root.add(sidebar, BorderLayout.WEST);
        root.add(mainArea, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void loadRecentBookings() {
        recentModel.setRowCount(0);
        String sql = "SELECT b.id_booking, p.nama_pelanggan, l.nama_lapangan, b.tanggal_main, "
                   + "b.jam_mulai, b.jam_selesai, b.status_booking "
                   + "FROM booking b "
                   + "JOIN pelanggan p ON b.id_pelanggan = p.id_pelanggan "
                   + "JOIN lapangan l ON b.id_lapangan = l.id_lapangan "
                   + "ORDER BY b.id_booking DESC LIMIT 8";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                String jamMulai = rs.getString("jam_mulai");
                String jamSelesai = rs.getString("jam_selesai");
                if (jamMulai != null && jamMulai.length() >= 5) jamMulai = jamMulai.substring(0, 5);
                if (jamSelesai != null && jamSelesai.length() >= 5) jamSelesai = jamSelesai.substring(0, 5);

                recentModel.addRow(new Object[]{
                        "#" + rs.getInt("id_booking"),
                        rs.getString("nama_pelanggan"),
                        rs.getString("nama_lapangan"),
                        rs.getString("tanggal_main"),
                        jamMulai + " - " + jamSelesai,
                        rs.getString("status_booking")
                });
            }
        } catch (SQLException e) {
            // Biarkan kosong jika gagal koneksi agar tidak mengganggu UI saat startup
            System.err.println("Gagal memuat booking terbaru: " + e.getMessage());
        }
    }

    private JLabel createSectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lbl.setForeground(SIDEBAR_MUTED);
        lbl.setBorder(new EmptyBorder(0, 10, 6, 0));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JButton createNavButton(String text, Runnable action) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setForeground(SIDEBAR_TEXT);
        btn.setBackground(SIDEBAR_BG);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btn.setBorder(new EmptyBorder(8, 12, 8, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(SIDEBAR_HOVER);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(SIDEBAR_BG);
            }
        });
        btn.addActionListener(e -> action.run());
        return btn;
    }

    private JPanel createStatCard(String label, String value, String desc) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
                new EmptyBorder(16, 20, 16, 20)
        ));

        JLabel lblTitle = new JLabel(label);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTitle.setForeground(TEXT_SECONDARY);

        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 19));
        lblValue.setForeground(TEXT_PRIMARY);

        JLabel lblDesc = new JLabel(desc);
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblDesc.setForeground(TEXT_SECONDARY);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblValue, BorderLayout.CENTER);
        card.add(lblDesc, BorderLayout.SOUTH);
        return card;
    }

    private JButton createPrimaryAction(String text, Runnable action) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(ACCENT_PRIMARY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setPreferredSize(new Dimension(0, 44));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(ACCENT_HOVER);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(ACCENT_PRIMARY);
            }
        });
        btn.addActionListener(e -> action.run());
        return btn;
    }

    private JButton createOutlineAction(String text, Runnable action) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(ACCENT_PRIMARY);
        btn.setBackground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createLineBorder(new Color(214, 220, 236), 1));
        btn.setPreferredSize(new Dimension(0, 44));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(241, 245, 255));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(Color.WHITE);
            }
        });
        btn.addActionListener(e -> action.run());
        return btn;
    }

    // Renderer warna status booking agar rapi seperti badge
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
