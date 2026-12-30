package Backend;

import database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ThongKeDAO {

    // =====================================================
    // 1. THONG KE KPI TONG QUAN
    // =====================================================
    public Map<String, Object> getThongKeTongQuan(
            java.sql.Date tuNgay, java.sql.Date denNgay) {

        Map<String, Object> data = new LinkedHashMap<>();

        String sql =
            "SELECT " +
            "   COUNT(DISTINCT hd.MaHoaDon) AS SoHoaDon, " +
            "   ISNULL(SUM(hd.TongTien), 0) AS TongDoanhThu, " +

            "   ISNULL(( " +
            "       SELECT COUNT(*) FROM Ve v " +
            "       JOIN HoaDon h ON v.MaHoaDon = h.MaHoaDon " +
            "       WHERE h.TrangThai = N'Đã thanh toán' " +
            "       AND CAST(h.NgayLap AS DATE) BETWEEN ? AND ? " +
            "       AND v.TrangThai = N'Đã bán' " +
            "   ), 0) AS SoVeBan, " +

            "   ISNULL(( " +
            "       SELECT SUM(ct.SoLuong) " +
            "       FROM ChiTietHoaDon ct " +
            "       JOIN HoaDon h ON ct.MaHoaDon = h.MaHoaDon " +
            "       JOIN Combo c ON ct.MaCombo = c.MaCombo " +
            "       WHERE ct.MaCombo IS NOT NULL " +
            "       AND h.TrangThai = N'Đã thanh toán' " +
            "       AND CAST(h.NgayLap AS DATE) BETWEEN ? AND ? " +
            "   ), 0) AS SoComboBan, " +

            "   ISNULL(( " +
            "       SELECT SUM(ct.ThanhTien) " +
            "       FROM ChiTietHoaDon ct " +
            "       JOIN HoaDon h ON ct.MaHoaDon = h.MaHoaDon " +
            "       WHERE ct.MaCombo IS NOT NULL " +
            "       AND h.TrangThai = N'Đã thanh toán' " +
            "       AND CAST(h.NgayLap AS DATE) BETWEEN ? AND ? " +
            "   ), 0) AS DoanhThuCombo " +

            "FROM HoaDon hd " +
            "WHERE hd.TrangThai = N'Đã thanh toán' " +
            "AND CAST(hd.NgayLap AS DATE) BETWEEN ? AND ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, tuNgay);
            ps.setDate(2, denNgay);

            ps.setDate(3, tuNgay);
            ps.setDate(4, denNgay);

            ps.setDate(5, tuNgay);
            ps.setDate(6, denNgay);

            ps.setDate(7, tuNgay);
            ps.setDate(8, denNgay);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    data.put("soHoaDon", rs.getInt("SoHoaDon"));
                    data.put("tongDoanhThu", rs.getDouble("TongDoanhThu"));
                    data.put("soVeBan", rs.getInt("SoVeBan"));
                    data.put("soComboBan", rs.getInt("SoComboBan"));
                    data.put("doanhThuCombo", rs.getDouble("DoanhThuCombo"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return data;
    }

    // =====================================================
    // 2. DOANH THU THEO NGAY
    // =====================================================
    public List<Map<String, Object>> getDoanhThuTheoNgay(
            java.sql.Date tuNgay, java.sql.Date denNgay) {

        List<Map<String, Object>> list = new ArrayList<>();

        String sql =
            "SELECT CAST(NgayLap AS DATE) AS Ngay, " +
            "SUM(TongTien) AS DoanhThu " +
            "FROM HoaDon " +
            "WHERE TrangThai = N'Đã thanh toán' " +
            "AND CAST(NgayLap AS DATE) BETWEEN ? AND ? " +
            "GROUP BY CAST(NgayLap AS DATE) " +
            "ORDER BY Ngay";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, tuNgay);
            ps.setDate(2, denNgay);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();

                    row.put("ngay", rs.getDate("Ngay"));
                    row.put("doanhThu", rs.getDouble("DoanhThu"));

                    list.add(row);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // =====================================================
    // 3. TOP 10 PHIM BAN CHAY
    // =====================================================
    public List<Map<String, Object>> getTopPhim(
            java.sql.Date tuNgay, java.sql.Date denNgay) {

        List<Map<String, Object>> list = new ArrayList<>();

        String sql =
            "SELECT TOP 10 " +
            "   p.MaPhim, " +
            "   p.TenPhim, " +
            "   COUNT(v.MaVe) AS SoVeBan, " +
            "   ISNULL(SUM(ct.ThanhTien), 0) AS DoanhThu " +

            "FROM Phim p " +
            "JOIN SuatChieu sc ON p.MaPhim = sc.MaPhim " +
            "JOIN Ve v ON sc.MaSuatChieu = v.MaSuatChieu " +
            "JOIN HoaDon hd ON v.MaHoaDon = hd.MaHoaDon " +
            "JOIN ChiTietHoaDon ct ON ct.MaVe = v.MaVe " +

            "WHERE hd.TrangThai = N'Đã thanh toán' " +
            "AND v.TrangThai = N'Đã bán' " +
            "AND CAST(hd.NgayLap AS DATE) BETWEEN ? AND ? " +

            "GROUP BY p.MaPhim, p.TenPhim " +
            "ORDER BY COUNT(v.MaVe) DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, tuNgay);
            ps.setDate(2, denNgay);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();

                    row.put("maPhim", rs.getInt("MaPhim"));
                    row.put("tenPhim", rs.getString("TenPhim"));
                    row.put("soVeBan", rs.getInt("SoVeBan"));
                    row.put("doanhThu", rs.getDouble("DoanhThu"));

                    list.add(row);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // =====================================================
    // 4. TOP 10 COMBO BAN CHAY
    // =====================================================
    public List<Map<String, Object>> getTopCombo(
            java.sql.Date tuNgay, java.sql.Date denNgay) {

        List<Map<String, Object>> list = new ArrayList<>();

        String sql =
            "SELECT TOP 10 " +
            "   c.MaCombo, " +
            "   c.TenCombo, " +
            "   SUM(ct.SoLuong) AS SoLuongBan, " +
            "   SUM(ct.ThanhTien) AS DoanhThu " +

            "FROM ChiTietHoaDon ct " +
            "JOIN Combo c ON ct.MaCombo = c.MaCombo " +
            "JOIN HoaDon hd ON ct.MaHoaDon = hd.MaHoaDon " +

            "WHERE ct.MaCombo IS NOT NULL " +
            "AND hd.TrangThai = N'Đã thanh toán' " +
            "AND CAST(hd.NgayLap AS DATE) BETWEEN ? AND ? " +

            "GROUP BY c.MaCombo, c.TenCombo " +
            "ORDER BY SUM(ct.SoLuong) DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, tuNgay);
            ps.setDate(2, denNgay);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();

                    row.put("maCombo", rs.getInt("MaCombo"));
                    row.put("tenCombo", rs.getString("TenCombo"));
                    row.put("soLuongBan", rs.getInt("SoLuongBan"));
                    row.put("doanhThu", rs.getDouble("DoanhThu"));

                    list.add(row);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // =====================================================
    // 5. THONG KE PHONG CHIEU
    // =====================================================
    public Map<String, Object> getThongKePhong(
            java.sql.Date tuNgay, java.sql.Date denNgay) {

        Map<String, Object> data = new LinkedHashMap<>();

        String sql =
            "WITH SuatChieuTrongKhoang AS ( " +
            "    SELECT sc.MaSuatChieu, sc.MaPhong " +
            "    FROM SuatChieu sc " +
            "    WHERE sc.NgayChieu BETWEEN ? AND ? " +
            "), " +

            "GheTheoPhong AS ( " +
            "    SELECT MaPhong, COUNT(*) AS TongGhe " +
            "    FROM Ghe " +
            "    GROUP BY MaPhong " +
            "), " +

            "VeTheoSuat AS ( " +
            "    SELECT v.MaSuatChieu, COUNT(*) AS SoVeDaBan " +
            "    FROM Ve v " +
            "    JOIN HoaDon hd ON v.MaHoaDon = hd.MaHoaDon " +
            "    WHERE v.TrangThai = N'Đã bán' " +
            "    AND hd.TrangThai = N'Đã thanh toán' " +
            "    GROUP BY v.MaSuatChieu " +
            ") " +

            "SELECT " +
            "    COUNT(DISTINCT sc.MaSuatChieu) AS SoSuatChieu, " +
            "    COUNT(DISTINCT sc.MaPhong) AS SoPhongHoatDong, " +
            "    ISNULL(SUM(ISNULL(g.TongGhe, 0)), 0) AS TongGheTheoSuat, " +
            "    ISNULL(SUM(ISNULL(v.SoVeDaBan, 0)), 0) AS TongGheDaBan " +

            "FROM SuatChieuTrongKhoang sc " +

            "LEFT JOIN GheTheoPhong g " +
            "    ON g.MaPhong = sc.MaPhong " +

            "LEFT JOIN VeTheoSuat v " +
            "    ON v.MaSuatChieu = sc.MaSuatChieu";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, tuNgay);
            ps.setDate(2, denNgay);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    data.put("soSuatChieu", rs.getInt("SoSuatChieu"));
                    data.put("soPhongHoatDong", rs.getInt("SoPhongHoatDong"));
                    data.put("tongGheTheoSuat", rs.getInt("TongGheTheoSuat"));
                    data.put("tongGheDaBan", rs.getInt("TongGheDaBan"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return data;
    }
}