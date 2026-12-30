package Frontend;

import Backend.ThongKeService;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.sql.Date;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Map;

public class ThongKePanel extends JPanel {

    // =====================================================
    // COLORS - GIỮ NGUYÊN BẢNG MÀU NỀN TỐI
    // =====================================================
    private final Color BG = new Color(15, 17, 22);
    private final Color CARD = new Color(23, 26, 33);
    private final Color CARD2 = new Color(29, 33, 41);
    private final Color CARD_HOVER = new Color(36, 40, 48);
    private final Color BORDER = new Color(43, 47, 56);
    private final Color BORDER_LIGHT = new Color(68, 76, 92);

    private final Color RED = new Color(166, 48, 58);
    private final Color RED_LIGHT = new Color(216, 82, 92);
    private final Color RED_DARK = new Color(105, 32, 40);

    private final Color TEXT = new Color(238, 240, 244);
    private final Color MUTED = new Color(148, 155, 168);

    // Màu nhấn đồng bộ trên nền tối
    private final Color GREEN = new Color(68, 185, 130);
    private final Color BLUE = new Color(78, 154, 241);
    private final Color ORANGE = new Color(235, 156, 76);
    private final Color PURPLE = new Color(168, 118, 232);
    private final Color GOLD = new Color(242, 190, 72);

    // =====================================================
    // SERVICE
    // =====================================================
    private final ThongKeService service = new ThongKeService();

    // =====================================================
    // DATE FILTER
    // =====================================================
    private Date tuNgay;
    private Date denNgay;
    private String filterMode = "month";

    // =====================================================
    // COMPONENTS
    // =====================================================
    private JPanel mainContent;

    private JLabel lblDoanhThu;
    private JLabel lblVeBan;
    private JLabel lblHoaDon;
    private JLabel lblCombo;

    private JLabel lblDoanhThuBadge;
    private JLabel lblVeBadge;
    private JLabel lblHoaDonBadge;
    private JLabel lblComboBadge;

    private JLabel lblPeakStat;
    private JLabel lblAvgStat;
    private JLabel lblActiveDaysStat;
    private RevenueChart revenueChart;

    private JPanel topFilmList;
    private JPanel topComboList;

    private JLabel lblSoSuat;
    private JLabel lblSoSuatSub;
    private JLabel lblSoPhong;
    private JLabel lblSoPhongSub;
    private JLabel lblGheBan;
    private JLabel lblGheBanSub;

    private JLabel lblSeatFraction;
    private JLabel lblOccupancyStatus;
    private CircularGauge occupancyGauge;

    private JLabel lblFilterInfo;

    // Các nút lọc
    private JButton btn7Ngay;
    private JButton btn30Ngay;
    private JButton btnThang;
    private JButton btnNam;

    // =====================================================
    // FORMAT
    // =====================================================
    private final DecimalFormat currencyFormat = new DecimalFormat("#,##0");
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM");
    private final SimpleDateFormat fullDateFormat = new SimpleDateFormat("dd/MM/yyyy");

    // =====================================================
    // CONSTRUCTOR
    // =====================================================
    public ThongKePanel() {
        setLayout(new BorderLayout());
        setBackground(BG);

        setDefaultFilter();
        initUI();
        loadData();
    }

    // =====================================================
    // DEFAULT FILTER
    // =====================================================
    private void setDefaultFilter() {
        Calendar cal = Calendar.getInstance();
        denNgay = new Date(cal.getTimeInMillis());

        cal.set(Calendar.DAY_OF_MONTH, 1);
        tuNgay = new Date(cal.getTimeInMillis());

        filterMode = "month";
    }

