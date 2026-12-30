package Backend;

public class Ghe {

    private int maGhe;
    private String maGheCode;
    private int maPhong;
    private String tenGhe;
    private String loaiGhe;
    private double giaPhuThu;
    private String trangThai;

    public Ghe() {
        this.loaiGhe = "Thường";
        this.giaPhuThu = 0;
    }

    public Ghe(int maGhe, String maGheCode, int maPhong,
               String tenGhe, String loaiGhe,
               double giaPhuThu, String trangThai) {

        this.maGhe = maGhe;
        this.maGheCode = maGheCode;
        this.maPhong = maPhong;
        this.tenGhe = tenGhe;
        this.loaiGhe = "Thường";
        this.giaPhuThu = 0;
        this.trangThai = trangThai;
    }

    public int getMaGhe() {
        return maGhe;
    }

    public void setMaGhe(int maGhe) {
        this.maGhe = maGhe;
    }

    public String getMaGheCode() {
        return maGheCode;
    }

    public void setMaGheCode(String maGheCode) {
        this.maGheCode = maGheCode;
    }

    public int getMaPhong() {
        return maPhong;
    }

    public void setMaPhong(int maPhong) {
        this.maPhong = maPhong;
    }

    public String getTenGhe() {
        return tenGhe;
    }

    public void setTenGhe(String tenGhe) {
        this.tenGhe = tenGhe;
    }

    public String getLoaiGhe() {
        return loaiGhe;
    }

    public void setLoaiGhe(String loaiGhe) {
        this.loaiGhe = "Thường";
    }

    public double getGiaPhuThu() {
        return giaPhuThu;
    }

    public void setGiaPhuThu(double giaPhuThu) {
        this.giaPhuThu = 0;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }
}