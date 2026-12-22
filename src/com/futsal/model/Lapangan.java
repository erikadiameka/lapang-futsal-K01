package com.futsal.model;

public class Lapangan {
    private int idLapangan;
    private String namaLapangan;
    private String jenisRumput;

    public Lapangan() {}

    public int getIdLapangan() { return idLapangan; }
    public void setIdLapangan(int idLapangan) { this.idLapangan = idLapangan; }

    public String getNamaLapangan() { return namaLapangan; }
    public void setNamaLapangan(String namaLapangan) { this.namaLapangan = namaLapangan; }

    public String getJenisRumput() { return jenisRumput; }
    public void setJenisRumput(String jenisRumput) { this.jenisRumput = jenisRumput; }
}
