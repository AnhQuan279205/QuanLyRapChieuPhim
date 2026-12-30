package Backend;

import java.sql.SQLException;
import java.util.List;

public class HoaDonService {

    private final HoaDonDAO dao = new HoaDonDAO();

    public List<HoaDon> getAll() throws SQLException {
        return dao.getAll();
    }

    public List<HoaDon> search(String keyword) throws SQLException {

        if (keyword == null || keyword.trim().isEmpty()) {
            return dao.getAll();
        }

        return dao.search(keyword.trim());
    }

    public HoaDon getById(int maHoaDon) throws SQLException {
        return dao.getById(maHoaDon);
    }

    public List<ChiTietHoaDon> getChiTiet(int maHoaDon) throws SQLException {
        return dao.getChiTiet(maHoaDon);
    }

    public boolean update(int maHoaDon, String phuongThuc, String trangThai)
            throws SQLException {

        if (maHoaDon <= 0) {
            throw new IllegalArgumentException("Mã hóa đơn không hợp lệ!");
        }

        if (phuongThuc == null || phuongThuc.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Vui lòng chọn phương thức thanh toán!");
        }

        if (trangThai == null || trangThai.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn trạng thái!");
        }

        return dao.update(maHoaDon, phuongThuc.trim(), trangThai.trim());
    }

    public boolean delete(int maHoaDon) throws SQLException {

        if (maHoaDon <= 0) {
            throw new IllegalArgumentException("Mã hóa đơn không hợp lệ!");
        }

        return dao.delete(maHoaDon);
    }
}