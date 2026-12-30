package Backend;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class ComboService {

    private final ComboDAO comboDAO;

    public ComboService() {
        comboDAO = new ComboDAO();
    }

    // Lấy danh sách combo
    public List<Combo> getAll() throws SQLException {
        return comboDAO.getAll();
    }

    // Tìm kiếm combo
    public List<Combo> search(String keyword) throws SQLException {

        if (keyword == null || keyword.trim().isEmpty()) {
            return getAll();
        }

        return comboDAO.search(keyword.trim());
    }

    // Thêm combo
    public boolean insert(Combo combo) throws SQLException {

        validate(combo);

        return comboDAO.insert(combo);
    }

    // Cập nhật combo
    public boolean update(Combo combo) throws SQLException {

        if (combo.getMaCombo() <= 0) {
            throw new IllegalArgumentException("Mã combo không hợp lệ!");
        }

        validate(combo);

        return comboDAO.update(combo);
    }

    // Xóa combo
    public boolean delete(int maCombo) throws SQLException {

        if (maCombo <= 0) {
            throw new IllegalArgumentException("Vui lòng chọn combo cần xóa!");
        }

        return comboDAO.delete(maCombo);
    }

    // Kiểm tra dữ liệu
    private void validate(Combo combo) {

        if (combo == null) {
            throw new IllegalArgumentException("Dữ liệu combo không hợp lệ!");
        }

        if (combo.getTenCombo() == null ||
            combo.getTenCombo().trim().isEmpty()) {

            throw new IllegalArgumentException(
                "Tên combo không được để trống!"
            );
        }

        if (combo.getTenCombo().trim().length() > 100) {
            throw new IllegalArgumentException(
                "Tên combo không được vượt quá 100 ký tự!"
            );
        }

        if (combo.getMoTa() != null &&
            combo.getMoTa().length() > 255) {

            throw new IllegalArgumentException(
                "Mô tả không được vượt quá 255 ký tự!"
            );
        }

        if (combo.getGia() == null ||
            combo.getGia().compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                "Giá combo phải lớn hơn hoặc bằng 0!"
            );
        }

        if (combo.getGia().scale() > 2) {
            throw new IllegalArgumentException(
                "Giá combo chỉ được có tối đa 2 chữ số thập phân!"
            );
        }

        if (combo.getSoLuong() < 0) {
            throw new IllegalArgumentException(
                "Số lượng không được âm!"
            );
        }

        if (!"Đang bán".equals(combo.getTrangThai()) &&
            !"Ngừng bán".equals(combo.getTrangThai())) {

            throw new IllegalArgumentException(
                "Trạng thái combo không hợp lệ!"
            );
        }
    }
}