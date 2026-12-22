package com.futsal.dao;

import com.futsal.model.Booking;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface BookingDAO {
    boolean isJadwalBentrok(int idLapangan, LocalDate tanggal, LocalTime jamMulai, LocalTime jamSelesai);
    boolean insert(Booking b);
    boolean updateStatus(int idBooking, String status);
    List<Booking> getAll();
}