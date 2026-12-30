package com.futsal.view;

import com.futsal.model.Pengguna;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainFrame extends JFrame {
    private final Pengguna user;

    // Palet warna modern (Tema Lapangan Futsal)
    private static final Color SIDEBAR_BG = new Color(15, 23, 42);      // Dark Navy
    private static final Color SIDEBAR_HOVER = new Color(30, 41, 59);   // Slate
    private static final Color ACCENT_GREEN = new Color(22, 163, 74);   // Emerald Green
    private static final Color CONTENT_BG = new Color(241, 245, 249);   // Light Gray
    private static final Color CARD_BG = Color.WHITE;
    private static final Color TEXT_DARK = new Color(15, 23, 42);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);

    public MainFrame(Pengguna user) {
        this.user = user;
        setTitle("Dashboard - Penyewaan Lapangan Futsal (" + user.getRole() + ")");
        setSize(1024, 640);
        setMinimumSize(new Dimension(900, 560));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(CONTENT_BG);

        // === 1. SIDEBAR KIRI ===
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(20, 15, 20, 15));

        JLabel brand = new JLabel("FUTSAL K01");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 20));
        brand.setForeground(Color.WHITE);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subBrand = new JLabel("Sistem Penyewaan Lapangan");
        subBrand.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subBrand.setForeground(new Color(148, 163, 184));
        subBrand.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(brand);
        sidebar.add(Box.createRigidArea(new Dimension(0, 4)));
        sidebar.add(subBrand);
        sidebar.add(Box.createRigidArea(new Dimension(0, 28)));

        sidebar.add(createSectionLabel("DATA MASTER"));
        sidebar.add(createNavButton("Data Lapangan", () -> new LapanganForm(this).setVisible(true)));
        sidebar.add(createNavButton("Data Pelanggan", () -> new PelangganForm(this).setVisible(true)));
        sidebar.add(Box.createRigidArea(new Dimension(0, 16)));

        sidebar.add(createSectionLabel("TRANSAKSI"));
        sidebar.add(createNavButton("Booking Lapangan", () -> new BookingForm(this).setVisible(true)));
        sidebar.add(createNavButton("Pembayaran", () -> new PembayaranForm(this).setVisible(true)));
        sidebar.add(createNavButton("Pembatalan", () -> new PembatalanForm(this).setVisible(true)));
        sidebar.add(Box.createRigidArea(new Dimension(0, 16)));

        sidebar.add(createSectionLabel("LAPORAN"));
        sidebar.add(createNavButton("Laporan Transaksi", () -> new LaporanForm(this).setVisible(true)));

        sidebar.add(Box.createVerticalGlue());

        JButton btnLogout = createNavButton("Keluar (Logout)", () -> {
            int confirm = JOptionPane.showConfirmDialog(
                    this, "Yakin ingin keluar dari aplikasi?", "Konfirmasi Logout",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new LoginForm().setVisible(true);
            }
        });
        btnLogout.setBackground(new Color(185, 28, 28));
        sidebar.add(btnLogout);

        // === 2. AREA UTAMA (KANAN) ===
        JPanel mainArea = new JPanel(new BorderLayout(0, 20));
        mainArea.setBackground(CONTENT_BG);
        mainArea.setBorder(new EmptyBorder(24, 28, 24, 28));

        // Header Atas
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel greetPanel = new JPanel();
        greetPanel.setOpaque(false);
        greetPanel.setLayout(new BoxLayout(greetPanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Selamat datang, " + user.getNamaLengkap());
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(TEXT_DARK);

        JLabel subtitle = new JLabel("Kelola jadwal lapangan, transaksi booking, pembayaran, dan laporan di satu tempat.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(TEXT_MUTED);

        greetPanel.add(title);
        greetPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        greetPanel.add(subtitle);

        JLabel roleBadge = new JLabel("  " + user.getRole() + "  ");
        roleBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        roleBadge.setForeground(Color.WHITE);
        roleBadge.setOpaque(true);
        roleBadge.setBackground(ACCENT_GREEN);
        roleBadge.setBorder(new EmptyBorder(6, 12, 6, 12));

        JPanel badgeWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        badgeWrapper.setOpaque(false);
        badgeWrapper.add(roleBadge);

        header.add(greetPanel, BorderLayout.WEST);
        header.add(badgeWrapper, BorderLayout.EAST);

        // Panel Konten Tengah
        JPanel centerContent = new JPanel();
        centerContent.setOpaque(false);
        centerContent.setLayout(new BoxLayout(centerContent, BoxLayout.Y_AXIS));

        // Baris 1: Kartu Ringkasan (KPI Cards)
        JPanel cardsGrid = new JPanel(new GridLayout(1, 3, 16, 0));
        cardsGrid.setOpaque(false);
        cardsGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));

        cardsGrid.add(createStatCard("Total Lapangan", "3 Lapangan", "Sintetis, Vinyl, Matras", new Color(22, 163, 74)));
        cardsGrid.add(createStatCard("Sesi Tarif", "Siang & Malam", "Mulai Rp 90.000 / jam", new Color(37, 99, 235)));
        cardsGrid.add(createStatCard("Status Sistem", "Online", "Terhubung ke db_futsal", new Color(124, 58, 237)));

        centerContent.add(cardsGrid);
        centerContent.add(Box.createRigidArea(new Dimension(0, 22)));

        // Baris 2: Panel Akses Cepat (Quick Actions)
        JPanel quickPanel = new JPanel(new BorderLayout(0, 12));
        quickPanel.setBackground(CARD_BG);
        quickPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                new EmptyBorder(20, 22, 22, 22)
        ));
        quickPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 170));

        JLabel quickTitle = new JLabel("Akses Cepat Transaksi & Laporan");
        quickTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        quickTitle.setForeground(TEXT_DARK);

        JPanel quickButtons = new JPanel(new GridLayout(1, 4, 12, 0));
        quickButtons.setOpaque(false);

        quickButtons.add(createQuickCard("Booking Baru", new Color(22, 163, 74),
                () -> new BookingForm(this).setVisible(true)));
        quickButtons.add(createQuickCard("Pembayaran", new Color(37, 99, 235),
                () -> new PembayaranForm(this).setVisible(true)));
        quickButtons.add(createQuickCard("Pembatalan", new Color(220, 38, 38),
                () -> new PembatalanForm(this).setVisible(true)));
        quickButtons.add(createQuickCard("Cetak Laporan", new Color(71, 85, 105),
                () -> new LaporanForm(this).setVisible(true)));

        quickPanel.add(quickTitle, BorderLayout.NORTH);
        quickPanel.add(quickButtons, BorderLayout.CENTER);

        centerContent.add(quickPanel);
        centerContent.add(Box.createVerticalGlue());

        mainArea.add(header, BorderLayout.NORTH);
        mainArea.add(centerContent, BorderLayout.CENTER);

        root.add(sidebar, BorderLayout.WEST);
        root.add(mainArea, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JLabel createSectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lbl.setForeground(new Color(148, 163, 184));
        lbl.setBorder(new EmptyBorder(0, 6, 6, 0));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JButton createNavButton(String text, Runnable action) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(SIDEBAR_HOVER);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btn.setBorder(new EmptyBorder(8, 12, 8, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addActionListener(e -> action.run());
        return btn;
    }

    private JPanel createStatCard(String label, String value, String desc, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                        new EmptyBorder(16, 18, 16, 18)
                )
        ));

        JLabel lblTitle = new JLabel(label);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTitle.setForeground(TEXT_MUTED);

        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblValue.setForeground(TEXT_DARK);

        JLabel lblDesc = new JLabel(desc);
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblDesc.setForeground(TEXT_MUTED);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblValue, BorderLayout.CENTER);
        card.add(lblDesc, BorderLayout.SOUTH);
        return card;
    }

    private JButton createQuickCard(String text, Color bg, Runnable action) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(0, 68));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> action.run());
        return btn;
    }
}