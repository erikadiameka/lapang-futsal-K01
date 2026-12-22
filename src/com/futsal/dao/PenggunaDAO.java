package com.futsal.dao;

import com.futsal.model.Pengguna;

public interface PenggunaDAO {
    Pengguna login(String username, String passwordHash);
    boolean isUsernameExists(String username);
}
