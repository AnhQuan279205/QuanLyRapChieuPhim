package Backend;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class PhimService {

    private final PhimDAO phimDAO = new PhimDAO();

    public List<Phim> getAll() throws SQLException {
        return phimDAO.getAll();
    }

    public Phim getById(int maPhim) throws SQLException {

        if (maPhim <= 0) {
            throw new IllegalArgumentException("Mã phim không hợp lệ!");
        }

        return phimDAO.getById(maPhim);
    }

    // Thêm phim theo cách cũ
    public boolean insert(Phim p) throws SQLException {

        validate(p);
        return phimDAO.insert(p);
    }

    // Thêm phim kèm thể loại
    public boolean insert(
            Phim p,
            List<Integer> danhSachTheLoai
    ) throws SQLException {

        validate(p);
        validateTheLoai(danhSachTheLoai);

        return phimDAO.insert(p, danhSachTheLoai);
    }

    // Cập nhật phim theo cách cũ
    public boolean update(Phim p) throws SQLException {

        if (p == null || p.getMaPhim() <= 0) {
            throw new IllegalArgumentException("Mã phim không hợp lệ!");
        }

        validate(p);
        return phimDAO.update(p);
    }

    // Cập nhật phim kèm thể loại
    public boolean update(
            Phim p,
            List<Integer> danhSachTheLoai
    ) throws SQLException {

        if (p == null || p.getMaPhim() <= 0) {
            throw new IllegalArgumentException("Mã phim không hợp lệ!");
        }

        validate(p);
        validateTheLoai(danhSachTheLoai);

        return phimDAO.update(p, danhSachTheLoai);
    }

    public boolean delete(int maPhim) throws SQLException {

        if (maPhim <= 0) {
            throw new IllegalArgumentException("Mã phim không hợp lệ!");
        }

        return phimDAO.delete(maPhim);
    }

    public List<Phim> search(String keyword) throws SQLException {

        if (keyword == null) {
            keyword = "";
        }

        return phimDAO.search(keyword.trim());
    }

    public List<Phim> getByTheLoai(int maTheLoai)
            throws SQLException {

        if (maTheLoai <= 0) {
            throw new IllegalArgumentException(
                    "Mã thể loại không hợp lệ!"
            );
        }

        return phimDAO.getByTheLoai(maTheLoai);
    }

    // Lấy thể loại đã gán cho phim
    public List<Integer> getTheLoaiByPhim(int maPhim)
            throws SQLException {

        if (maPhim <= 0) {
            throw new IllegalArgumentException("Mã phim không hợp lệ!");
        }

        return phimDAO.getTheLoaiByPhim(maPhim);
    }

    // Kiểm tra danh sách thể loại
    private void validateTheLoai(List<Integer> danhSachTheLoai) {

        if (danhSachTheLoai == null || danhSachTheLoai.isEmpty()) {
            throw new IllegalArgumentException(
                    "Vui lòng chọn ít nhất một thể loại phim!"
            );
        }

        Set<Integer> ds = new LinkedHashSet<>(danhSachTheLoai);

        for (Integer maTheLoai : ds) {

            if (maTheLoai == null || maTheLoai <= 0) {
                throw new IllegalArgumentException(
                        "Mã thể loại không hợp lệ!"
                );
            }
        }
    }

    // Kiểm tra dữ liệu phim
    private void validate(Phim p) {

        if (p == null) {
            throw new IllegalArgumentException(
                    "Thông tin phim không được để trống!"
            );
        }

        if (p.getTenPhim() == null
                || p.getTenPhim().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Tên phim không được để trống!"
            );
        }

        if (p.getThoiLuong() <= 0) {
            throw new IllegalArgumentException(
                    "Thời lượng phim phải lớn hơn 0!"
            );
        }

        if (p.getDoTuoi() == null
                || p.getDoTuoi().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Vui lòng chọn độ tuổi!"
            );
        }

        String doTuoi = p.getDoTuoi().trim();

        if (!doTuoi.equals("P")
                && !doTuoi.equals("K")
                && !doTuoi.equals("T13")
                && !doTuoi.equals("T16")
                && !doTuoi.equals("T18")
                && !doTuoi.equals("C")) {

            throw new IllegalArgumentException(
                    "Độ tuổi không hợp lệ!"
            );
        }

        String ngayBD = p.getNgayKhoiChieu();
        String ngayKT = p.getNgayKetThuc();

        java.sql.Date batDau = null;
        java.sql.Date ketThuc = null;

        try {

            if (ngayBD != null && !ngayBD.trim().isEmpty()) {
                batDau = java.sql.Date.valueOf(ngayBD.trim());
            }

            if (ngayKT != null && !ngayKT.trim().isEmpty()) {
                ketThuc = java.sql.Date.valueOf(ngayKT.trim());
            }

        } catch (IllegalArgumentException e) {

            throw new IllegalArgumentException(
                    "Ngày phải đúng định dạng yyyy-MM-dd!"
            );
        }

        if (batDau != null && ketThuc != null
                && batDau.after(ketThuc)) {

            throw new IllegalArgumentException(
                    "Ngày khởi chiếu không được sau ngày kết thúc!"
            );
        }

        if (p.getTrangThai() == null
                || p.getTrangThai().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Vui lòng chọn trạng thái phim!"
            );
        }
    }
}