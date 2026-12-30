package Backend;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import database.DatabaseConnection;

public class PhimDAO {

    public List<Phim> getAll() throws SQLException {

        List<Phim> list = new ArrayList<>();

        String sql = "SELECT * FROM Phim ORDER BY MaPhim DESC";

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                list.add(readPhim(rs));
            }
        }

        return list;
    }

    public Phim getById(int maPhim) throws SQLException {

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
        }

        return null;
    }

    // Thêm phim theo cách cũ
    public boolean insert(Phim p) throws SQLException {

        String sql = "INSERT INTO Phim "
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
        }
    }

    // Thêm phim kèm danh sách thể loại
    public boolean insert(Phim p, List<Integer> danhSachTheLoai)
            throws SQLException {

        String sql = "INSERT INTO Phim "
                + "(TenPhim, DaoDien, DienVien, ThoiLuong, "
                + "NgayKhoiChieu, NgayKetThuc, NgonNgu, "
                + "DoTuoi, MoTa, TrangThai, HinhAnh) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {

            boolean autoCommitCu = conn.getAutoCommit();

            try {
                conn.setAutoCommit(false);

                int maPhim;

                try (
                    PreparedStatement ps = conn.prepareStatement(
                            sql,
                            Statement.RETURN_GENERATED_KEYS
                    )
                ) {
                    setParameters(ps, p);

                    if (ps.executeUpdate() <= 0) {
                        throw new SQLException("Không thể thêm phim!");
                    }

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException(
                                    "Không lấy được mã phim vừa thêm!"
                            );
                        }

                        maPhim = keys.getInt(1);
                    }
                }

                luuTheLoai(conn, maPhim, danhSachTheLoai);

                conn.commit();
                return true;

            } catch (SQLException | RuntimeException e) {

                conn.rollback();
                throw e;

            } finally {
                conn.setAutoCommit(autoCommitCu);
            }
        }
    }

    // Cập nhật phim theo cách cũ
    public boolean update(Phim p) throws SQLException {

        String sql = "UPDATE Phim SET "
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
        }
    }

    // Cập nhật phim và danh sách thể loại
    public boolean update(Phim p, List<Integer> danhSachTheLoai)
            throws SQLException {

        String sql = "UPDATE Phim SET "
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

        try (Connection conn = DatabaseConnection.getConnection()) {

            boolean autoCommitCu = conn.getAutoCommit();

            try {
                conn.setAutoCommit(false);

                int soDong;

                try (PreparedStatement ps = conn.prepareStatement(sql)) {

                    setParameters(ps, p);
                    ps.setInt(12, p.getMaPhim());

                    soDong = ps.executeUpdate();
                }

                if (soDong <= 0) {
                    throw new SQLException("Không tìm thấy phim cần sửa!");
                }

                luuTheLoai(conn, p.getMaPhim(), danhSachTheLoai);

                conn.commit();
                return true;

            } catch (SQLException | RuntimeException e) {

                conn.rollback();
                throw e;

            } finally {
                conn.setAutoCommit(autoCommitCu);
            }
        }
    }

    // Xóa phim
    public boolean delete(int maPhim) throws SQLException {

        String sql = "DELETE FROM Phim WHERE MaPhim = ?";

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setInt(1, maPhim);
            return ps.executeUpdate() > 0;
        }
    }

    // Tìm kiếm phim
    public List<Phim> search(String keyword) throws SQLException {

        List<Phim> list = new ArrayList<>();

        String sql = "SELECT * FROM Phim "
                + "WHERE TenPhim LIKE ? "
                + "OR DaoDien LIKE ? "
                + "OR DienVien LIKE ? "
                + "ORDER BY MaPhim DESC";

        if (keyword == null) {
            keyword = "";
        }

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            String value = "%" + keyword.trim() + "%";

            ps.setString(1, value);
            ps.setString(2, value);
            ps.setString(3, value);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(readPhim(rs));
                }
            }
        }

        return list;
    }

    // Lấy danh sách phim theo thể loại
    public List<Phim> getByTheLoai(int maTheLoai) throws SQLException {

        List<Phim> list = new ArrayList<>();

        String sql = "SELECT p.* FROM Phim p "
                + "JOIN Phim_TheLoai pt ON p.MaPhim = pt.MaPhim "
                + "WHERE pt.MaTheLoai = ? "
                + "ORDER BY p.MaPhim DESC";

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setInt(1, maTheLoai);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(readPhim(rs));
                }
            }
        }

        return list;
    }

    // Lấy mã các thể loại của một phim
    public List<Integer> getTheLoaiByPhim(int maPhim)
            throws SQLException {

        List<Integer> list = new ArrayList<>();

        String sql = "SELECT MaTheLoai FROM Phim_TheLoai "
                + "WHERE MaPhim = ? ORDER BY MaTheLoai";

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setInt(1, maPhim);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getInt("MaTheLoai"));
                }
            }
        }

        return list;
    }

    // Thay thế toàn bộ thể loại của phim
    private void luuTheLoai(
            Connection conn,
            int maPhim,
            List<Integer> danhSachTheLoai
    ) throws SQLException {

        String sqlXoa = "DELETE FROM Phim_TheLoai WHERE MaPhim = ?";

        try (PreparedStatement ps = conn.prepareStatement(sqlXoa)) {
            ps.setInt(1, maPhim);
            ps.executeUpdate();
        }

        if (danhSachTheLoai == null || danhSachTheLoai.isEmpty()) {
            return;
        }

        String sqlThem = "INSERT INTO Phim_TheLoai "
                + "(MaPhim, MaTheLoai) VALUES (?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sqlThem)) {

            Set<Integer> danhSachKhongTrung =
                    new LinkedHashSet<>(danhSachTheLoai);

            for (Integer maTheLoai : danhSachKhongTrung) {

                if (maTheLoai == null || maTheLoai <= 0) {
                    throw new SQLException("Mã thể loại không hợp lệ!");
                }

                ps.setInt(1, maPhim);
                ps.setInt(2, maTheLoai);
                ps.addBatch();
            }

            ps.executeBatch();
        }
    }

    // Đọc dữ liệu từ ResultSet
    private Phim readPhim(ResultSet rs) throws SQLException {

        Phim p = new Phim();

        p.setMaPhim(rs.getInt("MaPhim"));
        p.setTenPhim(rs.getString("TenPhim"));
        p.setDaoDien(rs.getString("DaoDien"));
        p.setDienVien(rs.getString("DienVien"));
        p.setThoiLuong(rs.getInt("ThoiLuong"));

        java.sql.Date ngayKhoiChieu = rs.getDate("NgayKhoiChieu");
        java.sql.Date ngayKetThuc = rs.getDate("NgayKetThuc");

        p.setNgayKhoiChieu(
                ngayKhoiChieu == null ? null : ngayKhoiChieu.toString()
        );

        p.setNgayKetThuc(
                ngayKetThuc == null ? null : ngayKetThuc.toString()
        );

        p.setNgonNgu(rs.getString("NgonNgu"));
        p.setDoTuoi(rs.getString("DoTuoi"));
        p.setMoTa(rs.getString("MoTa"));
        p.setTrangThai(rs.getString("TrangThai"));
        p.setHinhAnh(rs.getString("HinhAnh"));

        return p;
    }

    // Gán tham số
    private void setParameters(PreparedStatement ps, Phim p)
            throws SQLException {

        ps.setString(1, p.getTenPhim());
        ps.setString(2, p.getDaoDien());
        ps.setString(3, p.getDienVien());
        ps.setInt(4, p.getThoiLuong());

        if (p.getNgayKhoiChieu() != null
                && !p.getNgayKhoiChieu().trim().isEmpty()) {

            ps.setDate(5, java.sql.Date.valueOf(
                    p.getNgayKhoiChieu().trim()
            ));

        } else {
            ps.setNull(5, Types.DATE);
        }

        if (p.getNgayKetThuc() != null
                && !p.getNgayKetThuc().trim().isEmpty()) {

            ps.setDate(6, java.sql.Date.valueOf(
                    p.getNgayKetThuc().trim()
            ));

        } else {
            ps.setNull(6, Types.DATE);
        }

        ps.setString(7, p.getNgonNgu());
        ps.setString(8, p.getDoTuoi());
        ps.setString(9, p.getMoTa());
        ps.setString(10, p.getTrangThai());
        ps.setString(11, p.getHinhAnh());
    }
}