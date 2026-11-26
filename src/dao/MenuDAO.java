package dao;

import model.Menu;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MenuDAO {

    // READ: ambil semua menu (pakai ResultSet)
    public List<Menu> getAll() throws SQLException {
        List<Menu> list = new ArrayList<>();
        String sql = "SELECT * FROM menu ORDER BY id";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Menu m = new Menu(
                        rs.getInt("id"),
                        rs.getString("nama"),
                        rs.getString("kategori"),
                        rs.getInt("harga"),
                        rs.getInt("stok"));
                list.add(m);
            }
        }
        return list;
    }

    // CREATE: tambah menu (pakai transaction)
    public void insert(Menu m) throws SQLException {
        String sql = "INSERT INTO menu (nama, kategori, harga, stok) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);          // mulai transaction
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, m.getNama());
                ps.setString(2, m.getKategori());
                ps.setInt(3, m.getHarga());
                ps.setInt(4, m.getStok());
                ps.executeUpdate();
                conn.commit();                  // berhasil -> simpan
            } catch (SQLException e) {
                conn.rollback();                // gagal -> batalkan
                throw e;
            }
        }
    }

    // UPDATE: ubah menu (pakai transaction)
    public void update(Menu m) throws SQLException {
        String sql = "UPDATE menu SET nama = ?, kategori = ?, harga = ?, stok = ? WHERE id = ?";

        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, m.getNama());
                ps.setString(2, m.getKategori());
                ps.setInt(3, m.getHarga());
                ps.setInt(4, m.getStok());
                ps.setInt(5, m.getId());
                ps.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // DELETE: hapus menu (pakai transaction)
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM menu WHERE id = ?";

        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                ps.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }
}