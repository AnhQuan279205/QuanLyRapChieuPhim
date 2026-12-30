package Backend;

import java.util.List;

public class KhachHangService {

    private KhachHangDAO dao = new KhachHangDAO();

    // LAY DANH SACH
    public List<KhachHang> getAll() {
        return dao.getAll();
    }

    // TIM KIEM
    public List<KhachHang> search(String keyword) {
        return dao.search(keyword);
    }

    // DEM KHACH HANG
    public int count() {
        return dao.count();
    }

    // KIEM TRA DU LIEU
    private String validate(KhachHang kh) {

        if (kh.getHoTen() == null || kh.getHoTen().trim().isEmpty()) {
            return "Họ tên khách hàng không được để trống!";
        }

        String phone = kh.getSoDienThoai();

        if (phone != null && !phone.trim().isEmpty()) {

            if (!phone.trim().matches("[0-9]{9,15}")) {
                return "Số điện thoại phải có từ 9 đến 15 chữ số!";
            }
        }

        String email = kh.getEmail();

        if (email != null && !email.trim().isEmpty()) {

            if (!email.trim().matches(
                    "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
                return "Email không hợp lệ!";
            }
        }

        return null;
    }

    // THEM
    public String insert(KhachHang kh) {

        String error = validate(kh);

        if (error != null) {
            return error;
        }

        if (kh.getSoDienThoai() != null
                && kh.getSoDienThoai().trim().isEmpty()) {
            kh.setSoDienThoai(null);
        }

        if (kh.getEmail() != null
                && kh.getEmail().trim().isEmpty()) {
            kh.setEmail(null);
        }

        return dao.insert(kh)
                ? null : "Không thể thêm khách hàng! Kiểm tra dữ liệu hoặc số điện thoại đã tồn tại.";
    }

    // SUA
    public String update(KhachHang kh) {

        String error = validate(kh);

        if (error != null) {
            return error;
        }

        if (kh.getSoDienThoai() != null
                && kh.getSoDienThoai().trim().isEmpty()) {
            kh.setSoDienThoai(null);
        }

        if (kh.getEmail() != null
                && kh.getEmail().trim().isEmpty()) {
            kh.setEmail(null);
        }

        return dao.update(kh)
                ? null : "Không thể cập nhật khách hàng! Kiểm tra dữ liệu hoặc số điện thoại đã tồn tại.";
    }

    // XOA
    public boolean delete(int maKhachHang) {
        return dao.delete(maKhachHang);
    }
}