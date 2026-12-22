package com.futsal.dao;

import com.futsal.model.Lapangan;
import java.util.List;

public interface LapanganDAO {
    boolean insert(Lapangan l);
    boolean update(Lapangan l);
    boolean delete(int idLapangan);
    List<Lapangan> getAll();
}