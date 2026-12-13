Java
package com.futsal.view;

import javax.swing.SwingUtilities;

public class MainApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            System.out.println("Aplikasi Penyewaan Lapangan Futsal siap dijalankan.");
        });
    }
}