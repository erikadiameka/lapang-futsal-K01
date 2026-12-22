package com.futsal.view;

import com.futsal.model.Pengguna;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private Pengguna currentUser;

    public MainFrame(Pengguna user) {
        this.currentUser = user;
        setTitle("Dashboard - Penyewaan Lapangan Futsal (" + user.getRole() + ")");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JMenuBar menuBar = new JMenuBar();
        JMenu menuMaster = new JMenu("Data Master");
        JMenu menuTransaksi = new JMenu("Transaksi");
        JMenu menuLaporan = new JMenu("Laporan");

        menuMaster.add(new JMenuItem("Pelanggan"));
        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            menuMaster.add(new JMenuItem("Lapangan"));
        }
        menuTransaksi.add(new JMenuItem("Booking Lapangan"));
        menuTransaksi.add(new JMenuItem("Pembayaran"));
        menuTransaksi.add(new JMenuItem("Pembatalan"));
        menuLaporan.add(new JMenuItem("Laporan Pendapatan"));

        menuBar.add(menuMaster);
        menuBar.add(menuTransaksi);
        menuBar.add(menuLaporan);
        setJMenuBar(menuBar);

        JLabel welcome = new JLabel("Selamat datang, " + user.getNamaLengkap() + " [" + user.getRole() + "]", SwingConstants.CENTER);
        welcome.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(welcome, BorderLayout.CENTER);
    }
}
