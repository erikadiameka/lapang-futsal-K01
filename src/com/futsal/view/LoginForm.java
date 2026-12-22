package com.futsal.view;

import com.futsal.dao.PenggunaDAO;
import com.futsal.dao.impl.PenggunaDAOImpl;
import com.futsal.model.Pengguna;
import com.futsal.util.PasswordUtil;
import javax.swing.*;
import java.awt.*;

public class LoginForm extends JFrame {
    private JTextField txtUsername = new JTextField(15);
    private JPasswordField txtPassword = new JPasswordField(15);
    private JButton btnLogin = new JButton("Masuk");
    private PenggunaDAO penggunaDAO = new PenggunaDAOImpl();

    public LoginForm() {
        setTitle("Login - Penyewaan Lapangan Futsal");
        setSize(360, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; add(txtUsername, gbc);
        gbc.gridx = 0; gbc.gridy = 1; add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; add(txtPassword, gbc);
        gbc.gridx = 1; gbc.gridy = 2; add(btnLogin, gbc);

        btnLogin.addActionListener(e -> prosesLogin());
    }

    private void prosesLogin() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword()).trim();
        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan Password wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        btnLogin.setEnabled(false);
        String hashed = PasswordUtil.hashPassword(pass);
        new SwingWorker<Pengguna, Void>() {
            @Override protected Pengguna doInBackground() { return penggunaDAO.login(user, hashed); }
            @Override protected void done() {
                btnLogin.setEnabled(true);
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
