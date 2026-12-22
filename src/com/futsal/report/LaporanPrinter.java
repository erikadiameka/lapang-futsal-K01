package com.futsal.report;

import java.awt.print.PrinterException;
import java.text.MessageFormat;
import javax.swing.*;

public class LaporanPrinter {
    public static void cetakTabel(JTable table, String judul, String periode) {
        try {
            MessageFormat header = new MessageFormat(judul + " (" + periode + ")");
            MessageFormat footer = new MessageFormat("Halaman {0,number,integer}");
            boolean selesai = table.print(JTable.PrintMode.FIT_WIDTH, header, footer);
            if (selesai) {
                JOptionPane.showMessageDialog(null, "Laporan berhasil dicetak!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (PrinterException e) {
            JOptionPane.showMessageDialog(null, "Gagal mencetak laporan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}