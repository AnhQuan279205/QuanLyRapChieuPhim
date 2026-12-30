package Backend;

import java.math.BigDecimal;

public class Combo {
    private int maCombo;
    private String tenCombo;
    private String moTa;
    private BigDecimal gia;
    private int soLuong;
    private String trangThai;

    public Combo() {
    }

    public Combo(int maCombo, String tenCombo, String moTa,
                 BigDecimal gia, int soLuong, String trangThai) {
        this.maCombo = maCombo;
        this.tenCombo = tenCombo;
        this.moTa = moTa;
        this.gia = gia;
        this.soLuong = soLuong;
        this.trangThai = trangThai;
    }

    public int getMaCombo() {
        return maCombo;
    }

    public void setMaCombo(int maCombo) {
        this.maCombo = maCombo;
    }

    public String getTenCombo() {
        return tenCombo;
    }

    public void setTenCombo(String tenCombo) {
        this.tenCombo = tenCombo;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public BigDecimal getGia() {
        return gia;
    }

    public void setGia(BigDecimal gia) {
        this.gia = gia;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }
}