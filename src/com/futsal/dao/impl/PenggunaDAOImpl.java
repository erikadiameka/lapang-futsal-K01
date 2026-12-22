package com.futsal.dao.impl;

import com.futsal.dao.PenggunaDAO;
import com.futsal.model.Pengguna;
import com.futsal.util.DBConnection;
import java.sql.*;

public class PenggunaDAOImpl implements PenggunaDAO {
    @Override
    public Pengguna login(String username, String passwordHash) {
        String sql = "SELECT * FROM pengguna WHERE username = ? AND password_hash = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Pengguna p = new Pengguna();
                    p.setIdPengguna(rs.getInt("id_pengguna"));
                    p.setUsername(rs.getString("username"));
                    p.setNamaLengkap(rs.getString("nama_lengkap"));
                    p.setRole(rs.getString("role"));
                    return p;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean isUsernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM pengguna WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
