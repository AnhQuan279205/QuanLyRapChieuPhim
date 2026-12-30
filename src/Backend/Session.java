package Backend;

public class Session {
    public static final String QUAN_LY = "Quản lý", BAN_VE = "Nhân viên bán vé";
    public static int maNhanVien;
    public static String hoTen, vaiTro;

    public static boolean laQuanLy() { return QUAN_LY.equals(vaiTro); }

    public static void xoa() { maNhanVien = 0; hoTen = null; vaiTro = null; }
}