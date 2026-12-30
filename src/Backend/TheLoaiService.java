package Backend;

import java.sql.SQLException;
import java.util.List;

public class TheLoaiService {

    private TheLoaiDAO theLoaiDAO = new TheLoaiDAO();

    // Lấy danh sách thể loại
    public List<TheLoai> getAll() throws SQLException {
        return theLoaiDAO.getAll();
    }

    // Lấy thể loại theo mã
    public TheLoai getById(int maTheLoai) throws SQLException {

        if (maTheLoai <= 0) {
            throw new IllegalArgumentException("Mã thể loại không hợp lệ!");
        }

        return theLoaiDAO.getById(maTheLoai);
    }

    // Thêm thể loại
    public boolean insert(TheLoai tl) throws SQLException {

        validate(tl);

        return theLoaiDAO.insert(tl);
    }

    // Cập nhật thể loại
    public boolean update(TheLoai tl) throws SQLException {

        if (tl == null || tl.getMaTheLoai() <= 0) {
            throw new IllegalArgumentException("Vui lòng chọn thể loại cần sửa!");
        }

        validate(tl);

        return theLoaiDAO.update(tl);
    }

    // Xóa thể loại
    public boolean delete(int maTheLoai) throws SQLException {

        if (maTheLoai <= 0) {
            throw new IllegalArgumentException("Vui lòng chọn thể loại cần xóa!");
        }

        return theLoaiDAO.delete(maTheLoai);
    }

    // Tìm kiếm thể loại
    public List<TheLoai> search(String keyword) throws SQLException {

        if (keyword == null) {
            keyword = "";
        }

        return theLoaiDAO.search(keyword.trim());
    }

    // Kiểm tra dữ liệu
    private void validate(TheLoai tl) {

        if (tl == null) {
            throw new IllegalArgumentException("Dữ liệu thể loại không hợp lệ!");
        }

        if (tl.getTenTheLoai() == null || tl.getTenTheLoai().trim().isEmpty()) {
            throw new IllegalArgumentException("Tên thể loại không được để trống!");
        }

        if (tl.getTenTheLoai().trim().length() > 100) {
            throw new IllegalArgumentException("Tên thể loại không được vượt quá 100 ký tự!");
        }
    }
}