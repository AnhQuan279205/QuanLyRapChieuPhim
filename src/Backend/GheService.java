package Backend;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class GheService {

    private final GheDAO gheDAO = new GheDAO();

    // Lấy danh sách ghế
    public List<Ghe> getAll() throws SQLException {
        return gheDAO.getAll();
    }

    // Lấy ghế theo mã
    public Ghe getById(int maGhe) throws SQLException {

        if (maGhe <= 0) {
            throw new IllegalArgumentException("Mã ghế không hợp lệ!");
        }

        return gheDAO.getById(maGhe);
    }

    // Lấy danh sách phòng chiếu
    public Map<Integer, String> getDanhSachPhong() throws SQLException {
        return gheDAO.getDanhSachPhong();
    }

    // Lấy trạng thái phòng chiếu
    public String getTrangThaiPhong(int maPhong) throws SQLException {

        if (maPhong <= 0) {
            throw new IllegalArgumentException("Mã phòng không hợp lệ!");
        }

        return gheDAO.getTrangThaiPhong(maPhong);
    }

    // Kiểm tra phòng có đang hoạt động không
    private void kiemTraPhongHoatDong(int maPhong) throws SQLException {

        String trangThai = gheDAO.getTrangThaiPhong(maPhong);

        if (trangThai == null) {
            throw new IllegalArgumentException("Không tìm thấy phòng chiếu!");
        }

        if (!"Hoạt động".equalsIgnoreCase(trangThai.trim())) {
            throw new IllegalArgumentException(
                    "Phòng chiếu hiện đang " + trangThai
                    + ", không thể thêm hoặc chỉnh sửa ghế!"
            );
        }
    }

    // Tìm kiếm ghế
    public List<Ghe> search(String keyword) throws SQLException {

        if (keyword == null) {
            keyword = "";
        }

        return gheDAO.search(keyword.trim());
    }

    // Thêm ghế
    public boolean insert(Ghe ghe) throws SQLException {

        validate(ghe);

        kiemTraPhongHoatDong(ghe.getMaPhong());

        ghe.setLoaiGhe("Thường");
        ghe.setGiaPhuThu(0);

        return gheDAO.insert(ghe);
    }

    // Cập nhật ghế
    public boolean update(Ghe ghe) throws SQLException {

        if (ghe == null || ghe.getMaGhe() <= 0) {
            throw new IllegalArgumentException("Mã ghế không hợp lệ!");
        }

        validate(ghe);

        // Kiểm tra phòng mới
        kiemTraPhongHoatDong(ghe.getMaPhong());

        ghe.setLoaiGhe("Thường");
        ghe.setGiaPhuThu(0);

        return gheDAO.update(ghe);
    }

    // Xóa ghế
    public boolean delete(int maGhe) throws SQLException {

        if (maGhe <= 0) {
            throw new IllegalArgumentException("Mã ghế không hợp lệ!");
        }

        return gheDAO.delete(maGhe);
    }

    // Kiểm tra dữ liệu
    private void validate(Ghe ghe) {

        if (ghe == null) {
            throw new IllegalArgumentException("Dữ liệu ghế không hợp lệ!");
        }

        if (ghe.getMaPhong() <= 0) {
            throw new IllegalArgumentException("Vui lòng chọn phòng chiếu!");
        }

        if (ghe.getTenGhe() == null
                || ghe.getTenGhe().trim().isEmpty()) {

            throw new IllegalArgumentException("Vui lòng nhập tên ghế!");
        }

        if (ghe.getTenGhe().trim().length() > 20) {
            throw new IllegalArgumentException("Tên ghế tối đa 20 ký tự!");
        }

        if (ghe.getTrangThai() == null
                || ghe.getTrangThai().trim().isEmpty()) {

            throw new IllegalArgumentException("Vui lòng chọn trạng thái!");
        }
    }
}