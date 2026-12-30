package Frontend;

import Backend.Session;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class MainFrame extends JFrame {

    public static final Color BACKGROUND = new Color(15, 18, 30);
    public static final Color SIDEBAR = new Color(11, 14, 24);
    public static final Color CARD = new Color(25, 30, 46);
    public static final Color PRIMARY = new Color(229, 43, 67);
    public static final Color ACCENT_BLUE = new Color(49, 145, 220);
    public static final Color BORDER = new Color(48, 56, 76);
    public static final Color TEXT = new Color(240, 243, 250);
    public static final Color MUTED = new Color(155, 166, 190);
    public static final Color MENU_TEXT = new Color(185, 194, 214);
    public static final Color MENU_HOVER = new Color(28, 34, 52);
    public static final Color MENU_ACTIVE_BG = new Color(66, 28, 42);

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private final List<JButton> menuButtons = new ArrayList<>();
    private JButton selectedButton;
    private JButton btnAccount;

    private PhimPanel phimPanel;
    private TheLoaiPanel theLoaiPanel;
    private PhongChieuPanel phongChieuPanel;
    private GhePanel ghePanel;
    private SuatChieuPanel suatChieuPanel;
    private BanVePanel banVePanel;
    private KhachHangPanel khachHangPanel;
    private NhanVienPanel nhanVienPanel;
    private ComboPanel comboPanel;
    private HoaDonPanel hoaDonPanel;
    private ThongKePanel thongKePanel;

    public MainFrame() {
        setTitle("CINEMA | Quản lý rạp chiếu phim");
        setMinimumSize(new Dimension(1150, 700));
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BACKGROUND);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setOpaque(true);
        contentPanel.setBackground(BACKGROUND);

        createPages();
        add(createHeader(), BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);
        showCard("dashboard");
    }

    private void showCard(String card) {
        cardLayout.show(contentPanel, card);
        validate();

        JRootPane root = getRootPane();
        if (root != null) {
            root.repaint();
        } else {
            repaint();
        }

        SwingUtilities.invokeLater(() -> {
            if (!isShowing()) {
                return;
            }
            JRootPane rp = getRootPane();
            if (rp != null && rp.getWidth() > 0 && rp.getHeight() > 0) {
                rp.paintImmediately(0, 0, rp.getWidth(), rp.getHeight());
            } else if (contentPanel.getWidth() > 0 && contentPanel.getHeight() > 0) {
                contentPanel.paintImmediately(0, 0, contentPanel.getWidth(), contentPanel.getHeight());
            }
        });
    }

    // ===== HEADER: LOGO + MENU + TÀI KHOẢN =====
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(BORDER);
                g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
                g2.dispose();
            }
        };
        header.setPreferredSize(new Dimension(0, 72));
        header.setBackground(SIDEBAR);
        header.setBorder(new EmptyBorder(0, 22, 1, 20));

        JPanel logoBox = new JPanel(new GridBagLayout());
        logoBox.setOpaque(false);
        logoBox.setPreferredSize(new Dimension(110, 70));
        JLabel logo = new JLabel("CINEMA");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 25));
        logo.setForeground(new Color(34, 192, 245));
        logoBox.add(logo);

        JScrollPane menuScroll = new JScrollPane(createMenu(),
                JScrollPane.VERTICAL_SCROLLBAR_NEVER,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        menuScroll.setBorder(null);
        menuScroll.setOpaque(false);
        menuScroll.getViewport().setOpaque(false);
        menuScroll.getHorizontalScrollBar().setUnitIncrement(24);
        menuScroll.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 4));
        styleMenuScrollBar(menuScroll.getHorizontalScrollBar());

        btnAccount = new JButton() {
            private boolean hovered = false;

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                int sz = 36;
                int x = (getWidth() - sz) / 2;
                int y = (getHeight() - sz) / 2;
                g2.setColor(hovered ? MENU_HOVER : CARD);
                g2.fillRoundRect(x, y, sz, sz, 10, 10);
                g2.setColor(hovered ? ACCENT_BLUE : BORDER);
                g2.drawRoundRect(x, y, sz, sz, 10, 10);
                g2.setColor(hovered ? Color.WHITE : TEXT);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                g2.drawOval(cx - 4, cy - 8, 8, 8);
                g2.drawArc(cx - 8, cy + 1, 16, 10, 0, 180);
                g2.dispose();
            }
        };
        btnAccount.setUI(new BasicButtonUI());
        btnAccount.setPreferredSize(new Dimension(42, 42));
        btnAccount.setOpaque(false);
        btnAccount.setContentAreaFilled(false);
        btnAccount.setBorderPainted(false);
        btnAccount.setFocusPainted(false);
        btnAccount.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAccount.addActionListener(e -> showAccountMenu(btnAccount));

        JPanel centerWrap = new JPanel(new GridBagLayout());
        centerWrap.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        centerWrap.add(menuScroll, gbc);

        JPanel eastWrap = new JPanel(new GridBagLayout());
        eastWrap.setOpaque(false);
        eastWrap.add(btnAccount);

        header.add(logoBox, BorderLayout.WEST);
        header.add(centerWrap, BorderLayout.CENTER);
        header.add(eastWrap, BorderLayout.EAST);
        return header;
    }

    private void showAccountMenu(JButton source) {
        JPopupMenu popup = new JPopupMenu();
        popup.add(Session.hoTen + " - " + Session.vaiTro).setEnabled(false);
        popup.addSeparator();
        popup.add("Đăng xuất").addActionListener(e -> {
            Session.xoa();
            dispose();
            Main.Main.khoiDong();
        });
        popup.show(source, 0, source.getHeight());
    }

    // ===== MENU NGANG =====
    private JPanel createMenu() {
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.X_AXIS));
        menu.setOpaque(false);
        menuButtons.clear();

        String[] names = {"Trang chủ", "Phim", "Thể loại", "Suất chiếu", "Vé", "Khách hàng",
            "Nhân viên", "Phòng chiếu", "Ghế", "Combo", "Hóa đơn", "Thống kê"};
        String[] cards = {"dashboard", "phim", "theloai", "suatchieu", "banve", "khachhang",
            "nhanvien", "phongchieu", "ghe", "combo", "hoadon", "thongke"};

        for (int i = 0; i < names.length; i++) {
            JButton button = createMenuButton(names[i], cards[i]);
            menuButtons.add(button);
            menu.add(button);
            if (i < names.length - 1) {
                menu.add(Box.createHorizontalStrut(4));
            }
            if (i == 0) {
                selectButton(button);
            }
        }
        return menu;
    }

    private JButton createMenuButton(String name, String card) {
        JButton button = new JButton(name);
        button.setUI(new BasicButtonUI());
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(MENU_TEXT);
        button.setBackground(SIDEBAR);
        button.setBorder(menuBorder(SIDEBAR));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setAlignmentY(Component.CENTER_ALIGNMENT);

        button.addActionListener(e -> {
            selectButton(button);
            showCard(card);
            refreshPage(card);
        });

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button != selectedButton) {
                    button.setBackground(MENU_HOVER);
                    button.setForeground(Color.WHITE);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                boolean active = button == selectedButton;
                button.setBackground(active ? MENU_ACTIVE_BG : SIDEBAR);
                button.setForeground(active ? Color.WHITE : MENU_TEXT);
            }
        });
        return button;
    }

    private void selectButton(JButton button) {
        selectedButton = button;
        for (JButton btn : menuButtons) {
            boolean active = btn == selectedButton;
            btn.setBackground(active ? MENU_ACTIVE_BG : SIDEBAR);
            btn.setForeground(active ? Color.WHITE : MENU_TEXT);
            btn.setBorder(menuBorder(active ? PRIMARY : SIDEBAR));
            btn.repaint();
        }
    }

    private Border menuBorder(Color bottomColor) {
        return BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 3, 0, bottomColor),
                new EmptyBorder(13, 14, 10, 14));
    }

    private void styleMenuScrollBar(JScrollBar scrollBar) {
        scrollBar.setBackground(SIDEBAR);
        scrollBar.setBorder(null);
        scrollBar.setUI(new BasicScrollBarUI() {
            @Override
            protected JButton createDecreaseButton(int orientation) {
                return emptyBtn();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return emptyBtn();
            }

            private JButton emptyBtn() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                b.setMinimumSize(new Dimension(0, 0));
                b.setMaximumSize(new Dimension(0, 0));
                return b;
            }

            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
                g.setColor(SIDEBAR);
                g.fillRect(r.x, r.y, r.width, r.height);
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                if (r.isEmpty() || !scrollbar.isEnabled()) {
                    return;
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(65, 75, 100));
                g2.fillRoundRect(r.x + 2, r.y, r.width - 4, r.height, 4, 4);
                g2.dispose();
            }
        });
    }

    // ===== TẠO CÁC TRANG + PHÂN QUYỀN =====
    private void createPages() {
        contentPanel.add(new DashboardPanel(), "dashboard");
        contentPanel.add(phimPanel = new PhimPanel(), "phim");
        contentPanel.add(theLoaiPanel = new TheLoaiPanel(), "theloai");
        contentPanel.add(phongChieuPanel = new PhongChieuPanel(), "phongchieu");
        contentPanel.add(ghePanel = new GhePanel(), "ghe");
        contentPanel.add(suatChieuPanel = new SuatChieuPanel(), "suatchieu");
        contentPanel.add(banVePanel = new BanVePanel(), "banve");
        contentPanel.add(khachHangPanel = new KhachHangPanel(), "khachhang");
        contentPanel.add(nhanVienPanel = new NhanVienPanel(), "nhanvien");
        contentPanel.add(comboPanel = new ComboPanel(), "combo");
        contentPanel.add(hoaDonPanel = new HoaDonPanel(), "hoadon");
        contentPanel.add(thongKePanel = new ThongKePanel(), "thongke");
    }

    // Gọi sau khi đăng nhập thành công
    public void phanQuyen() {
    	banVePanel.loadNhanVien();
        btnAccount.setToolTipText(Session.hoTen + " (" + Session.vaiTro + ")");
        if (!Session.laQuanLy()) {
            Component[] chiXem = {phimPanel, theLoaiPanel, suatChieuPanel, nhanVienPanel,
                phongChieuPanel, ghePanel, comboPanel, hoaDonPanel, thongKePanel};
            for (Component p : chiXem) {
                ChiXem.apDung(p);
            }
        }
    }

    private void refreshPage(String card) {
        if ("hoadon".equals(card)) {
            hoaDonPanel.refresh();
        }
    }
}