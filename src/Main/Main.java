package Main;

import java.awt.Font;
import javax.swing.*;
import Frontend.LoginFrame;
import Frontend.MainFrame;

public class Main {

    public static void main(String[] args) {
        System.setProperty("sun.java2d.d3d", "false");
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            khoiDong();
        });
    }

    // Tải sẵn phần mềm (ẩn), xong mới hiện form đăng nhập
    public static void khoiDong() {
        JFrame cho = new JFrame("CINEMA");
        cho.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JLabel chu = new JLabel("Đang tải dữ liệu, vui lòng chờ...", SwingConstants.CENTER);
        chu.setFont(new Font("Segoe UI", Font.BOLD, 15));
        cho.add(chu);
        cho.setSize(340, 140);
        cho.setLocationRelativeTo(null);
        cho.setVisible(true);

        Timer t = new Timer(200, e -> {
            try {
                MainFrame app = new MainFrame();
                new LoginFrame(app).setVisible(true);
                cho.dispose();
            } catch (Exception ex) {
                ex.printStackTrace();
                chu.setText("Lỗi khởi động, xem Console.");
            }
        });
        t.setRepeats(false);
        t.start();
    }
}