package com.futsal.dao.impl;

import com.futsal.dao.BookingDAO;
import com.futsal.model.Booking;
import com.futsal.util.DBConnection;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class BookingDAOImpl implements BookingDAO {
    @Override
    public boolean isJadwalBentrok(int idLapangan, LocalDate tanggal, LocalTime jamMulai, LocalTime jamSelesai) {
        String sql = "SELECT COUNT(*) FROM booking WHERE id_lapangan = ? AND tanggal_main = ? "
                   + "AND status_booking != 'BATAL' AND (jam_mulai < ? AND jam_selesai > ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idLapangan);
            ps.setDate(2, Date.valueOf(tanggal));
            ps.setTime(3, Time.valueOf(jamSelesai));
            ps.setTime(4, Time.valueOf(jamMulai));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return true;
        }
    }

    @Override
    public boolean insert(Booking b) {
        String sql = "INSERT INTO booking (id_pengguna, id_pelanggan, id_lapangan, tanggal_main, jam_mulai, jam_selesai, durasi_jam, total_bayar, status_booking) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, b.getIdPengguna());
            ps.setInt(2, b.getIdPelanggan());
            ps.setInt(3, b.getIdLapangan());
            ps.setDate(4, Date.valueOf(b.getTanggalMain()));
            ps.setTime(5, Time.valueOf(b.getJamMulai()));
            ps.setTime(6, Time.valueOf(b.getJamSelesai()));
            ps.setInt(7, b.getDurasiJam());
            ps.setDouble(8, b.getTotalBayar());
            ps.setString(9, b.getStatusBooking());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean updateStatus(int idBooking, String status) {
        String sql = "UPDATE booking SET status_booking = ? WHERE id_booking = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, idBooking);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Booking> getAll() {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM booking ORDER BY tanggal_main DESC, jam_mulai DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Booking b = new Booking();
                b.setIdBooking(rs.getInt("id_booking"));
                b.setIdPengguna(rs.getInt("id_pengguna"));
                b.setIdPelanggan(rs.getInt("id_pelanggan"));
                b.setIdLapangan(rs.getInt("id_lapangan"));
                b.setTanggalMain(rs.getDate("tanggal_main").toLocalDate());
                b.setJamMulai(rs.getTime("jam_mulai").toLocalTime());
                b.setJamSelesai(rs.getTime("jam_selesai").toLocalTime());
                b.setDurasiJam(rs.getInt("durasi_jam"));
                b.setTotalBayar(rs.getDouble("total_bayar"));
                b.setStatusBooking(rs.getString("status_booking"));
                list.add(b);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}