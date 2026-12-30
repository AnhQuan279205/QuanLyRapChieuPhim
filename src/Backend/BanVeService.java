package Backend;

import java.sql.SQLException;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BanVeService {

    private final BanVeDAO banVeDAO = new BanVeDAO();

    // Lấy danh sách ghế trong suất chiếu
    public List<Ghe> getDanhSachGheTheoSuatChieu(int maSuatChieu)
            throws SQLException {

        if (maSuatChieu <= 0) {
            throw new IllegalArgumentException(
                    "Mã suất chiếu không hợp lệ."
            );
        }

        return banVeDAO.getDanhSachGheTheoSuatChieu(maSuatChieu);
    }

    // Lấy danh sách ghế còn trống
    public List<Ghe> getGheTrongSuatChieu(int maSuatChieu)
            throws SQLException {

        if (maSuatChieu <= 0) {
            throw new IllegalArgumentException(
                    "Mã suất chiếu không hợp lệ."
            );
        }

        return banVeDAO.getGheTrongSuatChieu(maSuatChieu);
    }

    // Lấy giá vé của suất chiếu
    public double getGiaVeSuatChieu(int maSuatChieu)
            throws SQLException {

        if (maSuatChieu <= 0) {
            throw new IllegalArgumentException(
                    "Mã suất chiếu không hợp lệ."
            );
        }

        return banVeDAO.getGiaVeSuatChieu(maSuatChieu);
    }

    // Tính giá vé của một ghế
    public double tinhGiaVe(int maSuatChieu, int maGhe)
            throws SQLException {

        if (maSuatChieu <= 0 || maGhe <= 0) {
            throw new IllegalArgumentException(
                    "Thông tin suất chiếu hoặc ghế không hợp lệ."
            );
        }

        return banVeDAO.tinhGiaVe(maSuatChieu, maGhe);
    }

    // Lấy danh sách combo đang bán
    public List<ComboBan> getComboDangBan() throws SQLException {
        return banVeDAO.getComboDangBan();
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
            throw new IllegalArgumentException(
                    "Vui lòng chọn suất chiếu."
            );
        }

        if (danhSachMaGhe == null || danhSachMaGhe.isEmpty()) {
            throw new IllegalArgumentException(
                    "Vui lòng chọn ghế."
            );
        }

        for (Integer maGhe : danhSachMaGhe) {
            if (maGhe == null || maGhe <= 0) {
                throw new IllegalArgumentException(
                        "Mã ghế không hợp lệ."
                );
            }
        }

        Set<Integer> set = new HashSet<>(danhSachMaGhe);

        if (set.size() != danhSachMaGhe.size()) {
            throw new IllegalArgumentException(
                    "Danh sách có ghế bị trùng."
            );
        }

        if (danhSachCombo != null) {
            for (Map.Entry<Integer, Integer> e
                    : danhSachCombo.entrySet()) {

                if (e.getKey() == null || e.getKey() <= 0
                        || e.getValue() == null || e.getValue() <= 0) {

                    throw new IllegalArgumentException(
                            "Thông tin combo không hợp lệ."
                    );
                }
            }
        }

        if (maNhanVien <= 0) {
            throw new IllegalArgumentException(
                    "Mã nhân viên không hợp lệ."
            );
        }

        if (phuongThucThanhToan == null
                || phuongThucThanhToan.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Vui lòng chọn phương thức thanh toán."
            );
        }

        // Chuẩn hóa tên khách hàng nhập tự do
        if (tenKhachHangLe != null) {
            tenKhachHangLe = tenKhachHangLe.trim();

            if (tenKhachHangLe.isEmpty()) {
                tenKhachHangLe = null;
            }
        }

        // Nếu chọn khách hàng đã có trong database,
        // không lưu tên khách lẻ
        if (maKhachHang != null) {
            tenKhachHangLe = null;
        }

        return banVeDAO.banVe(
                maSuatChieu,
                danhSachMaGhe,
                danhSachCombo,
                maKhachHang,
                tenKhachHangLe,
                maNhanVien,
                phuongThucThanhToan.trim()
        );
    }
}