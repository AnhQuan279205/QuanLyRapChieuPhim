package Backend;

import database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class HoaDonDAO {

	private static final String BASE_SELECT =
	        "SELECT h.MaHoaDon, h.MaNhanVien, nv.HoTen AS TenNhanVien, "
	      + "h.MaKhachHang, "
	      + "COALESCE(kh.HoTen, h.TenKhachHangLe, N'Khách lẻ') AS TenKhachHang, "
	      + "h.NgayLap, h.TongTien, h.PhuongThucThanhToan, h.TrangThai "
	      + "FROM HoaDon h "
	      + "JOIN NhanVien nv ON h.MaNhanVien = nv.MaNhanVien "
	      + "LEFT JOIN KhachHang kh ON h.MaKhachHang = kh.MaKhachHang ";

    // ===== LAY TAT CA =====

    public List<HoaDon> getAll() throws SQLException {

        String sql = BASE_SELECT + "ORDER BY h.NgayLap DESC, h.MaHoaDon DESC";

        List<HoaDon> list = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }

        return list;
    }

    // ===== TIM KIEM =====

    public List<HoaDon> search(String keyword) throws SQLException {

    	String sql = BASE_SELECT
    	        + "WHERE CAST(h.MaHoaDon AS NVARCHAR(20)) LIKE ? "
    	        + "OR nv.HoTen LIKE ? "
    	        + "OR kh.HoTen LIKE ? "
    	        + "OR h.TenKhachHangLe LIKE ? "
    	        + "OR h.PhuongThucThanhToan LIKE ? "
    	        + "OR h.TrangThai LIKE ? "
    	        + "ORDER BY h.NgayLap DESC, h.MaHoaDon DESC";

        List<HoaDon> list = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String like = "%" + keyword + "%";

            for (int i = 1; i <= 6; i++) {
                ps.setString(i, like);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }

        return list;
    }

    // ===== LAY THEO MA =====

    public HoaDon getById(int maHoaDon) throws SQLException {

        String sql = BASE_SELECT + "WHERE h.MaHoaDon = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maHoaDon);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }

        return null;
    }

    // ===== CHI TIET HOA DON =====

    public List<ChiTietHoaDon> getChiTiet(int maHoaDon) throws SQLException {

        String sql =
                "SELECT ct.MaChiTiet, ct.MaHoaDon, ct.SoLuong, ct.DonGia, "
              + "ct.ThanhTien, "
              + "CASE WHEN ct.MaVe IS NOT NULL "
              + "THEN N'Vé ' + g.TenGhe + N' - ' + p.TenPhim "
              + "ELSE c.TenCombo END AS TenHang "
              + "FROM ChiTietHoaDon ct "
              + "LEFT JOIN Ve v ON ct.MaVe = v.MaVe "
              + "LEFT JOIN Ghe g ON v.MaGhe = g.MaGhe "
              + "LEFT JOIN SuatChieu s ON v.MaSuatChieu = s.MaSuatChieu "
              + "LEFT JOIN Phim p ON s.MaPhim = p.MaPhim "
              + "LEFT JOIN Combo c ON ct.MaCombo = c.MaCombo "
              + "WHERE ct.MaHoaDon = ? "
              + "ORDER BY ct.MaChiTiet";

        List<ChiTietHoaDon> list = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maHoaDon);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    ChiTietHoaDon ct = new ChiTietHoaDon();

                    ct.setMaChiTiet(rs.getInt("MaChiTiet"));
                    ct.setMaHoaDon(rs.getInt("MaHoaDon"));
                    ct.setTenHang(rs.getString("TenHang"));
                    ct.setSoLuong(rs.getInt("SoLuong"));
                    ct.setDonGia(rs.getDouble("DonGia"));
                    ct.setThanhTien(rs.getDouble("ThanhTien"));

                    list.add(ct);
                }
            }
        }

        return list;
    }

    // ===== CAP NHAT PHUONG THUC / TRANG THAI =====

    public boolean update(int maHoaDon, String phuongThuc, String trangThai)
            throws SQLException {

        String sql = "UPDATE HoaDon SET PhuongThucThanhToan = ?, "
                   + "TrangThai = ? WHERE MaHoaDon = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, phuongThuc);
            ps.setString(2, trangThai);
            ps.setInt(3, maHoaDon);

            return ps.executeUpdate() > 0;
        }
    }

    // ===== XOA HOA DON (kem chi tiet va ve, tra lai ghe) =====

    public boolean delete(int maHoaDon) throws SQLException {

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
            	
            	// Hoàn lại số lượng combo vào kho
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE c SET c.SoLuong = c.SoLuong + ct.SoLuong "
                      + "FROM Combo c "
                      + "JOIN ChiTietHoaDon ct ON c.MaCombo = ct.MaCombo "
                      + "WHERE ct.MaHoaDon = ?")) {
                    ps.setInt(1, maHoaDon);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM ChiTietHoaDon WHERE MaHoaDon = ?")) {
                    ps.setInt(1, maHoaDon);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM Ve WHERE MaHoaDon = ?")) {
                    ps.setInt(1, maHoaDon);
                    ps.executeUpdate();
                }

                int rows;

                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM HoaDon WHERE MaHoaDon = ?")) {
                    ps.setInt(1, maHoaDon);
                    rows = ps.executeUpdate();
                }

                conn.commit();

                return rows > 0;

            } catch (SQLException e) {

                conn.rollback();
                throw e;

            } finally {

                conn.setAutoCommit(true);
            }
        }
    }

    // ===== MAP =====

    private HoaDon mapRow(ResultSet rs) throws SQLException {

        HoaDon h = new HoaDon();

        h.setMaHoaDon(rs.getInt("MaHoaDon"));
        h.setMaNhanVien(rs.getInt("MaNhanVien"));
        h.setTenNhanVien(rs.getString("TenNhanVien"));

        int maKh = rs.getInt("MaKhachHang");
        h.setMaKhachHang(rs.wasNull() ? null : maKh);

        h.setTenKhachHang(rs.getString("TenKhachHang"));
        h.setNgayLap(rs.getTimestamp("NgayLap"));
        h.setTongTien(rs.getDouble("TongTien"));
        h.setPhuongThucThanhToan(rs.getString("PhuongThucThanhToan"));
        h.setTrangThai(rs.getString("TrangThai"));

        return h;
    }
}