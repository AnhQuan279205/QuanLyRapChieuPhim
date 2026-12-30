package Backend;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import database.DatabaseConnection;

public class TheLoaiDAO {

    // Lấy danh sách thể loại
    public List<TheLoai> getAll() throws SQLException {

        List<TheLoai> list = new ArrayList<>();

        String sql = "SELECT * FROM TheLoai";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                TheLoai tl = new TheLoai();

                tl.setMaTheLoai(rs.getInt("MaTheLoai"));
                tl.setTenTheLoai(rs.getString("TenTheLoai"));
                tl.setMoTa(rs.getString("MoTa"));

                list.add(tl);
            }
        }

        return list;
    }

    // Lấy thể loại theo mã
    public TheLoai getById(int maTheLoai) throws SQLException {

        String sql = "SELECT * FROM TheLoai WHERE MaTheLoai = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maTheLoai);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new TheLoai(
                    rs.getInt("MaTheLoai"),
                    rs.getString("TenTheLoai"),
                    rs.getString("MoTa")
                );
            }
        }

        return null;
    }

    // Thêm thể loại
    public boolean insert(TheLoai tl) throws SQLException {

        String sql = "INSERT INTO TheLoai (TenTheLoai, MoTa) VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tl.getTenTheLoai());
            ps.setString(2, tl.getMoTa());

            return ps.executeUpdate() > 0;
        }
    }

    // Sửa thể loại
    public boolean update(TheLoai tl) throws SQLException {

        String sql = "UPDATE TheLoai SET TenTheLoai = ?, MoTa = ? WHERE MaTheLoai = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tl.getTenTheLoai());
            ps.setString(2, tl.getMoTa());
            ps.setInt(3, tl.getMaTheLoai());

            return ps.executeUpdate() > 0;
        }
    }

    // Xóa thể loại
    public boolean delete(int maTheLoai) throws SQLException {

        String sql = "DELETE FROM TheLoai WHERE MaTheLoai = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maTheLoai);

            return ps.executeUpdate() > 0;
        }
    }

    // Tìm kiếm thể loại
    public List<TheLoai> search(String keyword) throws SQLException {

        List<TheLoai> list = new ArrayList<>();

        String sql = "SELECT * FROM TheLoai WHERE TenTheLoai LIKE ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                TheLoai tl = new TheLoai();

                tl.setMaTheLoai(rs.getInt("MaTheLoai"));
                tl.setTenTheLoai(rs.getString("TenTheLoai"));
                tl.setMoTa(rs.getString("MoTa"));

                list.add(tl);
            }
        }

        return list;
    }
}