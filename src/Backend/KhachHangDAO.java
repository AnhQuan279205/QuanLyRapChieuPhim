package Backend;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import database.DatabaseConnection;

public class KhachHangDAO {

    // LAY TAT CA KHACH HANG
    public List<KhachHang> getAll() {

        List<KhachHang> list = new ArrayList<>();

        String sql = "SELECT * FROM KhachHang ORDER BY MaKhachHang DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                KhachHang kh = new KhachHang();

                kh.setMaKhachHang(rs.getInt("MaKhachHang"));
                kh.setHoTen(rs.getString("HoTen"));
                kh.setSoDienThoai(rs.getString("SoDienThoai"));
                kh.setEmail(rs.getString("Email"));
                kh.setNgaySinh(rs.getDate("NgaySinh"));
                kh.setGioiTinh(rs.getString("GioiTinh"));
                kh.setDiaChi(rs.getString("DiaChi"));
                kh.setNgayDangKy(rs.getDate("NgayDangKy"));

                list.add(kh);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // TIM KIEM KHACH HANG
    public List<KhachHang> search(String keyword) {

        List<KhachHang> list = new ArrayList<>();

        String sql = """
            SELECT * FROM KhachHang
            WHERE CAST(MaKhachHang AS VARCHAR(20)) LIKE ?
               OR HoTen LIKE ?
               OR SoDienThoai LIKE ?
            ORDER BY MaKhachHang DESC
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String value = "%" + keyword.trim() + "%";

            ps.setString(1, value);
            ps.setString(2, value);
            ps.setString(3, value);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    KhachHang kh = new KhachHang();

                    kh.setMaKhachHang(rs.getInt("MaKhachHang"));
                    kh.setHoTen(rs.getString("HoTen"));
                    kh.setSoDienThoai(rs.getString("SoDienThoai"));
                    kh.setEmail(rs.getString("Email"));
                    kh.setNgaySinh(rs.getDate("NgaySinh"));
                    kh.setGioiTinh(rs.getString("GioiTinh"));
                    kh.setDiaChi(rs.getString("DiaChi"));
                    kh.setNgayDangKy(rs.getDate("NgayDangKy"));

                    list.add(kh);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // THEM KHACH HANG
    public boolean insert(KhachHang kh) {

        String sql = """
            INSERT INTO KhachHang
            (HoTen, SoDienThoai, Email, NgaySinh,
             GioiTinh, DiaChi)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kh.getHoTen());
            ps.setString(2, kh.getSoDienThoai());
            ps.setString(3, kh.getEmail());
            ps.setDate(4, kh.getNgaySinh());
            ps.setString(5, kh.getGioiTinh());
            ps.setString(6, kh.getDiaChi());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // CAP NHAT KHACH HANG
    public boolean update(KhachHang kh) {

        String sql = """
            UPDATE KhachHang
            SET HoTen = ?,
                SoDienThoai = ?,
                Email = ?,
                NgaySinh = ?,
                GioiTinh = ?,
                DiaChi = ?
            WHERE MaKhachHang = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kh.getHoTen());
            ps.setString(2, kh.getSoDienThoai());
            ps.setString(3, kh.getEmail());
            ps.setDate(4, kh.getNgaySinh());
            ps.setString(5, kh.getGioiTinh());
            ps.setString(6, kh.getDiaChi());
            ps.setInt(7, kh.getMaKhachHang());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // XOA KHACH HANG
    public boolean delete(int maKhachHang) {

        String sql = "DELETE FROM KhachHang WHERE MaKhachHang = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maKhachHang);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // DEM TONG SO KHACH HANG
    public int count() {

        String sql = "SELECT COUNT(*) FROM KhachHang";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }
}