package com.futsal.dao;

import com.futsal.model.Pelanggan;
import java.util.List;

public interface PelangganDAO {
    boolean insert(Pelanggan p);
    boolean update(Pelanggan p);
    boolean delete(int idPelanggan);
    List<Pelanggan> getAll();
    List<Pelanggan> search(String keyword);
}