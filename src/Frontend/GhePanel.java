package Frontend;

import Backend.Ghe;
import Backend.GheService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.QuadCurve2D;
import java.sql.SQLException;
import java.util.*;
import java.util.List;

public class GhePanel extends JPanel {

    private final GheService gheService = new GheService();

    // ================= COLORS (DARK CINEMA) =================

    private final Color BG = new Color(15, 18, 30);
    private final Color PANEL = new Color(25, 30, 46);
    private final Color CARD = new Color(29, 35, 54);
    private final Color INPUT_BG = new Color(29, 35, 52);
    private final Color SIDEBAR = new Color(20, 24, 38);
    private final Color BORDER = new Color(48, 56, 76);
    private final Color BORDER_LIGHT = new Color(72, 84, 114);

    private final Color RED = new Color(229, 43, 67);
    private final Color PRIMARY = new Color(49, 145, 220);
    private final Color SUCCESS = new Color(20, 180, 130);
    private final Color WARNING = new Color(235, 170, 45);
    private final Color MUTED_BTN = new Color(65, 75, 98);

    private final Color WHITE = new Color(240, 243, 250);
    private final Color MUTED = new Color(155, 166, 190);

    private final Color NORMAL = new Color(36, 98, 168);
    private final Color NORMAL_HOVER = new Color(48, 122, 205);
    private final Color MAINTENANCE = new Color(76, 84, 104);

    // ================= DATA =================

    private List<Ghe> danhSachGhe = new ArrayList<>();
    private Map<Integer, String> danhSachPhong = new LinkedHashMap<>();
    private Map<Integer, String> trangThaiPhong = new LinkedHashMap<>();

    private JComboBox<PhongItem> cboPhong;
    private JTextField txtTimKiem;

    private JPanel seatMapPanel;
    private JPanel seatInfoPanel;
    private SeatPreviewPanel seatPreviewPanel;

    private JTable table;
    private DefaultTableModel tableModel;
    private boolean isSyncingTable = false;

    private JLabel lblTongGhe;
    private JLabel lblGheHoatDong;
    private JLabel lblBaoTri;

    private JLabel lblMaGheCode;
    private JLabel lblTenGhe;
    private JLabel lblPhong;
    private JLabel lblTrangThai;
    private StatusBadgeLabel lblTrangThaiPhong;

    private JButton btnThem;
    private JButton btnSua;
    private JButton btnXoa;

    private Ghe gheDangChon;

    public GhePanel() {

        setLayout(new BorderLayout());
        setBackground(BG);

        initUI();
        loadData();
    }

    // =====================================================
    // GIAO DIỆN CHÍNH
    // =====================================================

    private void initUI() {

        JPanel main = new JPanel(new BorderLayout(0, 18));
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(20, 24, 20, 24));

        add(main, BorderLayout.CENTER);

        main.add(createHeader(), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setBackground(BG);

        main.add(center, BorderLayout.CENTER);

        center.add(createStatistics(), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(16, 0));
        content.setBackground(BG);

        center.add(content, BorderLayout.CENTER);

        JPanel left = new JPanel(new BorderLayout(0, 14));
        left.setBackground(BG);

        left.add(createToolbar(), BorderLayout.NORTH);
        left.add(createWorkspacePanel(), BorderLayout.CENTER);

        content.add(left, BorderLayout.CENTER);

        seatInfoPanel = createSeatInfo();
        content.add(seatInfoPanel, BorderLayout.EAST);
    }

    // =====================================================
    // HEADER ĐỒNG BỘ PHONG CÁCH MỚI
    // =====================================================

