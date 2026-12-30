
package Backend;

import database.DatabaseConnection;

import java.sql.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

public class DashboardService {

    // MODEL THỐNG KÊ

    public static class Statistics {
        public int totalMovies;
        public int totalCustomers;
        public int totalEmployees;
        public int todayShowtimes;
    }

    // MODEL PHIM

    public static class Movie {
        public int maPhim;
        public String tenPhim;
        public String daoDien;
        public int thoiLuong;
        public String hinhAnh;
        public String trangThai;
    }

    // MODEL DOANH THU

    public static class Revenue {
        public LocalDate date;
        public BigDecimal amount;

        public Revenue(LocalDate date, BigDecimal amount) {
            this.date = date;
            this.amount = amount;
        }
    }

    // MODEL HOẠT ĐỘNG

    public static class Activity {
        public String title;
        public String description;
        public Timestamp time;

        public Activity(
                String title,
                String description,
                Timestamp time
        ) {
            this.title = title;
            this.description = description;
            this.time = time;
        }
    }

    // THỐNG KÊ TỔNG QUAN

    public Statistics getStatistics() throws SQLException {

        String sql =
                "SELECT " +
                "(SELECT COUNT(*) FROM Phim) AS TongPhim, " +
                "(SELECT COUNT(*) FROM KhachHang) AS TongKhachHang, " +
                "(SELECT COUNT(*) FROM NhanVien) AS TongNhanVien, " +
                "(SELECT COUNT(*) FROM SuatChieu " +
                " WHERE NgayChieu = CAST(GETDATE() AS DATE)) AS SuatChieuHomNay";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            Statistics s = new Statistics();

            if (rs.next()) {
                s.totalMovies = rs.getInt("TongPhim");
                s.totalCustomers = rs.getInt("TongKhachHang");
                s.totalEmployees = rs.getInt("TongNhanVien");
                s.todayShowtimes = rs.getInt("SuatChieuHomNay");
            }

            return s;
        }
    }

    // LẤY 7 PHIM HOT ĐANG CHIẾU

    public List<Movie> getNowShowingMovies() throws SQLException {

        List<Movie> list = new ArrayList<>(7);

        String sql =
                "SELECT TOP (7) MaPhim, TenPhim, DaoDien, " +
                "ThoiLuong, HinhAnh, TrangThai " +
                "FROM Phim " +
                "WHERE TrangThai = N'Đang chiếu' " +
                "AND (NgayKetThuc IS NULL " +
                "OR NgayKetThuc >= CAST(GETDATE() AS DATE)) " +
                "ORDER BY NgayKhoiChieu DESC, MaPhim DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Movie movie = new Movie();

                movie.maPhim = rs.getInt("MaPhim");
                movie.tenPhim = rs.getString("TenPhim");
                movie.daoDien = rs.getString("DaoDien");
                movie.thoiLuong = rs.getInt("ThoiLuong");
                movie.hinhAnh = rs.getString("HinhAnh");
                movie.trangThai = rs.getString("TrangThai");

                list.add(movie);
            }
        }

        return list;
    }

    // DOANH THU 7 NGÀY GẦN NHẤT

    public List<Revenue> getRevenueLast7Days() throws SQLException {

        Map<LocalDate, BigDecimal> revenueMap = new HashMap<>();

        String sql =
                "SELECT CAST(NgayLap AS DATE) AS Ngay, " +
                "SUM(TongTien) AS DoanhThu " +
                "FROM HoaDon " +
                "WHERE NgayLap >= DATEADD(DAY, -6, CAST(GETDATE() AS DATE)) " +
                "AND NgayLap < DATEADD(DAY, 1, CAST(GETDATE() AS DATE)) " +
                "AND TrangThai = N'Đã thanh toán' " +
                "GROUP BY CAST(NgayLap AS DATE) " +
                "ORDER BY Ngay";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                LocalDate date = rs.getDate("Ngay").toLocalDate();

                BigDecimal amount = rs.getBigDecimal("DoanhThu");

                revenueMap.put(
                        date,
                        amount == null ? BigDecimal.ZERO : amount
                );
            }
        }

        List<Revenue> result = new ArrayList<>(7);

        for (int i = 6; i >= 0; i--) {

            LocalDate date = LocalDate.now().minusDays(i);

            result.add(
                    new Revenue(
                            date,
                            revenueMap.getOrDefault(
                                    date,
                                    BigDecimal.ZERO
                            )
                    )
            );
        }

        return result;
    }

    // TỔNG DOANH THU 7 NGÀY

    public BigDecimal getTotalRevenueLast7Days() throws SQLException {

        String sql =
                "SELECT COALESCE(SUM(TongTien), 0) AS TongDoanhThu " +
                "FROM HoaDon " +
                "WHERE NgayLap >= DATEADD(DAY, -6, CAST(GETDATE() AS DATE)) " +
                "AND NgayLap < DATEADD(DAY, 1, CAST(GETDATE() AS DATE)) " +
                "AND TrangThai = N'Đã thanh toán'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                BigDecimal result = rs.getBigDecimal("TongDoanhThu");

                return result == null
                        ? BigDecimal.ZERO
                        : result;
            }
        }

        return BigDecimal.ZERO;
    }

    // HOẠT ĐỘNG GẦN ĐÂY

    public List<Activity> getRecentActivities() throws SQLException {

        List<Activity> list = new ArrayList<>(4);

        String sql =
                "SELECT TOP 4 " +
                "hd.MaHoaDon, hd.NgayLap, kh.HoTen " +
                "FROM HoaDon hd " +
                "LEFT JOIN KhachHang kh " +
                "ON hd.MaKhachHang = kh.MaKhachHang " +
                "ORDER BY hd.NgayLap DESC, hd.MaHoaDon DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                int maHoaDon = rs.getInt("MaHoaDon");

                String tenKhach = rs.getString("HoTen");

                if (tenKhach == null || tenKhach.trim().isEmpty()) {
                    tenKhach = "Khách lẻ";
                }

                Timestamp ngayLap = rs.getTimestamp("NgayLap");

                list.add(
                        new Activity(
                                "Hóa đơn #" + maHoaDon,
                                "Khách hàng: " + tenKhach,
                                ngayLap
                        )
                );
            }
        }

        return list;
    }
}