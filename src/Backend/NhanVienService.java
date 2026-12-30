package Backend;

import java.util.List;

public class NhanVienService {

    private NhanVienDAO dao = new NhanVienDAO();

    public List<NhanVien> getAll() {
        return dao.getAll();
    }

    public List<NhanVien> search(String keyword) {
        return dao.search(keyword);
    }

    public NhanVien getById(int maNhanVien) {
        return dao.getById(maNhanVien);
    }

    public boolean insert(NhanVien nv) {

        if (nv == null || nv.getHoTen() == null
                || nv.getHoTen().trim().isEmpty()) {
            return false;
        }

        return dao.insert(nv);
    }

    public boolean update(NhanVien nv) {

        if (nv == null || nv.getMaNhanVien() <= 0
                || nv.getHoTen() == null
                || nv.getHoTen().trim().isEmpty()) {
            return false;
        }

        return dao.update(nv);
    }

    public boolean delete(int maNhanVien) {

        if (maNhanVien <= 0) {
            return false;
        }

        return dao.delete(maNhanVien);
    }

    public int count() {
        return dao.getAll().size();
    }

    public int countWorking() {
        return dao.countByStatus("Đang làm");
    }

    public int countInactive() {
        return dao.countByStatus("Đã nghỉ");
    }
}