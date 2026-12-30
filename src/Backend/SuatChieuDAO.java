package Backend;

import database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SuatChieuDAO {

    public List<SuatChieu> getAll() throws SQLException {

        List<SuatChieu> list = new ArrayList<>();

        String sql = """
            SELECT sc.*, p.TenPhim, pc.TenPhong
            FROM SuatChieu sc
            JOIN Phim p ON sc.MaPhim = p.MaPhim
            JOIN PhongChieu pc ON sc.MaPhong = pc.MaPhong
            ORDER BY sc.NgayChieu DESC, sc.GioBatDau
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(readSuatChieu(rs));
            }
        }

        return list;
    }

    public SuatChieu getById(int ma) throws SQLException {

        String sql = """
            SELECT sc.*, p.TenPhim, pc.TenPhong
            FROM SuatChieu sc
            JOIN Phim p ON sc.MaPhim = p.MaPhim
            JOIN PhongChieu pc ON sc.MaPhong = pc.MaPhong
            WHERE sc.MaSuatChieu = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, ma);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return readSuatChieu(rs);
                }
            }
        }

        return null;
    }

    public List<Object[]> getDanhSachPhim() throws SQLException {

        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT MaPhim, TenPhim FROM Phim ORDER BY TenPhim";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Object[]{
                        rs.getInt("MaPhim"),
                        rs.getString("TenPhim")
                });
            }
        }

        return list;
    }

    public List<Object[]> getDanhSachPhong() throws SQLException {

        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT MaPhong, TenPhong FROM PhongChieu ORDER BY TenPhong";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Object[]{
                        rs.getInt("MaPhong"),
                        rs.getString("TenPhong")
                });
            }
        }

        return list;
    }

    public boolean insert(SuatChieu sc) throws SQLException {

        String sql = """
            INSERT INTO SuatChieu
            (MaPhim, MaPhong, NgayChieu, GioBatDau,
             GioKetThuc, GiaVe, TrangThai)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            setParameters(ps, sc);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(SuatChieu sc) throws SQLException {

        String sql = """
            UPDATE SuatChieu
            SET MaPhim = ?, MaPhong = ?, NgayChieu = ?,
                GioBatDau = ?, GioKetThuc = ?,
                GiaVe = ?, TrangThai = ?
            WHERE MaSuatChieu = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            setParameters(ps, sc);
            ps.setInt(8, sc.getMaSuatChieu());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int ma) throws SQLException {

        String sql = "DELETE FROM SuatChieu WHERE MaSuatChieu = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, ma);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean checkTrungLich(SuatChieu sc) throws SQLException {

        String sql = """
            SELECT COUNT(*)
            FROM SuatChieu
            WHERE MaPhong = ?
              AND NgayChieu = ?
              AND MaSuatChieu <> ?
              AND GioBatDau < CAST(? AS TIME)
              AND GioKetThuc > CAST(? AS TIME)
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, sc.getMaPhong());
            ps.setDate(2, Date.valueOf(sc.getNgayChieu()));
            ps.setInt(3, sc.getMaSuatChieu());
            ps.setTime(4, Time.valueOf(sc.getGioKetThuc()));
            ps.setTime(5, Time.valueOf(sc.getGioBatDau()));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    public List<SuatChieu> search(String keyword) throws SQLException {

        List<SuatChieu> list = new ArrayList<>();

        String sql = """
            SELECT sc.*, p.TenPhim, pc.TenPhong
            FROM SuatChieu sc
            JOIN Phim p ON sc.MaPhim = p.MaPhim
            JOIN PhongChieu pc ON sc.MaPhong = pc.MaPhong
            WHERE p.TenPhim LIKE ?
               OR pc.TenPhong LIKE ?
               OR sc.TrangThai LIKE ?
            ORDER BY sc.NgayChieu DESC, sc.GioBatDau
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String value = "%" + keyword + "%";

            ps.setString(1, value);
            ps.setString(2, value);
            ps.setString(3, value);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(readSuatChieu(rs));
                }
            }
        }

        return list;
    }

    private SuatChieu readSuatChieu(ResultSet rs) throws SQLException {

        SuatChieu sc = new SuatChieu();

        sc.setMaSuatChieu(rs.getInt("MaSuatChieu"));
        sc.setMaPhim(rs.getInt("MaPhim"));
        sc.setMaPhong(rs.getInt("MaPhong"));
        sc.setTenPhim(rs.getString("TenPhim"));
        sc.setTenPhong(rs.getString("TenPhong"));
        sc.setNgayChieu(rs.getDate("NgayChieu").toString());
        sc.setGioBatDau(rs.getTime("GioBatDau").toString());
        sc.setGioKetThuc(rs.getTime("GioKetThuc").toString());
        sc.setGiaVe(rs.getDouble("GiaVe"));
        sc.setTrangThai(rs.getString("TrangThai"));

        return sc;
    }

    private void setParameters(PreparedStatement ps, SuatChieu sc)
            throws SQLException {

        ps.setInt(1, sc.getMaPhim());
        ps.setInt(2, sc.getMaPhong());
        ps.setDate(3, Date.valueOf(sc.getNgayChieu()));
        ps.setTime(4, Time.valueOf(sc.getGioBatDau()));
        ps.setTime(5, Time.valueOf(sc.getGioKetThuc()));
        ps.setDouble(6, sc.getGiaVe());
        ps.setString(7, sc.getTrangThai());
    }
}