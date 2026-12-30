package Backend;

import database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BanVeDAO {

    // =====================================================
    // LẤY TOÀN BỘ GHẾ CỦA SUẤT CHIẾU
    // Chỉ lấy ghế thuộc phòng đang hoạt động
    // =====================================================

	public List<Ghe> getDanhSachGheTheoSuatChieu(int maSuatChieu)
	        throws SQLException {

	    List<Ghe> list = new ArrayList<>();

	    String sql =
	            "SELECT g.*, " +
	            "CASE " +
	            "    WHEN EXISTS ( " +
	            "        SELECT 1 FROM Ve v " +
	            "        WHERE v.MaGhe = g.MaGhe " +
	            "        AND v.MaSuatChieu = sc.MaSuatChieu " +
	            "    ) THEN N'Đã bán' " +
	            "    WHEN ISNULL(g.TrangThai, N'') <> N'Hoạt động' " +
	            "        THEN N'Bảo trì' " +
	            "    ELSE N'Còn trống' " +
	            "END AS TrangThaiBanVe " +
	            "FROM Ghe g " +
	            "JOIN SuatChieu sc ON g.MaPhong = sc.MaPhong " +
	            "JOIN PhongChieu pc ON pc.MaPhong = sc.MaPhong " +
	            "WHERE sc.MaSuatChieu = ? " +
	            "AND pc.TrangThai = N'Hoạt động' " +
	            "ORDER BY g.TenGhe";

	    try (Connection conn = DatabaseConnection.getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql)) {

	        ps.setInt(1, maSuatChieu);

	        try (ResultSet rs = ps.executeQuery()) {

	            while (rs.next()) {

	                Ghe ghe = new Ghe();

	                ghe.setMaGhe(rs.getInt("MaGhe"));
	                ghe.setMaGheCode(rs.getString("MaGheCode"));
	                ghe.setMaPhong(rs.getInt("MaPhong"));
	                ghe.setTenGhe(rs.getString("TenGhe"));
	                ghe.setLoaiGhe("Thường");
	                ghe.setGiaPhuThu(0);
	                ghe.setTrangThai(rs.getString("TrangThaiBanVe"));

	                list.add(ghe);
	            }
	        }
	    }

	    return list;
	}

    // =====================================================
    // LẤY DANH SÁCH GHẾ CÒN TRỐNG
    // =====================================================

    public List<Ghe> getGheTrongSuatChieu(int maSuatChieu)
            throws SQLException {

        List<Ghe> list = new ArrayList<>();

        String sql =
                "SELECT g.* " +
                "FROM Ghe g " +
                "JOIN SuatChieu sc ON g.MaPhong = sc.MaPhong " +
                "JOIN PhongChieu pc ON pc.MaPhong = sc.MaPhong " +
                "WHERE sc.MaSuatChieu = ? " +
                "AND pc.TrangThai = N'Hoạt động' " +
                "AND g.TrangThai = N'Hoạt động' " +
                "AND NOT EXISTS ( " +
                "    SELECT 1 FROM Ve v " +
                "    WHERE v.MaSuatChieu = sc.MaSuatChieu " +
                "    AND v.MaGhe = g.MaGhe " +
                ") " +
                "ORDER BY g.TenGhe";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maSuatChieu);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Ghe ghe = new Ghe();

                    ghe.setMaGhe(rs.getInt("MaGhe"));
                    ghe.setMaGheCode(rs.getString("MaGheCode"));
                    ghe.setMaPhong(rs.getInt("MaPhong"));
                    ghe.setTenGhe(rs.getString("TenGhe"));

                    ghe.setLoaiGhe("Thường");
                    ghe.setGiaPhuThu(0);
                    ghe.setTrangThai("Còn trống");

                    list.add(ghe);
                }
            }
        }

        return list;
    }

    // =====================================================
    // LẤY GIÁ VÉ SUẤT CHIẾU
    // Chỉ lấy khi suất chiếu đang mở bán
    // và phòng đang hoạt động
    // =====================================================

    public double getGiaVeSuatChieu(int maSuatChieu)
            throws SQLException {

        String sql =
                "SELECT sc.GiaVe " +
                "FROM SuatChieu sc " +
                "INNER JOIN PhongChieu pc " +
                "ON pc.MaPhong = sc.MaPhong " +
                "WHERE sc.MaSuatChieu = ? " +
                "AND sc.TrangThai = N'Đang mở bán' " +
                "AND pc.TrangThai = N'Hoạt động'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maSuatChieu);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getDouble("GiaVe");
                }
            }
        }

        throw new SQLException(
                "Không thể lấy giá vé!\n"
                + "Suất chiếu không tồn tại, đã ngừng bán "
                + "hoặc phòng chiếu không hoạt động."
        );
    }

    // =====================================================
    // TÍNH GIÁ MỘT GHẾ
    // =====================================================

    public double tinhGiaVe(int maSuatChieu, int maGhe)
            throws SQLException {

        String sql =
                "SELECT sc.GiaVe AS TongGia " +
                "FROM SuatChieu sc " +
                "INNER JOIN PhongChieu pc " +
                "ON pc.MaPhong = sc.MaPhong " +
                "INNER JOIN Ghe g " +
                "ON g.MaPhong = sc.MaPhong " +
                "WHERE sc.MaSuatChieu = ? " +
                "AND g.MaGhe = ? " +
                "AND sc.TrangThai = N'Đang mở bán' " +
                "AND pc.TrangThai = N'Hoạt động' " +
                "AND g.TrangThai = N'Hoạt động'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maSuatChieu);
            ps.setInt(2, maGhe);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getDouble("TongGia");
                }
            }
        }

        throw new SQLException(
                "Ghế không hợp lệ, không thuộc suất chiếu "
                + "hoặc phòng chiếu không hoạt động."
        );
    }

    // =====================================================
    // LẤY DANH SÁCH COMBO ĐANG BÁN VÀ CÒN HÀNG
    // =====================================================

    public List<ComboBan> getComboDangBan()
            throws SQLException {

        List<ComboBan> list = new ArrayList<>();

        String sql =
                "SELECT MaCombo, TenCombo, Gia, SoLuong " +
                "FROM Combo " +
                "WHERE TrangThai = N'Đang bán' " +
                "AND SoLuong > 0 " +
                "ORDER BY TenCombo";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                list.add(new ComboBan(
                        rs.getInt("MaCombo"),
                        rs.getString("TenCombo"),
                        rs.getDouble("Gia"),
                        rs.getInt("SoLuong")
                ));
            }
        }

        return list;
    }

    // =====================================================
    // BÁN VÉ KHÔNG COMBO - PHƯƠNG THỨC CŨ
    // =====================================================

    public int banVe(
            int maSuatChieu,
            List<Integer> danhSachMaGhe,
            Integer maKhachHang,
            int maNhanVien,
            String phuongThucThanhToan
    ) throws SQLException {

        return banVe(
                maSuatChieu,
                danhSachMaGhe,
                new LinkedHashMap<>(),
                maKhachHang,
                null,
                maNhanVien,
                phuongThucThanhToan
        );
    }

    // =====================================================
    // BÁN VÉ + COMBO - PHƯƠNG THỨC CŨ
    // =====================================================

    public int banVe(
            int maSuatChieu,
            List<Integer> danhSachMaGhe,
            Map<Integer, Integer> danhSachCombo,
            Integer maKhachHang,
            int maNhanVien,
            String phuongThucThanhToan
    ) throws SQLException {

        return banVe(
                maSuatChieu,
                danhSachMaGhe,
                danhSachCombo,
                maKhachHang,
                null,
                maNhanVien,
                phuongThucThanhToan
        );
    }

    // =====================================================
    // BÁN VÉ + COMBO + TÊN KHÁCH LẺ
    // =====================================================

    public int banVe(
            int maSuatChieu,
            List<Integer> danhSachMaGhe,
            Map<Integer, Integer> danhSachCombo,
            Integer maKhachHang,
            String tenKhachHangLe,
            int maNhanVien,
            String phuongThucThanhToan
    ) throws SQLException {

        if (maSuatChieu <= 0) {
            throw new SQLException("Mã suất chiếu không hợp lệ.");
        }

        if (danhSachMaGhe == null || danhSachMaGhe.isEmpty()) {
            throw new SQLException("Vui lòng chọn ít nhất một ghế.");
        }

        Set<Integer> danhSachKiemTra =
                new HashSet<>(danhSachMaGhe);

        if (danhSachKiemTra.size() != danhSachMaGhe.size()) {
            throw new SQLException("Danh sách ghế có ghế bị trùng.");
        }

        for (Integer maGhe : danhSachMaGhe) {
            if (maGhe == null || maGhe <= 0) {
                throw new SQLException("Mã ghế không hợp lệ.");
            }
        }

        if (maNhanVien <= 0) {
            throw new SQLException("Vui lòng chọn nhân viên hợp lệ.");
        }

        if (phuongThucThanhToan == null
                || phuongThucThanhToan.trim().isEmpty()) {
            throw new SQLException(
                    "Vui lòng chọn phương thức thanh toán."
            );
        }

        // Chuẩn hóa tên khách lẻ
        if (tenKhachHangLe != null) {

            tenKhachHangLe = tenKhachHangLe.trim();

            if (tenKhachHangLe.isEmpty()) {
                tenKhachHangLe = null;
            }
        }

        // Nếu có khách hàng trong hệ thống,
        // ưu tiên MaKhachHang
        if (maKhachHang != null) {
            tenKhachHangLe = null;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                // =================================================
                // KIỂM TRA SUẤT CHIẾU VÀ TRẠNG THÁI PHÒNG
                // Kiểm tra ngay trong transaction bán vé
                // =================================================

                String sqlSuatChieu =
                        "SELECT sc.MaPhong, pc.TrangThai AS TrangThaiPhong " +
                        "FROM SuatChieu sc " +
                        "INNER JOIN PhongChieu pc " +
                        "ON pc.MaPhong = sc.MaPhong " +
                        "WHERE sc.MaSuatChieu = ? " +
                        "AND sc.TrangThai = N'Đang mở bán' " +
                        "AND pc.TrangThai = N'Hoạt động'";

                int maPhong;

                try (PreparedStatement ps =
                        conn.prepareStatement(sqlSuatChieu)) {

                    ps.setInt(1, maSuatChieu);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {

                            throw new SQLException(
                                    "Không thể bán vé!\n\n"
                                    + "Suất chiếu không tồn tại, đã ngừng bán "
                                    + "hoặc phòng chiếu đang Bảo trì/Ngừng hoạt động."
                            );
                        }

                        maPhong = rs.getInt("MaPhong");
                    }
                }

                // =================================================
                // TẠO HÓA ĐƠN
                // =================================================

                String sqlHoaDon =
                        "INSERT INTO HoaDon " +
                        "(MaNhanVien, MaKhachHang, TenKhachHangLe, " +
                        "TongTien, PhuongThucThanhToan, TrangThai) " +
                        "VALUES (?, ?, ?, 0, ?, N'Đã thanh toán')";

                int maHoaDon;

                try (PreparedStatement ps = conn.prepareStatement(
                        sqlHoaDon,
                        Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, maNhanVien);

                    if (maKhachHang == null) {
                        ps.setNull(2, Types.INTEGER);
                    } else {
                        ps.setInt(2, maKhachHang);
                    }

                    if (tenKhachHangLe == null) {
                        ps.setNull(3, Types.NVARCHAR);
                    } else {
                        ps.setString(3, tenKhachHangLe);
                    }

                    ps.setString(4, phuongThucThanhToan);

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "Không thể tạo hóa đơn."
                            );
                        }

                        maHoaDon = rs.getInt(1);
                    }
                }

                double tongTien = 0;

                // =================================================
                // BÁN VÉ
                // =================================================

                for (int maGhe : danhSachMaGhe) {

                    String sqlGhe =
                            "SELECT g.MaGhe, sc.GiaVe AS Gia " +
                            "FROM Ghe g " +
                            "INNER JOIN SuatChieu sc " +
                            "ON sc.MaPhong = g.MaPhong " +
                            "INNER JOIN PhongChieu pc " +
                            "ON pc.MaPhong = sc.MaPhong " +
                            "WHERE sc.MaSuatChieu = ? " +
                            "AND g.MaGhe = ? " +
                            "AND g.MaPhong = ? " +
                            "AND sc.TrangThai = N'Đang mở bán' " +
                            "AND pc.TrangThai = N'Hoạt động' " +
                            "AND g.TrangThai = N'Hoạt động' " +
                            "AND NOT EXISTS ( " +
                            "    SELECT 1 FROM Ve v " +
                            "    WHERE v.MaSuatChieu = sc.MaSuatChieu " +
                            "    AND v.MaGhe = g.MaGhe " +
                            ")";

                    double giaVe;

                    try (PreparedStatement ps =
                            conn.prepareStatement(sqlGhe)) {

                        ps.setInt(1, maSuatChieu);
                        ps.setInt(2, maGhe);
                        ps.setInt(3, maPhong);

                        try (ResultSet rs = ps.executeQuery()) {

                            if (!rs.next()) {

                                throw new SQLException(
                                        "Ghế mã " + maGhe
                                        + " đã được bán, không hoạt động "
                                        + "hoặc phòng chiếu không còn hoạt động."
                                );
                            }

                            giaVe = rs.getDouble("Gia");
                        }
                    }

                    // Tạo vé
                    String sqlVe =
                            "INSERT INTO Ve " +
                            "(MaSuatChieu, MaGhe, MaHoaDon, GiaVe, TrangThai) " +
                            "VALUES (?, ?, ?, ?, N'Đã bán')";

                    int maVe;

                    try (PreparedStatement ps = conn.prepareStatement(
                            sqlVe,
                            Statement.RETURN_GENERATED_KEYS)) {

                        ps.setInt(1, maSuatChieu);
                        ps.setInt(2, maGhe);
                        ps.setInt(3, maHoaDon);
                        ps.setDouble(4, giaVe);

                        ps.executeUpdate();

                        try (ResultSet rs = ps.getGeneratedKeys()) {

                            if (!rs.next()) {
                                throw new SQLException(
                                        "Không thể tạo vé."
                                );
                            }

                            maVe = rs.getInt(1);
                        }
                    }

                    // Tạo chi tiết hóa đơn vé
                    String sqlChiTiet =
                            "INSERT INTO ChiTietHoaDon " +
                            "(MaHoaDon, MaVe, MaCombo, SoLuong, DonGia, ThanhTien) " +
                            "VALUES (?, ?, NULL, 1, ?, ?)";

                    try (PreparedStatement ps =
                            conn.prepareStatement(sqlChiTiet)) {

                        ps.setInt(1, maHoaDon);
                        ps.setInt(2, maVe);
                        ps.setDouble(3, giaVe);
                        ps.setDouble(4, giaVe);

                        ps.executeUpdate();
                    }

                    tongTien += giaVe;
                }

                // =================================================
                // BÁN COMBO
                // =================================================

                if (danhSachCombo != null) {

                    for (Map.Entry<Integer, Integer> entry
                            : danhSachCombo.entrySet()) {

                        Integer maComboObj = entry.getKey();
                        Integer soLuongObj = entry.getValue();

                        if (maComboObj == null || maComboObj <= 0) {
                            throw new SQLException(
                                    "Mã combo không hợp lệ."
                            );
                        }

                        if (soLuongObj == null || soLuongObj <= 0) {
                            throw new SQLException(
                                    "Số lượng combo không hợp lệ."
                            );
                        }

                        int maCombo = maComboObj;
                        int soLuong = soLuongObj;

                        // Lấy giá combo trực tiếp từ database
                        String sqlGia =
                                "SELECT Gia FROM Combo " +
                                "WHERE MaCombo = ? " +
                                "AND TrangThai = N'Đang bán'";

                        double giaCombo;

                        try (PreparedStatement ps =
                                conn.prepareStatement(sqlGia)) {

                            ps.setInt(1, maCombo);

                            try (ResultSet rs = ps.executeQuery()) {

                                if (!rs.next()) {
                                    throw new SQLException(
                                            "Combo mã " + maCombo
                                            + " không tồn tại hoặc đã ngừng bán."
                                    );
                                }

                                giaCombo = rs.getDouble("Gia");
                            }
                        }

                        // Trừ kho combo
                        String sqlTruKho =
                                "UPDATE Combo " +
                                "SET SoLuong = SoLuong - ? " +
                                "WHERE MaCombo = ? " +
                                "AND SoLuong >= ? " +
                                "AND TrangThai = N'Đang bán'";

                        try (PreparedStatement ps =
                                conn.prepareStatement(sqlTruKho)) {

                            ps.setInt(1, soLuong);
                            ps.setInt(2, maCombo);
                            ps.setInt(3, soLuong);

                            if (ps.executeUpdate() == 0) {

                                throw new SQLException(
                                        "Combo mã " + maCombo
                                        + " không đủ số lượng trong kho "
                                        + "hoặc đã ngừng bán."
                                );
                            }
                        }

                        double thanhTien = giaCombo * soLuong;

                        // Tạo chi tiết hóa đơn combo
                        String sqlChiTietCombo =
                                "INSERT INTO ChiTietHoaDon " +
                                "(MaHoaDon, MaVe, MaCombo, SoLuong, DonGia, ThanhTien) " +
                                "VALUES (?, NULL, ?, ?, ?, ?)";

                        try (PreparedStatement ps =
                                conn.prepareStatement(sqlChiTietCombo)) {

                            ps.setInt(1, maHoaDon);
                            ps.setInt(2, maCombo);
                            ps.setInt(3, soLuong);
                            ps.setDouble(4, giaCombo);
                            ps.setDouble(5, thanhTien);

                            ps.executeUpdate();
                        }

                        tongTien += thanhTien;
                    }
                }

                // =================================================
                // CẬP NHẬT TỔNG TIỀN HÓA ĐƠN
                // =================================================

                String sqlCapNhat =
                        "UPDATE HoaDon " +
                        "SET TongTien = ? " +
                        "WHERE MaHoaDon = ?";

                try (PreparedStatement ps =
                        conn.prepareStatement(sqlCapNhat)) {

                    ps.setDouble(1, tongTien);
                    ps.setInt(2, maHoaDon);

                    ps.executeUpdate();
                }

                conn.commit();

                return maHoaDon;

            } catch (Exception e) {

                conn.rollback();

                if (e instanceof SQLException) {
                    throw (SQLException) e;
                }

                throw new SQLException(
                        "Bán vé thất bại: " + e.getMessage(),
                        e
                );

            } finally {

                conn.setAutoCommit(true);
            }
        }
    }
}
