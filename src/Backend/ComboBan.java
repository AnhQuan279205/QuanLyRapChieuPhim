package Backend;

public class ComboBan {

    private int maCombo;
    private String tenCombo;
    private double gia;
    private int soLuong;   // số lượng còn trong kho

    public ComboBan(int maCombo, String tenCombo, double gia, int soLuong) {
        this.maCombo = maCombo;
        this.tenCombo = tenCombo;
        this.gia = gia;
        this.soLuong = soLuong;
    }

    public int getMaCombo() { return maCombo; }
    public String getTenCombo() { return tenCombo; }
    public double getGia() { return gia; }
    public int getSoLuong() { return soLuong; }

    // Hiển thị trong ComboBox
    @Override
    public String toString() {
        return tenCombo + " - " + String.format("%,.0f", gia) + " VNĐ";
    }
}