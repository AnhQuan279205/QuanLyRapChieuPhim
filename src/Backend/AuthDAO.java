package Backend;

import database.DatabaseConnection;
import java.security.*;
import java.sql.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class AuthDAO {

    public boolean dangNhap(String user, String pass) throws Exception {
        String sql = "SELECT t.MatKhau, t.VaiTro, n.MaNhanVien, n.HoTen FROM TaiKhoan t "
                + "JOIN NhanVien n ON n.MaNhanVien = t.MaNhanVien "
                + "WHERE t.TenDangNhap = ? AND t.TrangThai = N'Hoạt động' AND n.TrangThai = N'Đang làm'";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, user);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return false;
                String luu = rs.getString(1);
                boolean daBam = luu.contains(":");
                boolean dung = daBam
                        ? luu.equals(bam(pass, Base64.getDecoder().decode(luu.split(":")[0])))
                        : luu.equals(pass);
                if (!dung) return false;
                Session.vaiTro = rs.getString(2);
                Session.maNhanVien = rs.getInt(3);
                Session.hoTen = rs.getString(4);
            }
            // Mật khẩu mẫu dạng chữ thường được mã hóa sau lần đăng nhập đầu
            try (PreparedStatement up = c.prepareStatement(
                    "UPDATE TaiKhoan SET MatKhau = ? WHERE TenDangNhap = ? AND MatKhau = ?")) {
                up.setString(1, bam(pass, null));
                up.setString(2, user);
                up.setString(3, pass);
                up.executeUpdate();
            }
            return true;
        }
    }

    // Đăng ký cho nhân viên đã có hồ sơ, phải được một Quản lý xác nhận
    public void dangKy(int maNV, String user, String pass, String userQL, String passQL) throws Exception {
        String cuTen = Session.hoTen, cuVaiTro = Session.vaiTro;
        int cuMa = Session.maNhanVien;
        boolean ok = dangNhap(userQL, passQL) && Session.laQuanLy();
        Session.hoTen = cuTen; Session.vaiTro = cuVaiTro; Session.maNhanVien = cuMa;
        if (!ok) throw new Exception("Tài khoản quản lý xác nhận không đúng.");

        try (Connection c = DatabaseConnection.getConnection()) {
            String vaiTro;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT ChucVu FROM NhanVien WHERE MaNhanVien = ? AND TrangThai = N'Đang làm'")) {
                ps.setInt(1, maNV);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new Exception("Không tìm thấy nhân viên đang làm.");
                    vaiTro = rs.getString(1);
                }
            }
            if (!Session.QUAN_LY.equals(vaiTro) && !Session.BAN_VE.equals(vaiTro))
                throw new Exception("Chức vụ này không được cấp tài khoản.");
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO TaiKhoan (TenDangNhap, MatKhau, VaiTro, MaNhanVien) VALUES (?, ?, ?, ?)")) {
                ps.setString(1, user);
                ps.setString(2, bam(pass, null));
                ps.setNString(3, vaiTro);
                ps.setInt(4, maNV);
                ps.executeUpdate();
            } catch (SQLException e) {
                if (e.getErrorCode() == 2627 || e.getErrorCode() == 2601)
                    throw new Exception("Tên đăng nhập đã tồn tại hoặc nhân viên đã có tài khoản.");
                throw e;
            }
        }
    }

    private static String bam(String pass, byte[] salt) throws GeneralSecurityException {
        if (salt == null) {
            salt = new byte[16];
            new SecureRandom().nextBytes(salt);
        }
        byte[] h = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(new PBEKeySpec(pass.toCharArray(), salt, 65536, 256)).getEncoded();
        Base64.Encoder b = Base64.getEncoder();
        return b.encodeToString(salt) + ":" + b.encodeToString(h);
    }
}