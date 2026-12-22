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

        // Menu Pelanggan (sudah terhubung ke PelangganForm)
        JMenuItem itemPelanggan = new JMenuItem("Pelanggan");
        itemPelanggan.addActionListener(e -> new PelangganForm(this).setVisible(true));
        menuMaster.add(itemPelanggan);

        // Menu Lapangan (khusus ADMIN, sudah terhubung ke LapanganForm)
        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            JMenuItem itemLapangan = new JMenuItem("Lapangan");
            itemLapangan.addActionListener(e -> new LapanganForm(this).setVisible(true));
            menuMaster.add(itemLapangan);
        }

        // Menu Transaksi
        JMenuItem itemBooking = new JMenuItem("Booking Lapangan");
        JMenuItem itemPembayaran = new JMenuItem("Pembayaran");
        JMenuItem itemPembatalan = new JMenuItem("Pembatalan");
        menuTransaksi.add(itemBooking);
        menuTransaksi.add(itemPembayaran);
        menuTransaksi.add(itemPembatalan);

        // Menu Laporan
        JMenuItem itemLaporan = new JMenuItem("Laporan Pendapatan");
        menuLaporan.add(itemLaporan);

        menuBar.add(menuMaster);
        menuBar.add(menuTransaksi);
        menuBar.add(menuLaporan);
        setJMenuBar(menuBar);

        JLabel welcome = new JLabel("Selamat datang, " + user.getNamaLengkap() + " [" + user.getRole() + "]", SwingConstants.CENTER);
        welcome.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(welcome, BorderLayout.CENTER);
    }
}
