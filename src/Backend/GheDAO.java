package Backend;

import database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

public class GheDAO {

    private static final String PHONG_HOAT_DONG = "Hoạt động";

    // =====================================================
    // LẤY DANH SÁCH GHẾ
    // Cho phép xem ghế ở tất cả trạng thái phòng
    // =====================================================

    public List<Ghe> getAll() throws SQLException {

        List<Ghe> list = new ArrayList<>();

        String sql =
                "SELECT * FROM Ghe " +
                "ORDER BY MaPhong, TenGhe";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(readGhe(rs));
            }
        }

        return list;
    }

    // =====================================================
    // LẤY GHẾ THEO MÃ
    // =====================================================

    public Ghe getById(int maGhe) throws SQLException {

        String sql =
                "SELECT * FROM Ghe WHERE MaGhe = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maGhe);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return readGhe(rs);
                }
            }
        }

        return null;
    }

    // =====================================================
    // KIỂM TRA PHÒNG CÓ ĐANG HOẠT ĐỘNG KHÔNG
    // =====================================================

    private void kiemTraPhongHoatDong(
            Connection conn,
            int maPhong
    ) throws SQLException {

        if (maPhong <= 0) {
            throw new SQLException(
                    "Mã phòng chiếu không hợp lệ!"
            );
        }

        String sql =
                "SELECT TenPhong, TrangThai " +
                "FROM PhongChieu WITH (UPDLOCK, HOLDLOCK) " +
                "WHERE MaPhong = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maPhong);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new SQLException(
                            "Không tìm thấy phòng chiếu mã "
                            + maPhong + "!"
                    );
                }

                String trangThai = rs.getString("TrangThai");

                if (!PHONG_HOAT_DONG.equalsIgnoreCase(
                        trangThai == null ? "" : trangThai.trim()
                )) {

                    throw new SQLException(
                            "Không thể thao tác ghế!\n\n"
                            + "Phòng "
                            + rs.getString("TenPhong")
                            + " hiện đang ở trạng thái: "
                            + trangThai
                            + ".\nChỉ phòng Hoạt động mới được "
                            + "thêm, sửa hoặc xóa ghế."
                    );
                }
            }
        }
    }

    // =====================================================
    // THÊM GHẾ
    // =====================================================

    public boolean insert(Ghe ghe) throws SQLException {

        if (ghe == null) {
            throw new SQLException(
                    "Thông tin ghế không được để trống!"
            );
        }

        if (ghe.getMaPhong() <= 0) {
            throw new SQLException(
                    "Vui lòng chọn phòng chiếu hợp lệ!"
            );
        }

        if (ghe.getTenGhe() == null
                || ghe.getTenGhe().trim().isEmpty()) {
            throw new SQLException(
                    "Tên ghế không được để trống!"
            );
        }

        String tenGhe = ghe.getTenGhe().trim();

        String maGheCode = String.format(
                "P%02d-%s",
                ghe.getMaPhong(),
                tenGhe
        );

        String sql =
                "INSERT INTO Ghe " +
                "(MaGheCode, MaPhong, TenGhe, LoaiGhe, GiaPhuThu, TrangThai) " +
                "VALUES (?, ?, ?, N'Thường', 0, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                // Kiểm tra trạng thái phòng ngay trong transaction
                kiemTraPhongHoatDong(
                        conn,
                        ghe.getMaPhong()
                );

                try (PreparedStatement ps =
                        conn.prepareStatement(sql)) {

                    ps.setString(1, maGheCode);
                    ps.setInt(2, ghe.getMaPhong());
                    ps.setString(3, tenGhe);
                    ps.setString(4, ghe.getTrangThai());

                    boolean result = ps.executeUpdate() > 0;

                    conn.commit();

                    return result;
                }

            } catch (Exception e) {

                conn.rollback();

                if (e instanceof SQLException) {
                    throw (SQLException) e;
                }

                throw new SQLException(
                        "Thêm ghế thất bại: " + e.getMessage(),
                        e
                );

            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // =====================================================
    // CẬP NHẬT GHẾ
    // Kiểm tra cả phòng cũ và phòng mới
    // =====================================================

    public boolean update(Ghe ghe) throws SQLException {

        if (ghe == null) {
            throw new SQLException(
                    "Thông tin ghế không được để trống!"
            );
        }

        if (ghe.getMaGhe() <= 0) {
            throw new SQLException(
                    "Mã ghế không hợp lệ!"
            );
        }

        if (ghe.getMaPhong() <= 0) {
            throw new SQLException(
                    "Vui lòng chọn phòng chiếu hợp lệ!"
            );
        }

        if (ghe.getTenGhe() == null
                || ghe.getTenGhe().trim().isEmpty()) {
            throw new SQLException(
                    "Tên ghế không được để trống!"
            );
        }

        String tenGhe = ghe.getTenGhe().trim();

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                // Lấy phòng hiện tại của ghế
                int maPhongCu;

                String sqlPhongCu =
                        "SELECT MaPhong FROM Ghe " +
                        "WITH (UPDLOCK, HOLDLOCK) " +
                        "WHERE MaGhe = ?";

                try (PreparedStatement ps =
                        conn.prepareStatement(sqlPhongCu)) {

                    ps.setInt(1, ghe.getMaGhe());

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "Không tìm thấy ghế cần cập nhật!"
                            );
                        }

                        maPhongCu = rs.getInt("MaPhong");
                    }
                }

                // Phòng cũ phải hoạt động
                kiemTraPhongHoatDong(
                        conn,
                        maPhongCu
                );

                // Phòng mới phải hoạt động
                if (maPhongCu != ghe.getMaPhong()) {

                    kiemTraPhongHoatDong(
                            conn,
                            ghe.getMaPhong()
                    );
                }

                String maGheCode = String.format(
                        "P%02d-%s",
                        ghe.getMaPhong(),
                        tenGhe
                );

                String sql =
                        "UPDATE Ghe SET " +
                        "MaGheCode = ?, " +
                        "MaPhong = ?, " +
                        "TenGhe = ?, " +
                        "LoaiGhe = N'Thường', " +
                        "GiaPhuThu = 0, " +
                        "TrangThai = ? " +
                        "WHERE MaGhe = ?";

                try (PreparedStatement ps =
                        conn.prepareStatement(sql)) {

                    ps.setString(1, maGheCode);
                    ps.setInt(2, ghe.getMaPhong());
                    ps.setString(3, tenGhe);
                    ps.setString(4, ghe.getTrangThai());
                    ps.setInt(5, ghe.getMaGhe());

                    boolean result = ps.executeUpdate() > 0;

                    conn.commit();

                    return result;
                }

            } catch (Exception e) {

                conn.rollback();

                if (e instanceof SQLException) {
                    throw (SQLException) e;
                }

                throw new SQLException(
                        "Cập nhật ghế thất bại: " + e.getMessage(),
                        e
                );

            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // =====================================================
    // XÓA GHẾ
    // Chỉ cho phép xóa ghế thuộc phòng đang hoạt động
    // =====================================================

    public boolean delete(int maGhe) throws SQLException {

        if (maGhe <= 0) {
            throw new SQLException(
                    "Mã ghế không hợp lệ!"
            );
        }

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                int maPhong;

                String sqlPhong =
                        "SELECT MaPhong FROM Ghe " +
                        "WITH (UPDLOCK, HOLDLOCK) " +
                        "WHERE MaGhe = ?";

                try (PreparedStatement ps =
                        conn.prepareStatement(sqlPhong)) {

                    ps.setInt(1, maGhe);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "Không tìm thấy ghế cần xóa!"
                            );
                        }

                        maPhong = rs.getInt("MaPhong");
                    }
                }

                // Kiểm tra trạng thái phòng
                kiemTraPhongHoatDong(
                        conn,
                        maPhong
                );

                // Không xóa ghế đã có vé
                String sqlKiemTraVe =
                        "SELECT COUNT(*) AS SoLuong " +
                        "FROM Ve WHERE MaGhe = ?";

                try (PreparedStatement ps =
                        conn.prepareStatement(sqlKiemTraVe)) {

                    ps.setInt(1, maGhe);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next() && rs.getInt("SoLuong") > 0) {

                            throw new SQLException(
                                    "Không thể xóa ghế này vì đã có vé "
                                    + "được tạo trong hệ thống.\n"
                                    + "Hãy giữ lại dữ liệu lịch sử."
                            );
                        }
                    }
                }

                String sql =
                        "DELETE FROM Ghe WHERE MaGhe = ?";

                try (PreparedStatement ps =
                        conn.prepareStatement(sql)) {

                    ps.setInt(1, maGhe);

                    boolean result = ps.executeUpdate() > 0;

                    conn.commit();

                    return result;
                }

            } catch (Exception e) {

                conn.rollback();

                if (e instanceof SQLException) {
                    throw (SQLException) e;
                }

                throw new SQLException(
                        "Xóa ghế thất bại: " + e.getMessage(),
                        e
                );

            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // =====================================================
    // TÌM KIẾM GHẾ
    // =====================================================

    public List<Ghe> search(String keyword) throws SQLException {

        List<Ghe> list = new ArrayList<>();

        if (keyword == null) {
            keyword = "";
        }

        keyword = keyword.trim();

        String sql =
                "SELECT * FROM Ghe " +
                "WHERE MaGheCode LIKE ? " +
                "OR TenGhe LIKE ? " +
                "ORDER BY MaPhong, TenGhe";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    list.add(readGhe(rs));
                }
            }
        }

        return list;
    }

    // =====================================================
    // LẤY DANH SÁCH PHÒNG
    // Giữ tất cả phòng để vẫn xem được ghế phòng bảo trì
    // =====================================================

    public Map<Integer, String> getDanhSachPhong()
            throws SQLException {

        Map<Integer, String> map = new LinkedHashMap<>();

        String sql =
                "SELECT MaPhong, TenPhong " +
                "FROM PhongChieu " +
                "ORDER BY MaPhong";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                map.put(
                        rs.getInt("MaPhong"),
                        rs.getString("TenPhong")
                );
            }
        }

        return map;
    }

    // =====================================================
    // LẤY TRẠNG THÁI PHÒNG
    // =====================================================

    public String getTrangThaiPhong(int maPhong)
            throws SQLException {

        String sql =
                "SELECT TrangThai FROM PhongChieu " +
                "WHERE MaPhong = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maPhong);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getString("TrangThai");
                }
            }
        }

        throw new SQLException(
                "Không tìm thấy phòng chiếu mã " + maPhong + "!"
        );
    }

    // =====================================================
    // ĐỌC DỮ LIỆU GHẾ
    // =====================================================

    private Ghe readGhe(ResultSet rs) throws SQLException {

        Ghe ghe = new Ghe();

        ghe.setMaGhe(rs.getInt("MaGhe"));
        ghe.setMaGheCode(rs.getString("MaGheCode"));
        ghe.setMaPhong(rs.getInt("MaPhong"));
        ghe.setTenGhe(rs.getString("TenGhe"));

        ghe.setLoaiGhe("Thường");
        ghe.setGiaPhuThu(0);

        ghe.setTrangThai(rs.getString("TrangThai"));

        return ghe;
    }
}
