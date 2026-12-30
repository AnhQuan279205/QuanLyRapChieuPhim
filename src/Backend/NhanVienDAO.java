package Backend;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import database.DatabaseConnection;

public class NhanVienDAO {

    // Lấy toàn bộ danh sách nhân viên
    public List<NhanVien> getAll() {

        List<NhanVien> list = new ArrayList<>();

        String sql = "SELECT * FROM NhanVien ORDER BY MaNhanVien DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSet(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // Tìm kiếm nhân viên
    public List<NhanVien> search(String keyword) {

        List<NhanVien> list = new ArrayList<>();

        String sql = """
            SELECT * FROM NhanVien
            WHERE CAST(MaNhanVien AS NVARCHAR) LIKE ?
               OR HoTen LIKE ?
               OR SoDienThoai LIKE ?
               OR Email LIKE ?
               OR ChucVu LIKE ?
               OR DiaChi LIKE ?
            ORDER BY MaNhanVien DESC
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String value = "%" + keyword + "%";

            for (int i = 1; i <= 6; i++) {
                ps.setString(i, value);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // Lấy nhân viên theo mã
    public NhanVien getById(int maNhanVien) {

        String sql = "SELECT * FROM NhanVien WHERE MaNhanVien = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maNhanVien);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Thêm nhân viên
    public boolean insert(NhanVien nv) {

        String sql = """
            INSERT INTO NhanVien
            (HoTen, GioiTinh, NgaySinh, SoDienThoai,
             Email, DiaChi, ChucVu, NgayVaoLam, TrangThai)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nv.getHoTen());
            ps.setString(2, nv.getGioiTinh());
            setDate(ps, 3, nv.getNgaySinh());
            ps.setString(4, nv.getSoDienThoai());
            ps.setString(5, nv.getEmail());
            ps.setString(6, nv.getDiaChi());
            ps.setString(7, nv.getChucVu());
            setDate(ps, 8, nv.getNgayVaoLam());
            ps.setString(9, nv.getTrangThai());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Cập nhật nhân viên
    public boolean update(NhanVien nv) {

        String sql = """
            UPDATE NhanVien SET
                HoTen = ?,
                GioiTinh = ?,
                NgaySinh = ?,
                SoDienThoai = ?,
                Email = ?,
                DiaChi = ?,
                ChucVu = ?,
                NgayVaoLam = ?,
                TrangThai = ?
            WHERE MaNhanVien = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nv.getHoTen());
            ps.setString(2, nv.getGioiTinh());
            setDate(ps, 3, nv.getNgaySinh());
            ps.setString(4, nv.getSoDienThoai());
            ps.setString(5, nv.getEmail());
            ps.setString(6, nv.getDiaChi());
            ps.setString(7, nv.getChucVu());
            setDate(ps, 8, nv.getNgayVaoLam());
            ps.setString(9, nv.getTrangThai());
            ps.setInt(10, nv.getMaNhanVien());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Xóa nhân viên
    public boolean delete(int maNhanVien) {

        String sql = "DELETE FROM NhanVien WHERE MaNhanVien = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maNhanVien);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Đếm nhân viên theo trạng thái
    public int countByStatus(String trangThai) {

        String sql = "SELECT COUNT(*) FROM NhanVien WHERE TrangThai = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, trangThai);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    // Chuyển dữ liệu SQL thành đối tượng NhanVien
    private NhanVien mapResultSet(ResultSet rs) throws SQLException {

        NhanVien nv = new NhanVien();

        nv.setMaNhanVien(rs.getInt("MaNhanVien"));
        nv.setHoTen(rs.getString("HoTen"));
        nv.setGioiTinh(rs.getString("GioiTinh"));

        Date ngaySinh = rs.getDate("NgaySinh");
        if (ngaySinh != null) {
            nv.setNgaySinh(ngaySinh.toLocalDate());
        }

        nv.setSoDienThoai(rs.getString("SoDienThoai"));
        nv.setEmail(rs.getString("Email"));
        nv.setDiaChi(rs.getString("DiaChi"));
        nv.setChucVu(rs.getString("ChucVu"));

        Date ngayVaoLam = rs.getDate("NgayVaoLam");
        if (ngayVaoLam != null) {
            nv.setNgayVaoLam(ngayVaoLam.toLocalDate());
        }

        nv.setTrangThai(rs.getString("TrangThai"));

        return nv;
    }

    private void setDate(PreparedStatement ps, int index,
                         java.time.LocalDate date) throws SQLException {

        if (date == null) {
            ps.setNull(index, Types.DATE);
        } else {
            ps.setDate(index, Date.valueOf(date));
        }
    }
}