    // =====================================================
    // INITIALIZE UI
    // =====================================================
    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(20, 24, 20, 24));

        root.add(createHeader(), BorderLayout.NORTH);

        mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setBackground(BG);
        mainContent.setBorder(new EmptyBorder(2, 0, 14, 4));

        mainContent.add(createKpiSection());
        mainContent.add(Box.createVerticalStrut(18));

        mainContent.add(createRevenueSection());
        mainContent.add(Box.createVerticalStrut(18));

        mainContent.add(createRankingSection());
        mainContent.add(Box.createVerticalStrut(18));

        mainContent.add(createCinemaSection());

        JScrollPane scrollPane = new JScrollPane(mainContent);
        scrollPane.setBorder(null);
        scrollPane.setBackground(BG);
        scrollPane.getViewport().setBackground(BG);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        scrollPane.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));

        root.add(scrollPane, BorderLayout.CENTER);
        add(root, BorderLayout.CENTER);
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
                                new Color(RED_LIGHT.getRed(), RED_LIGHT.getGreen(), RED_LIGHT.getBlue(), 26),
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
                                RED_LIGHT,
                                new Color(BLUE.getRed(), BLUE.getGreen(), BLUE.getBlue(), 140),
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

        // LEFT: Squircle Icon + Title + Subtitle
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
                        0, 0, new Color(RED_LIGHT.getRed(), RED_LIGHT.getGreen(), RED_LIGHT.getBlue(), 42),
                        w, h, new Color(BLUE.getRed(), BLUE.getGreen(), BLUE.getBlue(), 26)
                );
                g2.setPaint(fill);
                g2.fillRoundRect(0, 0, w, h, 14, 14);

                GradientPaint stroke = new GradientPaint(
                        0, 0, new Color(RED_LIGHT.getRed(), RED_LIGHT.getGreen(), RED_LIGHT.getBlue(), 150),
                        w, h, new Color(BLUE.getRed(), BLUE.getGreen(), BLUE.getBlue(), 95)
                );
                g2.setPaint(stroke);
                g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);
                g2.dispose();
            }
        };
        heroIcon.setOpaque(false);
        heroIcon.setPreferredSize(new Dimension(52, 52));
        heroIcon.add(createVectorIcon("chart", TEXT, 22));

        JPanel iconWrap = new JPanel(new GridBagLayout());
        iconWrap.setOpaque(false);
        iconWrap.add(heroIcon);

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);

        JLabel title = new JLabel("THỐNG KÊ & BÁO CÁO");
        title.setForeground(TEXT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Phân tích doanh thu, cơ cấu vé bán và hiệu suất khai thác phòng chiếu");
        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        left.add(title);
        left.add(Box.createVerticalStrut(4));
        left.add(subtitle);

        JPanel textWrap = new JPanel(new GridBagLayout());
        textWrap.setOpaque(false);
        GridBagConstraints tGbc = new GridBagConstraints();
        tGbc.gridx = 0;
        tGbc.gridy = 0;
        tGbc.weightx = 1.0;
        tGbc.fill = GridBagConstraints.HORIZONTAL;
        tGbc.anchor = GridBagConstraints.WEST;
        textWrap.add(left, tGbc);

        titleWrap.add(iconWrap, BorderLayout.WEST);
        titleWrap.add(textWrap, BorderLayout.CENTER);

        // RIGHT: Date Range Pill + Filter Tabs + Refresh
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        DashboardCard dateBadge = new DashboardCard(10, CARD, BORDER, null, null);
        dateBadge.setLayout(new FlowLayout(FlowLayout.CENTER, 8, 7));
        dateBadge.setBorder(new EmptyBorder(0, 6, 0, 10));

        JComponent calendarIcon = createVectorIcon("calendar", RED_LIGHT, 14);
        lblFilterInfo = new JLabel(
                fullDateFormat.format(tuNgay) + "  →  " + fullDateFormat.format(denNgay));
        lblFilterInfo.setForeground(TEXT);
        lblFilterInfo.setFont(new Font("Segoe UI", Font.BOLD, 12));

        dateBadge.add(calendarIcon);
        dateBadge.add(lblFilterInfo);

        DashboardCard filterGroup = new DashboardCard(10, CARD2, BORDER, null, null);
        filterGroup.setLayout(new FlowLayout(FlowLayout.CENTER, 4, 4));

        btn7Ngay = createFilterButton("7 ngày");
        btn30Ngay = createFilterButton("30 ngày");
        btnThang = createFilterButton("Tháng này");
        btnNam = createFilterButton("Năm nay");

        btn7Ngay.addActionListener(e -> setFilter("7days"));
        btn30Ngay.addActionListener(e -> setFilter("30days"));
        btnThang.addActionListener(e -> setFilter("month"));
        btnNam.addActionListener(e -> setFilter("year"));

        filterGroup.add(btn7Ngay);
        filterGroup.add(btn30Ngay);
        filterGroup.add(btnThang);
        filterGroup.add(btnNam);

        JButton btnRefresh = createRefreshButton();
        btnRefresh.addActionListener(e -> loadData());

        right.add(dateBadge);
        right.add(filterGroup);
        right.add(btnRefresh);

        JPanel rightWrap = new JPanel(new GridBagLayout());
        rightWrap.setOpaque(false);
        rightWrap.add(right);

        panel.add(titleWrap, BorderLayout.CENTER);
        panel.add(rightWrap, BorderLayout.EAST);

        updateFilterButtons();
        return panel;
    }

    // =====================================================
    // FILTER BUTTON
    // =====================================================
    private JButton createFilterButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                if (isSelectedFilter(this)) {
                    GradientPaint gp = new GradientPaint(0, 0, RED, 0, h, RED_DARK);
                    g2.setPaint(gp);
                    g2.fillRoundRect(0, 0, w, h, 8, 8);

                    g2.setColor(new Color(255, 255, 255, 42));
                    g2.drawLine(5, 1, w - 6, 1);

                    g2.setColor(RED_LIGHT);
                    g2.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);
                } else {
                    g2.setColor(getBackground());
                    g2.fillRoundRect(0, 0, w, h, 8, 8);
                }

                g2.dispose();
                super.paintComponent(g);
            }
        };

        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(MUTED);
        button.setBackground(CARD2);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setBorder(new EmptyBorder(6, 13, 6, 13));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setUI(new BasicButtonUI());

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!isSelectedFilter(button)) {
                    button.setBackground(CARD_HOVER);
                    button.setForeground(TEXT);
                    button.repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!isSelectedFilter(button)) {
                    button.setBackground(CARD2);
                    button.setForeground(MUTED);
                    button.repaint();
                }
            }
        });

        return button;
    }

    private boolean isSelectedFilter(JButton button) {
        if (button == btn7Ngay) return "7days".equals(filterMode);
        if (button == btn30Ngay) return "30days".equals(filterMode);
        if (button == btnThang) return "month".equals(filterMode);
        if (button == btnNam) return "year".equals(filterMode);
        return false;
    }

    private void updateFilterButtons() {
        styleFilterButton(btn7Ngay, "7days");
        styleFilterButton(btn30Ngay, "30days");
        styleFilterButton(btnThang, "month");
        styleFilterButton(btnNam, "year");
    }

    private void styleFilterButton(JButton button, String mode) {
        if (button == null) return;
        boolean selected = filterMode.equals(mode);

        if (selected) {
            button.setBackground(RED_DARK);
            button.setForeground(TEXT);
        } else {
            button.setBackground(CARD2);
            button.setForeground(MUTED);
        }
        button.repaint();
    }

    // =====================================================
    // REFRESH BUTTON
    // =====================================================
    private JButton createRefreshButton() {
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

                int w = getWidth();
                int h = getHeight();

                g2.setColor(hovered ? CARD_HOVER : CARD2);
                g2.fillRoundRect(0, 0, w, h, 10, 10);

                g2.setColor(hovered ? BORDER_LIGHT : BORDER);
                g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);

                g2.setColor(hovered ? TEXT : MUTED);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = w / 2;
                int cy = h / 2;
                int r = 6;
                g2.drawArc(cx - r, cy - r, r * 2, r * 2, 35, 290);

                double rad = Math.toRadians(35);
                int ax = (int) (cx + r * Math.cos(rad));
                int ay = (int) (cy - r * Math.sin(rad));
                g2.drawLine(ax, ay, ax - 4, ay - 1);
                g2.drawLine(ax, ay, ax - 1, ay + 4);

                g2.dispose();
            }
        };

        button.setPreferredSize(new Dimension(36, 36));
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setToolTipText("Làm mới dữ liệu");
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setUI(new BasicButtonUI());

        return button;
    }

    // =====================================================
    // SET FILTER
    // =====================================================
    private void setFilter(String mode) {
        filterMode = mode;

        Calendar cal = Calendar.getInstance();
        denNgay = new Date(cal.getTimeInMillis());

        switch (mode) {
            case "7days":
                cal.add(Calendar.DAY_OF_MONTH, -6);
                tuNgay = new Date(cal.getTimeInMillis());
                break;
            case "30days":
                cal.add(Calendar.DAY_OF_MONTH, -29);
                tuNgay = new Date(cal.getTimeInMillis());
                break;
            case "month":
                cal.set(Calendar.DAY_OF_MONTH, 1);
                tuNgay = new Date(cal.getTimeInMillis());
                break;
            case "year":
                cal.set(Calendar.DAY_OF_YEAR, 1);
                tuNgay = new Date(cal.getTimeInMillis());
                break;
        }

        if (lblFilterInfo != null) {
            lblFilterInfo.setText(
                    fullDateFormat.format(tuNgay) + "  →  " + fullDateFormat.format(denNgay));
        }

        updateFilterButtons();
        loadData();
    }

    // =====================================================
    // KPI SECTION (4 EXECUTIVE CARDS WITH ANALYTICAL PILLS)
    // =====================================================
    private JPanel createKpiSection() {
        JPanel section = new JPanel(new GridLayout(1, 4, 16, 0));
        section.setBackground(BG);
        section.setMaximumSize(new Dimension(Integer.MAX_VALUE, 158));
        section.setPreferredSize(new Dimension(1000, 158));

        lblDoanhThu = new JLabel("0 đ");
        lblVeBan = new JLabel("0");
        lblHoaDon = new JLabel("0");
        lblCombo = new JLabel("0");

        lblDoanhThuBadge = new JLabel("TB 0 đ / ngày");
        lblVeBadge = new JLabel("TB 0 vé / suất");
        lblHoaDonBadge = new JLabel("TB 0 đ / đơn");
        lblComboBadge = new JLabel("Tỷ lệ 0% / đơn");

        section.add(createKpiCard("TỔNG DOANH THU", lblDoanhThu, lblDoanhThuBadge, RED_LIGHT, "revenue"));
        section.add(createKpiCard("VÉ ĐÃ BÁN", lblVeBan, lblVeBadge, BLUE, "ticket"));
        section.add(createKpiCard("HÓA ĐƠN", lblHoaDon, lblHoaDonBadge, ORANGE, "invoice"));
        section.add(createKpiCard("COMBO ĐÃ BÁN", lblCombo, lblComboBadge, PURPLE, "combo"));

        return section;
    }

    private JPanel createKpiCard(
            String title,
            JLabel valueLabel,
            JLabel badgeLabel,
            Color accent,
            String iconType) {

        DashboardCard card = new DashboardCard(14, CARD, BORDER, accent, accent);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(16, 20, 16, 18));

        // TOP: Label + Icon Badge
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(MUTED);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));

        JPanel iconBadge = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 30));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 11, 11);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 95));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 11, 11);
                g2.dispose();
            }
        };
        iconBadge.setOpaque(false);
        iconBadge.setPreferredSize(new Dimension(38, 38));
        iconBadge.add(createVectorIcon(iconType, accent, 18));

        top.add(titleLabel, BorderLayout.WEST);
        top.add(iconBadge, BorderLayout.EAST);

        // VALUE
        valueLabel.setForeground(TEXT);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 25));
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // ANALYTICAL PILL BADGE
        JPanel pillWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pillWrap.setOpaque(false);
        pillWrap.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel insightPill = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 3)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 22));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 60));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
            }
        };
        insightPill.setOpaque(false);

        badgeLabel.setForeground(accent);
        badgeLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        insightPill.add(badgeLabel);

        pillWrap.add(insightPill);

        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setOpaque(false);
        bottom.add(valueLabel);
        bottom.add(Box.createVerticalStrut(8));
        bottom.add(pillWrap);

        card.add(top, BorderLayout.NORTH);
        card.add(bottom, BorderLayout.CENTER);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setHovered(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setHovered(false);
            }
        });

        return card;
    }

    // =====================================================
    // REVENUE SECTION (WITH 3 ANALYTICAL SUMMARY PILLS)
    // =====================================================
    private JPanel createRevenueSection() {
        DashboardCard card = createSectionCard();
        card.setLayout(new BorderLayout());

        lblPeakStat = new JLabel("Đỉnh: 0 đ");
        lblAvgStat = new JLabel("TB/ngày: 0 đ");
        lblActiveDaysStat = new JLabel("0 ngày có DT");

        JPanel statsRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        statsRow.setOpaque(false);

        statsRow.add(createStatPill("trend", lblPeakStat, RED_LIGHT));
        statsRow.add(createStatPill("avg", lblAvgStat, BLUE));
        statsRow.add(createStatPill("calendar", lblActiveDaysStat, GREEN));

        JPanel header = createSectionHeader(
                "BIỂU ĐỒ DOANH THU",
                "Đường nét đứt thể hiện mức trung bình ngày — rê chuột vào điểm bất kỳ để xem chi tiết",
                RED_LIGHT,
                statsRow);

        revenueChart = new RevenueChart();
        revenueChart.setOpaque(false);

        card.add(header, BorderLayout.NORTH);
        card.add(revenueChart, BorderLayout.CENTER);

        card.setPreferredSize(new Dimension(1000, 385));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 385));

        return card;
    }

    private JPanel createStatPill(String iconType, JLabel label, Color accent) {
        DashboardCard pill = new DashboardCard(9, CARD2, BORDER, null, null);
        pill.setLayout(new FlowLayout(FlowLayout.CENTER, 7, 5));
        pill.setBorder(new EmptyBorder(0, 4, 0, 6));

        label.setForeground(TEXT);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));

        pill.add(createVectorIcon(iconType, accent, 13));
        pill.add(label);
        return pill;
    }

    // =====================================================
    // RANKING SECTION (WITH COLUMN HEADERS & MARKET SHARE)
    // =====================================================
    private JPanel createRankingSection() {
        JPanel section = new JPanel(new GridLayout(1, 2, 16, 0));
        section.setBackground(BG);

        // TOP FILMS
        DashboardCard filmCard = createSectionCard();
        filmCard.setLayout(new BorderLayout());

        JPanel filmTop = new JPanel(new BorderLayout());
        filmTop.setOpaque(false);
        filmTop.add(
                createSectionHeader("PHIM BÁN CHẠY", "Xếp hạng theo lượng vé phát hành & tỷ trọng", BLUE, null),
                BorderLayout.NORTH);
        filmTop.add(createRankingTableHeader("TÊN PHIM", "VÉ BÁN / DOANH THU"), BorderLayout.SOUTH);

        topFilmList = new JPanel();
        topFilmList.setLayout(new BoxLayout(topFilmList, BoxLayout.Y_AXIS));
        topFilmList.setOpaque(false);

        filmCard.add(filmTop, BorderLayout.NORTH);
        filmCard.add(topFilmList, BorderLayout.CENTER);

        // TOP COMBO
        DashboardCard comboCard = createSectionCard();
        comboCard.setLayout(new BorderLayout());

        JPanel comboTop = new JPanel(new BorderLayout());
        comboTop.setOpaque(false);
        comboTop.add(
                createSectionHeader("COMBO BÁN CHẠY", "Xếp hạng theo số lượng tiêu thụ & tỷ trọng", PURPLE, null),
                BorderLayout.NORTH);
        comboTop.add(createRankingTableHeader("TÊN COMBO", "SỐ LƯỢNG / DOANH THU"), BorderLayout.SOUTH);

        topComboList = new JPanel();
        topComboList.setLayout(new BoxLayout(topComboList, BoxLayout.Y_AXIS));
        topComboList.setOpaque(false);

        comboCard.add(comboTop, BorderLayout.NORTH);
        comboCard.add(topComboList, BorderLayout.CENTER);

        section.add(filmCard);
        section.add(comboCard);

        section.setMaximumSize(new Dimension(Integer.MAX_VALUE, 470));
        section.setPreferredSize(new Dimension(1000, 470));

        return section;
    }

    private JPanel createRankingTableHeader(String colLeft, String colRight) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(CARD2);
        header.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 1, 0, BORDER),
                new EmptyBorder(6, 12, 6, 12)));

        JLabel left = new JLabel("HẠNG   " + colLeft);
        left.setForeground(MUTED);
        left.setFont(new Font("Segoe UI", Font.BOLD, 10));

        JLabel right = new JLabel(colRight);
        right.setForeground(MUTED);
        right.setFont(new Font("Segoe UI", Font.BOLD, 10));

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    // =====================================================
    // CINEMA SECTION (3 METRICS + DETAILED OCCUPANCY GAUGE)
    // =====================================================
    private JPanel createCinemaSection() {
        DashboardCard card = createSectionCard();
        card.setLayout(new BorderLayout());

        card.add(
                createSectionHeader(
                        "HOẠT ĐỘNG RẠP CHIẾU",
                        "Hiệu suất khai thác phòng chiếu, mật độ suất chiếu và tỷ lệ lấp đầy ghế",
                        GREEN,
                        null),
                BorderLayout.NORTH);

        JPanel metrics = new JPanel(new GridLayout(1, 4, 14, 0));
        metrics.setOpaque(false);
        metrics.setBorder(new EmptyBorder(4, 2, 2, 2));

        lblSoSuat = new JLabel("0");
        lblSoSuatSub = new JLabel("TB 0 suất / phòng");

        lblSoPhong = new JLabel("0");
        lblSoPhongSub = new JLabel("Phòng đang khai thác");

        lblGheBan = new JLabel("0");
        lblGheBanSub = new JLabel("TB 0 ghế / suất");

        metrics.add(createCinemaMetric("SUẤT CHIẾU", lblSoSuat, lblSoSuatSub, BLUE, "showtime"));
        metrics.add(createCinemaMetric("PHÒNG HOẠT ĐỘNG", lblSoPhong, lblSoPhongSub, GREEN, "room"));
        metrics.add(createCinemaMetric("GHẾ ĐÃ BÁN", lblGheBan, lblGheBanSub, ORANGE, "seat"));
        metrics.add(createOccupancyCard());

        card.add(metrics, BorderLayout.CENTER);

        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 205));
        card.setPreferredSize(new Dimension(1000, 205));

        return card;
    }

    private JPanel createCinemaMetric(
            String title,
            JLabel value,
            JLabel subLabel,
            Color accent,
            String iconType) {

        DashboardCard panel = new DashboardCard(12, CARD2, BORDER, null, accent);
        panel.setLayout(new BorderLayout(0, 8));
        panel.setBorder(new EmptyBorder(15, 16, 15, 16));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(MUTED);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));

        JPanel iconWrap = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 26));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
            }
        };
        iconWrap.setOpaque(false);
        iconWrap.setPreferredSize(new Dimension(28, 28));
        iconWrap.add(createVectorIcon(iconType, accent, 14));

        topRow.add(titleLabel, BorderLayout.WEST);
        topRow.add(iconWrap, BorderLayout.EAST);

        value.setForeground(TEXT);
        value.setFont(new Font("Segoe UI", Font.BOLD, 25));
        value.setAlignmentX(Component.LEFT_ALIGNMENT);

        subLabel.setForeground(MUTED);
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);
        body.add(value);
        body.add(Box.createVerticalStrut(6));
        body.add(subLabel);

        panel.add(topRow, BorderLayout.NORTH);
        panel.add(body, BorderLayout.CENTER);

        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                panel.setHovered(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                panel.setHovered(false);
            }
        });

        return panel;
    }

    private JPanel createOccupancyCard() {
        DashboardCard panel = new DashboardCard(12, CARD2, BORDER, null, RED_LIGHT);
        panel.setLayout(new BorderLayout(10, 0));
        panel.setBorder(new EmptyBorder(15, 16, 15, 16));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);

        JLabel titleLabel = new JLabel("TỶ LỆ LẤP ĐẦY");
        titleLabel.setForeground(MUTED);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblSeatFraction = new JLabel("0 / 0 ghế");
        lblSeatFraction.setForeground(TEXT);
        lblSeatFraction.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblSeatFraction.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblOccupancyStatus = new JLabel("Chưa có dữ liệu");
        lblOccupancyStatus.setForeground(MUTED);
        lblOccupancyStatus.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblOccupancyStatus.setAlignmentX(Component.LEFT_ALIGNMENT);

        left.add(titleLabel);
        left.add(Box.createVerticalStrut(12));
        left.add(lblSeatFraction);
        left.add(Box.createVerticalStrut(6));
        left.add(lblOccupancyStatus);

        occupancyGauge = new CircularGauge(RED, RED_LIGHT);
        occupancyGauge.setPreferredSize(new Dimension(78, 78));

        JPanel gaugeWrap = new JPanel(new GridBagLayout());
        gaugeWrap.setOpaque(false);
        gaugeWrap.add(occupancyGauge);

        panel.add(left, BorderLayout.CENTER);
        panel.add(gaugeWrap, BorderLayout.EAST);

        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                panel.setHovered(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                panel.setHovered(false);
            }
        });

        return panel;
    }

    // =====================================================
    // SECTION CARD & HEADER
    // =====================================================
    private DashboardCard createSectionCard() {
        DashboardCard panel = new DashboardCard(14, CARD, BORDER, null, null);
        panel.setBorder(new EmptyBorder(18, 20, 18, 20));
        return panel;
    }

    private JPanel createSectionHeader(String title, String subtitle, Color accent, JComponent rightBadge) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(0, 0, 14, 0));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel pill = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(accent);
                g2.fillRoundRect(0, 2, 4, 14, 4, 4);
                g2.dispose();
            }
        };
        pill.setOpaque(false);
        pill.setPreferredSize(new Dimension(11, 18));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(TEXT);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        titleRow.add(pill);
        titleRow.add(titleLabel);

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setForeground(MUTED);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitleLabel.setBorder(new EmptyBorder(0, 11, 0, 0));
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        left.add(titleRow);
        left.add(Box.createVerticalStrut(4));
        left.add(subtitleLabel);

        panel.add(left, BorderLayout.WEST);

        if (rightBadge != null) {
            JPanel rightWrap = new JPanel(new GridBagLayout());
            rightWrap.setOpaque(false);
            rightWrap.add(rightBadge);
            panel.add(rightWrap, BorderLayout.EAST);
        }

        return panel;
    }

    // =====================================================
    // LOAD DATA
    // =====================================================
    @SuppressWarnings({"rawtypes", "unchecked"})
    private void loadData() {
        if (lblDoanhThu != null) {
            lblDoanhThu.setText("...");
            lblVeBan.setText("...");
            lblHoaDon.setText("...");
            lblCombo.setText("...");
        }

        SwingWorker worker = new SwingWorker() {

            @Override
            protected Object doInBackground() {
                return service.getToanBoThongKe(tuNgay, denNgay);
            }

            @Override
            protected void done() {
                try {
                    Map data = (Map) get();

                    updateKpi(data);
                    updateRevenueChart(data);
                    updateTopFilms(data);
                    updateTopCombos(data);
                    updateCinema(data);

                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(
                            ThongKePanel.this,
                            "Không thể tải dữ liệu thống kê!\n" + e.getMessage(),
                            "Lỗi",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };

        worker.execute();
    }

    // =====================================================
    // UPDATE KPI (WITH REAL DERIVED INSIGHTS)
    // =====================================================
    @SuppressWarnings("rawtypes")
    private void updateKpi(Map data) {
        Map kpi = (Map) data.get("tongQuan");
        Map room = (Map) data.get("phongChieu");
        List daily = (List) data.get("doanhThuNgay");

        double doanhThu = getDouble(kpi, "tongDoanhThu");
        int soVe = getInt(kpi, "soVeBan");
        int soHoaDon = getInt(kpi, "soHoaDon");
        int soCombo = getInt(kpi, "soComboBan");
        int soSuat = getInt(room, "soSuatChieu");

        lblDoanhThu.setText(formatMoney(doanhThu));
        lblVeBan.setText(formatNumber(soVe));
        lblHoaDon.setText(formatNumber(soHoaDon));
        lblCombo.setText(formatNumber(soCombo));

        // Tính các chỉ số phụ phân tích
        int daysCount = (daily != null && !daily.isEmpty()) ? daily.size() : 1;
        double avgDailyRev = doanhThu / daysCount;
        lblDoanhThuBadge.setText("TB " + formatShortMoney(avgDailyRev) + " đ / ngày");

        double avgTicketsPerShow = soSuat > 0 ? (soVe * 1.0 / soSuat) : 0;
        lblVeBadge.setText(String.format("TB %.1f vé / suất", avgTicketsPerShow));

        double avgOrderVal = soHoaDon > 0 ? (doanhThu / soHoaDon) : 0;
        lblHoaDonBadge.setText("TB " + formatShortMoney(avgOrderVal) + " đ / đơn");

        double comboAttachRate = soHoaDon > 0 ? (soCombo * 100.0 / soHoaDon) : 0;
        lblComboBadge.setText(String.format("Tỷ lệ %.0f%% / hóa đơn", comboAttachRate));

        if (lblFilterInfo != null) {
            lblFilterInfo.setText(
                    fullDateFormat.format(tuNgay) + "  →  " + fullDateFormat.format(denNgay));
        }
    }

    // =====================================================
    // UPDATE REVENUE CHART
    // =====================================================
    @SuppressWarnings("rawtypes")
    private void updateRevenueChart(Map data) {
        List list = (List) data.get("doanhThuNgay");

        if (list == null || list.isEmpty()) {
            revenueChart.setData(list, 0, -1);
            lblPeakStat.setText("Đỉnh: 0 đ");
            lblAvgStat.setText("TB/ngày: 0 đ");
            lblActiveDaysStat.setText("0 ngày có DT");
            return;
        }

        double maxRev = -1;
        int peakIdx = -1;
        String peakDate = "";
        double sumRev = 0;
        int activeDays = 0;

        for (int i = 0; i < list.size(); i++) {
            Map row = (Map) list.get(i);
            double rev = getDouble(row, "doanhThu");
            sumRev += rev;
            if (rev > 0) activeDays++;

            if (rev > maxRev) {
                maxRev = rev;
                peakIdx = i;
                Object d = row.get("ngay");
                peakDate = (d instanceof java.util.Date) ? " (" + dateFormat.format(d) + ")" : "";
            }
        }

        double avgRev = sumRev / list.size();
        revenueChart.setData(list, avgRev, peakIdx);

        lblPeakStat.setText("Đỉnh: " + formatShortMoney(Math.max(0, maxRev)) + " đ" + peakDate);
        lblAvgStat.setText("TB/ngày: " + formatShortMoney(avgRev) + " đ");
        lblActiveDaysStat.setText(activeDays + "/" + list.size() + " ngày có DT");
    }

    // =====================================================
    // UPDATE TOP FILMS
    // =====================================================
    @SuppressWarnings("rawtypes")
    private void updateTopFilms(Map data) {
        List list = (List) data.get("topPhim");

        topFilmList.removeAll();

        if (list == null || list.isEmpty()) {
            topFilmList.add(createEmptyLabel("Chưa có dữ liệu phim trong khoảng thời gian này"));
        } else {
            Map firstRow = (Map) list.get(0);
            int max = getInt(firstRow, "soVeBan");
            int totalQty = 0;
            for (Object item : list) {
                totalQty += getInt((Map) item, "soVeBan");
            }

            for (int i = 0; i < list.size(); i++) {
                Map row = (Map) list.get(i);
                String tenPhim = String.valueOf(row.get("tenPhim"));
                int soVe = getInt(row, "soVeBan");
                double doanhThu = getDouble(row, "doanhThu");
                double share = totalQty > 0 ? (soVe * 100.0 / totalQty) : 0;

                topFilmList.add(createRankingRow(
                        i + 1,
                        tenPhim,
                        soVe,
                        max,
                        share,
                        "vé",
                        formatMoney(doanhThu),
                        BLUE,
                        i < list.size() - 1));
            }
        }

        topFilmList.revalidate();
        topFilmList.repaint();
    }

    // =====================================================
    // UPDATE TOP COMBOS
    // =====================================================
    @SuppressWarnings("rawtypes")
    private void updateTopCombos(Map data) {
        List list = (List) data.get("topCombo");

        topComboList.removeAll();

        if (list == null || list.isEmpty()) {
            topComboList.add(createEmptyLabel("Chưa có dữ liệu combo trong khoảng thời gian này"));
        } else {
            Map firstRow = (Map) list.get(0);
            int max = getInt(firstRow, "soLuongBan");
            int totalQty = 0;
            for (Object item : list) {
                totalQty += getInt((Map) item, "soLuongBan");
            }

            for (int i = 0; i < list.size(); i++) {
                Map row = (Map) list.get(i);
                String tenCombo = String.valueOf(row.get("tenCombo"));
                int soLuong = getInt(row, "soLuongBan");
                double doanhThu = getDouble(row, "doanhThu");
                double share = totalQty > 0 ? (soLuong * 100.0 / totalQty) : 0;

                topComboList.add(createRankingRow(
                        i + 1,
                        tenCombo,
                        soLuong,
                        max,
                        share,
                        "combo",
                        formatMoney(doanhThu),
                        PURPLE,
                        i < list.size() - 1));
            }
        }

        topComboList.revalidate();
        topComboList.repaint();
    }

    // =====================================================
    // RANKING ROW (METALLIC MEDAL + SHARE % + PROGRESS BAR)
    // =====================================================
    private JPanel createRankingRow(
            int rank,
            String name,
            int quantity,
            int maxQuantity,
            double sharePercent,
            String unit,
            String revenue,
            Color barEndColor,
            boolean showDivider) {

        Color badgeColor;
        if (rank == 1) {
            badgeColor = GOLD;
        } else if (rank == 2) {
            badgeColor = new Color(192, 204, 222);
        } else if (rank == 3) {
            badgeColor = new Color(216, 140, 92);
        } else {
            badgeColor = MUTED;
        }

        DashboardCard row = new DashboardCard(10, CARD, CARD, null, null) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (showDivider) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(new Color(BORDER.getRed(), BORDER.getGreen(), BORDER.getBlue(), 120));
                    g2.drawLine(12, getHeight() - 1, getWidth() - 12, getHeight() - 1);
                    g2.dispose();
                }
            }
        };
        row.setLayout(new BorderLayout(12, 0));
        row.setBorder(new EmptyBorder(10, 10, 10, 10));

        // RANK MEDAL BADGE
        JLabel rankLabel = new JLabel(rank <= 3 ? "#" + rank : String.format("%02d", rank)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (rank <= 3) {
                    GradientPaint gp = new GradientPaint(
                            0, 0, new Color(badgeColor.getRed(), badgeColor.getGreen(), badgeColor.getBlue(), 48),
                            getWidth(), getHeight(), new Color(badgeColor.getRed(), badgeColor.getGreen(), badgeColor.getBlue(), 18));
                    g2.setPaint(gp);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 9, 9);
                    g2.setColor(new Color(badgeColor.getRed(), badgeColor.getGreen(), badgeColor.getBlue(), 130));
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 9, 9);
                } else {
                    g2.setColor(CARD2);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 9, 9);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        rankLabel.setPreferredSize(new Dimension(34, 34));
        rankLabel.setHorizontalAlignment(SwingConstants.CENTER);
        rankLabel.setForeground(badgeColor);
        rankLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));

        // CENTER: Name + Share Pill + Gradient Progress Bar
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);

        JPanel nameRow = new JPanel(new BorderLayout(6, 0));
        nameRow.setOpaque(false);
        nameRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel nameLabel = new JLabel(name);
        nameLabel.setForeground(TEXT);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JLabel shareLabel = new JLabel(String.format("%.1f%%", sharePercent));
        shareLabel.setForeground(rank == 1 ? GOLD : MUTED);
        shareLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));

        nameRow.add(nameLabel, BorderLayout.CENTER);
        nameRow.add(shareLabel, BorderLayout.EAST);

        int percentage = maxQuantity > 0
                ? (int) Math.round((quantity * 100.0) / maxQuantity)
                : 0;

        GradientProgressBar progress = new GradientProgressBar(RED, rank == 1 ? GOLD : barEndColor);
        progress.setValue(percentage);
        progress.setPreferredSize(new Dimension(100, 6));
        progress.setMaximumSize(new Dimension(Integer.MAX_VALUE, 6));
        progress.setAlignmentX(Component.LEFT_ALIGNMENT);

        center.add(nameRow);
        center.add(Box.createVerticalStrut(7));
        center.add(progress);

        // RIGHT: Quantity + Revenue
        JPanel right = new JPanel();
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setOpaque(false);
        right.setPreferredSize(new Dimension(115, 38));

        JLabel quantityLabel = new JLabel(formatNumber(quantity) + " " + unit);
        quantityLabel.setForeground(TEXT);
        quantityLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JLabel revenueLabel = new JLabel(revenue);
        revenueLabel.setForeground(MUTED);
        revenueLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        quantityLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        revenueLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);

        right.add(quantityLabel);
        right.add(Box.createVerticalStrut(3));
        right.add(revenueLabel);

        row.add(rankLabel, BorderLayout.WEST);
        row.add(center, BorderLayout.CENTER);
        row.add(right, BorderLayout.EAST);

        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        row.setPreferredSize(new Dimension(450, 64));

        row.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                row.setHovered(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                row.setHovered(false);
            }
        });

        return row;
    }

    // =====================================================
    // EMPTY LABEL
    // =====================================================
    private JLabel createEmptyLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setForeground(MUTED);
        label.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        label.setBorder(new EmptyBorder(45, 10, 45, 10));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    // =====================================================
    // UPDATE CINEMA
    // =====================================================
    @SuppressWarnings("rawtypes")
    private void updateCinema(Map data) {
        Map room = (Map) data.get("phongChieu");

        int soSuat = getInt(room, "soSuatChieu");
        int soPhong = getInt(room, "soPhongHoatDong");
        int tongGhe = getInt(room, "tongGheTheoSuat");
        int gheBan = getInt(room, "tongGheDaBan");

        double tyLe = tongGhe > 0 ? gheBan * 100.0 / tongGhe : 0;

        lblSoSuat.setText(formatNumber(soSuat));
        double avgShowsPerRoom = soPhong > 0 ? (soSuat * 1.0 / soPhong) : 0;
        lblSoSuatSub.setText(String.format("TB %.1f suất / phòng", avgShowsPerRoom));

        lblSoPhong.setText(formatNumber(soPhong));
        lblSoPhongSub.setText("Phòng đang khai thác");

        lblGheBan.setText(formatNumber(gheBan));
        double avgSeatsPerShow = soSuat > 0 ? (gheBan * 1.0 / soSuat) : 0;
        lblGheBanSub.setText(String.format("TB %.1f ghế / suất", avgSeatsPerShow));

        lblSeatFraction.setText(formatNumber(gheBan) + " / " + formatNumber(tongGhe) + " ghế");

        if (tongGhe == 0) {
            lblOccupancyStatus.setText("Chưa có dữ liệu");
            lblOccupancyStatus.setForeground(MUTED);
        } else if (tyLe >= 70.0) {
            lblOccupancyStatus.setText("● Hiệu suất cao");
            lblOccupancyStatus.setForeground(GREEN);
        } else if (tyLe >= 40.0) {
            lblOccupancyStatus.setText("● Mức ổn định");
            lblOccupancyStatus.setForeground(ORANGE);
        } else {
            lblOccupancyStatus.setText("● Cần đẩy mạnh");
            lblOccupancyStatus.setForeground(RED_LIGHT);
        }

        if (occupancyGauge != null) {
            occupancyGauge.setPercentage(tyLe);
        }
    }

    // =====================================================
    // FORMAT & PARSE HELPERS
    // =====================================================
    private String formatMoney(double value) {
        return currencyFormat.format(value) + " đ";
    }

    private String formatShortMoney(double value) {
        if (value >= 1_000_000_000) {
            return String.format("%.2fB", value / 1_000_000_000);
        }
        if (value >= 1_000_000) {
            return String.format("%.1fM", value / 1_000_000);
        }
        if (value >= 1_000) {
            return String.format("%.0fK", value / 1_000);
        }
        return String.format("%.0f", value);
    }

    private String formatNumber(int value) {
        return currencyFormat.format(value);
    }

    @SuppressWarnings("rawtypes")
    private int getInt(Map map, String key) {
        if (map == null) return 0;
        Object value = map.get(key);
        return value == null ? 0 : ((Number) value).intValue();
    }

    @SuppressWarnings("rawtypes")
    private double getDouble(Map map, String key) {
        if (map == null) return 0;
        Object value = map.get(key);
        return value == null ? 0 : ((Number) value).doubleValue();
    }

    // =====================================================
    // CUSTOM VECTOR ICONS (GRAPHICS2D)
    // =====================================================
    private JComponent createVectorIcon(String type, Color color, int size) {
        JComponent icon = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                int s = size;
                switch (type) {
                    case "chart": {
                        int pad = Math.max(2, Math.round(s * 0.14f));
                        int base = s - pad;
                        int w = Math.max(3, Math.round(s * 0.16f));
                        int gap = Math.max(2, Math.round(s * 0.12f));
                        int x1 = pad + 1;
                        int x2 = x1 + w + gap;
                        int x3 = x2 + w + gap;
                        g2.drawLine(pad, base, s - pad, base);
                        g2.drawRoundRect(x1, base - Math.round(s * 0.34f), w, Math.round(s * 0.34f), 2, 2);
                        g2.drawRoundRect(x2, base - Math.round(s * 0.62f), w, Math.round(s * 0.62f), 2, 2);
                        g2.drawRoundRect(x3, pad + 1, w, base - pad - 1, 2, 2);
                        break;
                    }

                    case "revenue":
                        g2.drawOval(1, 1, s - 3, s - 3);
                        g2.drawLine(s / 2, 4, s / 2, s - 4);
                        g2.drawArc(4, 4, s - 9, (s - 8) / 2, 40, 230);
                        g2.drawArc(4, s / 2, s - 9, (s - 8) / 2, -140, 230);
                        break;

                    case "ticket":
                        g2.drawRoundRect(1, 3, s - 3, s - 7, 4, 4);
                        g2.drawLine(s / 2 + 1, 4, s / 2 + 1, s - 5);
                        break;

                    case "invoice":
                        g2.drawRoundRect(2, 1, s - 5, s - 3, 3, 3);
                        g2.drawLine(5, 5, s - 6, 5);
                        g2.drawLine(5, 8, s - 6, 8);
                        g2.drawLine(5, 11, s - 8, 11);
                        break;

                    case "combo":
                        g2.drawLine(s / 2 + 2, 1, s / 2, 4);
                        g2.drawLine(3, 4, s - 4, 4);
                        g2.drawLine(4, 4, 5, s - 2);
                        g2.drawLine(s - 5, 4, s - 6, s - 2);
                        g2.drawLine(5, s - 2, s - 6, s - 2);
                        break;

                    case "calendar":
                        g2.drawRoundRect(1, 2, s - 3, s - 4, 3, 3);
                        g2.drawLine(1, 6, s - 2, 6);
                        g2.drawLine(4, 1, 4, 4);
                        g2.drawLine(s - 5, 1, s - 5, 4);
                        break;

                    case "trend":
                        g2.drawPolyline(
                                new int[]{1, s / 2 - 1, s / 2 + 2, s - 2},
                                new int[]{s - 3, s / 2 + 1, s / 2 + 3, 3},
                                4);
                        g2.drawLine(s - 6, 3, s - 2, 3);
                        g2.drawLine(s - 2, 3, s - 2, 7);
                        break;

                    case "avg":
                        g2.drawLine(1, s / 2, s - 2, s / 2);
                        g2.drawLine(4, 3, 4, s - 3);
                        g2.drawLine(s - 5, 3, s - 5, s - 3);
                        break;

                    case "showtime":
                        g2.drawOval(1, 1, s - 3, s - 3);
                        g2.drawLine(s / 2, 4, s / 2, s / 2);
                        g2.drawLine(s / 2, s / 2, s - 4, s / 2 + 2);
                        break;

                    case "room":
                        g2.drawRoundRect(1, 2, s - 3, s - 6, 3, 3);
                        g2.drawLine(4, s - 2, s - 5, s - 2);
                        break;

                    case "seat":
                        g2.drawRoundRect(3, 2, s - 7, s - 6, 3, 3);
                        g2.drawLine(2, s - 4, s - 3, s - 4);
                        g2.drawLine(4, s - 4, 4, s - 1);
                        g2.drawLine(s - 5, s - 4, s - 5, s - 1);
                        break;
                }
                g2.dispose();
            }
        };
        icon.setPreferredSize(new Dimension(size, size));
        icon.setOpaque(false);
        return icon;
    }

    // =====================================================
    // DASHBOARD CARD (GLOW + HOVER + BOTTOM ACCENT BAR)
    // =====================================================
    private class DashboardCard extends JPanel {
        private final int radius;
        private final Color baseBg;
        private final Color baseBorder;
        private final Color glowAccent;
        private final Color bottomAccent;
        private boolean hovered = false;

        public DashboardCard(
                int radius,
                Color baseBg,
                Color baseBorder,
                Color glowAccent,
                Color bottomAccent) {
            this.radius = radius;
            this.baseBg = baseBg;
            this.baseBorder = baseBorder;
            this.glowAccent = glowAccent;
            this.bottomAccent = bottomAccent;
            setOpaque(false);
        }

        public void setHovered(boolean hovered) {
            this.hovered = hovered;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            Color fill = hovered ? CARD_HOVER : baseBg;
            Color stroke = hovered
                    ? (bottomAccent != null ? bottomAccent : BORDER_LIGHT)
                    : baseBorder;

            RoundRectangle2D shape = new RoundRectangle2D.Float(0, 0, w - 1, h - 1, radius, radius);
            g2.setColor(fill);
            g2.fill(shape);

            Shape oldClip = g2.getClip();
            g2.setClip(shape);

            // Ánh sáng tỏa nhẹ ở góc icon
            if (glowAccent != null) {
                float[] dist = {0.0f, 1.0f};
                Color[] colors = {
                        new Color(glowAccent.getRed(), glowAccent.getGreen(), glowAccent.getBlue(), hovered ? 52 : 34),
                        new Color(glowAccent.getRed(), glowAccent.getGreen(), glowAccent.getBlue(), 0)
                };
                RadialGradientPaint rgp = new RadialGradientPaint(
                        new Point2D.Float(w - 30, 30), 105f, dist, colors);
                g2.setPaint(rgp);
                g2.fillRect(0, 0, w, h);
            }

            // Thanh nhấn phát sáng dưới đáy thẻ khi hover
            if (bottomAccent != null && hovered) {
                GradientPaint bottomGp = new GradientPaint(
                        0, 0, new Color(bottomAccent.getRed(), bottomAccent.getGreen(), bottomAccent.getBlue(), 0),
                        w / 2f, 0, bottomAccent,
                        true);
                g2.setPaint(bottomGp);
                g2.fillRect(0, h - 3, w, 3);
            }

            g2.setClip(oldClip);

            if (stroke != null && !fill.equals(stroke)) {
                g2.setColor(stroke);
                g2.draw(shape);
            }

            if (baseBorder != null && !baseBg.equals(baseBorder)) {
                g2.setColor(new Color(255, 255, 255, 14));
                g2.drawLine(radius, 1, w - radius, 1);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    // =====================================================
    // CUSTOM GRADIENT PROGRESS BAR
    // =====================================================
    private class GradientProgressBar extends JPanel {
        private int value = 0;
        private final Color startColor;
        private final Color endColor;

        public GradientProgressBar(Color startColor, Color endColor) {
            this.startColor = startColor;
            this.endColor = endColor;
            setOpaque(false);
        }

        public void setValue(int value) {
            this.value = Math.max(0, Math.min(100, value));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(CARD2);
            g2.fillRoundRect(0, 0, w, h, h, h);

            if (value > 0) {
                int fillW = Math.max(h, (int) (w * (value / 100.0)));
                GradientPaint gp = new GradientPaint(0, 0, startColor, fillW, 0, endColor);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, fillW, h, h, h);
            }

            g2.dispose();
        }
    }

    // =====================================================
    // CIRCULAR DONUT GAUGE
    // =====================================================
    private class CircularGauge extends JPanel {
        private double percentage = 0;
        private final Color startColor;
        private final Color endColor;

        public CircularGauge(Color startColor, Color endColor) {
            this.startColor = startColor;
            this.endColor = endColor;
            setOpaque(false);
        }

        public void setPercentage(double percentage) {
            this.percentage = Math.max(0, Math.min(100, percentage));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

            int size = Math.min(getWidth(), getHeight());
            int stroke = 7;
            int pad = stroke / 2 + 2;
            int arcSize = size - pad * 2;

            g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(BORDER);
            g2.drawArc(pad, pad, arcSize, arcSize, 0, 360);

            if (percentage > 0) {
                int angle = (int) Math.round(-360.0 * (percentage / 100.0));
                GradientPaint gp = new GradientPaint(0, 0, endColor, size, size, startColor);
                g2.setPaint(gp);
                g2.drawArc(pad, pad, arcSize, arcSize, 90, angle);
            }

            String text = String.format("%.1f%%", percentage);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
            g2.setColor(TEXT);
            FontMetrics fm = g2.getFontMetrics();
            int tx = (getWidth() - fm.stringWidth(text)) / 2;
            int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(text, tx, ty);

            g2.dispose();
        }
    }

    // =====================================================
    // DARK SCROLLBAR
    // =====================================================
    private class DarkScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(55, 59, 68);
            trackColor = BG;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return createZeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return createZeroButton();
        }

        private JButton createZeroButton() {
            JButton button = new JButton();
            button.setPreferredSize(new Dimension(0, 0));
            button.setMinimumSize(new Dimension(0, 0));
            button.setMaximumSize(new Dimension(0, 0));
            button.setOpaque(false);
            button.setBorder(null);
            return button;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            g.setColor(BG);
            g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) return;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            g2.fillRoundRect(
                    thumbBounds.x + 1,
                    thumbBounds.y + 2,
                    thumbBounds.width - 2,
                    thumbBounds.height - 4,
                    8,
                    8);
            g2.dispose();
        }
    }

    // =====================================================
    // REVENUE CHART (SMOOTH SPLINE + AVG LINE + PEAK + RICH TOOLTIP)
    // =====================================================
    @SuppressWarnings("rawtypes")
    private class RevenueChart extends JPanel {

        private List data;
        private double avgValue = 0;
        private int peakIndex = -1;
        private int hoveredIndex = -1;
        private int[] cachedX;
        private int[] cachedY;

        public RevenueChart() {
            setOpaque(false);
            setPreferredSize(new Dimension(900, 290));

            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    if (cachedX == null || cachedX.length == 0) return;

                    int nearest = -1;
                    int minDist = 28;

                    for (int i = 0; i < cachedX.length; i++) {
                        int dist = Math.abs(e.getX() - cachedX[i]);
                        if (dist < minDist) {
                            minDist = dist;
                            nearest = i;
                        }
                    }

                    if (nearest != hoveredIndex) {
                        hoveredIndex = nearest;
                        setCursor(hoveredIndex != -1
                                ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                                : Cursor.getDefaultCursor());
                        repaint();
                    }
                }
            });

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseExited(MouseEvent e) {
                    if (hoveredIndex != -1) {
                        hoveredIndex = -1;
                        setCursor(Cursor.getDefaultCursor());
                        repaint();
                    }
                }
            });
        }

        public void setData(List data, double avgValue, int peakIndex) {
            this.data = data;
            this.avgValue = avgValue;
            this.peakIndex = peakIndex;
            this.hoveredIndex = -1;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

            int width = getWidth();
            int height = getHeight();

            int left = 68;
            int right = 34;
            int top = 28;
            int bottom = 42;

            int chartWidth = width - left - right;
            int chartHeight = height - top - bottom;
            int baseY = top + chartHeight;

            if (data == null || data.isEmpty()) {
                cachedX = null;
                cachedY = null;
                g2.setColor(MUTED);
                g2.setFont(new Font("Segoe UI", Font.ITALIC, 13));
                String emptyMsg = "Chưa có dữ liệu doanh thu trong khoảng thời gian này";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(emptyMsg, (width - fm.stringWidth(emptyMsg)) / 2, height / 2);
                g2.dispose();
                return;
            }

            double max = 0;
            for (Object item : data) {
                Map row = (Map) item;
                double value = getDouble(row, "doanhThu");
                if (value > max) max = value;
            }
            if (max <= 0) max = 1;

            Stroke dashedGrid = new BasicStroke(
                    1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                    10f, new float[]{4f, 4f}, 0f);

            // Lưới ngang & nhãn trục Y
            for (int i = 0; i <= 4; i++) {
                int y = top + chartHeight * i / 4;

                g2.setStroke(i == 4 ? new BasicStroke(1f) : dashedGrid);
                g2.setColor(BORDER);
                g2.drawLine(left, y, width - right, y);

                double value = max * (4 - i) / 4.0;
                String text = formatShortMoney(value);

                g2.setColor(MUTED);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(text, left - fm.stringWidth(text) - 10, y + 4);
            }

            // Đường tham chiếu Trung Bình (TB)
            if (avgValue > 0 && avgValue <= max) {
                int avgY = baseY - (int) (avgValue / max * chartHeight);
                g2.setStroke(new BasicStroke(
                        1.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                        10f, new float[]{6f, 4f}, 0f));
                g2.setColor(new Color(BLUE.getRed(), BLUE.getGreen(), BLUE.getBlue(), 160));
                g2.drawLine(left, avgY, width - right, avgY);

                // Nhãn "TB" ở đầu phải đường trung bình
                g2.setColor(new Color(BLUE.getRed(), BLUE.getGreen(), BLUE.getBlue(), 40));
                g2.fillRoundRect(width - right + 4, avgY - 9, 24, 18, 6, 6);
                g2.setColor(BLUE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                g2.drawString("TB", width - right + 9, avgY + 4);
            }

            int count = data.size();
            int pointGap = count > 1 ? chartWidth / (count - 1) : 0;

            cachedX = new int[count];
            cachedY = new int[count];

            for (int i = 0; i < count; i++) {
                Map row = (Map) data.get(i);
                double value = getDouble(row, "doanhThu");
                cachedX[i] = count == 1 ? left + chartWidth / 2 : left + i * pointGap;
                cachedY[i] = baseY - (int) (value / max * chartHeight);
            }

            // Đường cong Cubic Spline & vùng Gradient dưới đường cong
            if (count >= 2) {
                Path2D.Double curvePath = buildSmoothCurve(cachedX, cachedY, top, baseY);

                Path2D.Double areaPath = (Path2D.Double) curvePath.clone();
                areaPath.lineTo(cachedX[count - 1], baseY);
                areaPath.lineTo(cachedX[0], baseY);
                areaPath.closePath();

                GradientPaint areaGrad = new GradientPaint(
                        0, top, new Color(216, 82, 92, 85),
                        0, baseY, new Color(216, 82, 92, 0));
                g2.setPaint(areaGrad);
                g2.fill(areaPath);

                g2.setColor(new Color(216, 82, 92, 48));
                g2.setStroke(new BasicStroke(6.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(curvePath);

                g2.setColor(RED_LIGHT);
                g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(curvePath);
            } else {
                g2.setStroke(dashedGrid);
                g2.setColor(new Color(216, 82, 92, 95));
                g2.drawLine(left, cachedY[0], width - right, cachedY[0]);
            }

            // Vẽ các nút điểm (làm nổi bật cả điểm Đỉnh và điểm Hover)
            for (int i = 0; i < count; i++) {
                boolean isHovered = (i == hoveredIndex);
                boolean isPeak = (i == peakIndex && max > 0);

                if (isHovered) {
                    g2.setStroke(dashedGrid);
                    g2.setColor(new Color(216, 82, 92, 150));
                    g2.drawLine(cachedX[i], top, cachedX[i], baseY);

                    g2.setColor(new Color(216, 82, 92, 65));
                    g2.fillOval(cachedX[i] - 11, cachedY[i] - 11, 22, 22);
                } else if (isPeak) {
                    g2.setColor(new Color(GOLD.getRed(), GOLD.getGreen(), GOLD.getBlue(), 55));
                    g2.fillOval(cachedX[i] - 9, cachedY[i] - 9, 18, 18);
                }

                int outerR = isHovered ? 6 : (isPeak ? 5 : 4);
                int innerR = isHovered ? 3 : (isPeak ? 3 : 2);

                g2.setColor(CARD);
                g2.fillOval(cachedX[i] - outerR, cachedY[i] - outerR, outerR * 2, outerR * 2);

                g2.setColor(isHovered ? TEXT : (isPeak ? GOLD : RED_LIGHT));
                g2.fillOval(cachedX[i] - innerR, cachedY[i] - innerR, innerR * 2, innerR * 2);
            }

            // Nhãn ngày trục X
            g2.setColor(MUTED);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            int maxLabels = 8;
            int step = Math.max(1, count / maxLabels);

            for (int i = 0; i < count; i += step) {
                drawXLabel(g2, i, cachedX[i], baseY + 22);
            }
            if (count > 1 && (count - 1) % step != 0) {
                drawXLabel(g2, count - 1, cachedX[count - 1], baseY + 22);
            }

            // Tooltip nổi chi tiết khi rê chuột
            if (hoveredIndex >= 0 && hoveredIndex < count) {
                drawTooltip(g2, hoveredIndex, cachedX[hoveredIndex], cachedY[hoveredIndex], width);
            }

            g2.dispose();
        }

        private Path2D.Double buildSmoothCurve(int[] xs, int[] ys, int minY, int maxY) {
            Path2D.Double path = new Path2D.Double();
            path.moveTo(xs[0], ys[0]);

            int n = xs.length;
            for (int i = 0; i < n - 1; i++) {
                double x0 = i > 0 ? xs[i - 1] : xs[i];
                double y0 = i > 0 ? ys[i - 1] : ys[i];
                double x1 = xs[i];
                double y1 = ys[i];
                double x2 = xs[i + 1];
                double y2 = ys[i + 1];
                double x3 = i + 2 < n ? xs[i + 2] : x2;
                double y3 = i + 2 < n ? ys[i + 2] : y2;

                double cp1x = x1 + (x2 - x0) / 6.0;
                double cp1y = clamp(y1 + (y2 - y0) / 6.0, minY, maxY);
                double cp2x = x2 - (x3 - x1) / 6.0;
                double cp2y = clamp(y2 - (y3 - y1) / 6.0, minY, maxY);

                path.curveTo(cp1x, cp1y, cp2x, cp2y, x2, y2);
            }
            return path;
        }

        private double clamp(double val, double min, double max) {
            return Math.max(min, Math.min(max, val));
        }

        private void drawXLabel(Graphics2D g2, int index, int x, int y) {
            Map row = (Map) data.get(index);
            Object dateObject = row.get("ngay");
            if (dateObject instanceof java.util.Date) {
                String dateText = dateFormat.format(dateObject);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(dateText, x - fm.stringWidth(dateText) / 2, y);
            }
        }

        private void drawTooltip(Graphics2D g2, int index, int px, int py, int panelWidth) {
            Map row = (Map) data.get(index);
            double rev = getDouble(row, "doanhThu");
            Object dateObj = row.get("ngay");

            String dateStr = (dateObj instanceof java.util.Date)
                    ? "Ngày " + fullDateFormat.format(dateObj)
                    : "Doanh thu ngày";
            String valStr = formatMoney(rev);

            String diffStr = "";
            Color diffColor = MUTED;
            if (avgValue > 0) {
                double diffPct = ((rev - avgValue) / avgValue) * 100.0;
                if (diffPct >= 0) {
                    diffStr = String.format("+%.1f%% so với TB", diffPct);
                    diffColor = GREEN;
                } else {
                    diffStr = String.format("%.1f%% so với TB", diffPct);
                    diffColor = ORANGE;
                }
            }

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            FontMetrics fmSub = g2.getFontMetrics();
            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
            FontMetrics fmVal = g2.getFontMetrics();

            int contentW = Math.max(fmSub.stringWidth(dateStr), fmVal.stringWidth(valStr));
            if (!diffStr.isEmpty()) {
                contentW = Math.max(contentW, fmSub.stringWidth(diffStr));
            }

            int boxW = contentW + 30;
            int boxH = diffStr.isEmpty() ? 48 : 64;

            int bx = px - boxW / 2;
            bx = Math.max(10, Math.min(panelWidth - boxW - 10, bx));
            int by = py - boxH - 16;
            if (by < 6) {
                by = py + 16;
            }

            g2.setColor(new Color(0, 0, 0, 125));
            g2.fillRoundRect(bx + 2, by + 4, boxW, boxH, 10, 10);

            g2.setColor(CARD2);
            g2.fillRoundRect(bx, by, boxW, boxH, 10, 10);

            g2.setStroke(new BasicStroke(1f));
            g2.setColor(RED_LIGHT);
            g2.drawRoundRect(bx, by, boxW, boxH, 10, 10);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.setColor(MUTED);
            g2.drawString(dateStr, bx + 12, by + 18);

            g2.setColor(RED_LIGHT);
            g2.fillOval(bx + 12, by + 29, 7, 7);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
            g2.setColor(TEXT);
            g2.drawString(valStr, bx + 24, by + 37);

            if (!diffStr.isEmpty()) {
                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                g2.setColor(diffColor);
                g2.drawString(diffStr, bx + 12, by + 54);
            }
        }
    }
}