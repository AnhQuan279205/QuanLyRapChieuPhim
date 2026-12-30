package Backend;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;

import java.util.ArrayList;
import java.util.List;

import database.DatabaseConnection;

public class PhimBackend {

    // LẤY DANH SÁCH PHIM
    public List<Phim> getAll() {

        List<Phim> list = new ArrayList<Phim>();

        String sql = "SELECT * FROM Phim ORDER BY MaPhim DESC";

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {
                list.add(readPhim(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // LẤY THÔNG TIN MỘT PHIM
    public Phim getById(int maPhim) {

        String sql = "SELECT * FROM Phim WHERE MaPhim = ?";

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setInt(1, maPhim);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return readPhim(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // THÊM PHIM
    public boolean insert(Phim p) {

        String sql =
            "INSERT INTO Phim "
            + "(TenPhim, DaoDien, DienVien, ThoiLuong, "
            + "NgayKhoiChieu, NgayKetThuc, NgonNgu, "
            + "DoTuoi, MoTa, TrangThai, HinhAnh) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            setParameters(ps, p);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // CẬP NHẬT PHIM
    public boolean update(Phim p) {

        String sql =
            "UPDATE Phim SET "
            + "TenPhim = ?, "
            + "DaoDien = ?, "
            + "DienVien = ?, "
            + "ThoiLuong = ?, "
            + "NgayKhoiChieu = ?, "
            + "NgayKetThuc = ?, "
            + "NgonNgu = ?, "
            + "DoTuoi = ?, "
            + "MoTa = ?, "
            + "TrangThai = ?, "
            + "HinhAnh = ? "
            + "WHERE MaPhim = ?";

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            setParameters(ps, p);
            ps.setInt(12, p.getMaPhim());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // XÓA PHIM
    public boolean delete(int maPhim) {

        String sql = "DELETE FROM Phim WHERE MaPhim = ?";

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setInt(1, maPhim);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // TÌM KIẾM PHIM
    public List<Phim> search(String keyword) {

        List<Phim> list = new ArrayList<Phim>();

        String sql =
            "SELECT * FROM Phim "
            + "WHERE TenPhim LIKE ? "
            + "OR DaoDien LIKE ? "
            + "OR DienVien LIKE ? "
            + "ORDER BY MaPhim DESC";

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            String key = "%" + keyword + "%";

            ps.setString(1, key);
            ps.setString(2, key);
            ps.setString(3, key);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    list.add(readPhim(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // ĐỌC DỮ LIỆU TỪ RESULTSET
    private Phim readPhim(ResultSet rs) throws SQLException {

        Phim p = new Phim();

        p.setMaPhim(rs.getInt("MaPhim"));
        p.setTenPhim(rs.getString("TenPhim"));
        p.setDaoDien(rs.getString("DaoDien"));
        p.setDienVien(rs.getString("DienVien"));
        p.setThoiLuong(rs.getInt("ThoiLuong"));

        Date ngayBD = rs.getDate("NgayKhoiChieu");
        Date ngayKT = rs.getDate("NgayKetThuc");

        p.setNgayKhoiChieu(
            ngayBD == null ? "" : ngayBD.toString()
        );

        p.setNgayKetThuc(
            ngayKT == null ? "" : ngayKT.toString()
        );

        p.setNgonNgu(rs.getString("NgonNgu"));
        p.setDoTuoi(rs.getString("DoTuoi"));
        p.setMoTa(rs.getString("MoTa"));
        p.setTrangThai(rs.getString("TrangThai"));
        p.setHinhAnh(rs.getString("HinhAnh"));

        return p;
    }

    // GÁN THAM SỐ
    private void setParameters(
        PreparedStatement ps,
        Phim p
    ) throws SQLException {

        ps.setString(1, p.getTenPhim());
        ps.setString(2, p.getDaoDien());
        ps.setString(3, p.getDienVien());
        ps.setInt(4, p.getThoiLuong());

        ps.setDate(5, Date.valueOf(p.getNgayKhoiChieu()));
        ps.setDate(6, Date.valueOf(p.getNgayKetThuc()));

        ps.setString(7, p.getNgonNgu());
        ps.setString(8, p.getDoTuoi());
        ps.setString(9, p.getMoTa());
        ps.setString(10, p.getTrangThai());
        ps.setString(11, p.getHinhAnh());
    }
}