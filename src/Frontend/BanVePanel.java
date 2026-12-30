package Frontend;

import Backend.BanVeService;
import Backend.ComboBan;
import Backend.Ghe;
import Backend.KhachHang;
import Backend.KhachHangService;
import Backend.NhanVien;
import Backend.NhanVienService;
import Backend.Phim;
import Backend.PhimService;
import Backend.PhongChieu;
import Backend.PhongChieuService;
import Backend.SuatChieu;
import Backend.SuatChieuService;
import Backend.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.QuadCurve2D;
import java.text.DecimalFormat;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BanVePanel extends JPanel {

    // =====================================================
    // BẢNG MÀU ĐỒNG BỘ HỆ THỐNG
    // =====================================================
    private final Color BACKGROUND = new Color(15, 18, 30);
    private final Color CARD = new Color(25, 30, 46);
    private final Color SIDEBAR = new Color(29, 35, 52);
    private final Color SURFACE_DARK = new Color(19, 23, 36);

    private final Color RED = new Color(229, 43, 67);
    private final Color GREEN = new Color(20, 180, 130);
    private final Color YELLOW = new Color(235, 170, 45);
    private final Color BLUE = new Color(49, 145, 220);
    private final Color GRAY = new Color(75, 82, 98);

    private final Color TEXT = new Color(240, 243, 250);
    private final Color MUTED = new Color(155, 166, 190);
    private final Color BORDER = new Color(48, 56, 76);

    private JComboBox<Phim> cboPhim;
    private JComboBox<PhongChieu> cboPhong;
    private JComboBox<SuatChieu> cboSuatChieu;

    private JComboBox<ComboBan> cboCombo;
    private JComboBox<Integer> cboSoLuongCombo;

    private JComboBox<NhanVien> cboNhanVien;
    private JComboBox<String> cboThanhToan;

    private JTextField txtKhachHang;
    private JPopupMenu popupKhachHang;
    private JList<KhachHang> listGoiY;
    private DefaultListModel<KhachHang> goiYModel;

    private final KhachHangService khachHangService = new KhachHangService();

    private List<KhachHang> dsKhachHang = new ArrayList<>();
    private KhachHang khachHangDaChon = null;
    private boolean dangDatTextKhach = false;

    private JPanel seatPanel;
    private JPanel roomPanel;

    private DefaultTableModel billModel;
    private final List<Runnable> xoaTheoDong = new ArrayList<>();
    private final Map<Integer, JButton> nutGhe = new HashMap<>();

    private JLabel lblTongTien;
    private JLabel lblSoGhe;
    private JLabel lblSoCombo;
    private JLabel lblThongTin;

    private JButton btnThanhToan;
    private JButton btnLamMoi;

    private final BanVeService banVeService = new BanVeService();
    private final PhimService phimService = new PhimService();
    private final PhongChieuService phongChieuService = new PhongChieuService();
    private final SuatChieuService suatChieuService = new SuatChieuService();

    private final List<Ghe> danhSachGheChon = new ArrayList<>();
    private final Map<Integer, DongCombo> comboDaChon = new LinkedHashMap<>();

    private final DecimalFormat df = new DecimalFormat("#,##0");

    private final NhanVienService nhanVienService = new NhanVienService();

    private boolean dangCapNhatCombo = false;

    // Dữ liệu lưu tạm để không phải đọc database mỗi lần bấm
    private List<SuatChieu> dsSuatChieu = new ArrayList<>();
    private double giaVeHienTai = 0;
    private int lanTaiGhe = 0;

    private static class DongCombo {

        final ComboBan combo;
        int soLuong;

        DongCombo(ComboBan combo, int soLuong) {
            this.combo = combo;
            this.soLuong = soLuong;
        }
    }

    public BanVePanel() {

        setLayout(new BorderLayout(16, 18));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(20, 24, 22, 24));

        initUI();

        dangCapNhatCombo = true;

        loadPhim();
        loadPhong();
        loadDanhSachSuat();
        chonPhongCoSuat();

        dangCapNhatCombo = false;

        loadCombo();
        loadKhachHang();
        loadNhanVien();
        loadSuatChieu();
    }

    // =====================================================
    // LÀM MỚI TRANG
    // =====================================================
    public void refresh() {

        Phim phimDangChon = (Phim) cboPhim.getSelectedItem();
        PhongChieu phongDangChon = (PhongChieu) cboPhong.getSelectedItem();
        SuatChieu suatDangChon = (SuatChieu) cboSuatChieu.getSelectedItem();

        Integer maPhim = phimDangChon == null ? null : phimDangChon.getMaPhim();
        Integer maPhong = phongDangChon == null ? null : phongDangChon.getMaPhong();
        Integer maSuat = suatDangChon == null ? null : suatDangChon.getMaSuatChieu();

        dangCapNhatCombo = true;

        loadPhim();
        loadPhong();
        loadDanhSachSuat();

        if (maPhim != null) {
            for (int i = 0; i < cboPhim.getItemCount(); i++) {
                if (cboPhim.getItemAt(i).getMaPhim() == maPhim) {
                    cboPhim.setSelectedIndex(i);
                    break;
                }
            }
        }

        if (maPhong != null) {
            for (int i = 0; i < cboPhong.getItemCount(); i++) {
                if (cboPhong.getItemAt(i).getMaPhong() == maPhong) {
                    cboPhong.setSelectedIndex(i);
                    break;
                }
            }
        }

        dangCapNhatCombo = false;

        comboDaChon.clear();

        loadCombo();
        loadKhachHang();
        loadNhanVien();
        loadSuatChieu(maSuat);
    }

    // =====================================================
    // GIAO DIỆN CHÍNH
    // =====================================================
    private void initUI() {

        JPanel header = new JPanel(new BorderLayout(16, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);

                int w = getWidth();
                int h = getHeight();

                RadialGradientPaint glow = new RadialGradientPaint(
                        new Point(34, h / 2),
                        190f,
                        new float[]{0f, 1f},
                        new Color[]{alpha(RED, 26), alpha(BACKGROUND, 0)}
                );
                g2.setPaint(glow);
                g2.fillRect(0, 0, 260, h);

                LinearGradientPaint divider = new LinearGradientPaint(
                        0, h - 1, Math.max(1, w), h - 1,
                        new float[]{0f, 0.22f, 0.65f, 1f},
                        new Color[]{RED, alpha(BLUE, 140), BORDER, alpha(BORDER, 0)}
                );
                g2.setPaint(divider);
                g2.fillRect(0, h - 1, w, 1);

                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(2, 2, 16, 2));

        JPanel titleWrap = new JPanel(new BorderLayout(16, 0));
        titleWrap.setOpaque(false);

        JPanel heroIcon = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                int w = getWidth();
                int h = getHeight();

                g2.setPaint(new GradientPaint(
                        0, 0, alpha(RED, 42), w, h, alpha(BLUE, 26)));
                g2.fillRoundRect(0, 0, w, h, 14, 14);

                g2.setPaint(new GradientPaint(
                        0, 0, alpha(RED, 150), w, h, alpha(BLUE, 95)));
                g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);
                g2.dispose();
            }
        };
        heroIcon.setOpaque(false);
        heroIcon.setPreferredSize(new Dimension(52, 52));
        heroIcon.add(new JLabel(new VectorIcon("ticket", TEXT, 22)));

        JPanel iconWrap = new JPanel(new GridBagLayout());
        iconWrap.setOpaque(false);
        iconWrap.add(heroIcon);

        JPanel titleText = new JPanel();
        titleText.setLayout(new BoxLayout(titleText, BoxLayout.Y_AXIS));
        titleText.setOpaque(false);

        JLabel title = new JLabel("BÁN VÉ");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
                "Chọn suất chiếu, ghế ngồi và combo bắp nước để thực hiện thanh toán"
        );
        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        titleText.add(title);
        titleText.add(Box.createVerticalStrut(4));
        titleText.add(subtitle);

        JPanel textWrap = new JPanel(new GridBagLayout());
        textWrap.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        textWrap.add(titleText, gbc);

        titleWrap.add(iconWrap, BorderLayout.WEST);
        titleWrap.add(textWrap, BorderLayout.CENTER);
        header.add(titleWrap, BorderLayout.CENTER);

        btnLamMoi = createModernButton("Làm mới", BLUE, "refresh");
        btnLamMoi.setPreferredSize(new Dimension(126, 40));
        btnLamMoi.setToolTipText(
                "Tải lại phim, phòng, suất chiếu, ghế, combo và khách hàng"
        );
        btnLamMoi.addActionListener(e -> lamMoiDuLieu());

        JPanel refreshWrap = new JPanel(new GridBagLayout());
        refreshWrap.setOpaque(false);
        refreshWrap.add(btnLamMoi);
        header.add(refreshWrap, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        JPanel main = new JPanel(new BorderLayout(16, 16));
        main.setOpaque(false);
        main.add(createFilterPanel(), BorderLayout.WEST);

        JPanel center = new JPanel(new BorderLayout(16, 16));
        center.setOpaque(false);
        center.add(createSeatArea(), BorderLayout.CENTER);
        center.add(createPaymentPanel(), BorderLayout.EAST);

        main.add(center, BorderLayout.CENTER);
        add(main, BorderLayout.CENTER);
    }

    private void lamMoiDuLieu() {

        if (!btnLamMoi.isEnabled()) {
            return;
        }

        btnLamMoi.setEnabled(false);
        btnLamMoi.setText("Đang tải...");

        try {
            refresh();
            JOptionPane.showMessageDialog(
                    this,
                    "Đã làm mới dữ liệu thành công!",
                    "Thông báo",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (Exception e) {
            showError("Không thể làm mới dữ liệu: " + e.getMessage());
        } finally {
            btnLamMoi.setText("Làm mới");
            btnLamMoi.setEnabled(true);
        }
    }

    // =====================================================
    // BỘ LỌC
    // =====================================================
    private JPanel createFilterPanel() {

        JPanel panel = createCard();
        panel.setLayout(new BorderLayout());
        panel.setBorder(new EmptyBorder(16, 14, 16, 14));
        panel.setPreferredSize(new Dimension(270, 0));

        cboPhim = createComboBox();
        cboPhong = createComboBox(); // chỉ giữ dữ liệu, hiển thị bằng các ô phòng
        cboSuatChieu = createComboBox();
        cboPhim.setMaximumRowCount(10);

        roomPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        roomPanel.setOpaque(false);

        JPanel column = new JPanel();
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.setOpaque(false);

        JComponent[] fields = {
                createField("Phim", cboPhim),
                createField("Phòng chiếu", roomPanel),
                createField("Suất chiếu", cboSuatChieu)
        };

        for (JComponent field : fields) {
            field.setAlignmentX(Component.LEFT_ALIGNMENT);
            column.add(field);
            column.add(Box.createVerticalStrut(20));
        }

        panel.add(column, BorderLayout.NORTH);

        cboPhim.addActionListener(e -> {
            if (!dangCapNhatCombo) {
                chonPhongCoSuat();
                loadSuatChieu();
            }
        });

        cboPhong.addActionListener(e -> {
            if (!dangCapNhatCombo) {
                loadSuatChieu();
            }
        });

        cboSuatChieu.addActionListener(e -> {
            if (!dangCapNhatCombo) {
                loadGhe();
            }
        });

        return panel;
    }

    // =====================================================
    // KHU VỰC SƠ ĐỒ GHẾ
    // =====================================================
    private JPanel createSeatArea() {

        JPanel panel = createCard();
        panel.setLayout(new BorderLayout(10, 12));
        panel.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);

        JLabel title = new JLabel("SƠ ĐỒ GHẾ");
        title.setForeground(TEXT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 4, 0, 0, BLUE),
                new EmptyBorder(0, 8, 0, 0)));

        JPanel titleLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        titleLeft.setOpaque(false);
        titleLeft.add(title);
        top.add(titleLeft, BorderLayout.WEST);

        JPanel legend = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        legend.setOpaque(false);
        legend.add(createLegend(GREEN, "Còn trống"));
        legend.add(createLegend(RED, "Đã bán"));
        legend.add(createLegend(YELLOW, "Đang chọn"));
        top.add(legend, BorderLayout.EAST);

        panel.add(top, BorderLayout.NORTH);

        JPanel seatContent = new JPanel(new BorderLayout(0, 10));
        seatContent.setOpaque(false);

        JPanel screen = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                Graphics2D g2 = smooth(g);

                int w = getWidth();
                int padX = Math.max(40, w / 8);
                int x1 = padX;
                int x2 = w - padX;
                int midX = w / 2;

                Polygon glowArea = new Polygon(
                        new int[]{x1 + 12, x2 - 12, x2 + 18, x1 - 18},
                        new int[]{10, 10, 34, 34},
                        4
                );
                g2.setPaint(new GradientPaint(
                        0, 8, alpha(BLUE, 42), 0, 34, alpha(BLUE, 0)));
                g2.fill(glowArea);

                g2.setStroke(new BasicStroke(
                        3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(new Color(130, 175, 235));
                g2.draw(new QuadCurve2D.Float(x1, 12, midX, 3, x2, 12));

                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                g2.setColor(MUTED);

                String text = "M À N   H Ì N H";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(text, (w - fm.stringWidth(text)) / 2, 28);

                g2.dispose();
            }
        };
        screen.setOpaque(false);
        screen.setPreferredSize(new Dimension(200, 36));

        seatContent.add(screen, BorderLayout.NORTH);

        seatPanel = new JPanel(new GridLayout(0, 1, 0, 12));
        seatPanel.setOpaque(false);
        seatPanel.setBorder(new EmptyBorder(10, 16, 4, 16));

        seatContent.add(seatPanel, BorderLayout.CENTER);
        panel.add(seatContent, BorderLayout.CENTER);

        return panel;
    }

    // =====================================================
    // KHU VỰC HÓA ĐƠN VÀ THANH TOÁN
    // =====================================================
    private JPanel createPaymentPanel() {

        JPanel card = createCard();
        card.setPreferredSize(new Dimension(500, 0));
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel head = new JPanel(new GridLayout(2, 1, 0, 4));
        head.setOpaque(false);

        JLabel title = createSectionLabel("CHI TIẾT HÓA ĐƠN");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));

        lblThongTin = createLabel("Chưa chọn suất chiếu");
        lblThongTin.setForeground(MUTED);

        head.add(title);
        head.add(lblThongTin);
        card.add(head, BorderLayout.NORTH);

        card.add(createBillTable(), BorderLayout.CENTER);

        cboCombo = createComboBox();
        cboSoLuongCombo = createComboBox();

        for (int i = 1; i <= 10; i++) {
            cboSoLuongCombo.addItem(i);
        }

        cboSoLuongCombo.setPreferredSize(new Dimension(70, 40));

        JButton btnThem = createModernButton("Thêm", GREEN, "add");
        btnThem.setPreferredSize(new Dimension(96, 40));
        btnThem.addActionListener(e -> themCombo());

        JPanel qty = new JPanel(new BorderLayout(8, 0));
        qty.setOpaque(false);
        qty.add(cboSoLuongCombo, BorderLayout.WEST);
        qty.add(btnThem, BorderLayout.EAST);

        JPanel comboRow = new JPanel(new BorderLayout(8, 0));
        comboRow.setOpaque(false);
        comboRow.add(cboCombo, BorderLayout.CENTER);
        comboRow.add(qty, BorderLayout.EAST);

        cboNhanVien = createComboBox();

        cboThanhToan = createComboBox();
        cboThanhToan.addItem("Tiền mặt");
        cboThanhToan.addItem("Chuyển khoản");

        JPanel twoCols = new JPanel(new GridLayout(1, 2, 8, 0));
        twoCols.setOpaque(false);
        twoCols.add(createField("Nhân viên", cboNhanVien));
        twoCols.add(createField("Thanh toán", cboThanhToan));

        lblSoGhe = createLabel("Số ghế: 0");
        lblSoGhe.setForeground(MUTED);
        lblSoCombo = createLabel("Combo: 0 món");
        lblSoCombo.setForeground(MUTED);

        JPanel counts = new JPanel(new GridLayout(2, 1));
        counts.setOpaque(false);
        counts.add(lblSoGhe);
        counts.add(lblSoCombo);

        lblTongTien = new JLabel("0 VNĐ", SwingConstants.RIGHT);
        lblTongTien.setForeground(YELLOW);
        lblTongTien.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JPanel total = new JPanel(new BorderLayout());
        total.setOpaque(false);
        total.add(counts, BorderLayout.WEST);
        total.add(lblTongTien, BorderLayout.CENTER);

        btnThanhToan = createModernButton("THANH TOÁN", RED, "check");
        btnThanhToan.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnThanhToan.setPreferredSize(new Dimension(200, 46));
        btnThanhToan.addActionListener(e -> thanhToan());

        JPanel payRow = new JPanel(new BorderLayout());
        payRow.setOpaque(false);
        payRow.add(btnThanhToan);

        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setOpaque(false);

        JComponent[] rows = {
                comboRow,
                createField("Khách hàng", createCustomerField()),
                twoCols,
                total,
                payRow
        };

        for (JComponent row : rows) {
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            bottom.add(row);
            bottom.add(Box.createVerticalStrut(10));
        }

        card.add(bottom, BorderLayout.SOUTH);

        return card;
    }

    private JScrollPane createBillTable() {

        billModel = new DefaultTableModel(
                new Object[]{"Mặt hàng", "SL", "Đơn giá", "Thành tiền", ""}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(billModel);
        table.setBackground(CARD);
        table.setRowHeight(36);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BORDER);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setRowSelectionAllowed(false);
        table.setFocusable(false);
        table.setFillsViewportHeight(true);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object value, boolean selected,
                    boolean focus, int row, int column) {

                super.getTableCellRendererComponent(
                        t, value, false, false, row, column);

                setHorizontalAlignment(SwingConstants.CENTER);
                setBorder(new EmptyBorder(0, 3, 0, 3));
                setBackground(CARD);
                setForeground(column == 3 ? GREEN : column == 4 ? RED : TEXT);
                setFont(new Font("Segoe UI",
                        column == 3 ? Font.BOLD : Font.PLAIN,
                        column == 4 ? 17 : 12));
                setToolTipText(column == 4 ? "Bỏ khỏi hóa đơn"
                        : String.valueOf(value));

                return this;
            }
        });

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object value, boolean selected,
                    boolean focus, int row, int column) {

                super.getTableCellRendererComponent(
                        t, value, false, false, row, column);

                setHorizontalAlignment(SwingConstants.CENTER);
                setBackground(SURFACE_DARK);
                setForeground(MUTED);
                setFont(new Font("Segoe UI", Font.BOLD, 12));
                setBorder(new MatteBorder(0, 0, 1, 0, BORDER));

                return this;
            }
        };

        table.getTableHeader().setDefaultRenderer(headerRenderer);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setResizingAllowed(false);

        int[] widths = {0, 32, 84, 94, 26};

        for (int i = 1; i < widths.length; i++) {
            TableColumn col = table.getColumnModel().getColumn(i);
            col.setMinWidth(widths[i]);
            col.setMaxWidth(widths[i]);
        }

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());

                if (row >= 0 && table.columnAtPoint(e.getPoint()) == 4) {
                    xoaTheoDong.get(row).run();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(BORDER, 1));
        scroll.getViewport().setBackground(CARD);
        applyDarkScroll(scroll);

        return scroll;
    }

    private JLabel createSectionLabel(String text) {

        JLabel label = new JLabel(text);
        label.setForeground(TEXT);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));

        return label;
    }

    // =====================================================
    // Ô KHÁCH HÀNG
    // =====================================================
    private JTextField createCustomerField() {

        txtKhachHang = new JTextField() {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = smooth(g);
                boolean focused = isFocusOwner();

                g2.setColor(SIDEBAR);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(focused ? BLUE : BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

                g2.setColor(focused ? BLUE : MUTED);
                g2.setStroke(new BasicStroke(
                        1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                int cy = getHeight() / 2;
                g2.drawOval(12, cy - 5, 9, 9);
                g2.drawLine(19, cy + 2, 23, cy + 6);
                g2.dispose();

                super.paintComponent(g);

                if (getText().isEmpty()) {
                    Graphics2D gText = smooth(g);
                    gText.setColor(MUTED);
                    gText.setFont(getFont());

                    FontMetrics fm = gText.getFontMetrics();
                    gText.drawString(
                            "Khách lẻ (gõ tên hoặc SĐT để tìm)",
                            getInsets().left,
                            (getHeight() + fm.getAscent() - fm.getDescent()) / 2
                    );
                    gText.dispose();
                }
            }
        };

        txtKhachHang.setOpaque(false);
        txtKhachHang.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtKhachHang.setForeground(TEXT);
        txtKhachHang.setCaretColor(TEXT);
        txtKhachHang.setBorder(new EmptyBorder(8, 32, 8, 12));
        txtKhachHang.setPreferredSize(new Dimension(200, 40));
        txtKhachHang.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtKhachHang.setToolTipText(
                "Để trống nếu là khách lẻ. "
                + "Gõ tên hoặc số điện thoại để chọn khách hàng."
        );

        goiYModel = new DefaultListModel<>();
        listGoiY = new JList<>(goiYModel);
        listGoiY.setBackground(SIDEBAR);
        listGoiY.setForeground(TEXT);
        listGoiY.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        listGoiY.setFixedCellHeight(38);
        listGoiY.setFocusable(false);
        listGoiY.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        listGoiY.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                if (value instanceof KhachHang) {
                    label.setText(dinhDangKhach((KhachHang) value));
                }

                label.setOpaque(true);
                label.setBackground(isSelected ? RED : SIDEBAR);
                label.setForeground(TEXT);
                label.setBorder(new EmptyBorder(0, 12, 0, 12));

                return label;
            }
        });

        listGoiY.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                int index = listGoiY.locationToIndex(e.getPoint());

                if (index >= 0) {
                    chonKhachHang(goiYModel.get(index));
                }
            }
        });

        popupKhachHang = new JPopupMenu();
        popupKhachHang.setFocusable(false);
        popupKhachHang.setBorder(new LineBorder(BORDER, 1));
        popupKhachHang.add(listGoiY);

        txtKhachHang.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                khiGoTenKhach();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                khiGoTenKhach();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                khiGoTenKhach();
            }
        });

        txtKhachHang.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {

                if (!popupKhachHang.isVisible() || goiYModel.isEmpty()) {
                    return;
                }

                int n = goiYModel.size();
                int i = listGoiY.getSelectedIndex();

                switch (e.getKeyCode()) {
                    case KeyEvent.VK_DOWN:
                        listGoiY.setSelectedIndex((i + 1) % n);
                        e.consume();
                        break;
                    case KeyEvent.VK_UP:
                        listGoiY.setSelectedIndex((i - 1 + n) % n);
                        e.consume();
                        break;
                    case KeyEvent.VK_ENTER:
                        chonKhachHang(listGoiY.getSelectedValue());
                        e.consume();
                        break;
                    case KeyEvent.VK_ESCAPE:
                        popupKhachHang.setVisible(false);
                        e.consume();
                        break;
                    default:
                        break;
                }
            }
        });

        txtKhachHang.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                txtKhachHang.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                popupKhachHang.setVisible(false);
                txtKhachHang.repaint();
            }
        });

        return txtKhachHang;
    }

    private void loadKhachHang() {

        try {
            List<KhachHang> ds = khachHangService.getAll();
            dsKhachHang = ds == null ? new ArrayList<>() : ds;
        } catch (Exception e) {
            dsKhachHang = new ArrayList<>();
        }

        khachHangDaChon = null;

        dangDatTextKhach = true;
        txtKhachHang.setText("");
        dangDatTextKhach = false;

        popupKhachHang.setVisible(false);
    }

    private String dinhDangKhach(KhachHang kh) {

        String sdt = kh.getSoDienThoai();

        return (sdt == null || sdt.isEmpty())
                ? kh.getHoTen()
                : kh.getHoTen() + "  •  " + sdt;
    }

    private void khiGoTenKhach() {

        if (dangDatTextKhach) {
            return;
        }

        khachHangDaChon = null;
        capNhatGoiYKhach();
    }

    private void capNhatGoiYKhach() {

        String tuKhoa = chuanHoa(txtKhachHang.getText());

        goiYModel.clear();

        if (!tuKhoa.isEmpty()) {
            for (KhachHang kh : dsKhachHang) {

                String ten = chuanHoa(kh.getHoTen());
                String sdt = kh.getSoDienThoai() == null
                        ? "" : kh.getSoDienThoai();

                if (ten.contains(tuKhoa) || sdt.contains(tuKhoa)) {
                    goiYModel.addElement(kh);

                    if (goiYModel.size() >= 6) {
                        break;
                    }
                }
            }
        }

        popupKhachHang.setVisible(false);

        if (goiYModel.isEmpty() || !txtKhachHang.isShowing()) {
            return;
        }

        listGoiY.setSelectedIndex(0);
        listGoiY.setPreferredSize(new Dimension(
                txtKhachHang.getWidth(), goiYModel.size() * 38));

        popupKhachHang.show(txtKhachHang, 0, txtKhachHang.getHeight() + 2);
    }

    private void chonKhachHang(KhachHang kh) {

        if (kh == null) {
            return;
        }

        khachHangDaChon = kh;

        dangDatTextKhach = true;
        txtKhachHang.setText(dinhDangKhach(kh));
        txtKhachHang.setCaretPosition(0);
        dangDatTextKhach = false;

        popupKhachHang.setVisible(false);
    }

    private String chuanHoa(String s) {

        if (s == null) {
            return "";
        }

        String r = Normalizer.normalize(s.toLowerCase(), Normalizer.Form.NFD);

        return r.replaceAll("\\p{M}", "")
                .replace('đ', 'd')
                .trim();
    }

    // =====================================================
    // THANH CUỘN TỐI
    // =====================================================
    private void applyDarkScroll(JScrollPane scroll) {

        scroll.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        scroll.getHorizontalScrollBar().setUI(new DarkScrollBarUI());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(7, 0));
        scroll.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 7));
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        scroll.getHorizontalScrollBar().setUnitIncrement(14);
    }

    private class DarkScrollBarUI extends BasicScrollBarUI {

        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(65, 75, 100);
            trackColor = CARD;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return createEmptyButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return createEmptyButton();
        }

        private JButton createEmptyButton() {

            JButton button = new JButton();
            button.setPreferredSize(new Dimension(0, 0));
            button.setMinimumSize(new Dimension(0, 0));
            button.setMaximumSize(new Dimension(0, 0));
            button.setBorder(null);
            button.setFocusable(false);

            return button;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle b) {
            g.setColor(CARD);
            g.fillRect(b.x, b.y, b.width, b.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle b) {

            if (b.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }

            Graphics2D g2 = smooth(g);
            g2.setColor(thumbColor);
            g2.fillRoundRect(b.x + 1, b.y + 1, b.width - 2, b.height - 2, 8, 8);
            g2.dispose();
        }

        @Override
        protected Dimension getMinimumThumbSize() {
            return new Dimension(7, 30);
        }
    }

    // =====================================================
    // COMPONENT DÙNG CHUNG
    // =====================================================
    private static Graphics2D smooth(Graphics g) {

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );
        g2.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON
        );

        return g2;
    }

    private static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
    }

    private JPanel createField(String title, JComponent component) {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel lbl = new JLabel(title);
        lbl.setForeground(MUTED);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        component.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(lbl);
        panel.add(Box.createVerticalStrut(7));
        panel.add(component);

        return panel;
    }

    private JPanel createCard() {

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = smooth(g);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
            }
        };

        panel.setOpaque(false);
        panel.setBackground(CARD);

        return panel;
    }

    private JLabel createLabel(String text) {

        JLabel label = new JLabel(text);
        label.setForeground(TEXT);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        return label;
    }

    // =====================================================
    // COMBOBOX NỀN TỐI
    // =====================================================
    private <T> JComboBox<T> createComboBox() {

        JComboBox<T> combo = new JComboBox<>();

        combo.setBackground(SIDEBAR);
        combo.setForeground(TEXT);
        combo.setOpaque(false);
        combo.setFocusable(false);
        combo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        combo.setBorder(new EmptyBorder(2, 6, 2, 4));
        combo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        combo.setPreferredSize(new Dimension(200, 40));
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        combo.setUI(new BasicComboBoxUI() {

            @Override
            public void paint(Graphics g, JComponent c) {

                Graphics2D g2 = smooth(g);
                g2.setColor(SIDEBAR);
                g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 10, 10);
                g2.setColor(combo.isPopupVisible() ? BLUE : BORDER);
                g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 10, 10);
                g2.dispose();

                super.paint(g, c);
            }

            @Override
            protected JButton createArrowButton() {

                JButton btn = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {

                        Graphics2D g2 = smooth(g);
                        g2.setColor(MUTED);
                        g2.setStroke(new BasicStroke(
                                1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                        int cx = getWidth() / 2;
                        int cy = getHeight() / 2;

                        g2.drawPolyline(
                                new int[]{cx - 4, cx, cx + 4},
                                new int[]{cy - 2, cy + 2, cy - 2},
                                3
                        );
                        g2.dispose();
                    }
                };

                btn.setPreferredSize(new Dimension(28, 28));
                btn.setBorder(BorderFactory.createEmptyBorder());
                btn.setFocusPainted(false);
                btn.setBorderPainted(false);
                btn.setContentAreaFilled(false);
                btn.setOpaque(false);
                btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

                return btn;
            }

            @Override
            protected ComboPopup createPopup() {

                BasicComboPopup popup = (BasicComboPopup) super.createPopup();
                popup.setBorder(new LineBorder(BORDER, 1));
                popup.getList().setBackground(SIDEBAR);
                popup.getList().setForeground(TEXT);

                return popup;
            }

            @Override
            public void paintCurrentValueBackground(
                    Graphics g, Rectangle bounds, boolean hasFocus) {
            }
        });

        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                String chu = value == null ? "" : value.toString();

                if (value instanceof SuatChieu) {
                    chu = chu.replaceFirst(
                            ".*?(\\d{4})-(\\d{2})-(\\d{2}) - (\\d{2}:\\d{2}).*",
                            "$4  •  $3/$2/$1");
                }

                if (value instanceof NhanVien) {
                    chu = ((NhanVien) value).getHoTen();
                }

                label.setText(chu);
                label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                label.setForeground(TEXT);

                if (index == -1) {
                    label.setOpaque(false);
                    label.setBorder(new EmptyBorder(0, 6, 0, 4));
                } else {
                    label.setOpaque(true);
                    label.setBackground(isSelected ? RED : SIDEBAR);
                    label.setBorder(new EmptyBorder(9, 12, 9, 12));
                }

                return label;
            }
        });

        return combo;
    }

    // =====================================================
    // NÚT BẤM
    // =====================================================
    private JButton createModernButton(String text, Color color, String iconType) {

        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = smooth(g);
                g2.setColor(getModel().isRollover()
                        ? brighten(getBackground(), 0.14f) : getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(new Color(255, 255, 255, 38));
                g2.drawLine(5, 1, getWidth() - 6, 1);
                g2.dispose();

                super.paintComponent(g);
            }
        };

        styleButton(button, color);

        if (iconType != null) {
            button.setIcon(new VectorIcon(iconType, Color.WHITE, 14));
            button.setIconTextGap(8);
        }

        return button;
    }

    // Nút ghế
    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = smooth(g);

                int w = getWidth();
                int h = getHeight();
                boolean hovered = isEnabled() && getModel().isRollover();
                Color state = getBackground();

                boolean isSelected = YELLOW.equals(state);
                boolean isSold = RED.equals(state);

                Color fill;
                Color borderColor;
                Color textColor = Color.WHITE;

                if (isSold) {
                    fill = new Color(115, 35, 48);
                    borderColor = new Color(165, 52, 68);
                    textColor = new Color(235, 185, 192);
                } else if (isSelected) {
                    fill = hovered ? brighten(YELLOW, 0.12f) : YELLOW;
                    borderColor = new Color(255, 225, 130);
                    textColor = new Color(24, 20, 12);
                } else if (GREEN.equals(state)) {
                    fill = hovered ? brighten(GREEN, 0.14f) : GREEN;
                    borderColor = hovered
                            ? new Color(130, 240, 200)
                            : new Color(45, 205, 155);
                } else {
                    fill = new Color(52, 58, 72);
                    borderColor = new Color(72, 80, 98);
                    textColor = MUTED;
                }

                g2.setColor(fill);
                g2.fillRoundRect(1, 1, w - 2, h - 2, 10, 10);
                g2.setColor(borderColor);
                g2.drawRoundRect(1, 1, w - 3, h - 3, 10, 10);

                g2.setFont(getFont());
                g2.setColor(textColor);

                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(
                        getText(),
                        (w - fm.stringWidth(getText())) / 2,
                        (h - fm.getHeight()) / 2 + fm.getAscent()
                );
                g2.dispose();
            }
        };

        styleButton(button, color);

        return button;
    }

    private void styleButton(JButton button, Color color) {

        button.setUI(new BasicButtonUI());
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setMargin(new Insets(0, 0, 0, 0));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private Color brighten(Color c, float factor) {

        int r = Math.min(255, (int) (c.getRed() + (255 - c.getRed()) * factor));
        int g = Math.min(255, (int) (c.getGreen() + (255 - c.getGreen()) * factor));
        int b = Math.min(255, (int) (c.getBlue() + (255 - c.getBlue()) * factor));

        return new Color(r, g, b);
    }

    // =====================================================
    // CHÚ THÍCH MÀU GHẾ
    // =====================================================
    private JPanel createLegend(Color color, String text) {

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 3)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                g2.setColor(SURFACE_DARK);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(1, 6, 1, 8));

        JPanel box = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
                g2.dispose();
            }
        };
        box.setOpaque(false);
        box.setPreferredSize(new Dimension(11, 11));

        JLabel label = createLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));

        panel.add(box);
        panel.add(label);

        return panel;
    }

    // =====================================================
    // VECTOR ICON
    // =====================================================
    private static class VectorIcon implements Icon {

        private final String type;
        private final Color color;
        private final int size;

        VectorIcon(String type, Color color, int size) {
            this.type = type;
            this.color = color;
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {

            Graphics2D g2 = smooth(g);
            g2.setRenderingHint(
                    RenderingHints.KEY_STROKE_CONTROL,
                    RenderingHints.VALUE_STROKE_PURE
            );
            g2.translate(x, y);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(
                    1.65f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            int s = size;

            switch (type) {
                case "ticket":
                    g2.drawRoundRect(1, 3, s - 3, s - 6, 3, 3);
                    g2.drawLine(s / 2, 3, s / 2, s - 4);
                    break;
                case "refresh":
                    g2.drawArc(2, 2, s - 5, s - 5, 35, 290);
                    g2.drawPolyline(
                            new int[]{s - 6, s - 2, s - 2},
                            new int[]{2, 2, 6},
                            3
                    );
                    break;
                case "add":
                    g2.drawLine(s / 2, 2, s / 2, s - 3);
                    g2.drawLine(2, s / 2, s - 3, s / 2);
                    break;
                case "check":
                    g2.drawPolyline(
                            new int[]{2, s / 2 - 1, s - 2},
                            new int[]{s / 2, s - 4, 3},
                            3
                    );
                    break;
                default:
                    break;
            }

            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }

    // =====================================================
    // TẢI DỮ LIỆU
    // =====================================================
    private void loadPhim() {

        try {
            cboPhim.removeAllItems();

            for (Phim phim : phimService.getAll()) {
                cboPhim.addItem(phim);
            }
        } catch (Exception e) {
            showError("Không thể tải danh sách phim: " + e.getMessage());
        }
    }

    private void loadPhong() {

        try {
            cboPhong.removeAllItems();

            for (PhongChieu phong : phongChieuService.getAll()) {
                cboPhong.addItem(phong);
            }
        } catch (Exception e) {
            showError("Không thể tải danh sách phòng: " + e.getMessage());
        }
    }

    // Các mã phòng có suất chiếu của phim đang chọn
    private Set<Integer> phongCoSuat() {

        Set<Integer> ma = new HashSet<>();
        Phim phim = (Phim) cboPhim.getSelectedItem();

        if (phim == null) {
            return ma;
        }

        for (SuatChieu s : dsSuatChieu) {
            if (s.getMaPhim() == phim.getMaPhim()) {
                ma.add(s.getMaPhong());
            }
        }

        return ma;
    }

    // Nếu phòng đang chọn không chiếu phim này thì chuyển sang phòng có chiếu
    private void chonPhongCoSuat() {

        Set<Integer> co = phongCoSuat();
        PhongChieu cu = (PhongChieu) cboPhong.getSelectedItem();

        if (cu != null && co.contains(cu.getMaPhong())) {
            return;
        }

        boolean truoc = dangCapNhatCombo;
        dangCapNhatCombo = true;

        for (int i = 0; i < cboPhong.getItemCount(); i++) {
            if (co.contains(cboPhong.getItemAt(i).getMaPhong())) {
                cboPhong.setSelectedIndex(i);
                break;
            }
        }

        dangCapNhatCombo = truoc;
    }

    // Vẽ các ô phòng chiếu
    private void veThePhong() {

        roomPanel.removeAll();
        Set<Integer> co = phongCoSuat();

        for (int i = 0; i < cboPhong.getItemCount(); i++) {

            PhongChieu p = cboPhong.getItemAt(i);
            int viTri = i;
            boolean dangChon = i == cboPhong.getSelectedIndex();
            boolean coSuat = co.contains(p.getMaPhong());

            JButton btn = createButton(p.getTenPhong(),
                    dangChon ? YELLOW : coSuat ? GREEN : GRAY);
            btn.setPreferredSize(new Dimension(100, 52));
            btn.setToolTipText(coSuat
                    ? "Có suất chiếu phim này"
                    : "Chưa có suất chiếu phim này");
            btn.addActionListener(e -> {
                if (cboPhong.getSelectedIndex() != viTri) {
                    cboPhong.setSelectedIndex(viTri);
                }
            });

            roomPanel.add(btn);
        }

        roomPanel.revalidate();
        roomPanel.repaint();
    }

    // Chỉ hiện nhân viên đang đăng nhập
    public void loadNhanVien() {

        try {
            cboNhanVien.removeAllItems();

            for (NhanVien nv : nhanVienService.getAll()) {
                if (nv.getMaNhanVien() == Session.maNhanVien) {
                    cboNhanVien.addItem(nv);
                    break;
                }
            }
        } catch (Exception e) {
            showError("Không thể tải thông tin nhân viên: " + e.getMessage());
        }

        cboNhanVien.setEnabled(false); // không cho đổi người bán
    }

    private void loadDanhSachSuat() {

        try {
            dsSuatChieu = suatChieuService.getAll();
        } catch (Exception e) {
            dsSuatChieu = new ArrayList<>();
            showError("Không thể tải suất chiếu: " + e.getMessage());
        }
    }

    private void loadCombo() {

        try {
            cboCombo.removeAllItems();

            for (ComboBan combo : banVeService.getComboDangBan()) {
                cboCombo.addItem(combo);
            }
        } catch (Exception e) {
            showError("Không thể tải danh sách combo: " + e.getMessage());
        }

        capNhatThongTin();
    }

    private void themCombo() {

        ComboBan combo = (ComboBan) cboCombo.getSelectedItem();

        if (combo == null) {
            showWarning("Vui lòng chọn combo!");
            return;
        }

        int soLuongThem = (Integer) cboSoLuongCombo.getSelectedItem();

        DongCombo dong = comboDaChon.get(combo.getMaCombo());

        int tong = soLuongThem + (dong == null ? 0 : dong.soLuong);

        if (tong > combo.getSoLuong()) {
            showWarning("Combo \"" + combo.getTenCombo()
                    + "\" chỉ còn " + combo.getSoLuong()
                    + " phần trong kho!");
            return;
        }

        if (dong == null) {
            comboDaChon.put(combo.getMaCombo(), new DongCombo(combo, soLuongThem));
        } else {
            dong.soLuong = tong;
        }

        capNhatThongTin();
    }

    private void loadSuatChieu() {
        loadSuatChieu(null);
    }

    private void loadSuatChieu(Integer maSuatGiuLai) {

        dangCapNhatCombo = true;

        cboSuatChieu.removeAllItems();

        Phim phim = (Phim) cboPhim.getSelectedItem();
        PhongChieu phong = (PhongChieu) cboPhong.getSelectedItem();

        if (phim != null && phong != null) {
            for (SuatChieu sc : dsSuatChieu) {
                if (sc.getMaPhim() == phim.getMaPhim()
                        && sc.getMaPhong() == phong.getMaPhong()) {

                    cboSuatChieu.addItem(sc);

                    if (maSuatGiuLai != null
                            && sc.getMaSuatChieu() == maSuatGiuLai) {
                        cboSuatChieu.setSelectedItem(sc);
                    }
                }
            }
        }

        dangCapNhatCombo = false;

        veThePhong();
        loadGhe();
    }

    // =====================================================
    // SƠ ĐỒ GHẾ
    // =====================================================
    private void xoaSoDoGhe() {

        seatPanel.removeAll();
        nutGhe.clear();
        danhSachGheChon.clear();
        capNhatThongTin();
        seatPanel.revalidate();
        seatPanel.repaint();
    }

    private String getSeatRow(String seatName) {

        if (seatName == null) {
            return "";
        }

        seatName = seatName.trim().toUpperCase();

        int i = 0;

        while (i < seatName.length() && !Character.isDigit(seatName.charAt(i))) {
            i++;
        }

        return seatName.substring(0, i);
    }

    private int compareSeatName(String a, String b) {

        if (a == null) a = "";
        if (b == null) b = "";

        a = a.trim().toUpperCase();
        b = b.trim().toUpperCase();

        int i1 = a.length() - 1;
        int i2 = b.length() - 1;

        while (i1 >= 0 && Character.isDigit(a.charAt(i1))) {
            i1--;
        }

        while (i2 >= 0 && Character.isDigit(b.charAt(i2))) {
            i2--;
        }

        int compareHang = a.substring(0, i1 + 1)
                .compareTo(b.substring(0, i2 + 1));

        if (compareHang != 0) {
            return compareHang;
        }

        try {
            return Integer.compare(
                    Integer.parseInt(a.substring(i1 + 1)),
                    Integer.parseInt(b.substring(i2 + 1)));
        } catch (NumberFormatException e) {
            return a.compareTo(b);
        }
    }

    private JPanel createSeatRowPanel(int soCot) {

        JPanel row = new JPanel(new GridLayout(1, soCot, 12, 0));
        row.setOpaque(false);

        return row;
    }

    // Đọc database ở luồng nền để giao diện không bị đứng
    private void loadGhe() {

        final int lan = ++lanTaiGhe;

        SuatChieu sc = (SuatChieu) cboSuatChieu.getSelectedItem();

        // Khóa sơ đồ cũ trong lúc chờ, tránh bấm nhầm ghế của suất trước
        for (JButton b : nutGhe.values()) {
            b.setEnabled(false);
        }

        danhSachGheChon.clear();
        giaVeHienTai = 0;
        capNhatThongTin();

        if (sc == null) {
            xoaSoDoGhe();
            lblThongTin.setText("Chưa có suất chiếu cho phim và phòng đã chọn");
            return;
        }

        lblThongTin.setText("Đang tải ghế...");

        new SwingWorker<List<Ghe>, Void>() {

            private double gia;

            @Override
            protected List<Ghe> doInBackground() throws Exception {
                gia = banVeService.getGiaVeSuatChieu(sc.getMaSuatChieu());
                return banVeService.getDanhSachGheTheoSuatChieu(
                        sc.getMaSuatChieu());
            }

            @Override
            protected void done() {

                // Bỏ kết quả cũ nếu người dùng đã chọn suất khác
                if (lan != lanTaiGhe) {
                    return;
                }

                try {
                    List<Ghe> ds = get();
                    giaVeHienTai = gia;
                    veSoDoGhe(ds);
                } catch (Exception e) {
                    xoaSoDoGhe();
                    Throwable loi = e.getCause() == null ? e : e.getCause();
                    showError("Không thể tải sơ đồ ghế: " + loi.getMessage());
                }
            }
        }.execute();
    }

    private void veSoDoGhe(List<Ghe> danhSachGhe) {

        seatPanel.removeAll();
        nutGhe.clear();

        PhongChieu phong = (PhongChieu) cboPhong.getSelectedItem();

        lblThongTin.setText(danhSachGhe.isEmpty() || phong == null
                ? "Phòng chiếu chưa có ghế"
                : "Phòng: " + phong.getTenPhong());

        danhSachGhe.sort((g1, g2) ->
                compareSeatName(g1.getTenGhe(), g2.getTenGhe()));

        Map<String, List<Ghe>> cacHangGhe = new LinkedHashMap<>();
        int soCot = 1;

        for (Ghe ghe : danhSachGhe) {
            List<Ghe> hang = cacHangGhe.computeIfAbsent(
                    getSeatRow(ghe.getTenGhe()), k -> new ArrayList<>());
            hang.add(ghe);
            soCot = Math.max(soCot, hang.size());
        }

        for (List<Ghe> gheTrongHang : cacHangGhe.values()) {

            JPanel rowPanel = createSeatRowPanel(soCot);

            for (Ghe ghe : gheTrongHang) {
                rowPanel.add(taoNutGhe(ghe));
            }

            for (int i = gheTrongHang.size(); i < soCot; i++) {
                rowPanel.add(new JLabel());
            }

            seatPanel.add(rowPanel);
        }

        seatPanel.revalidate();
        seatPanel.repaint();
    }

    private JButton taoNutGhe(Ghe ghe) {

        JButton btn = createButton(ghe.getTenGhe(), GREEN);
        btn.setPreferredSize(new Dimension(64, 48));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        nutGhe.put(ghe.getMaGhe(), btn);

        String trangThai = ghe.getTrangThai();

        if ("Còn trống".equalsIgnoreCase(trangThai)) {
            btn.setToolTipText("Mã ghế: " + ghe.getMaGheCode());
            btn.addActionListener(e -> chonGhe(ghe, btn));
        } else {
            boolean daBan = "Đã bán".equalsIgnoreCase(trangThai);
            btn.setBackground(daBan ? RED : GRAY);
            btn.setEnabled(false);
            btn.setToolTipText(daBan ? "Ghế đã bán" : "Trạng thái: " + trangThai);
        }

        return btn;
    }

    private void chonGhe(Ghe ghe, JButton button) {

        if (danhSachGheChon.contains(ghe)) {
            danhSachGheChon.remove(ghe);
            button.setBackground(GREEN);
        } else {
            danhSachGheChon.add(ghe);
            button.setBackground(YELLOW);
        }

        capNhatThongTin();
    }

    // =====================================================
    // CẬP NHẬT HÓA ĐƠN
    // =====================================================
    private void capNhatThongTin() {

        billModel.setRowCount(0);
        xoaTheoDong.clear();

        double tongTien = 0;
        double giaVe = giaVeHienTai;

        Object phim = cboPhim.getSelectedItem();

        for (Ghe ghe : danhSachGheChon) {

            tongTien += giaVe;

            billModel.addRow(new Object[]{
                    "Vé " + ghe.getTenGhe() + " - " + phim,
                    1,
                    df.format(giaVe) + " VNĐ",
                    df.format(giaVe) + " VNĐ",
                    "×"
            });

            xoaTheoDong.add(() -> chonGhe(ghe, nutGhe.get(ghe.getMaGhe())));
        }

        int soMonCombo = 0;

        for (DongCombo dong : comboDaChon.values()) {

            double thanhTien = dong.combo.getGia() * dong.soLuong;

            tongTien += thanhTien;
            soMonCombo += dong.soLuong;

            billModel.addRow(new Object[]{
                    dong.combo.getTenCombo(),
                    dong.soLuong,
                    df.format(dong.combo.getGia()) + " VNĐ",
                    df.format(thanhTien) + " VNĐ",
                    "×"
            });

            xoaTheoDong.add(() -> {
                comboDaChon.remove(dong.combo.getMaCombo());
                capNhatThongTin();
            });
        }

        lblSoGhe.setText("Số ghế: " + danhSachGheChon.size());
        lblSoCombo.setText("Combo: " + soMonCombo + " món");
        lblTongTien.setText(df.format(tongTien) + " VNĐ");
    }

    // =====================================================
    // THANH TOÁN
    // =====================================================
    private void thanhToan() {

        SuatChieu sc = (SuatChieu) cboSuatChieu.getSelectedItem();

        if (sc == null) {
            showWarning("Vui lòng chọn suất chiếu!");
            return;
        }

        if (danhSachGheChon.isEmpty()) {
            showWarning("Vui lòng chọn ít nhất một ghế!");
            return;
        }

        Integer maKhachHang = null;
        String tenKhachHangLe = null;
        String tenKhachHienThi = "Khách lẻ";

        String tenNhap = txtKhachHang.getText().trim();

        if (khachHangDaChon != null) {
            maKhachHang = khachHangDaChon.getMaKhachHang();
            tenKhachHienThi = khachHangDaChon.getHoTen();
        } else if (!tenNhap.isEmpty()) {
            tenKhachHangLe = tenNhap;
            tenKhachHienThi = tenNhap;
        }

        List<Integer> danhSachMaGhe = new ArrayList<>();

        for (Ghe ghe : danhSachGheChon) {
            danhSachMaGhe.add(ghe.getMaGhe());
        }

        Map<Integer, Integer> danhSachCombo = new LinkedHashMap<>();

        for (DongCombo dong : comboDaChon.values()) {
            danhSachCombo.put(dong.combo.getMaCombo(), dong.soLuong);
        }

        String phuongThuc = (String) cboThanhToan.getSelectedItem();

        if (phuongThuc == null) {
            showWarning("Vui lòng chọn phương thức thanh toán!");
            return;
        }

        NhanVien nhanVien = (NhanVien) cboNhanVien.getSelectedItem();

        if (nhanVien == null) {
            showWarning("Vui lòng chọn nhân viên bán vé!");
            return;
        }

        int xacNhan = JOptionPane.showConfirmDialog(
                this,
                "Thanh toán " + danhSachGheChon.size() + " vé"
                        + (danhSachCombo.isEmpty()
                                ? ""
                                : " và " + danhSachCombo.size() + " loại combo")
                        + "?\nKhách hàng: " + tenKhachHienThi
                        + "\nTổng tiền: " + lblTongTien.getText(),
                "Xác nhận thanh toán",
                JOptionPane.YES_NO_OPTION
        );

        if (xacNhan != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int maHoaDon = banVeService.banVe(
                    sc.getMaSuatChieu(),
                    danhSachMaGhe,
                    danhSachCombo,
                    maKhachHang,
                    tenKhachHangLe,
                    nhanVien.getMaNhanVien(),
                    phuongThuc
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Thanh toán thành công!\nMã hóa đơn: " + maHoaDon,
                    "Thông báo",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IllegalArgumentException e) {
            showWarning(e.getMessage());
        } catch (Exception e) {
            showError("Thanh toán thất bại: " + e.getMessage());
        }

        comboDaChon.clear();

        loadCombo();
        loadKhachHang();
        loadGhe();
    }

    // =====================================================
    // THÔNG BÁO
    // =====================================================
    private void showWarning(String message) {

        JOptionPane.showMessageDialog(
                this, message, "Thông báo", JOptionPane.WARNING_MESSAGE);
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this, message, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}