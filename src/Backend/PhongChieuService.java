package Backend;

import java.sql.SQLException;
import java.util.List;

public class PhongChieuService {

    private final PhongChieuDAO dao = new PhongChieuDAO();
    private final TrangThaiPhongDAO trangThaiDAO = new TrangThaiPhongDAO();

    // =====================================================
    // LẤY DANH SÁCH PHÒNG
    // =====================================================

    public List<PhongChieu> getAll() throws SQLException {
        return dao.getAll();
    }

    // =====================================================
    // LẤY PHÒNG THEO MÃ
    // =====================================================

    public PhongChieu getById(int maPhong) throws SQLException {

        if (maPhong <= 0) {
            throw new SQLException("Mã phòng không hợp lệ!");
        }

        return dao.getById(maPhong);
    }

    // =====================================================
    // TÌM KIẾM PHÒNG
    // =====================================================

    public List<PhongChieu> search(String keyword)
            throws SQLException {

        return dao.search(keyword == null ? "" : keyword.trim());
    }

    // =====================================================
    // THÊM PHÒNG
    // =====================================================

    public boolean insert(PhongChieu phong) throws SQLException {

        validate(phong);

        if (!"Hoạt động".equalsIgnoreCase(phong.getTrangThai())) {
            throw new SQLException(
                "Phòng mới phải có trạng thái Hoạt động!"
            );
        }

        return dao.insert(phong);
    }

    // =====================================================
    // CẬP NHẬT PHÒNG
    // =====================================================

    public boolean update(PhongChieu phong) throws SQLException {

        validate(phong);

        if (phong.getMaPhong() <= 0) {
            throw new SQLException("Mã phòng không hợp lệ!");
        }

        // Lấy trạng thái hiện tại trong database
        String trangThaiCu =
            trangThaiDAO.getTrangThaiPhong(phong.getMaPhong());

        String trangThaiMoi = phong.getTrangThai().trim();

        boolean dangHoatDong =
            "Hoạt động".equalsIgnoreCase(trangThaiCu);

        boolean chuyenSangKhongHoatDong =
            !"Hoạt động".equalsIgnoreCase(trangThaiMoi);

        /*
         * Chỉ kiểm tra khi phòng đang hoạt động
         * và người dùng chuyển sang Bảo trì hoặc Ngừng hoạt động.
         */
        if (dangHoatDong && chuyenSangKhongHoatDong) {

            trangThaiDAO.kiemTraCoTheNgungHoatDong(
                phong.getMaPhong()
            );
        }

        return dao.update(phong);
    }

    // =====================================================
    // XÓA PHÒNG
    // =====================================================

    public boolean delete(int maPhong) throws SQLException {

        if (maPhong <= 0) {
            throw new SQLException("Mã phòng không hợp lệ!");
        }

        return dao.delete(maPhong);
    }

    // =====================================================
    // KIỂM TRA TRẠNG THÁI PHÒNG
    // =====================================================

    public boolean kiemTraPhongHoatDong(int maPhong)
            throws SQLException {

        return trangThaiDAO.kiemTraPhongHoatDong(maPhong);
    }

    public String getTrangThaiPhong(int maPhong)
            throws SQLException {

        return trangThaiDAO.getTrangThaiPhong(maPhong);
    }

    // =====================================================
    // VALIDATE
    // =====================================================

    private void validate(PhongChieu phong) throws SQLException {

        if (phong == null) {
            throw new SQLException("Thông tin phòng không được để trống!");
        }

        if (phong.getTenPhong() == null
                || phong.getTenPhong().trim().isEmpty()) {

            throw new SQLException("Tên phòng không được để trống!");
        }

        if (phong.getTenPhong().trim().length() > 100) {
            throw new SQLException("Tên phòng không được vượt quá 100 ký tự!");
        }

        if (phong.getLoaiPhong() == null
                || phong.getLoaiPhong().trim().isEmpty()) {

            throw new SQLException("Loại phòng không được để trống!");
        }

        if (phong.getSoLuongGhe() <= 0) {
            throw new SQLException("Số lượng ghế phải lớn hơn 0!");
        }

        if (phong.getTrangThai() == null
                || phong.getTrangThai().trim().isEmpty()) {

            throw new SQLException("Vui lòng chọn trạng thái phòng!");
        }

        String trangThai = phong.getTrangThai().trim();

        if (!trangThai.equals("Hoạt động")
                && !trangThai.equals("Bảo trì")
                && !trangThai.equals("Ngừng hoạt động")) {

            throw new SQLException("Trạng thái phòng không hợp lệ!");
        }
    }
}