    private JPanel createHeader() {

        JPanel panel = new JPanel(new BorderLayout(16, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Vùng tỏa sáng đỏ/xanh nhẹ ở góc trái
                RadialGradientPaint glow = new RadialGradientPaint(
                        new Point(34, h / 2),
                        190f,
                        new float[]{0f, 1f},
                        new Color[]{
                                new Color(RED.getRed(), RED.getGreen(), RED.getBlue(), 26),
                                new Color(BG.getRed(), BG.getGreen(), BG.getBlue(), 0)
                        }
                );
                g2.setPaint(glow);
                g2.fillRect(0, 0, 260, h);

                // Đường kẻ ngang phân tách chuyển sắc phía dưới
                LinearGradientPaint divider = new LinearGradientPaint(
                        0, h - 1, w, h - 1,
                        new float[]{0f, 0.22f, 0.65f, 1f},
                        new Color[]{
                                RED,
                                new Color(PRIMARY.getRed(), PRIMARY.getGreen(), PRIMARY.getBlue(), 140),
                                BORDER,
                                new Color(BORDER.getRed(), BORDER.getGreen(), BORDER.getBlue(), 0)
                        }
                );
                g2.setPaint(divider);
                g2.fillRect(0, h - 1, w, 1);

                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(2, 2, 16, 2));

        // Cụm trái: Squircle Icon + Tiêu đề + Mô tả
        JPanel titleWrap = new JPanel(new BorderLayout(16, 0));
        titleWrap.setOpaque(false);

        JPanel heroIcon = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();

                GradientPaint fill = new GradientPaint(
                        0, 0, new Color(RED.getRed(), RED.getGreen(), RED.getBlue(), 42),
                        w, h, new Color(PRIMARY.getRed(), PRIMARY.getGreen(), PRIMARY.getBlue(), 26)
                );
                g2.setPaint(fill);
                g2.fillRoundRect(0, 0, w, h, 14, 14);

                GradientPaint stroke = new GradientPaint(
                        0, 0, new Color(RED.getRed(), RED.getGreen(), RED.getBlue(), 150),
                        w, h, new Color(PRIMARY.getRed(), PRIMARY.getGreen(), PRIMARY.getBlue(), 95)
                );
                g2.setPaint(stroke);
                g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);
                g2.dispose();
            }
        };
        heroIcon.setOpaque(false);
        heroIcon.setPreferredSize(new Dimension(52, 52));

        JComponent iconComp = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                new VectorIcon("seat", WHITE, 22).paintIcon(this, g, 0, 0);
            }
        };
        iconComp.setPreferredSize(new Dimension(22, 22));
        iconComp.setOpaque(false);
        heroIcon.add(iconComp);

        JPanel iconWrap = new JPanel(new GridBagLayout());
        iconWrap.setOpaque(false);
        iconWrap.add(heroIcon);

        JPanel titleText = new JPanel();
        titleText.setLayout(new BoxLayout(titleText, BoxLayout.Y_AXIS));
        titleText.setOpaque(false);

        JLabel title = new JLabel("QUẢN LÝ GHẾ");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "Quản lý sơ đồ chỗ ngồi, trạng thái ghế và bảo trì theo từng phòng chiếu"
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        titleText.add(title);
        titleText.add(Box.createVerticalStrut(4));
        titleText.add(subtitle);

        JPanel textWrap = new JPanel(new GridBagLayout());
        textWrap.setOpaque(false);
        GridBagConstraints tGbc = new GridBagConstraints();
        tGbc.gridx = 0;
        tGbc.gridy = 0;
        tGbc.weightx = 1.0;
        tGbc.fill = GridBagConstraints.HORIZONTAL;
        tGbc.anchor = GridBagConstraints.WEST;
        textWrap.add(titleText, tGbc);

        titleWrap.add(iconWrap, BorderLayout.WEST);
        titleWrap.add(textWrap, BorderLayout.CENTER);

        // Cụm phải: Nút Thêm ghế nổi khối
        btnThem = createElevatedAddButton("Thêm ghế");
        btnThem.addActionListener(e -> openDialog(null));

        JPanel rightBtnWrap = new JPanel(new GridBagLayout());
        rightBtnWrap.setOpaque(false);
        rightBtnWrap.add(btnThem);

        panel.add(titleWrap, BorderLayout.CENTER);
        panel.add(rightBtnWrap, BorderLayout.EAST);

        return panel;
    }

    // =====================================================
    // THỐNG KÊ
    // =====================================================

    private JPanel createStatistics() {

        JPanel panel = new JPanel(new GridLayout(1, 3, 14, 0));
        panel.setBackground(BG);

        lblTongGhe = new JLabel("0");
        lblGheHoatDong = new JLabel("0");
        lblBaoTri = new JLabel("0");

        panel.add(createStatCard(
                "TỔNG SỐ GHẾ", lblTongGhe, "Tất cả ghế trong phòng", PRIMARY, "seat"));

        panel.add(createStatCard(
                "GHẾ HOẠT ĐỘNG", lblGheHoatDong, "Sẵn sàng phục vụ khách", SUCCESS, "check"));

        panel.add(createStatCard(
                "GHẾ BẢO TRÌ", lblBaoTri, "Đang tạm ngưng sử dụng", WARNING, "wrench"));

        return panel;
    }

    private JPanel createStatCard(
            String title, JLabel number, String description, Color accent, String iconType) {

        JPanel card = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(PANEL);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);

                g2.setColor(accent);
                g2.fillRoundRect(0, 14, 3, getHeight() - 28, 3, 3);

                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(13, 18, 13, 16));

        JPanel textCol = new JPanel();
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
        textCol.setOpaque(false);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setForeground(MUTED);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        number.setForeground(WHITE);
        number.setFont(new Font("Segoe UI", Font.BOLD, 25));
        number.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDescription = new JLabel(description);
        lblDescription.setForeground(MUTED);
        lblDescription.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblDescription.setAlignmentX(Component.LEFT_ALIGNMENT);

        textCol.add(lblTitle);
        textCol.add(Box.createVerticalStrut(3));
        textCol.add(number);
        textCol.add(Box.createVerticalStrut(2));
        textCol.add(lblDescription);

        JPanel iconWrap = new JPanel(new GridBagLayout());
        iconWrap.setOpaque(false);
        iconWrap.add(createIconBadge(iconType, accent, 42, 18));

        card.add(textCol, BorderLayout.CENTER);
        card.add(iconWrap, BorderLayout.EAST);

        return card;
    }

    // =====================================================
    // THANH TÌM KIẾM & CHỌN PHÒNG
    // =====================================================

    private JPanel createToolbar() {

        JPanel panel = new JPanel(new BorderLayout(12, 0));
        panel.setBackground(BG);

        txtTimKiem = new SearchTextField("Tìm theo mã ghế hoặc tên ghế (VD: P01-A1, A1)...");
        txtTimKiem.setPreferredSize(new Dimension(240, 40));

        txtTimKiem.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                refreshDisplay();
            }
        });

        cboPhong = createRoomCombo();
        cboPhong.setPreferredSize(new Dimension(215, 40));

        lblTrangThaiPhong = new StatusBadgeLabel("Chưa chọn phòng", MUTED);

        JButton btnLamMoi = createModernButton("Làm mới", MUTED_BTN, "refresh");
        btnLamMoi.setPreferredSize(new Dimension(112, 40));

        btnLamMoi.addActionListener(e -> {
            txtTimKiem.setText("");

            if (cboPhong.getItemCount() > 0) {
                cboPhong.setSelectedIndex(0);
            }

            gheDangChon = null;
            resetSeatInfo();
            refreshDisplay();
        });

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(cboPhong);
        right.add(lblTrangThaiPhong);
        right.add(btnLamMoi);

        panel.add(txtTimKiem, BorderLayout.CENTER);
        panel.add(right, BorderLayout.EAST);

        return panel;
    }

    // =====================================================
    // COMBOBOX CHỌN PHÒNG
    // =====================================================

    private JComboBox<PhongItem> createRoomCombo() {

        JComboBox<PhongItem> combo = new JComboBox<>();

        combo.setPreferredSize(new Dimension(215, 40));
        combo.setBackground(INPUT_BG);
        combo.setForeground(WHITE);
        combo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        combo.setOpaque(false);
        combo.setFocusable(false);
        combo.setBorder(new EmptyBorder(2, 6, 2, 4));
        combo.setCursor(new Cursor(Cursor.HAND_CURSOR));

        combo.setUI(new BasicComboBoxUI() {

            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(INPUT_BG);
                g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 10, 10);
                g2.setColor(combo.isPopupVisible() ? PRIMARY : BORDER);
                g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 10, 10);
                g2.dispose();
                super.paint(g, c);
            }

            @Override
            protected JButton createArrowButton() {
                JButton button = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(MUTED);
                        g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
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
                button.setPreferredSize(new Dimension(28, 28));
                button.setBorder(BorderFactory.createEmptyBorder());
                button.setFocusPainted(false);
                button.setBorderPainted(false);
                button.setContentAreaFilled(false);
                button.setOpaque(false);
                button.setCursor(new Cursor(Cursor.HAND_CURSOR));
                return button;
            }

            @Override
            protected ComboPopup createPopup() {
                BasicComboPopup popup = (BasicComboPopup) super.createPopup();
                popup.setBorder(new LineBorder(BORDER, 1));
                popup.getList().setBackground(INPUT_BG);
                popup.getList().setForeground(WHITE);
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
                    JList<?> list, Object value,
                    int index, boolean isSelected,
                    boolean cellHasFocus) {

                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                label.setText(value == null ? "" : value.toString());
                label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                label.setForeground(WHITE);

                if (index == -1) {
                    label.setOpaque(false);
                    label.setBorder(new EmptyBorder(0, 6, 0, 4));
                } else {
                    label.setOpaque(true);
                    label.setBorder(new EmptyBorder(8, 12, 8, 12));
                    if (isSelected) {
                        label.setBackground(PRIMARY);
                        label.setForeground(Color.WHITE);
                    } else {
                        label.setBackground(INPUT_BG);
                    }
                }

                return label;
            }
        });

        combo.addActionListener(e -> refreshDisplay());

        return combo;
    }

    // =====================================================
    // WORKSPACE (CHUYỂN TAB SƠ ĐỒ GHẾ / DANH SÁCH GHẾ)
    // =====================================================

    private JPanel createWorkspacePanel() {

        JPanel container = createRoundedCard(PANEL, BORDER, 14);
        container.setLayout(new BorderLayout(0, 0));

        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setOpaque(false);
        topBar.setBorder(new EmptyBorder(14, 18, 12, 18));

        JPanel leftTitle = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftTitle.setOpaque(false);
        leftTitle.add(createIconBadge("grid", PRIMARY, 30, 14));

        JLabel lblSection = new JLabel("KHÔNG GIAN PHÒNG CHIẾU");
        lblSection.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSection.setForeground(WHITE);
        leftTitle.add(lblSection);

        CardLayout cardLayout = new CardLayout();
        JPanel viewCards = new JPanel(cardLayout);
        viewCards.setOpaque(false);

        viewCards.add(createSeatMap(), "MAP");
        viewCards.add(createTablePanel(), "TABLE");

        JPanel tabSwitcher = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        tabSwitcher.setOpaque(false);

        ButtonGroup tabGroup = new ButtonGroup();
        JToggleButton tabMap = createTabPill("Sơ đồ ghế", "grid", tabGroup, true);
        JToggleButton tabTable = createTabPill("Danh sách ghế", "list", tabGroup, false);

        tabMap.addActionListener(e -> cardLayout.show(viewCards, "MAP"));
        tabTable.addActionListener(e -> cardLayout.show(viewCards, "TABLE"));

        tabSwitcher.add(tabMap);
        tabSwitcher.add(tabTable);

        topBar.add(leftTitle, BorderLayout.WEST);
        topBar.add(tabSwitcher, BorderLayout.EAST);

        JPanel headerWrap = new JPanel(new BorderLayout());
        headerWrap.setOpaque(false);
        headerWrap.add(topBar, BorderLayout.CENTER);

        JPanel line = new JPanel();
        line.setBackground(BORDER);
        line.setPreferredSize(new Dimension(0, 1));
        headerWrap.add(line, BorderLayout.SOUTH);

        container.add(headerWrap, BorderLayout.NORTH);
        container.add(viewCards, BorderLayout.CENTER);

        return container;
    }

    private JToggleButton createTabPill(String text, String iconType, ButtonGroup group, boolean selected) {
        JToggleButton btn = new JToggleButton(text, selected) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (isSelected()) {
                    g2.setColor(RED);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                } else {
                    g2.setColor(INPUT_BG);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g2.setColor(BORDER);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(selected ? Color.WHITE : MUTED);
        btn.setIcon(new VectorIcon(iconType, selected ? Color.WHITE : MUTED, 13));
        btn.setIconTextGap(7);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(7, 14, 7, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addChangeListener(e -> {
            boolean sel = btn.isSelected();
            btn.setForeground(sel ? Color.WHITE : MUTED);
            btn.setIcon(new VectorIcon(iconType, sel ? Color.WHITE : MUTED, 13));
        });

        group.add(btn);
        return btn;
    }

    // =====================================================
    // SƠ ĐỒ GHẾ (DÀN RỘNG CÂN ĐỐI THEO MÀN HÌNH CHIẾU)
    // =====================================================

    private JPanel createSeatMap() {

        JPanel wrapper = new JPanel(new BorderLayout(0, 6));
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(12, 20, 12, 20));

        CinemaScreenPanel screenPanel = new CinemaScreenPanel();
        wrapper.add(screenPanel, BorderLayout.NORTH);

        seatMapPanel = new JPanel();
        seatMapPanel.setLayout(new BoxLayout(seatMapPanel, BoxLayout.Y_AXIS));
        seatMapPanel.setBackground(PANEL);
        seatMapPanel.setOpaque(true);
        seatMapPanel.setBorder(new EmptyBorder(10, 24, 10, 24));

        // Bọc trong panel bám chiều ngang viewport để các hàng ghế tự dàn đều
        JPanel scrollContent = new JPanel(new BorderLayout());
        scrollContent.setBackground(PANEL);
        scrollContent.add(seatMapPanel, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(scrollContent);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(PANEL);
        scroll.setBackground(PANEL);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        styleDarkScrollBar(scroll.getVerticalScrollBar());

        wrapper.add(scroll, BorderLayout.CENTER);
        wrapper.add(createLegend(), BorderLayout.SOUTH);

        return wrapper;
    }

    // =====================================================
    // CHÚ THÍCH
    // =====================================================

    private JPanel createLegend() {

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER, 28, 8)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(20, 24, 38));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
            }
        };
        bar.setOpaque(false);

        bar.add(createLegendItem(NORMAL, "Ghế hoạt động"));
        bar.add(createLegendItem(RED, "Ghế đang chọn"));
        bar.add(createLegendItem(MAINTENANCE, "Ghế bảo trì"));

        return bar;
    }

    private JPanel createLegendItem(Color color, String text) {

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panel.setOpaque(false);

        JComponent swatch = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 5, 5);
                g2.setColor(brighten(color, 0.25f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 5, 5);
                g2.dispose();
            }
        };
        swatch.setPreferredSize(new Dimension(15, 15));

        JLabel label = new JLabel(text);
        label.setForeground(WHITE);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        panel.add(swatch);
        panel.add(label);

        return panel;
    }

    // =====================================================
    // XỬ LÝ TÊN HÀNG GHẾ
    // =====================================================

    private String getSeatRow(String seatName) {

        if (seatName == null) {
            return "";
        }

        seatName = seatName.trim().toUpperCase();

        int i = 0;

        while (i < seatName.length()
                && !Character.isDigit(seatName.charAt(i))) {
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

        String hang1 = a.substring(0, i1 + 1);
        String hang2 = b.substring(0, i2 + 1);

        int compareHang = hang1.compareTo(hang2);

        if (compareHang != 0) {
            return compareHang;
        }

        try {
            int so1 = Integer.parseInt(a.substring(i1 + 1));
            int so2 = Integer.parseInt(b.substring(i2 + 1));

            return Integer.compare(so1, so2);

        } catch (NumberFormatException e) {
            return a.compareTo(b);
        }
    }

    // =====================================================
    // HIỂN THỊ SƠ ĐỒ GHẾ (DÀN ĐỀU FULL CHIỀU NGANG)
    // =====================================================

    private void renderSeatMap(List<Ghe> list) {

        seatMapPanel.removeAll();
        seatMapPanel.setLayout(new BoxLayout(seatMapPanel, BoxLayout.Y_AXIS));

        if (list.isEmpty()) {

            JLabel empty = new JLabel(
                    "Không có ghế nào trong phòng chiếu này",
                    SwingConstants.CENTER);
            empty.setForeground(MUTED);
            empty.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);

            seatMapPanel.add(Box.createVerticalStrut(36));
            seatMapPanel.add(empty);
            seatMapPanel.add(Box.createVerticalStrut(36));

        } else {

            List<Ghe> sorted = new ArrayList<>(list);
            sorted.sort((a, b) -> compareSeatName(a.getTenGhe(), b.getTenGhe()));

            Map<String, List<Ghe>> cacHangGhe = new LinkedHashMap<>();

            for (Ghe ghe : sorted) {
                String tenHang = getSeatRow(ghe.getTenGhe());
                cacHangGhe.putIfAbsent(tenHang, new ArrayList<>());
                cacHangGhe.get(tenHang).add(ghe);
            }

            for (Map.Entry<String, List<Ghe>> entry : cacHangGhe.entrySet()) {

                String tenHang = entry.getKey().isEmpty() ? "-" : entry.getKey();
                List<Ghe> gheTrongHang = entry.getValue();

                JPanel rowWrap = new JPanel(new BorderLayout(16, 0));
                rowWrap.setOpaque(false);
                rowWrap.setAlignmentX(Component.LEFT_ALIGNMENT);
                rowWrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));

                JPanel leftTagWrap = new JPanel(new GridBagLayout());
                leftTagWrap.setOpaque(false);
                leftTagWrap.add(createRowTag(tenHang));

                JPanel rightTagWrap = new JPanel(new GridBagLayout());
                rightTagWrap.setOpaque(false);
                rightTagWrap.add(createRowTag(tenHang));

                // GridLayout dàn đều các ghế lấp đầy chiều ngang, tự co giãn theo cửa sổ
                JPanel seatsStrip = new JPanel(new GridLayout(1, gheTrongHang.size(), 16, 0));
                seatsStrip.setOpaque(false);

                for (Ghe ghe : gheTrongHang) {
                    seatsStrip.add(createSeatButton(ghe));
                }

                rowWrap.add(leftTagWrap, BorderLayout.WEST);
                rowWrap.add(seatsStrip, BorderLayout.CENTER);
                rowWrap.add(rightTagWrap, BorderLayout.EAST);

                seatMapPanel.add(rowWrap);
                seatMapPanel.add(Box.createVerticalStrut(10));
            }
        }

        seatMapPanel.revalidate();
        seatMapPanel.repaint();
    }

    private JLabel createRowTag(String rowLetter) {
        JLabel tag = new JLabel(rowLetter, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(20, 24, 38));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 9, 9);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 9, 9);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        tag.setFont(new Font("Segoe UI", Font.BOLD, 12));
        tag.setForeground(MUTED);
        tag.setPreferredSize(new Dimension(32, 32));
        return tag;
    }

    // =====================================================
    // TẠO NÚT GHẾ
    // =====================================================

    private JButton createSeatButton(Ghe ghe) {

        String rawCode = ghe.getMaGheCode();
        final String maCode = (rawCode == null || rawCode.trim().isEmpty())
                ? ghe.getTenGhe()
                : rawCode.trim();
        final String tenGhe = ghe.getTenGhe() == null ? "" : ghe.getTenGhe().trim();
        final boolean isSelected = gheDangChon != null
                && gheDangChon.getMaGhe() == ghe.getMaGhe();

        JButton button = new JButton() {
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
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Giới hạn độ rộng tối đa của hình vẽ ghế để luôn cân đối kể cả khi ít ghế
                int drawW = Math.min(w - 4, 128);
                int drawX = (w - drawW) / 2;

                Color baseColor = isSelected ? RED : getSeatColor(ghe);
                if (hovered && !isSelected) {
                    baseColor = baseColor.equals(NORMAL) ? NORMAL_HOVER : brighten(baseColor, 0.14f);
                }

                // Tựa lưng ghế phía trên
                g2.setColor(baseColor);
                g2.fillRoundRect(drawX, 2, drawW, h - 9, 12, 12);

                // Đệm ghế phía dưới
                g2.setColor(baseColor.darker());
                g2.fillRoundRect(drawX + 8, h - 10, drawW - 16, 8, 6, 6);

                // Tay vịn hai bên tạo cảm giác ghế rạp sang trọng
                g2.setColor(brighten(baseColor, 0.12f));
                g2.fillRoundRect(drawX - 2, 12, 5, h - 22, 4, 4);
                g2.fillRoundRect(drawX + drawW - 3, 12, 5, h - 22, 4, 4);

                // Viền nổi
                if (isSelected) {
                    g2.setColor(new Color(255, 195, 205));
                    g2.setStroke(new BasicStroke(1.8f));
                    g2.drawRoundRect(drawX, 2, drawW - 1, h - 10, 12, 12);
                } else {
                    g2.setColor(brighten(baseColor, 0.25f));
                    g2.drawRoundRect(drawX, 2, drawW - 1, h - 10, 12, 12);
                }

                // Mã ghế & Tên ghế
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                FontMetrics fmTop = g2.getFontMetrics();
                int topX = drawX + (drawW - fmTop.stringWidth(maCode)) / 2;
                g2.drawString(maCode, topX, 21);

                g2.setColor(new Color(235, 240, 250, 215));
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                FontMetrics fmSub = g2.getFontMetrics();
                int subX = drawX + (drawW - fmSub.stringWidth(tenGhe)) / 2;
                g2.drawString(tenGhe, subX, 37);

                g2.dispose();
            }
        };

        button.setUI(new BasicButtonUI());
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(88, 54));

        String tenPhong = danhSachPhong.getOrDefault(
                ghe.getMaPhong(), "Không rõ");

        button.setToolTipText(
                "Mã ghế: " + maCode
                + " | Tên ghế: " + tenGhe
                + " | Phòng: " + tenPhong
                + " | Trạng thái: " + ghe.getTrangThai());

        button.addActionListener(e -> {

            if (gheDangChon != null
                    && gheDangChon.getMaGhe() == ghe.getMaGhe()) {

                gheDangChon = null;
                resetSeatInfo();

            } else {

                gheDangChon = ghe;
                showSeatInfo(ghe);
            }

            refreshDisplay();
        });

        return button;
    }

    private Color getSeatColor(Ghe ghe) {

        if (ghe.getTrangThai() != null
                && ghe.getTrangThai().equalsIgnoreCase("Bảo trì")) {

            return MAINTENANCE;
        }

        return NORMAL;
    }

    // =====================================================
    // BẢNG DANH SÁCH GHẾ
    // =====================================================

    private JPanel createTablePanel() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(14, 16, 14, 16));

        String[] columns = {
                "Mã ghế", "Phòng chiếu", "Tên ghế", "Trạng thái"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(40);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setForeground(WHITE);
        table.setBackground(CARD);
        table.setSelectionBackground(new Color(62, 34, 48));
        table.setSelectionForeground(WHITE);
        table.setGridColor(new Color(40, 47, 66));
        table.setOpaque(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));

        table.getTableHeader().setBackground(SIDEBAR);
        table.getTableHeader().setForeground(MUTED);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.getTableHeader().setOpaque(true);
        table.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
        headerRenderer.setBackground(SIDEBAR);
        headerRenderer.setForeground(MUTED);
        headerRenderer.setFont(new Font("Segoe UI", Font.BOLD, 12));
        headerRenderer.setHorizontalAlignment(SwingConstants.LEFT);
        headerRenderer.setBorder(new EmptyBorder(0, 14, 0, 14));
        headerRenderer.setOpaque(true);
        table.getTableHeader().setDefaultRenderer(headerRenderer);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {

                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        tbl, value, isSelected, hasFocus, row, column);

                lbl.setBorder(new EmptyBorder(0, 14, 0, 14));
                lbl.setOpaque(true);

                if (isSelected) {
                    lbl.setBackground(new Color(62, 34, 48));
                } else {
                    lbl.setBackground(row % 2 == 0 ? CARD : new Color(26, 32, 49));
                }

                if (column == 0) {
                    lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
                    lbl.setForeground(PRIMARY);
                } else if (column == 3) {
                    String st = value == null ? "" : value.toString();
                    lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    lbl.setForeground("Bảo trì".equalsIgnoreCase(st) ? WARNING : SUCCESS);
                } else {
                    lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                    lbl.setForeground(WHITE);
                }

                return lbl;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBackground(CARD);
        scroll.getViewport().setBackground(CARD);
        scroll.setBorder(new LineBorder(BORDER, 1, true));
        styleDarkScrollBar(scroll.getVerticalScrollBar());
        styleDarkScrollBar(scroll.getHorizontalScrollBar());

        table.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting() && !isSyncingTable) {

                int row = table.getSelectedRow();

                if (row >= 0) {

                    String maGheCode = tableModel.getValueAt(row, 0).toString();

                    for (Ghe ghe : danhSachGhe) {

                        if (maGheCode.equals(ghe.getMaGheCode())) {

                            gheDangChon = ghe;
                            showSeatInfo(ghe);
                            refreshDisplay();
                            break;
                        }
                    }
                }
            }
        });

        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    // =====================================================
    // THÔNG TIN CHI TIẾT GHẾ (CỘT PHẢI)
    // =====================================================

    private JPanel createSeatInfo() {

        JPanel outer = createRoundedCard(PANEL, BORDER, 14);
        outer.setPreferredSize(new Dimension(268, 0));
        outer.setLayout(new BorderLayout());

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(18, 18, 18, 18));

        JPanel head = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        head.setOpaque(false);
        head.setAlignmentX(Component.LEFT_ALIGNMENT);
        head.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        head.add(createIconBadge("seat", RED, 34, 16));

        JPanel headText = new JPanel(new GridLayout(2, 1, 0, 1));
        headText.setOpaque(false);

        JLabel title = new JLabel("Chi tiết ghế");
        title.setForeground(WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JLabel sub = new JLabel("Nhấp vào ghế để xem & sửa");
        sub.setForeground(MUTED);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        headText.add(title);
        headText.add(sub);
        head.add(headText);

        panel.add(head);
        panel.add(Box.createVerticalStrut(14));

        seatPreviewPanel = new SeatPreviewPanel();
        seatPreviewPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        seatPreviewPanel.setPreferredSize(new Dimension(230, 96));
        seatPreviewPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        panel.add(seatPreviewPanel);
        panel.add(Box.createVerticalStrut(14));

        lblMaGheCode = createInfoLabel("-");
        lblTenGhe = createInfoLabel("Chưa chọn ghế");
        lblPhong = createInfoLabel("-");
        lblTrangThai = createInfoLabel("-");

        addInfoCard(panel, "Mã ghế", lblMaGheCode);
        addInfoCard(panel, "Tên ghế", lblTenGhe);
        addInfoCard(panel, "Phòng chiếu", lblPhong);
        addInfoCard(panel, "Trạng thái ghế", lblTrangThai);

        panel.add(Box.createVerticalGlue());
        panel.add(Box.createVerticalStrut(12));

        btnSua = createModernButton("Chỉnh sửa ghế", PRIMARY, "edit");
        btnSua.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSua.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        btnSua.addActionListener(e -> {
            if (gheDangChon != null) {
                openDialog(gheDangChon);
            } else {
                showMessage("Vui lòng chọn một ghế.");
            }
        });

        btnXoa = createModernButton("Xóa ghế", RED, "trash");
        btnXoa.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnXoa.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        btnXoa.addActionListener(e -> deleteSelected());

        panel.add(btnSua);
        panel.add(Box.createVerticalStrut(9));
        panel.add(btnXoa);

        outer.add(panel, BorderLayout.CENTER);
        return outer;
    }

    private JLabel createInfoLabel(String value) {

        JLabel label = new JLabel(value);
        label.setForeground(WHITE);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));

        return label;
    }

    private void addInfoCard(JPanel panel, String title, JLabel value) {

        JPanel box = new JPanel(new BorderLayout(0, 3)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(INPUT_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
            }
        };
        box.setOpaque(false);
        box.setBorder(new EmptyBorder(8, 12, 8, 12));
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));

        JLabel lbl = new JLabel(title);
        lbl.setForeground(MUTED);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        box.add(lbl, BorderLayout.NORTH);
        box.add(value, BorderLayout.CENTER);

        panel.add(box);
        panel.add(Box.createVerticalStrut(8));
    }

    private void showSeatInfo(Ghe ghe) {

        lblMaGheCode.setText(
                ghe.getMaGheCode() == null ? "-" : ghe.getMaGheCode());
        lblMaGheCode.setForeground(PRIMARY);

        lblTenGhe.setText(ghe.getTenGhe());

        lblPhong.setText(
                danhSachPhong.getOrDefault(ghe.getMaPhong(), "Không rõ"));

        String st = ghe.getTrangThai() == null ? "-" : ghe.getTrangThai();
        lblTrangThai.setText(st);
        if ("Bảo trì".equalsIgnoreCase(st)) {
            lblTrangThai.setForeground(WARNING);
        } else {
            lblTrangThai.setForeground(SUCCESS);
        }

        if (seatPreviewPanel != null) {
            seatPreviewPanel.setSeat(ghe);
        }
    }

    private void resetSeatInfo() {

        lblMaGheCode.setText("-");
        lblMaGheCode.setForeground(WHITE);
        lblTenGhe.setText("Chưa chọn ghế");
        lblPhong.setText("-");
        lblTrangThai.setText("-");
        lblTrangThai.setForeground(WHITE);

        if (seatPreviewPanel != null) {
            seatPreviewPanel.setSeat(null);
        }
    }

    // =====================================================
    // KIỂM TRA TRẠNG THÁI PHÒNG ĐANG CHỌN
    // =====================================================

    private String getTrangThaiPhongDangChon() {

        PhongItem selected = cboPhong == null
                ? null
                : (PhongItem) cboPhong.getSelectedItem();

        if (selected == null) {
            return null;
        }

        return trangThaiPhong.get(selected.maPhong);
    }

    private boolean phongDangHoatDong() {

        return "Hoạt động".equalsIgnoreCase(
                getTrangThaiPhongDangChon() == null
                        ? ""
                        : getTrangThaiPhongDangChon().trim());
    }

    private void capNhatQuyenThaoTac() {

        boolean duocThaoTac = phongDangHoatDong();

        if (btnThem != null) {
            btnThem.setEnabled(duocThaoTac);
            btnThem.setToolTipText(
                    duocThaoTac
                            ? "Thêm ghế vào phòng"
                            : "Phòng không hoạt động nên không thể thêm ghế");
        }

        if (btnSua != null) {
            btnSua.setEnabled(duocThaoTac && gheDangChon != null);
        }

        if (btnXoa != null) {
            btnXoa.setEnabled(duocThaoTac && gheDangChon != null);
        }

        if (lblTrangThaiPhong != null) {

            String trangThai = getTrangThaiPhongDangChon();

            if (trangThai == null) {
                lblTrangThaiPhong.updateStatus("Chưa chọn phòng", MUTED);

            } else if ("Hoạt động".equalsIgnoreCase(trangThai)) {
                lblTrangThaiPhong.updateStatus(trangThai, SUCCESS);

            } else if ("Bảo trì".equalsIgnoreCase(trangThai)) {
                lblTrangThaiPhong.updateStatus(trangThai, WARNING);

            } else {
                lblTrangThaiPhong.updateStatus(trangThai, RED);
            }
        }
    }

    // =====================================================
    // DIALOG THÊM / SỬA GHẾ
    // =====================================================

    private void openDialog(Ghe gheCu) {

        boolean isEdit = gheCu != null;

        if (isEdit) {

            String trangThaiCu = trangThaiPhong.get(gheCu.getMaPhong());

            if (!"Hoạt động".equalsIgnoreCase(
                    trangThaiCu == null ? "" : trangThaiCu.trim())) {

                showMessage(
                        "Phòng chiếu hiện không hoạt động. "
                        + "Không thể chỉnh sửa ghế.");

                return;
            }
        }

        if (danhSachPhong == null || danhSachPhong.isEmpty()) {
            showMessage(
                    "Chưa có phòng chiếu. "
                    + "Vui lòng thêm phòng chiếu trước.");
            return;
        }

        JDialog dialog = new JDialog(
                (Frame) SwingUtilities.getWindowAncestor(this),
                isEdit ? "Cập nhật ghế" : "Thêm ghế mới",
                true);

        dialog.setSize(430, 395);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel main = new JPanel(new BorderLayout(0, 16));
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(20, 22, 20, 22));

        JPanel dialogHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        dialogHeader.setOpaque(false);
        dialogHeader.add(createIconBadge("seat", RED, 38, 18));

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBox.setOpaque(false);

        JLabel title = new JLabel(
                isEdit ? "CẬP NHẬT THÔNG TIN GHẾ" : "THÊM GHẾ MỚI");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(WHITE);

        JLabel sub = new JLabel(
                isEdit ? "Chỉnh sửa vị trí hoặc trạng thái ghế" : "Tạo ghế mới cho phòng chiếu đang hoạt động");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(MUTED);

        titleBox.add(title);
        titleBox.add(sub);
        dialogHeader.add(titleBox);

        main.add(dialogHeader, BorderLayout.NORTH);

        JPanel formCard = createRoundedCard(PANEL, BORDER, 14);
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        JComboBox<PhongItem> cboPhongDialog = createRoomCombo();
        cboPhongDialog.removeAllItems();
        cboPhongDialog.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        cboPhongDialog.setAlignmentX(Component.LEFT_ALIGNMENT);

        for (Map.Entry<Integer, String> entry : danhSachPhong.entrySet()) {
            String trangThai = trangThaiPhong.get(entry.getKey());
            if ("Hoạt động".equalsIgnoreCase(
                    trangThai == null ? "" : trangThai.trim())) {
                cboPhongDialog.addItem(
                        new PhongItem(entry.getKey(), entry.getValue(), trangThai));
            }
        }

        PhongItem currentToolbarRoom = cboPhong == null
                ? null
                : (PhongItem) cboPhong.getSelectedItem();
        cboPhongDialog.setSelectedIndex(-1);
        if (!isEdit && currentToolbarRoom != null) {
            for (int i = 0; i < cboPhongDialog.getItemCount(); i++) {
                if (cboPhongDialog.getItemAt(i).maPhong == currentToolbarRoom.maPhong) {
                    cboPhongDialog.setSelectedIndex(i);
                    break;
                }
            }
        }

        JComboBox<String> cboTrangThai =
                createDialogCombo(new String[]{"Hoạt động", "Bảo trì"});
        cboTrangThai.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        cboTrangThai.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (!isEdit) {
            cboTrangThai.setSelectedIndex(0);
        }

        JTextField txtTenGhe = createRoundedTextField();
        txtTenGhe.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtTenGhe.setAlignmentX(Component.LEFT_ALIGNMENT);

        addStackedFormRow(formCard, "Phòng chiếu *", cboPhongDialog);
        addStackedFormRow(formCard, "Tên ghế (VD: A1, B5) *", txtTenGhe);
        addStackedFormRow(formCard, "Trạng thái *", cboTrangThai);

        if (isEdit) {
            for (int i = 0; i < cboPhongDialog.getItemCount(); i++) {
                if (cboPhongDialog.getItemAt(i).maPhong == gheCu.getMaPhong()) {
                    cboPhongDialog.setSelectedIndex(i);
                    break;
                }
            }
            txtTenGhe.setText(gheCu.getTenGhe());
            cboTrangThai.setSelectedItem(gheCu.getTrangThai());
        }

        if (cboPhongDialog.getItemCount() == 0) {
            showMessage(
                    "Hiện không có phòng nào đang hoạt động "
                    + "để thêm hoặc chỉnh sửa ghế.");
            return;
        }

        main.add(formCard, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);

        JButton btnHuy = createModernButton("Hủy bỏ", MUTED_BTN, null);
        btnHuy.setPreferredSize(new Dimension(96, 38));

        JButton btnLuu = createModernButton(
                isEdit ? "Cập nhật" : "Lưu ghế", RED, isEdit ? "edit" : "add");
        btnLuu.setPreferredSize(new Dimension(118, 38));

        btnHuy.addActionListener(e -> dialog.dispose());

        btnLuu.addActionListener(event -> {

            try {

                PhongItem phong =
                        (PhongItem) cboPhongDialog.getSelectedItem();

                if (phong == null) {
                    showMessage("Vui lòng chọn phòng chiếu.");
                    return;
                }

                String tenGhe = txtTenGhe.getText().trim();

                if (tenGhe.isEmpty()) {
                    showMessage("Vui lòng nhập tên ghế.");
                    return;
                }

                if (tenGhe.length() > 20) {
                    showMessage("Tên ghế không được quá 20 ký tự.");
                    return;
                }

                if (cboTrangThai.getSelectedItem() == null) {
                    showMessage("Vui lòng chọn trạng thái.");
                    return;
                }

                Ghe ghe = new Ghe();

                if (isEdit) {
                    ghe.setMaGhe(gheCu.getMaGhe());
                }

                ghe.setMaPhong(phong.maPhong);
                ghe.setTenGhe(tenGhe);
                ghe.setLoaiGhe("Thường");
                ghe.setGiaPhuThu(0);
                ghe.setTrangThai(cboTrangThai.getSelectedItem().toString());

                boolean result;

                if (isEdit) {
                    result = gheService.update(ghe);
                } else {
                    result = gheService.insert(ghe);
                }

                if (result) {

                    gheDangChon = null;
                    dialog.dispose();
                    loadData();

                    showMessage(
                            isEdit
                                    ? "Cập nhật ghế thành công!"
                                    : "Thêm ghế thành công!");

                } else {

                    showMessage("Không thể lưu thông tin ghế.");
                }

            } catch (SQLException ex) {

                showError(ex);

            } catch (IllegalArgumentException ex) {

                showMessage(ex.getMessage());
            }
        });

        buttons.add(btnHuy);
        buttons.add(btnLuu);

        main.add(buttons, BorderLayout.SOUTH);

        dialog.setContentPane(main);
        dialog.setVisible(true);
    }

    // =====================================================
    // CÁC THÀNH PHẦN FORM DIALOG
    // =====================================================

    private void addStackedFormRow(
            JPanel panel, String title, JComponent component) {

        JLabel label = new JLabel(title);
        label.setForeground(WHITE);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(label);
        panel.add(Box.createVerticalStrut(6));
        panel.add(component);
        panel.add(Box.createVerticalStrut(12));
    }

    private JTextField createRoundedTextField() {

        JTextField field = new JTextField() {
            private boolean focused = false;

            {
                addFocusListener(new FocusAdapter() {
                    @Override
                    public void focusGained(FocusEvent e) {
                        focused = true;
                        repaint();
                    }

                    @Override
                    public void focusLost(FocusEvent e) {
                        focused = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(INPUT_BG);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(focused ? PRIMARY : BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };

        field.setOpaque(false);
        field.setForeground(WHITE);
        field.setCaretColor(WHITE);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(new EmptyBorder(8, 12, 8, 12));

        return field;
    }

    private JComboBox<String> createDialogCombo(String[] values) {

        JComboBox<String> combo = new JComboBox<>(values);

        combo.setBackground(INPUT_BG);
        combo.setForeground(WHITE);
        combo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        combo.setOpaque(false);
        combo.setFocusable(false);
        combo.setBorder(new EmptyBorder(2, 6, 2, 4));
        combo.setSelectedIndex(-1);
        combo.setCursor(new Cursor(Cursor.HAND_CURSOR));

        combo.setUI(new BasicComboBoxUI() {

            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(INPUT_BG);
                g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 10, 10);
                g2.setColor(combo.isPopupVisible() ? PRIMARY : BORDER);
                g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 10, 10);
                g2.dispose();
                super.paint(g, c);
            }

            @Override
            protected JButton createArrowButton() {
                JButton button = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(MUTED);
                        g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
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
                button.setPreferredSize(new Dimension(28, 28));
                button.setBorder(BorderFactory.createEmptyBorder());
                button.setFocusPainted(false);
                button.setBorderPainted(false);
                button.setContentAreaFilled(false);
                button.setOpaque(false);
                button.setCursor(new Cursor(Cursor.HAND_CURSOR));
                return button;
            }

            @Override
            protected ComboPopup createPopup() {
                BasicComboPopup popup = (BasicComboPopup) super.createPopup();
                popup.setBorder(new LineBorder(BORDER, 1));
                popup.getList().setBackground(INPUT_BG);
                popup.getList().setForeground(WHITE);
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
                    JList<?> list, Object value,
                    int index, boolean isSelected,
                    boolean cellHasFocus) {

                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                label.setText(value == null ? "" : value.toString());
                label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                label.setForeground(WHITE);

                if (index == -1) {
                    label.setOpaque(false);
                    label.setBorder(new EmptyBorder(0, 6, 0, 4));
                } else {
                    label.setOpaque(true);
                    label.setBorder(new EmptyBorder(8, 12, 8, 12));
                    if (isSelected) {
                        label.setBackground(PRIMARY);
                        label.setForeground(Color.WHITE);
                    } else {
                        label.setBackground(INPUT_BG);
                    }
                }

                return label;
            }
        });

        return combo;
    }

    // =====================================================
    // XÓA GHẾ
    // =====================================================

    private void deleteSelected() {

        if (gheDangChon == null) {
            showMessage("Vui lòng chọn ghế cần xóa.");
            return;
        }

        String trangThai =
                trangThaiPhong.get(gheDangChon.getMaPhong());

        if (!"Hoạt động".equalsIgnoreCase(
                trangThai == null ? "" : trangThai.trim())) {

            showMessage(
                    "Phòng chiếu hiện không hoạt động. "
                    + "Không thể xóa ghế.");

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn xóa ghế "
                        + gheDangChon.getTenGhe() + "?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            boolean result =
                    gheService.delete(gheDangChon.getMaGhe());

            if (result) {

                gheDangChon = null;
                loadData();

                showMessage("Xóa ghế thành công!");

            } else {

                showMessage("Không thể xóa ghế.");
            }

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // =====================================================
    // LOAD DỮ LIỆU
    // =====================================================

    private void loadData() {

        try {

            PhongItem previousRoom = cboPhong == null
                    ? null
                    : (PhongItem) cboPhong.getSelectedItem();
            int prevRoomId = previousRoom == null ? -1 : previousRoom.maPhong;

            danhSachGhe = gheService.getAll();
            danhSachPhong = gheService.getDanhSachPhong();

            trangThaiPhong.clear();

            for (Integer maPhong : danhSachPhong.keySet()) {

                String trangThai =
                        gheService.getTrangThaiPhong(maPhong);

                trangThaiPhong.put(maPhong, trangThai);
            }

            updateRoomCombo(prevRoomId);
            refreshDisplay();

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void updateRoomCombo(int preferredRoomId) {

        cboPhong.removeAllItems();

        int selectedIdx = 0;
        int idx = 0;

        for (Map.Entry<Integer, String> entry : danhSachPhong.entrySet()) {

            String trangThai = trangThaiPhong.get(entry.getKey());

            cboPhong.addItem(
                    new PhongItem(entry.getKey(), entry.getValue(), trangThai));

            if (entry.getKey() == preferredRoomId) {
                selectedIdx = idx;
            }
            idx++;
        }

        if (cboPhong.getItemCount() > 0) {
            cboPhong.setSelectedIndex(selectedIdx);
        }
    }

    // =====================================================
    // LỌC VÀ LÀM MỚI GIAO DIỆN
    // =====================================================

    private void refreshDisplay() {

        if (danhSachGhe == null
                || seatMapPanel == null
                || tableModel == null) {
            return;
        }

        List<Ghe> filtered = new ArrayList<>();

        String keyword = txtTimKiem == null
                ? ""
                : txtTimKiem.getText().trim().toLowerCase();

        PhongItem selected = cboPhong == null
                ? null
                : (PhongItem) cboPhong.getSelectedItem();

        int maPhong = selected == null
                ? -1 : selected.maPhong;

        for (Ghe ghe : danhSachGhe) {

            boolean matchRoom =
                    selected != null
                    && ghe.getMaPhong() == maPhong;

            String maCode = ghe.getMaGheCode() == null
                    ? "" : ghe.getMaGheCode().toLowerCase();

            String tenGhe = ghe.getTenGhe() == null
                    ? "" : ghe.getTenGhe().toLowerCase();

            boolean matchName =
                    maCode.contains(keyword)
                    || tenGhe.contains(keyword);

            if (matchRoom && matchName) {
                filtered.add(ghe);
            }
        }

        updateStatistics(filtered);
        renderSeatMap(filtered);
        updateTable(filtered);

        if (gheDangChon != null) {

            boolean found = false;

            for (Ghe ghe : filtered) {

                if (ghe.getMaGhe() == gheDangChon.getMaGhe()) {

                    gheDangChon = ghe;
                    showSeatInfo(ghe);
                    found = true;
                    break;
                }
            }

            if (!found) {
                gheDangChon = null;
                resetSeatInfo();
            }
        } else {
            resetSeatInfo();
        }

        capNhatQuyenThaoTac();
    }

    // =====================================================
    // CẬP NHẬT THỐNG KÊ
    // =====================================================

    private void updateStatistics(List<Ghe> list) {

        int hoatDong = 0;
        int baoTri = 0;

        for (Ghe ghe : list) {

            if ("Bảo trì".equalsIgnoreCase(ghe.getTrangThai())) {
                baoTri++;
            } else {
                hoatDong++;
            }
        }

        lblTongGhe.setText(String.valueOf(list.size()));
        lblGheHoatDong.setText(String.valueOf(hoatDong));
        lblBaoTri.setText(String.valueOf(baoTri));
    }

    // =====================================================
    // CẬP NHẬT BẢNG
    // =====================================================

    private void updateTable(List<Ghe> list) {

        isSyncingTable = true;
        try {
            tableModel.setRowCount(0);

            List<Ghe> sorted = new ArrayList<>(list);
            sorted.sort((a, b) -> compareSeatName(a.getTenGhe(), b.getTenGhe()));

            int selectedRow = -1;

            for (int i = 0; i < sorted.size(); i++) {
                Ghe ghe = sorted.get(i);
                String tenPhong = danhSachPhong.getOrDefault(
                        ghe.getMaPhong(), "Không rõ");

                tableModel.addRow(new Object[]{
                        ghe.getMaGheCode(),
                        tenPhong,
                        ghe.getTenGhe(),
                        ghe.getTrangThai()
                });

                if (gheDangChon != null && ghe.getMaGhe() == gheDangChon.getMaGhe()) {
                    selectedRow = i;
                }
            }

            if (selectedRow >= 0 && selectedRow < table.getRowCount()) {
                table.setRowSelectionInterval(selectedRow, selectedRow);
            }
        } finally {
            isSyncingTable = false;
        }
    }

    // =====================================================
    // CUSTOM UI COMPONENTS (SCREEN, PREVIEW, BUTTONS, ICONS)
    // =====================================================

    private class CinemaScreenPanel extends JPanel {
        public CinemaScreenPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(400, 52));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int padX = Math.max(40, w / 8);
            int left = padX;
            int right = w - padX;
            int midX = w / 2;

            GradientPaint glow = new GradientPaint(
                    midX, 8, new Color(49, 145, 220, 48),
                    midX, 46, new Color(49, 145, 220, 0)
            );
            g2.setPaint(glow);
            g2.fillRect(left + 12, 10, right - left - 24, 36);

            QuadCurve2D curve = new QuadCurve2D.Float(left, 20, midX, 4, right, 20);
            g2.setColor(new Color(140, 195, 250));
            g2.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(curve);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g2.setColor(MUTED);
            String label = "MÀN HÌNH CHIẾU";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(label, (w - fm.stringWidth(label)) / 2, 39);

            g2.dispose();
        }
    }

    private class SeatPreviewPanel extends JPanel {
        private Ghe seat;

        public SeatPreviewPanel() {
            setOpaque(false);
        }

        public void setSeat(Ghe seat) {
            this.seat = seat;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(new Color(20, 24, 38));
            g2.fillRoundRect(0, 0, w, h, 12, 12);
            g2.setColor(BORDER);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);

            int seatW = 84;
            int seatH = 58;
            int sx = (w - seatW) / 2;
            int sy = (h - seatH) / 2;

            if (seat == null) {
                g2.setColor(BORDER_LIGHT);
                Stroke dashed = new BasicStroke(
                        1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                        0, new float[]{4, 4}, 0);
                g2.setStroke(dashed);
                g2.drawRoundRect(sx, sy, seatW, seatH - 6, 12, 12);

                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                g2.setColor(MUTED);
                String txt = "Chưa chọn";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(txt, (w - fm.stringWidth(txt)) / 2, sy + 32);
            } else {
                Color base = "Bảo trì".equalsIgnoreCase(seat.getTrangThai())
                        ? MAINTENANCE
                        : RED;

                g2.setColor(base);
                g2.fillRoundRect(sx, sy, seatW, seatH - 6, 12, 12);

                g2.setColor(base.darker());
                g2.fillRoundRect(sx + 6, sy + seatH - 9, seatW - 12, 8, 6, 6);

                g2.setColor(brighten(base, 0.3f));
                g2.drawRoundRect(sx, sy, seatW - 1, seatH - 7, 12, 12);

                String code = seat.getMaGheCode() == null || seat.getMaGheCode().isEmpty()
                        ? seat.getTenGhe()
                        : seat.getMaGheCode();
                String name = seat.getTenGhe() == null ? "" : seat.getTenGhe();

                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                FontMetrics fm1 = g2.getFontMetrics();
                g2.drawString(code, sx + (seatW - fm1.stringWidth(code)) / 2, sy + 23);

                g2.setColor(new Color(235, 240, 250, 210));
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                FontMetrics fm2 = g2.getFontMetrics();
                g2.drawString(name, sx + (seatW - fm2.stringWidth(name)) / 2, sy + 40);
            }

            g2.dispose();
        }
    }

    private static class StatusBadgeLabel extends JLabel {
        private Color badgeColor;

        public StatusBadgeLabel(String text, Color color) {
            super(text, SwingConstants.CENTER);
            this.badgeColor = color;
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setForeground(color);
            setOpaque(false);
            setBorder(new EmptyBorder(6, 12, 6, 12));
        }

        public void updateStatus(String text, Color color) {
            setText(text);
            this.badgeColor = color;
            setForeground(color);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(badgeColor.getRed(), badgeColor.getGreen(), badgeColor.getBlue(), 34));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.setColor(new Color(badgeColor.getRed(), badgeColor.getGreen(), badgeColor.getBlue(), 120));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private class SearchTextField extends JTextField {
        private final String placeholder;
        private boolean focused = false;

        public SearchTextField(String placeholder) {
            this.placeholder = placeholder;
            setOpaque(false);
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
            setForeground(WHITE);
            setCaretColor(WHITE);
            setSelectionColor(PRIMARY);
            setSelectedTextColor(Color.WHITE);
            setBorder(new EmptyBorder(8, 36, 8, 12));

            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    focused = true;
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    focused = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(INPUT_BG);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

            g2.setColor(focused ? PRIMARY : BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

            g2.setColor(focused ? PRIMARY : MUTED);
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int cy = getHeight() / 2;
            g2.drawOval(13, cy - 6, 10, 10);
            g2.drawLine(21, cy + 2, 25, cy + 6);

            g2.dispose();
            super.paintComponent(g);

            if (getText().isEmpty() && !focused) {
                Graphics2D gText = (Graphics2D) g.create();
                gText.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                gText.setFont(getFont());
                gText.setColor(MUTED);
                FontMetrics fm = gText.getFontMetrics();
                int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                gText.drawString(placeholder, 36, ty);
                gText.dispose();
            }
        }
    }

    private JButton createElevatedAddButton(String text) {
        JButton button = new JButton(text) {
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
            public void setEnabled(boolean b) {
                super.setEnabled(b);
                Color fg = b ? Color.WHITE : MUTED;
                setForeground(fg);
                setIcon(new VectorIcon("add", fg, 14));
                setCursor(new Cursor(b ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                if (!isEnabled()) {
                    g2.setColor(new Color(46, 52, 68));
                    g2.fillRoundRect(0, 0, w, h - 2, 11, 11);
                    g2.setColor(BORDER);
                    g2.drawRoundRect(0, 0, w - 1, h - 3, 11, 11);
                } else {
                    // Bóng đỏ mềm phía dưới nút
                    g2.setColor(new Color(RED.getRed(), RED.getGreen(), RED.getBlue(), hovered ? 85 : 50));
                    g2.fillRoundRect(3, 4, w - 6, h - 4, 12, 12);

                    Color c1 = hovered ? brighten(RED, 0.14f) : RED;
                    Color c2 = hovered ? brighten(new Color(195, 32, 58), 0.14f) : new Color(195, 32, 58);
                    GradientPaint gp = new GradientPaint(0, 0, c1, w, h, c2);
                    g2.setPaint(gp);
                    g2.fillRoundRect(0, 0, w, h - 2, 11, 11);

                    g2.setColor(new Color(255, 255, 255, 55));
                    g2.drawLine(6, 1, w - 7, 1);
                }

                g2.dispose();
                super.paintComponent(g);
            }
        };

        button.setUI(new BasicButtonUI());
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setIcon(new VectorIcon("add", Color.WHITE, 14));
        button.setIconTextGap(8);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 18, 12, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private JButton createModernButton(String title, Color color, String iconType) {

        JButton button = new JButton(title) {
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
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color bg;
                if (!isEnabled()) {
                    bg = new Color(46, 52, 68);
                } else if (getModel().isPressed()) {
                    bg = color.darker();
                } else if (hovered) {
                    bg = brighten(color, 0.14f);
                } else {
                    bg = color;
                }

                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

                if (isEnabled()) {
                    g2.setColor(new Color(255, 255, 255, 38));
                    g2.drawLine(5, 1, getWidth() - 6, 1);
                }

                g2.dispose();
                super.paintComponent(g);
            }
        };

        button.setUI(new BasicButtonUI());
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(color);

        if (iconType != null) {
            button.setIcon(new VectorIcon(iconType, Color.WHITE, 14));
            button.setIconTextGap(8);
        }

        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(8, 14, 8, 14));

        return button;
    }

    private JPanel createRoundedCard(Color bgColor, Color borderColor, int radius) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
                g2.dispose();
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(borderColor);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBackground(bgColor);
        return panel;
    }

    private JPanel createIconBadge(String iconType, Color accent, int boxSize, int iconSize) {
        JPanel iconBadge = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 28));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 85));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
            }
        };
        iconBadge.setOpaque(false);
        iconBadge.setPreferredSize(new Dimension(boxSize, boxSize));
        iconBadge.setMaximumSize(new Dimension(boxSize, boxSize));

        JComponent ic = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                new VectorIcon(iconType, accent, iconSize).paintIcon(this, g, 0, 0);
            }
        };
        ic.setPreferredSize(new Dimension(iconSize, iconSize));
        ic.setOpaque(false);
        iconBadge.add(ic);
        return iconBadge;
    }

    private void styleDarkScrollBar(JScrollBar scrollBar) {
        scrollBar.setPreferredSize(new Dimension(8, 8));
        scrollBar.setBackground(PANEL);
        scrollBar.setBorder(null);

        scrollBar.setUI(new BasicScrollBarUI() {
            private final Color TRACK_COLOR = PANEL;
            private final Color THUMB_COLOR = new Color(65, 75, 100);
            private final Color THUMB_HOVER = new Color(90, 105, 138);

            @Override
            protected void configureScrollBarColors() {
                thumbColor = THUMB_COLOR;
                trackColor = TRACK_COLOR;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createInvisibleButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createInvisibleButton();
            }

            private JButton createInvisibleButton() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                button.setMinimumSize(new Dimension(0, 0));
                button.setMaximumSize(new Dimension(0, 0));
                button.setBackground(TRACK_COLOR);
                button.setBorder(null);
                return button;
            }

            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
                g.setColor(TRACK_COLOR);
                g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
                if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                    return;
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isThumbRollover() ? THUMB_HOVER : THUMB_COLOR);
                g2.fillRoundRect(
                        thumbBounds.x + 1,
                        thumbBounds.y + 2,
                        thumbBounds.width - 2,
                        thumbBounds.height - 4,
                        8,
                        8
                );
                g2.dispose();
            }
        });
    }

    private Color brighten(Color c, float factor) {
        int r = Math.min(255, (int) (c.getRed() + (255 - c.getRed()) * factor));
        int g = Math.min(255, (int) (c.getGreen() + (255 - c.getGreen()) * factor));
        int b = Math.min(255, (int) (c.getBlue() + (255 - c.getBlue()) * factor));
        return new Color(r, g, b);
    }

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
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.translate(x, y);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.65f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            int s = size;
            switch (type) {
                case "add":
                    g2.drawLine(s / 2, 2, s / 2, s - 3);
                    g2.drawLine(2, s / 2, s - 3, s / 2);
                    break;
                case "refresh":
                    g2.drawArc(2, 2, s - 5, s - 5, 35, 290);
                    g2.drawPolyline(new int[]{s - 5, s - 2, s - 2}, new int[]{2, 2, 5}, 3);
                    break;
                case "edit":
                    g2.drawLine(3, s - 3, 6, s - 3);
                    g2.drawLine(3, s - 3, 3, s - 6);
                    g2.drawLine(3, s - 6, s - 5, 2);
                    g2.drawLine(6, s - 3, s - 2, 5);
                    g2.drawLine(s - 5, 2, s - 2, 5);
                    break;
                case "trash":
                    g2.drawLine(2, 4, s - 3, 4);
                    g2.drawLine(5, 2, s - 6, 2);
                    g2.drawRoundRect(4, 4, s - 9, s - 6, 2, 2);
                    break;
                case "seat":
                    g2.drawRoundRect(3, 2, s - 6, s - 7, 4, 4);
                    g2.drawLine(2, s - 4, s - 2, s - 4);
                    g2.drawLine(4, s - 4, 4, s - 2);
                    g2.drawLine(s - 4, s - 4, s - 4, s - 2);
                    break;
                case "check":
                    g2.drawOval(1, 1, s - 3, s - 3);
                    g2.drawPolyline(
                            new int[]{4, s / 2 - 1, s - 4},
                            new int[]{s / 2, s - 5, 5},
                            3
                    );
                    break;
                case "wrench":
                    g2.drawArc(s - 8, 2, 6, 6, 45, 250);
                    g2.drawLine(3, s - 3, s - 6, 6);
                    break;
                case "grid":
                    int h = s / 2 - 2;
                    g2.drawRoundRect(1, 1, h, h, 2, 2);
                    g2.drawRoundRect(s - h - 1, 1, h, h, 2, 2);
                    g2.drawRoundRect(1, s - h - 1, h, h, 2, 2);
                    g2.drawRoundRect(s - h - 1, s - h - 1, h, h, 2, 2);
                    break;
                case "list":
                    g2.drawLine(2, 3, s - 2, 3);
                    g2.drawLine(2, s / 2, s - 2, s / 2);
                    g2.drawLine(2, s - 3, s - 2, s - 3);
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
    // THÔNG BÁO
    // =====================================================

    private void showMessage(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Thông báo",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(SQLException ex) {

        JOptionPane.showMessageDialog(
                this,
                "Lỗi cơ sở dữ liệu:\n" + ex.getMessage(),
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
    }

    // =====================================================
    // ĐỐI TƯỢNG PHÒNG
    // =====================================================

    private static class PhongItem {

        private final int maPhong;
        private final String tenPhong;
        private final String trangThai;

        public PhongItem(
                int maPhong, String tenPhong, String trangThai) {

            this.maPhong = maPhong;
            this.tenPhong = tenPhong;
            this.trangThai = trangThai;
        }

        @Override
        public String toString() {

            return tenPhong + " - "
                    + (trangThai == null
                            ? "Không rõ trạng thái"
                            : trangThai);
        }
    }
}