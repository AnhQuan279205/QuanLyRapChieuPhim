package Backend;

import java.sql.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ThongKeService {

    private final ThongKeDAO dao = new ThongKeDAO();

    // =====================================================
    // 1. KPI
    // =====================================================
    public Map<String, Object> getThongKeTongQuan(Date tuNgay, Date denNgay) {
        return dao.getThongKeTongQuan(tuNgay, denNgay);
    }

    // =====================================================
    // 2. DOANH THU THEO NGAY
    // =====================================================
    public List<Map<String, Object>> getDoanhThuTheoNgay(
            Date tuNgay, Date denNgay) {

        return dao.getDoanhThuTheoNgay(tuNgay, denNgay);
    }

    // =====================================================
    // 3. TOP PHIM
    // =====================================================
    public List<Map<String, Object>> getTopPhim(
            Date tuNgay, Date denNgay) {

        return dao.getTopPhim(tuNgay, denNgay);
    }

    // =====================================================
    // 4. TOP COMBO
    // =====================================================
    public List<Map<String, Object>> getTopCombo(
            Date tuNgay, Date denNgay) {

        return dao.getTopCombo(tuNgay, denNgay);
    }

    // =====================================================
    // 5. PHONG CHIEU
    // =====================================================
    public Map<String, Object> getThongKePhong(
            Date tuNgay, Date denNgay) {

        return dao.getThongKePhong(tuNgay, denNgay);
    }

    // =====================================================
    // 6. LAY TOAN BO DU LIEU THONG KE
    // =====================================================
    public Map<String, Object> getToanBoThongKe(Date tuNgay, Date denNgay) {

        Map<String, Object> data = new LinkedHashMap<>();

        data.put("tongQuan", getThongKeTongQuan(tuNgay, denNgay));
        data.put("doanhThuNgay", getDoanhThuTheoNgay(tuNgay, denNgay));
        data.put("topPhim", getTopPhim(tuNgay, denNgay));
        data.put("topCombo", getTopCombo(tuNgay, denNgay));
        data.put("phongChieu", getThongKePhong(tuNgay, denNgay));

        return data;
    }
}