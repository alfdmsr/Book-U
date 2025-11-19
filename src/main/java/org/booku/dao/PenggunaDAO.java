package org.booku.dao;

import org.booku.model.Pengguna;

public interface PenggunaDAO {

    // ini untuk mencari pengguna berdsarkan username
    Pengguna findByUsername(String username);
}
