package com.futsal.view;

import com.futsal.dao.PenggunaDAO;
import com.futsal.dao.impl.PenggunaDAOImpl;
import com.futsal.model.Pengguna;
import com.futsal.util.PasswordUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class LoginForm extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private final PenggunaDAO penggunaDAO = new PenggunaDAOImpl();

    // Palet Midnight Indigo (Sama dengan MainFrame & seluruh form)
    private static final Color SIDEBAR_BG     = new Color(30, 34, 53);      // #1E2235
    private static final Color SIDEBAR_MUTED  = new Color(138, 148, 173);
    private static final Color BG_MAIN        = new Color(244, 245, 249);   // #F4F5F9
    private static final Color CARD_BG        = Color.WHITE;
    private static final Color BORDER_SUBTLE  = new Color(226, 229, 241);   // #E2E5F1
    private static final Color TEXT_PRIMARY   = new Color(30, 34, 53);
    private static final Color TEXT_SECONDARY = new Color(100, 116, 139);
    private static final Color ACCENT_PRIMARY = new Color(59, 91, 219);     // #3B5BDB
    private static final Color ACCENT_HOVER   = new Color(47, 75, 191);

    public LoginForm() {
        setTitle("FUTSAL ARENA — Masuk ke Sistem");
        setSize(760, 440);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new GridLayout(1, 2));
        root.setBackground(BG_MAIN);

        // === PANEL KIRI: BRANDING ===
        JPanel leftPanel = new JPanel();
        leftPanel.setBackground(SIDEBAR_BG);
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(new EmptyBorder(48, 38, 40, 38));

        JLabel brand = new JLabel("FUTSAL ARENA");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 24));
        brand.setForeground(Color.WHITE);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel tagline = new JLabel("Manajemen Penyewaan");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tagline.setForeground(SIDEBAR_MUTED);
        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel divider = new JPanel();
        divider.setBackground(ACCENT_PRIMARY);
        divider.setMaximumSize(new Dimension(44, 3));
        divider.setPreferredSize(new Dimension(44, 3));
        divider.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel desc = new JLabel("<html><div style='width:220px;line-height:1.5;'>"
                + "Kelola jadwal lapangan, data pelanggan, transaksi booking, pembayaran, dan laporan operasional dalam satu aplikasi."
                + "</div></html>");
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        desc.setForeground(new Color(180, 189, 210));
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel footer = new JLabel("Sistem Operasional Kasir & Admin");
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footer.setForeground(SIDEBAR_MUTED);
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);

        leftPanel.add(Box.createVerticalGlue());
        leftPanel.add(brand);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        leftPanel.add(tagline);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        leftPanel.add(divider);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 18)));
        leftPanel.add(desc);
        leftPanel.add(Box.createVerticalGlue());
        leftPanel.add(footer);

        // === PANEL KANAN: FORM LOGIN ===
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(CARD_BG);
        rightPanel.setBorder(new EmptyBorder(36, 40, 36, 40));

        JPanel formWrap = new JPanel();
        formWrap.setOpaque(false);
        formWrap.setLayout(new BoxLayout(formWrap, BoxLayout.Y_AXIS));
        formWrap.setPreferredSize(new Dimension(280, 270));

        JLabel title = new JLabel("Masuk");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Silakan masuk menggunakan akun Anda.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUser.setForeground(TEXT_PRIMARY);
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtUsername = new JTextField();
        styleInputField(txtUsername);

        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPass.setForeground(TEXT_PRIMARY);
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtPassword = new JPasswordField();
        styleInputField(txtPassword);

        btnLogin = new JButton("Masuk");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setBackground(ACCENT_PRIMARY);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setOpaque(true);
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnLogin.setPreferredSize(new Dimension(280, 40));
        btnLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogin.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btnLogin.isEnabled()) btnLogin.setBackground(ACCENT_HOVER);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (btnLogin.isEnabled()) btnLogin.setBackground(ACCENT_PRIMARY);
            }
        });
        btnLogin.addActionListener(e -> prosesLogin());

        formWrap.add(title);
        formWrap.add(Box.createRigidArea(new Dimension(0, 4)));
        formWrap.add(subtitle);
        formWrap.add(Box.createRigidArea(new Dimension(0, 26)));
        formWrap.add(lblUser);
        formWrap.add(Box.createRigidArea(new Dimension(0, 6)));
        formWrap.add(txtUsername);
        formWrap.add(Box.createRigidArea(new Dimension(0, 14)));
        formWrap.add(lblPass);
        formWrap.add(Box.createRigidArea(new Dimension(0, 6)));
        formWrap.add(txtPassword);
        formWrap.add(Box.createRigidArea(new Dimension(0, 24)));
        formWrap.add(btnLogin);

        rightPanel.add(formWrap);

        root.add(leftPanel);
        root.add(rightPanel);
        setContentPane(root);

        // Enter langsung submit login
        getRootPane().setDefaultButton(btnLogin);
    }

    private void styleInputField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(Color.WHITE);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setPreferredSize(new Dimension(280, 38));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
                new EmptyBorder(6, 12, 6, 12)
        ));
    }

    private void prosesLogin() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword()).trim();
        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan Password wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        btnLogin.setEnabled(false);
        btnLogin.setText("Memproses...");
        String hashed = PasswordUtil.hashPassword(pass);

        new SwingWorker<Pengguna, Void>() {
            @Override
            protected Pengguna doInBackground() {
                return penggunaDAO.login(user, hashed);
            }

            @Override
            protected void done() {
                btnLogin.setEnabled(true);
                btnLogin.setText("Masuk");
                try {
                    Pengguna p = get();
                    if (p != null) {
                        dispose();
                        new MainFrame(p).setVisible(true);
                    } else {
                        JOptionPane.showMessageDialog(LoginForm.this, "Username atau Password salah!", "Gagal", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(LoginForm.this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}
