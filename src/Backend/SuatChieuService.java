package Backend;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class SuatChieuService {

    private final SuatChieuDAO dao = new SuatChieuDAO();

    private final TrangThaiPhongDAO trangThaiPhongDAO =
            new TrangThaiPhongDAO();

    // =====================================================
    // LẤY DANH SÁCH SUẤT CHIẾU
    // =====================================================

    public List<SuatChieu> getAll() throws SQLException {
        return dao.getAll();
    }

    // =====================================================
    // LẤY DANH SÁCH PHIM & PHÒNG CHIẾU CHO COMBOBOX
    // =====================================================

    public List<Object[]> getDanhSachPhim() throws SQLException {
        return dao.getDanhSachPhim();
    }

    public List<Object[]> getDanhSachPhong() throws SQLException {
        return dao.getDanhSachPhong();
    }

    // =====================================================
    // TÌM KIẾM SUẤT CHIẾU
    // =====================================================

    public List<SuatChieu> search(String keyword)
            throws SQLException {

        if (keyword == null) {
            keyword = "";
        }

        return dao.search(keyword.trim());
    }

    // =====================================================
    // THÊM SUẤT CHIẾU
    // =====================================================

    public boolean insert(SuatChieu suatChieu)
            throws SQLException {

        // Kiểm tra dữ liệu
        validate(suatChieu);

        // Kiểm tra phòng có đang hoạt động không
        trangThaiPhongDAO.kiemTraPhongHoatDong(
                suatChieu.getMaPhong()
        );

        // Kiểm tra trùng lịch
        if (dao.checkTrungLich(suatChieu)) {

            throw new SQLException(
                    "Phòng chiếu đã có suất chiếu trùng thời gian!"
            );
        }

        return dao.insert(suatChieu);
    }

    // =====================================================
    // CẬP NHẬT SUẤT CHIẾU
    // =====================================================

    public boolean update(SuatChieu suatChieu)
            throws SQLException {

        if (suatChieu == null) {
            throw new SQLException(
                    "Thông tin suất chiếu không được để trống!"
            );
        }

        if (suatChieu.getMaSuatChieu() <= 0) {
            throw new SQLException(
                    "Mã suất chiếu không hợp lệ!"
            );
        }

        // Kiểm tra dữ liệu
        validate(suatChieu);

        // Kiểm tra phòng mới có đang hoạt động không
        trangThaiPhongDAO.kiemTraPhongHoatDong(
                suatChieu.getMaPhong()
        );

        // Kiểm tra trùng lịch
        if (dao.checkTrungLich(suatChieu)) {

            throw new SQLException(
                    "Phòng chiếu đã có suất chiếu trùng thời gian!"
            );
        }

        return dao.update(suatChieu);
    }

    // =====================================================
    // XÓA SUẤT CHIẾU
    // =====================================================

    public boolean delete(int maSuatChieu)
            throws SQLException {

        if (maSuatChieu <= 0) {
            throw new SQLException(
                    "Mã suất chiếu không hợp lệ!"
            );
        }

        return dao.delete(maSuatChieu);
    }

    // =====================================================
    // KIỂM TRA TRẠNG THÁI PHÒNG
    // =====================================================

    public boolean kiemTraPhongHoatDong(int maPhong)
            throws SQLException {

        return trangThaiPhongDAO.kiemTraPhongHoatDong(
                maPhong
        );
    }

    // =====================================================
    // VALIDATE DỮ LIỆU SUẤT CHIẾU
    // =====================================================

    private void validate(SuatChieu suatChieu)
            throws SQLException {

        if (suatChieu == null) {
            throw new SQLException(
                    "Thông tin suất chiếu không được để trống!"
            );
        }

        if (suatChieu.getMaPhim() <= 0) {
            throw new SQLException(
                    "Vui lòng chọn phim hợp lệ!"
            );
        }

        if (suatChieu.getMaPhong() <= 0) {
            throw new SQLException(
                    "Vui lòng chọn phòng chiếu hợp lệ!"
            );
        }

        if (suatChieu.getNgayChieu() == null
                || suatChieu.getNgayChieu().trim().isEmpty()) {

            throw new SQLException(
                    "Ngày chiếu không được để trống!"
            );
        }

        if (suatChieu.getGioBatDau() == null
                || suatChieu.getGioBatDau().trim().isEmpty()) {

            throw new SQLException(
                    "Giờ bắt đầu không được để trống!"
            );
        }

        if (suatChieu.getGioKetThuc() == null
                || suatChieu.getGioKetThuc().trim().isEmpty()) {

            throw new SQLException(
                    "Giờ kết thúc không được để trống!"
            );
        }

        // Kiểm tra định dạng ngày và giờ
        LocalDate ngayChieu;
        LocalTime gioBatDau;
        LocalTime gioKetThuc;

        try {

            ngayChieu = LocalDate.parse(
                    suatChieu.getNgayChieu().trim()
            );

            gioBatDau = LocalTime.parse(
                    suatChieu.getGioBatDau().trim()
            );

            gioKetThuc = LocalTime.parse(
                    suatChieu.getGioKetThuc().trim()
            );

        } catch (Exception e) {

            throw new SQLException(
                    "Ngày hoặc giờ chiếu không đúng định dạng!\n"
                    + "Định dạng ngày: yyyy-MM-dd\n"
                    + "Định dạng giờ: HH:mm"
            );
        }

        // Kiểm tra giờ kết thúc
        if (!gioKetThuc.isAfter(gioBatDau)) {

            throw new SQLException(
                    "Giờ kết thúc phải sau giờ bắt đầu!"
            );
        }

        // Kiểm tra giá vé
        if (suatChieu.getGiaVe() <= 0) {

            throw new SQLException(
                    "Giá vé phải lớn hơn 0!"
            );
        }

        // Kiểm tra trạng thái
        if (suatChieu.getTrangThai() == null
                || suatChieu.getTrangThai().trim().isEmpty()) {

            throw new SQLException(
                    "Vui lòng chọn trạng thái suất chiếu!"
            );
        }
    }
}