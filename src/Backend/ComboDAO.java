package Backend;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import database.DatabaseConnection;

public class ComboDAO {

    // Lấy toàn bộ danh sách combo
    public List<Combo> getAll() throws SQLException {
        List<Combo> list = new ArrayList<>();

        String sql = "SELECT * FROM Combo ORDER BY MaCombo DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        }

        return list;
    }

    // Tìm kiếm theo mã hoặc tên combo
    public List<Combo> search(String keyword) throws SQLException {
        List<Combo> list = new ArrayList<>();

        String sql = """
            SELECT * FROM Combo
            WHERE CAST(MaCombo AS NVARCHAR(20)) LIKE ?
               OR TenCombo LIKE ?
            ORDER BY MaCombo DESC
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String value = "%" + keyword.trim() + "%";

            ps.setString(1, value);
            ps.setString(2, value);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        }

        return list;
    }

    // Thêm combo
    public boolean insert(Combo combo) throws SQLException {

        String sql = """
            INSERT INTO Combo
            (TenCombo, MoTa, Gia, SoLuong, TrangThai)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, combo.getTenCombo());
            ps.setString(2, combo.getMoTa());
            ps.setBigDecimal(3, combo.getGia());
            ps.setInt(4, combo.getSoLuong());
            ps.setString(5, combo.getTrangThai());

            return ps.executeUpdate() > 0;
        }
    }

    // Cập nhật combo
    public boolean update(Combo combo) throws SQLException {

        String sql = """
            UPDATE Combo
            SET TenCombo = ?,
                MoTa = ?,
                Gia = ?,
                SoLuong = ?,
                TrangThai = ?
            WHERE MaCombo = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, combo.getTenCombo());
            ps.setString(2, combo.getMoTa());
            ps.setBigDecimal(3, combo.getGia());
            ps.setInt(4, combo.getSoLuong());
            ps.setString(5, combo.getTrangThai());
            ps.setInt(6, combo.getMaCombo());

            return ps.executeUpdate() > 0;
        }
    }

    // Xóa combo
    public boolean delete(int maCombo) throws SQLException {

        String sql = "DELETE FROM Combo WHERE MaCombo = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maCombo);

            return ps.executeUpdate() > 0;
        }
    }

    // Chuyển dữ liệu ResultSet thành đối tượng Combo
    private Combo mapResultSet(ResultSet rs) throws SQLException {

        Combo combo = new Combo();

        combo.setMaCombo(rs.getInt("MaCombo"));
        combo.setTenCombo(rs.getString("TenCombo"));
        combo.setMoTa(rs.getString("MoTa"));
        combo.setGia(rs.getBigDecimal("Gia"));
        combo.setSoLuong(rs.getInt("SoLuong"));
        combo.setTrangThai(rs.getString("TrangThai"));

        return combo;
    }
}