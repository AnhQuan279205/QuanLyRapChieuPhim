package Backend;

import database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TrangThaiPhongDAO {

    private static final String HOAT_DONG = "Hoạt động";

    /**
     * Kiểm tra phòng có đang hoạt động hay không.
     * Dùng trước khi tạo suất chiếu hoặc bán vé.
     */
    public boolean kiemTraPhongHoatDong(int maPhong)
            throws SQLException {

        String sql = """
            SELECT TrangThai
            FROM PhongChieu
            WHERE MaPhong = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maPhong);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new SQLException(
                        "Không tìm thấy phòng chiếu mã " + maPhong + "!"
                    );
                }

                String trangThai = rs.getString("TrangThai");

                if (!HOAT_DONG.equalsIgnoreCase(trangThai)) {
                    throw new SQLException(
                        "Phòng chiếu hiện đang ở trạng thái "
                        + trangThai
                        + ". Không thể tạo suất chiếu hoặc bán vé!"
                    );
                }

                return true;
            }
        }
    }

    /**
     * Kiểm tra phòng có thể chuyển sang Bảo trì
     * hoặc Ngừng hoạt động hay không.
     *
     * Không cho phép chuyển nếu còn suất chiếu tương lai.
     */
    public void kiemTraCoTheNgungHoatDong(
            int maPhong
    ) throws SQLException {

        String sql = """
            SELECT COUNT(*) AS SoLuong
            FROM SuatChieu
            WHERE MaPhong = ?
              AND (
                    NgayChieu > CAST(GETDATE() AS DATE)
                    OR (
                        NgayChieu = CAST(GETDATE() AS DATE)
                        AND GioBatDau > CAST(GETDATE() AS TIME)
                    )
              )
              AND TrangThai <> N'Đã hủy'
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maPhong);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    int soLuong = rs.getInt("SoLuong");

                    if (soLuong > 0) {
                        throw new SQLException(
                            "Không thể chuyển trạng thái phòng!\n\n"
                            + "Phòng vẫn còn "
                            + soLuong
                            + " suất chiếu trong tương lai.\n"
                            + "Vui lòng xử lý các suất chiếu này trước."
                        );
                    }
                }
            }
        }
    }

    /**
     * Lấy trạng thái hiện tại của phòng.
     */
    public String getTrangThaiPhong(int maPhong)
            throws SQLException {

        String sql = """
            SELECT TrangThai
            FROM PhongChieu
            WHERE MaPhong = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maPhong);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getString("TrangThai");
                }

                throw new SQLException(
                    "Không tìm thấy phòng chiếu mã " + maPhong + "!"
                );
            }
        }
    }
}