package mybengkel.dao;

import java.sql.SQLException;
import java.util.List;

import mybengkel.util.DataDuplikatException;

/** Kontrak CRUD generik yang dipakai ulang oleh seluruh DAO (F5). */
public interface Dao<T> {

    void simpan(T obj) throws SQLException, DataDuplikatException;

    void ubah(T obj) throws SQLException, DataDuplikatException;

    void hapus(int id) throws SQLException;

    List<T> cariSemua() throws SQLException;
}
