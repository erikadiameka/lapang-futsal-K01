
package com.futsal.model;

public class Pengguna {
    private int idPengguna;
    private String username;
    private String namaLengkap;
    private String role;

    public Pengguna() {}

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}