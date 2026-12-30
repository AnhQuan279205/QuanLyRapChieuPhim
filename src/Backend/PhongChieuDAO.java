package Backend;

import database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PhongChieuDAO {

    // Lấy tất cả phòng chiếu
    public List<PhongChieu> getAll() throws SQLException {

        List<PhongChieu> list = new ArrayList<>();

        String sql = "SELECT * FROM PhongChieu ORDER BY MaPhong DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                PhongChieu p = new PhongChieu();

                p.setMaPhong(rs.getInt("MaPhong"));
                p.setTenPhong(rs.getString("TenPhong"));
                p.setLoaiPhong(rs.getString("LoaiPhong"));
                p.setSoLuongGhe(rs.getInt("SoLuongGhe"));
                p.setTrangThai(rs.getString("TrangThai"));

                list.add(p);
            }
        }

        return list;
    }

    // Lấy phòng theo mã
    public PhongChieu getById(int maPhong) throws SQLException {

        String sql = "SELECT * FROM PhongChieu WHERE MaPhong = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maPhong);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new PhongChieu(
                        rs.getInt("MaPhong"),
                        rs.getString("TenPhong"),
                        rs.getString("LoaiPhong"),
                        rs.getInt("SoLuongGhe"),
                        rs.getString("TrangThai")
                    );
                }
            }
        }

        return null;
    }

    // Thêm phòng chiếu
    public boolean insert(PhongChieu p) throws SQLException {

        String sql = "INSERT INTO PhongChieu "
                + "(TenPhong, LoaiPhong, SoLuongGhe, TrangThai) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getTenPhong());
            ps.setString(2, p.getLoaiPhong());
            ps.setInt(3, p.getSoLuongGhe());
            ps.setString(4, p.getTrangThai());

            return ps.executeUpdate() > 0;
        }
    }

    // Cập nhật phòng chiếu
    public boolean update(PhongChieu p) throws SQLException {

        String sql = "UPDATE PhongChieu SET "
                + "TenPhong = ?, "
                + "LoaiPhong = ?, "
                + "SoLuongGhe = ?, "
                + "TrangThai = ? "
                + "WHERE MaPhong = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getTenPhong());
            ps.setString(2, p.getLoaiPhong());
            ps.setInt(3, p.getSoLuongGhe());
            ps.setString(4, p.getTrangThai());
            ps.setInt(5, p.getMaPhong());

            return ps.executeUpdate() > 0;
        }
    }

    // Xóa phòng chiếu
    public boolean delete(int maPhong) throws SQLException {

        String sql = "DELETE FROM PhongChieu WHERE MaPhong = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maPhong);

            return ps.executeUpdate() > 0;
        }
    }

    // Tìm kiếm phòng chiếu
    public List<PhongChieu> search(String keyword) throws SQLException {

        List<PhongChieu> list = new ArrayList<>();

        String sql = "SELECT * FROM PhongChieu "
                + "WHERE TenPhong LIKE ? "
                + "OR LoaiPhong LIKE ? "
                + "OR TrangThai LIKE ? "
                + "ORDER BY MaPhong DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String key = "%" + keyword + "%";

            ps.setString(1, key);
            ps.setString(2, key);
            ps.setString(3, key);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    PhongChieu p = new PhongChieu();

                    p.setMaPhong(rs.getInt("MaPhong"));
                    p.setTenPhong(rs.getString("TenPhong"));
                    p.setLoaiPhong(rs.getString("LoaiPhong"));
                    p.setSoLuongGhe(rs.getInt("SoLuongGhe"));
                    p.setTrangThai(rs.getString("TrangThai"));

                    list.add(p);
                }
            }
        }

        return list;
    }
}