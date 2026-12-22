package com.futsal.dao.impl;

import com.futsal.dao.LapanganDAO;
import com.futsal.model.Lapangan;
import com.futsal.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LapanganDAOImpl implements LapanganDAO {
    @Override
    public boolean insert(Lapangan l) {
        String sql = "INSERT INTO lapangan (nama_lapangan, jenis_rumput) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, l.getNamaLapangan());
            ps.setString(2, l.getJenisRumput());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean update(Lapangan l) {
        String sql = "UPDATE lapangan SET nama_lapangan = ?, jenis_rumput = ? WHERE id_lapangan = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, l.getNamaLapangan());
            ps.setString(2, l.getJenisRumput());
            ps.setInt(3, l.getIdLapangan());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete(int idLapangan) {
        String sql = "DELETE FROM lapangan WHERE id_lapangan = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idLapangan);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Lapangan> getAll() {
        List<Lapangan> list = new ArrayList<>();
        String sql = "SELECT * FROM lapangan ORDER BY id_lapangan ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Lapangan l = new Lapangan();
                l.setIdLapangan(rs.getInt("id_lapangan"));
                l.setNamaLapangan(rs.getString("nama_lapangan"));
                l.setJenisRumput(rs.getString("jenis_rumput"));
                list.add(l);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}