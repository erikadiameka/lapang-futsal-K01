package com.futsal.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Booking {
    private int idBooking;
    private int idPengguna;
    private int idPelanggan;
    private int idLapangan;
    private LocalDate tanggalMain;
    private LocalTime jamMulai;
    private LocalTime jamSelesai;
    private int durasiJam;
    private double totalBayar;
    private String statusBooking;

    public Booking() {}

    public int getIdBooking() { return idBooking; }
    public void setIdBooking(int idBooking) { this.idBooking = idBooking; }

    public int getIdPengguna() { return idPengguna; }
    public void setIdPengguna(int idPengguna) { this.idPengguna = idPengguna; }

    public int getIdPelanggan() { return idPelanggan; }
    public void setIdPelanggan(int idPelanggan) { this.idPelanggan = idPelanggan; }

    public int getIdLapangan() { return idLapangan; }
    public void setIdLapangan(int idLapangan) { this.idLapangan = idLapangan; }

    public LocalDate getTanggalMain() { return tanggalMain; }
    public void setTanggalMain(LocalDate tanggalMain) { this.tanggalMain = tanggalMain; }

    public LocalTime getJamMulai() { return jamMulai; }
    public void setJamMulai(LocalTime jamMulai) { this.jamMulai = jamMulai; }

    public LocalTime getJamSelesai() { return jamSelesai; }
    public void setJamSelesai(LocalTime jamSelesai) { this.jamSelesai = jamSelesai; }

    public int getDurasiJam() { return durasiJam; }
    public void setDurasiJam(int durasiJam) { this.durasiJam = durasiJam; }

    public double getTotalBayar() { return totalBayar; }
    public void setTotalBayar(double totalBayar) { this.totalBayar = totalBayar; }

    public String getStatusBooking() { return statusBooking; }
    public void setStatusBooking(String statusBooking) { this.statusBooking = statusBooking; }
}