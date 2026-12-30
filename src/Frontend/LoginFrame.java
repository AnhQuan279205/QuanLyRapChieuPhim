package Frontend;

import Backend.AuthDAO;
import Backend.Session;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;

public class LoginFrame extends JFrame {
    private final JTextField user = new JTextField();
    private final JPasswordField pass = new JPasswordField();
    private final MainFrame app;

    public LoginFrame(MainFrame app) {
        this.app = app;
        setTitle("CINEMA | Đăng nhập");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.setPreferredSize(new Dimension(860, 520));
        root.add(taoPoster());
        root.add(taoForm());
        setContentPane(root);
        pack();
        setLocationRelativeTo(null);
    }

    // Cột trái: màn hình, luồng sáng và hàng ghế
    private JPanel taoPoster() {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();

                g2.setColor(MainFrame.SIDEBAR);
                g2.fillRect(0, 0, w, h);

                g2.setPaint(new GradientPaint(0, 150, new Color(49, 145, 220, 90), 0, h - 60, new Color(49, 145, 220, 0)));
                g2.fillPolygon(new int[]{70, w - 70, w, 0}, new int[]{165, 165, h, h}, 4);

                g2.setColor(new Color(170, 215, 255));
                g2.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawArc(60, 155, w - 120, 46, 20, 140);

                for (int hang = 0; hang < 4; hang++) {
                    int soGhe = 7 + hang, rong = 30, cach = 10;
                    int x = (w - soGhe * (rong + cach) + cach) / 2;
                    for (int i = 0; i < soGhe; i++) {
                        boolean chon = hang == 2 && (i == 4 || i == 5);
                        g2.setColor(chon ? MainFrame.PRIMARY : new Color(52, 60, 86));
                        g2.fillRoundRect(x + i * (rong + cach), 300 + hang * 48, rong, 28, 14, 14);
                    }
                }

                g2.setColor(MainFrame.TEXT);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 40));
                g2.drawString("CINEMA", 36, 70);
                g2.setColor(MainFrame.MUTED);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                g2.drawString("Hệ thống quản lý rạp chiếu phim", 38, 98);
                g2.dispose();
            }
        };
    }

    // Cột phải: biểu mẫu đăng nhập
    private JPanel taoForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(MainFrame.BACKGROUND);
        p.setBorder(new EmptyBorder(30, 55, 30, 55));

        JCheckBox hienMK = new JCheckBox("Hiện mật khẩu");
        hienMK.setOpaque(false);
        hienMK.setForeground(MainFrame.MUTED);
        hienMK.setFocusPainted(false);
        char an = pass.getEchoChar();
        hienMK.addActionListener(e -> pass.setEchoChar(hienMK.isSelected() ? (char) 0 : an));

        JButton vao = nut("Đăng nhập", MainFrame.PRIMARY);
        JButton dk = nut("Đăng ký tài khoản", MainFrame.CARD);
        vao.addActionListener(e -> dangNhap());
        dk.addActionListener(e -> dangKy());
        getRootPane().setDefaultButton(vao);

        them(p, nhan("Đăng nhập", 28, MainFrame.TEXT), 0);
        them(p, nhan("Nhập tài khoản nhân viên để bắt đầu ca làm", 13, MainFrame.MUTED), 4);
        them(p, nhan("Tên đăng nhập", 13, MainFrame.TEXT), 30);
        them(p, o(user), 8);
        them(p, nhan("Mật khẩu", 13, MainFrame.TEXT), 16);
        them(p, o(pass), 8);
        them(p, hienMK, 8);
        them(p, vao, 22);
        them(p, dk, 12);
        return p;
    }

    private void them(JPanel p, JComponent c, int cachTren) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(cachTren, 0, 0, 0);
        p.add(c, g);
    }

    private JLabel nhan(String s, int co, Color mau) {
        JLabel l = new JLabel(s);
        l.setFont(new Font("Segoe UI", co > 20 ? Font.BOLD : Font.PLAIN, co));
        l.setForeground(mau);
        return l;
    }

    // Ô nhập nền tối, viền xanh khi đang gõ
    private JTextField o(JTextField f) {
        f.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        f.setBackground(MainFrame.CARD);
        f.setForeground(MainFrame.TEXT);
        f.setCaretColor(MainFrame.TEXT);
        f.setPreferredSize(new Dimension(0, 44));
        vien(f, MainFrame.BORDER);
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { vien(f, MainFrame.ACCENT_BLUE); }
            @Override public void focusLost(FocusEvent e) { vien(f, MainFrame.BORDER); }
        });
        return f;
    }

    private void vien(JTextField f, Color mau) {
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(mau), new EmptyBorder(0, 12, 0, 12)));
    }

    private JButton nut(String s, Color mau) {
        JButton b = new JButton(s) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? mau.brighter() : mau);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setUI(new BasicButtonUI());
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setForeground(Color.WHITE);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setPreferredSize(new Dimension(0, 44));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void dangNhap() {
        try {
            if (new AuthDAO().dangNhap(user.getText().trim(), new String(pass.getPassword()))) {
                app.phanQuyen();
                app.setVisible(true);
                dispose();
            } else {
                bao("Sai tên đăng nhập, mật khẩu hoặc tài khoản đã khóa.");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            bao("Không đăng nhập được: " + ex.getMessage());
        }
    }

    private void dangKy() {
        JTextField ma = new JTextField(), ten = new JTextField(), ql = new JTextField();
        JPasswordField mk = new JPasswordField(), mk2 = new JPasswordField(), mkql = new JPasswordField();
        Object[] form = {"Mã nhân viên", ma, "Tên đăng nhập", ten, "Mật khẩu (từ 6 ký tự)", mk,
            "Nhập lại mật khẩu", mk2, "Tài khoản quản lý xác nhận", ql, "Mật khẩu quản lý", mkql};
        if (JOptionPane.showConfirmDialog(this, form, "Đăng ký",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        String p1 = new String(mk.getPassword());
        if (ten.getText().isBlank() || p1.length() < 6 || !p1.equals(new String(mk2.getPassword()))) {
            bao("Kiểm tra lại tên đăng nhập và mật khẩu.");
            return;
        }
        try {
            new AuthDAO().dangKy(Integer.parseInt(ma.getText().trim()), ten.getText().trim(), p1,
                    ql.getText().trim(), new String(mkql.getPassword()));
            bao("Đăng ký thành công.");
        } catch (NumberFormatException ex) {
            bao("Mã nhân viên phải là số.");
        } catch (Exception ex) {
            bao(ex.getMessage());
        }
    }

    private void bao(String s) { JOptionPane.showMessageDialog(this, s); }
}