package Frontend;

import Backend.SuatChieu;
import Backend.SuatChieuService;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SuatChieuPanel extends JPanel {

    // ==================================================
    // BẢNG MÀU ĐỒNG BỘ VỚI HỆ THỐNG
    // ==================================================
    private final Color BG = new Color(15, 18, 30);
    private final Color CARD = new Color(25, 30, 46);
    private final Color CARD_HOVER = new Color(32, 39, 59);
    private final Color TABLE_BG = new Color(29, 35, 52);
    private final Color TABLE_ALT = new Color(25, 31, 47);
    private final Color HEADER_BG = new Color(34, 40, 58);

    private final Color RED = new Color(229, 43, 67);
    private final Color BLUE = new Color(49, 145, 220);
    private final Color GREEN = new Color(20, 180, 130);
    private final Color YELLOW = new Color(235, 170, 45);
    private final Color MUTED_BTN = new Color(65, 75, 98);

    private final Color TEXT = new Color(240, 243, 250);
    private final Color MUTED = new Color(155, 166, 190);
    private final Color BORDER = new Color(48, 56, 76);
    private final Color BORDER_LIGHT = new Color(72, 84, 114);

    private final SuatChieuService service = new SuatChieuService();

    private JTable table;
    private DefaultTableModel model;

    private SearchTextField txtSearch;

    private JLabel lblTotal;
    private JLabel lblTotalSub;
    private JLabel lblToday;
    private JLabel lblTodaySub;
    private JLabel lblMovies;
    private JLabel lblMoviesSub;
    private JLabel lblCountBadge;

    private JButton btnAdd;
    private JButton btnEdit;
    private JButton btnDelete;
    private JButton btnSearch;
    private JButton btnRefresh;

    private int selectedId = -1;

    public SuatChieuPanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(BG);

        initUI();
        loadData();
    }

    // ==================================================
    // KHỞI TẠO GIAO DIỆN CHÍNH
    // ==================================================
    private void initUI() {
        JPanel main = new JPanel(new BorderLayout(0, 18));
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(20, 24, 22, 24));

        // 1. HEADER ĐỒNG BỘ PHONG CÁCH MỚI
        JPanel header = new JPanel(new BorderLayout(16, 0)) {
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
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(2, 2, 16, 2));

        // Cụm trái: Squircle Icon + Tiêu đề + Mô tả
        JPanel headerLeft = new JPanel(new BorderLayout(16, 0));
        headerLeft.setOpaque(false);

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
                        w, h, new Color(BLUE.getRed(), BLUE.getGreen(), BLUE.getBlue(), 26)
                );
                g2.setPaint(fill);
                g2.fillRoundRect(0, 0, w, h, 14, 14);

                GradientPaint stroke = new GradientPaint(
                        0, 0, new Color(RED.getRed(), RED.getGreen(), RED.getBlue(), 150),
                        w, h, new Color(BLUE.getRed(), BLUE.getGreen(), BLUE.getBlue(), 95)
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
                new VectorIcon("ticket", TEXT, 22).paintIcon(this, g, 0, 0);
            }
        };
        iconComp.setPreferredSize(new Dimension(22, 22));
        iconComp.setOpaque(false);
        heroIcon.add(iconComp);

        JPanel iconWrap = new JPanel(new GridBagLayout());
        iconWrap.setOpaque(false);
        iconWrap.add(heroIcon);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);

        JLabel lblTitle = new JLabel("QUẢN LÝ SUẤT CHIẾU");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(TEXT);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSubtitle = new JLabel("Quản lý lịch chiếu phim, phòng chiếu, khung giờ và giá vé");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubtitle.setForeground(MUTED);
        lblSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        titlePanel.add(lblTitle);
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(lblSubtitle);

        JPanel textWrap = new JPanel(new GridBagLayout());
        textWrap.setOpaque(false);
        GridBagConstraints tGbc = new GridBagConstraints();
        tGbc.gridx = 0;
        tGbc.gridy = 0;
        tGbc.weightx = 1.0;
        tGbc.fill = GridBagConstraints.HORIZONTAL;
        tGbc.anchor = GridBagConstraints.WEST;
        textWrap.add(titlePanel, tGbc);

        headerLeft.add(iconWrap, BorderLayout.WEST);
        headerLeft.add(textWrap, BorderLayout.CENTER);

        // Cụm phải: Nút Thêm suất chiếu nổi khối
        btnAdd = createElevatedAddButton("Thêm suất chiếu");

        JPanel headerRight = new JPanel(new GridBagLayout());
        headerRight.setOpaque(false);
        headerRight.add(btnAdd);

        header.add(headerLeft, BorderLayout.CENTER);
        header.add(headerRight, BorderLayout.EAST);

        // 2. STATISTICS CARDS
        JPanel statistics = new JPanel(new GridLayout(1, 3, 16, 0));
        statistics.setOpaque(false);

        lblTotal = new JLabel("0");
        lblTotalSub = new JLabel("0 suất đang mở bán");

        lblToday = new JLabel("0");
        lblTodaySub = new JLabel("Ngày " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));

        lblMovies = new JLabel("0");
        lblMoviesSub = new JLabel("Trên 0 phòng chiếu");

        statistics.add(createStatCard("TỔNG SUẤT CHIẾU", lblTotal, lblTotalSub, BLUE, "film"));
        statistics.add(createStatCard("SUẤT CHIẾU HÔM NAY", lblToday, lblTodaySub, GREEN, "calendar"));
        statistics.add(createStatCard("SỐ PHIM ĐƯỢC LÊN LỊCH", lblMovies, lblMoviesSub, YELLOW, "movie"));

        // 3. SEARCH & FILTER TOOLBAR
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);

        txtSearch = new SearchTextField("Tìm kiếm theo tên phim, phòng chiếu hoặc trạng thái...");
        txtSearch.setPreferredSize(new Dimension(300, 40));

        btnSearch = createModernButton("Tìm kiếm", BLUE, "search");
        btnRefresh = createModernButton("Làm mới", MUTED_BTN, "refresh");

        JPanel searchButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchButtons.setOpaque(false);
        searchButtons.add(btnSearch);
        searchButtons.add(btnRefresh);

        toolbar.add(txtSearch, BorderLayout.CENTER);
        toolbar.add(searchButtons, BorderLayout.EAST);

        // 4. TABLE
        String[] columns = {
                "Mã suất",
                "Tên phim",
                "Phòng chiếu",
                "Ngày chiếu",
                "Giờ bắt đầu",
                "Giờ kết thúc",
                "Giá vé",
                "Trạng thái"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        styleTable();

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new LineBorder(BORDER, 1));
        scrollPane.getViewport().setBackground(TABLE_BG);
        scrollPane.setBackground(TABLE_BG);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        scrollPane.getHorizontalScrollBar().setUI(new DarkScrollBarUI());
        scrollPane.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 8));

        JPanel corner = new JPanel();
        corner.setBackground(HEADER_BG);
        scrollPane.setCorner(ScrollPaneConstants.UPPER_RIGHT_CORNER, corner);

        // 5. BOTTOM ACTION BAR
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(4, 0, 0, 0));

        JPanel hintLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        hintLeft.setOpaque(false);

        lblCountBadge = new JLabel("0 bản ghi");
        lblCountBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblCountBadge.setForeground(BLUE);

        JLabel lblHint = new JLabel("•  Nhấp đúp vào dòng bất kỳ để chỉnh sửa nhanh");
        lblHint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblHint.setForeground(MUTED);

        hintLeft.add(lblCountBadge);
        hintLeft.add(lblHint);

        btnEdit = createModernButton("Sửa suất chiếu", BLUE, "edit");
        btnDelete = createModernButton("Xóa suất chiếu", RED, "delete");

        JPanel actionButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionButtons.setOpaque(false);
        actionButtons.add(btnEdit);
        actionButtons.add(btnDelete);

        bottom.add(hintLeft, BorderLayout.WEST);
        bottom.add(actionButtons, BorderLayout.EAST);

        // 6. TABLE CARD CONTAINER
        RoundedCard tableCard = new RoundedCard(14, CARD, BORDER, null);
        tableCard.setLayout(new BorderLayout(0, 14));
        tableCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        tableCard.add(toolbar, BorderLayout.NORTH);
        tableCard.add(scrollPane, BorderLayout.CENTER);
        tableCard.add(bottom, BorderLayout.SOUTH);

        // CENTER WRAPPER
        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);
        center.add(statistics, BorderLayout.NORTH);
        center.add(tableCard, BorderLayout.CENTER);

        main.add(header, BorderLayout.NORTH);
        main.add(center, BorderLayout.CENTER);

        add(main, BorderLayout.CENTER);

        // EVENTS
        btnAdd.addActionListener(e -> addShowtime());
        btnEdit.addActionListener(e -> editShowtime());
        btnDelete.addActionListener(e -> deleteShowtime());
        btnSearch.addActionListener(e -> searchShowtime());

        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            selectedId = -1;
            loadData();
        });

        txtSearch.addActionListener(e -> searchShowtime());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    int modelRow = table.convertRowIndexToModel(row);
                    String rawId = model.getValueAt(modelRow, 0).toString().replace("#", "").trim();
                    selectedId = Integer.parseInt(rawId);
                } else {
                    selectedId = -1;
                }
            }
        });

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    editShowtime();
                }
            }
        });
    }

    // ==================================================
    // THẺ THỐNG KÊ HIỆN ĐẠI
    // ==================================================
    private JPanel createStatCard(
            String title,
            JLabel value,
            JLabel subLabel,
            Color accent,
            String iconType) {

        RoundedCard card = new RoundedCard(14, CARD, BORDER, accent);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(16, 20, 16, 18));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTitle.setForeground(MUTED);

        JPanel iconBadge = createIconBadge(iconType, accent, 36, 17);

        top.add(lblTitle, BorderLayout.WEST);
        top.add(iconBadge, BorderLayout.EAST);

        value.setFont(new Font("Segoe UI", Font.BOLD, 26));
        value.setForeground(TEXT);
        value.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel subRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        subRow.setOpaque(false);
        subRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel dot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(accent);
                g2.fillOval(0, 4, 6, 6);
                g2.dispose();
            }
        };
        dot.setOpaque(false);
        dot.setPreferredSize(new Dimension(11, 14));

        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subLabel.setForeground(MUTED);

        subRow.add(dot);
        subRow.add(subLabel);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);
        body.add(value);
        body.add(Box.createVerticalStrut(6));
        body.add(subRow);

        card.add(top, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);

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
        iconBadge.add(createVectorIcon(iconType, accent, iconSize));
        return iconBadge;
    }

    // ==================================================
    // STYLE TABLE & CUSTOM CELL RENDERERS
    // ==================================================
    private void styleTable() {
        table.setBackground(TABLE_BG);
        table.setForeground(TEXT);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(44);

        table.setGridColor(new Color(BORDER.getRed(), BORDER.getGreen(), BORDER.getBlue(), 140));
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);

        table.setSelectionBackground(new Color(91, 43, 65));
        table.setSelectionForeground(Color.WHITE);

        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(0, 42));
        header.setBackground(HEADER_BG);
        header.setForeground(TEXT);
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setReorderingAllowed(false);

        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {

                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                label.setOpaque(true);
                label.setBackground(HEADER_BG);
                label.setForeground(MUTED);
                label.setFont(new Font("Segoe UI", Font.BOLD, 11));
                label.setText(value != null ? value.toString().toUpperCase() : "");

                if (column == 1) {
                    label.setHorizontalAlignment(SwingConstants.LEFT);
                    label.setBorder(new CompoundBorder(
                            new MatteBorder(0, 0, 1, 0, BORDER),
                            new EmptyBorder(0, 14, 0, 8)));
                } else {
                    label.setHorizontalAlignment(SwingConstants.CENTER);
                    label.setBorder(new MatteBorder(0, 0, 1, 0, BORDER));
                }

                return label;
            }
        });

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {

                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                label.setOpaque(true);

                if (isSelected) {
                    label.setBackground(table.getSelectionBackground());
                    label.setForeground(Color.WHITE);
                } else {
                    label.setBackground(row % 2 == 0 ? TABLE_BG : TABLE_ALT);
                    label.setForeground(TEXT);
                }

                if (column == 0) {
                    label.setHorizontalAlignment(SwingConstants.CENTER);
                    label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                    if (!isSelected) label.setForeground(MUTED);
                    label.setBorder(new EmptyBorder(0, 6, 0, 6));
                } else if (column == 1) {
                    label.setHorizontalAlignment(SwingConstants.LEFT);
                    label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                    label.setBorder(new EmptyBorder(0, 14, 0, 8));
                } else if (column == 4) {
                    label.setHorizontalAlignment(SwingConstants.CENTER);
                    label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                    if (!isSelected) label.setForeground(BLUE);
                    label.setBorder(new EmptyBorder(0, 6, 0, 6));
                } else if (column == 6) {
                    label.setHorizontalAlignment(SwingConstants.CENTER);
                    label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                    if (!isSelected) label.setForeground(YELLOW);
                    label.setBorder(new EmptyBorder(0, 6, 0, 6));
                } else {
                    label.setHorizontalAlignment(SwingConstants.CENTER);
                    label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                    label.setBorder(new EmptyBorder(0, 6, 0, 6));
                }

                return label;
            }
        };

        for (int i = 0; i < table.getColumnCount() - 1; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }

        table.getColumnModel().getColumn(7).setCellRenderer(new StatusBadgeRenderer());

        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(230);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
        table.getColumnModel().getColumn(3).setPreferredWidth(115);
        table.getColumnModel().getColumn(4).setPreferredWidth(105);
        table.getColumnModel().getColumn(5).setPreferredWidth(105);
        table.getColumnModel().getColumn(6).setPreferredWidth(125);
        table.getColumnModel().getColumn(7).setPreferredWidth(140);
    }

    // ==================================================
    // STATUS BADGE RENDERER TRONG BẢNG
    // ==================================================
    private class StatusBadgeRenderer extends JPanel implements TableCellRenderer {
        private String statusText = "";
        private Color badgeColor = GREEN;
        private boolean selected = false;
        private Color rowBg = TABLE_BG;

        public StatusBadgeRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {

            this.statusText = value != null ? value.toString() : "";
            this.selected = isSelected;
            this.rowBg = isSelected
                    ? table.getSelectionBackground()
                    : (row % 2 == 0 ? TABLE_BG : TABLE_ALT);

            setBackground(rowBg);
            this.badgeColor = resolveStatusColor(statusText);

            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (statusText.isEmpty()) return;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            FontMetrics fm = g2.getFontMetrics();

            int pillW = fm.stringWidth(statusText) + 28;
            int pillH = 26;
            int px = (getWidth() - pillW) / 2;
            int py = (getHeight() - pillH) / 2;

            Color c = selected ? Color.WHITE : badgeColor;

            g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), selected ? 45 : 28));
            g2.fillRoundRect(px, py, pillW, pillH, pillH, pillH);

            g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), selected ? 180 : 110));
            g2.drawRoundRect(px, py, pillW - 1, pillH - 1, pillH, pillH);

            g2.setColor(c);
            g2.fillOval(px + 10, py + (pillH - 6) / 2, 6, 6);

            g2.setColor(selected ? Color.WHITE : badgeColor);
            int tx = px + 21;
            int ty = py + (pillH - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(statusText, tx, ty);

            g2.dispose();
        }
    }

    private Color resolveStatusColor(String status) {
        if (status == null) return MUTED;
        String lower = status.toLowerCase();
        if (lower.contains("mở bán")) return GREEN;
        if (lower.contains("đang chiếu")) return BLUE;
        if (lower.contains("hủy")) return RED;
        return MUTED;
    }

    // ==================================================
    // TẠO BUTTON BO GÓC CÓ ICON & HOVER
    // ==================================================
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
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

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

    private JButton createModernButton(String text, Color baseColor, String iconType) {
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
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                Color fill = hovered ? brighten(baseColor, 0.14f) : baseColor;
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, w, h, 10, 10);

                g2.setColor(new Color(255, 255, 255, 38));
                g2.drawLine(5, 1, w - 6, 1);

                g2.dispose();
                super.paintComponent(g);
            }
        };

        button.setUI(new BasicButtonUI());
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(baseColor);
        button.setIcon(new VectorIcon(iconType, Color.WHITE, 14));
        button.setIconTextGap(8);

        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        button.setBorder(new EmptyBorder(9, 16, 9, 18));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private Color brighten(Color c, float factor) {
        int r = Math.min(255, (int) (c.getRed() + (255 - c.getRed()) * factor));
        int g = Math.min(255, (int) (c.getGreen() + (255 - c.getGreen()) * factor));
        int b = Math.min(255, (int) (c.getBlue() + (255 - c.getBlue()) * factor));
        return new Color(r, g, b);
    }

    // ==================================================
    // LOAD DATA & HIỂN THỊ
    // ==================================================
    private void loadData() {
        try {
            List<SuatChieu> list = service.getAll();
            displayData(list);
            updateStatistics(list);
        } catch (Exception e) {
            showError("Không thể tải danh sách suất chiếu.\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void displayData(List<SuatChieu> list) {
        model.setRowCount(0);

        if (list == null) {
            lblCountBadge.setText("0 bản ghi");
            return;
        }

        for (SuatChieu sc : list) {
            model.addRow(new Object[]{
                    "#" + sc.getMaSuatChieu(),
                    sc.getTenPhim(),
                    sc.getTenPhong(),
                    sc.getNgayChieu(),
                    formatTime(sc.getGioBatDau()),
                    formatTime(sc.getGioKetThuc()),
                    String.format("%,.0f VNĐ", sc.getGiaVe()),
                    sc.getTrangThai()
            });
        }

        lblCountBadge.setText("Hiển thị " + list.size() + " suất chiếu");
    }

    private void updateStatistics(List<SuatChieu> list) {
        int total = 0;
        int today = 0;
        int openCount = 0;
        Set<Integer> movies = new HashSet<>();
        Set<Integer> rooms = new HashSet<>();

        if (list != null) {
            total = list.size();
            String now = LocalDate.now().toString();

            for (SuatChieu sc : list) {
                if (now.equals(sc.getNgayChieu())) {
                    today++;
                }
                if (sc.getTrangThai() != null && sc.getTrangThai().toLowerCase().contains("mở bán")) {
                    openCount++;
                }
                movies.add(sc.getMaPhim());
                rooms.add(sc.getMaPhong());
            }
        }

        lblTotal.setText(String.valueOf(total));
        lblTotalSub.setText(openCount + " suất đang mở bán");

        lblToday.setText(String.valueOf(today));
        lblTodaySub.setText("Ngày " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));

        lblMovies.setText(String.valueOf(movies.size()));
        lblMoviesSub.setText("Khai thác trên " + rooms.size() + " phòng chiếu");
    }

    // ==================================================
    // TÌM KIẾM
    // ==================================================
    private void searchShowtime() {
        String keyword = txtSearch.getText().trim();

        try {
            List<SuatChieu> list = keyword.isEmpty()
                    ? service.getAll()
                    : service.search(keyword);

            selectedId = -1;
            displayData(list);
        } catch (Exception e) {
            showError("Không thể tìm kiếm suất chiếu.\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    // ==================================================
    // THÊM / SỬA / XÓA SUẤT CHIẾU
    // ==================================================
    private void addShowtime() {
        SuatChieu sc = showShowtimeDialog(null);

        if (sc == null) {
            return;
        }

        try {
            if (service.insert(sc)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Thêm suất chiếu thành công!",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE
                );
                txtSearch.setText("");
                loadData();
            }
        } catch (Exception e) {
            showError("Không thể thêm suất chiếu!\n" + e.getMessage());
        }
    }

    private void editShowtime() {
        if (selectedId == -1) {
            showWarning("Vui lòng chọn suất chiếu cần sửa!");
            return;
        }

        try {
            SuatChieu old = null;

            for (SuatChieu sc : service.getAll()) {
                if (sc.getMaSuatChieu() == selectedId) {
                    old = sc;
                    break;
                }
            }

            if (old == null) {
                showError("Không tìm thấy suất chiếu!");
                loadData();
                return;
            }

            SuatChieu updated = showShowtimeDialog(old);

            if (updated == null) {
                return;
            }

            updated.setMaSuatChieu(old.getMaSuatChieu());

            if (service.update(updated)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Cập nhật suất chiếu thành công!",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE
                );
                selectedId = -1;
                loadData();
            }
        } catch (Exception e) {
            showError("Không thể cập nhật suất chiếu!\n" + e.getMessage());
        }
    }

    private void deleteShowtime() {
        if (selectedId == -1) {
            showWarning("Vui lòng chọn suất chiếu cần xóa!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn xóa suất chiếu có mã #"
                        + selectedId + " không?\n"
                        + "Thao tác này không thể hoàn tác.",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (service.delete(selectedId)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Xóa suất chiếu thành công!",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE
                );
                selectedId = -1;
                loadData();
            } else {
                showError(
                        "Không thể xóa suất chiếu!\n"
                                + "Suất chiếu có thể đang liên kết với vé đã bán."
                );
            }
        } catch (Exception e) {
            showError("Không thể xóa suất chiếu!\n" + e.getMessage());
        }
    }

    // ==================================================
    // FORM THÊM / SỬA (CHỌN THEO TÊN PHIM & TÊN PHÒNG)
    // ==================================================
    private SuatChieu showShowtimeDialog(SuatChieu old) {
        boolean isEdit = old != null;
        Color modeColor = isEdit ? BLUE : RED;

        // Tải danh sách Phim và Phòng chiếu từ DB
        List<Object[]> phimList;
        List<Object[]> phongList;
        try {
            phimList = service.getDanhSachPhim();
            phongList = service.getDanhSachPhong();
        } catch (Exception e) {
            showError("Không thể tải danh sách phim và phòng chiếu!\n" + e.getMessage());
            return null;
        }

        if (phimList == null || phimList.isEmpty()) {
            showWarning("Chưa có dữ liệu phim trong hệ thống. Vui lòng thêm phim trước!");
            return null;
        }
        if (phongList == null || phongList.isEmpty()) {
            showWarning("Chưa có dữ liệu phòng chiếu. Vui lòng thêm phòng trước!");
            return null;
        }

        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);

        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(255, 255, 255, 18));
                g2.drawLine(1, 1, getWidth() - 2, 1);
                g2.dispose();
            }
        };
        root.setBackground(CARD);
        root.setBorder(new LineBorder(BORDER_LIGHT, 1));

        // --- 1. DIALOG HEADER ---
        JPanel dialogHeader = new JPanel(new BorderLayout(14, 0));
        dialogHeader.setBackground(BG);
        dialogHeader.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, BORDER),
                new EmptyBorder(18, 22, 18, 18)
        ));

        JPanel headerLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        headerLeft.setOpaque(false);

        JPanel headerIcon = createIconBadge(isEdit ? "edit" : "ticket", modeColor, 40, 18);

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);

        JLabel lblDialogTitle = new JLabel(
                isEdit ? "CẬP NHẬT SUẤT CHIẾU #" + old.getMaSuatChieu() : "THÊM SUẤT CHIẾU MỚI");
        lblDialogTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblDialogTitle.setForeground(TEXT);

        JLabel lblDialogSub = new JLabel(isEdit
                ? "Điều chỉnh phim chiếu, phòng chiếu, khung giờ và giá vé"
                : "Chọn phim, phòng chiếu và thiết lập khung giờ phát hành");
        lblDialogSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDialogSub.setForeground(MUTED);

        titleBox.add(lblDialogTitle);
        titleBox.add(Box.createVerticalStrut(3));
        titleBox.add(lblDialogSub);

        headerLeft.add(headerIcon);
        headerLeft.add(titleBox);

        final boolean[] closeHovered = {false};
        JButton btnClose = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(closeHovered[0]
                        ? new Color(RED.getRed(), RED.getGreen(), RED.getBlue(), 42)
                        : CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 9, 9);
                g2.setColor(closeHovered[0] ? RED : BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 9, 9);

                g2.setColor(closeHovered[0] ? RED : MUTED);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                int r = 5;
                g2.drawLine(cx - r, cy - r, cx + r, cy + r);
                g2.drawLine(cx + r, cy - r, cx - r, cy + r);
                g2.dispose();
            }
        };
        btnClose.setPreferredSize(new Dimension(34, 34));
        btnClose.setFocusPainted(false);
        btnClose.setBorderPainted(false);
        btnClose.setContentAreaFilled(false);
        btnClose.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnClose.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                closeHovered[0] = true;
                btnClose.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                closeHovered[0] = false;
                btnClose.repaint();
            }
        });
        btnClose.addActionListener(e -> dialog.dispose());

        JPanel closeWrap = new JPanel(new GridBagLayout());
        closeWrap.setOpaque(false);
        closeWrap.add(btnClose);

        dialogHeader.add(headerLeft, BorderLayout.WEST);
        dialogHeader.add(closeWrap, BorderLayout.EAST);

        // Hỗ trợ kéo thả cửa sổ
        final Point[] dragOffset = {null};
        dialogHeader.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                dragOffset[0] = e.getPoint();
            }
        });
        dialogHeader.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (dragOffset[0] != null) {
                    Point loc = dialog.getLocation();
                    dialog.setLocation(
                            loc.x + e.getX() - dragOffset[0].x,
                            loc.y + e.getY() - dragOffset[0].y
                    );
                }
            }
        });

        // --- 2. DIALOG BODY (3 NHÓM THÔNG TIN) ---
        JComboBox<ComboItem> cbPhim = new JComboBox<>();
        for (Object[] row : phimList) {
            cbPhim.addItem(new ComboItem(((Number) row[0]).intValue(), String.valueOf(row[1])));
        }
        styleEntityComboBox(cbPhim, "movie", modeColor);

        JComboBox<ComboItem> cbPhong = new JComboBox<>();
        for (Object[] row : phongList) {
            cbPhong.addItem(new ComboItem(((Number) row[0]).intValue(), String.valueOf(row[1])));
        }
        styleEntityComboBox(cbPhong, "room", modeColor);

        StyledTextField txtNgay = new StyledTextField("calendar", null, modeColor);
        StyledTextField txtBatDau = new StyledTextField("clock", null, modeColor);
        StyledTextField txtKetThuc = new StyledTextField("clock", null, modeColor);
        StyledTextField txtGiaVe = new StyledTextField("money", "VNĐ", modeColor);

        JComboBox<String> cbStatus = new JComboBox<>(new String[]{
                "Đang mở bán",
                "Đang chiếu",
                "Đã kết thúc",
                "Đã hủy"
        });
        styleStatusComboBox(cbStatus, modeColor);

        if (isEdit) {
            selectComboItemById(cbPhim, old.getMaPhim());
            selectComboItemById(cbPhong, old.getMaPhong());
            txtNgay.setText(old.getNgayChieu());
            txtBatDau.setText(formatTime(old.getGioBatDau()));
            txtKetThuc.setText(formatTime(old.getGioKetThuc()));
            txtGiaVe.setText(String.format("%.0f", old.getGiaVe()));
            cbStatus.setSelectedItem(old.getTrangThai());
        } else {
            txtNgay.setText(LocalDate.now().toString());
            txtBatDau.setText("08:00");
            txtKetThuc.setText("10:00");
            txtGiaVe.setText("75000");
        }

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(CARD);
        body.setBorder(new EmptyBorder(20, 24, 22, 24));

        // NHÓM 1: CHỌN PHIM & PHÒNG CHIẾU (62% / 38%)
        body.add(createFormSectionTitle("CHỌN PHIM & PHÒNG CHIẾU", BLUE));
        body.add(Box.createVerticalStrut(10));

        JPanel row1 = new JPanel(new GridBagLayout());
        row1.setOpaque(false);
        row1.setAlignmentX(Component.LEFT_ALIGNMENT);

        GridBagConstraints r1Gbc = new GridBagConstraints();
        r1Gbc.gridy = 0;
        r1Gbc.fill = GridBagConstraints.HORIZONTAL;

        r1Gbc.gridx = 0;
        r1Gbc.weightx = 0.62;
        r1Gbc.insets = new Insets(0, 0, 0, 12);
        row1.add(createLabeledField("Tên phim", true, null, cbPhim), r1Gbc);

        r1Gbc.gridx = 1;
        r1Gbc.weightx = 0.38;
        r1Gbc.insets = new Insets(0, 0, 0, 0);
        row1.add(createLabeledField("Phòng chiếu", true, null, cbPhong), r1Gbc);

        body.add(row1);
        body.add(Box.createVerticalStrut(18));

        // NHÓM 2: LỊCH CHIẾU & KHUNG GIỜ
        body.add(createFormSectionTitle("LỊCH CHIẾU & KHUNG GIỜ", GREEN));
        body.add(Box.createVerticalStrut(10));

        JPanel row2 = new JPanel(new GridLayout(1, 3, 12, 0));
        row2.setOpaque(false);
        row2.setAlignmentX(Component.LEFT_ALIGNMENT);
        row2.add(createLabeledField("Ngày chiếu", true, "yyyy-MM-dd", txtNgay));
        row2.add(createLabeledField("Giờ bắt đầu", true, "HH:mm", txtBatDau));
        row2.add(createLabeledField("Giờ kết thúc", true, "HH:mm", txtKetThuc));
        body.add(row2);

        body.add(Box.createVerticalStrut(18));

        // NHÓM 3: GIÁ VÉ & TRẠNG THÁI
        body.add(createFormSectionTitle("GIÁ VÉ & TRẠNG THÁI VẬN HÀNH", YELLOW));
        body.add(Box.createVerticalStrut(10));

        JPanel row3 = new JPanel(new GridLayout(1, 2, 14, 0));
        row3.setOpaque(false);
        row3.setAlignmentX(Component.LEFT_ALIGNMENT);
        row3.add(createLabeledField("Giá vé tiêu chuẩn", true, null, txtGiaVe));
        row3.add(createLabeledField("Trạng thái suất chiếu", false, null, cbStatus));
        body.add(row3);

        // --- 3. DIALOG FOOTER ---
        JPanel dialogFooter = new JPanel(new BorderLayout());
        dialogFooter.setBackground(BG);
        dialogFooter.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 0, 0, 0, BORDER),
                new EmptyBorder(14, 24, 14, 24)
        ));

        JLabel lblRequiredNote = new JLabel("* Thông tin bắt buộc nhập");
        lblRequiredNote.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblRequiredNote.setForeground(MUTED);

        JButton btnCancel = createModernButton("Hủy", MUTED_BTN, "close");
        JButton btnSave = createModernButton(
                isEdit ? "Lưu thay đổi" : "Thêm suất chiếu",
                modeColor,
                isEdit ? "edit" : "add"
        );

        JPanel footerButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footerButtons.setOpaque(false);
        footerButtons.add(btnCancel);
        footerButtons.add(btnSave);

        dialogFooter.add(lblRequiredNote, BorderLayout.WEST);
        dialogFooter.add(footerButtons, BorderLayout.EAST);

        final SuatChieu[] resultHolder = {null};

        btnCancel.addActionListener(e -> dialog.dispose());

        btnSave.addActionListener(e -> {
            try {
                ComboItem selectedPhim = (ComboItem) cbPhim.getSelectedItem();
                ComboItem selectedPhong = (ComboItem) cbPhong.getSelectedItem();

                if (selectedPhim == null || selectedPhong == null) {
                    showWarning("Vui lòng chọn phim và phòng chiếu!");
                    return;
                }

                int maPhim = selectedPhim.getId();
                int maPhong = selectedPhong.getId();

                String ngay = txtNgay.getText().trim();
                String batDau = normalizeTime(txtBatDau.getText().trim());
                String ketThuc = normalizeTime(txtKetThuc.getText().trim());

                double giaVe = Double.parseDouble(txtGiaVe.getText().trim());
                String trangThai = cbStatus.getSelectedItem().toString();

                if (giaVe <= 0) {
                    showWarning("Giá vé phải lớn hơn 0 VNĐ!");
                    return;
                }

                LocalDate.parse(ngay);
                LocalTime startTime = LocalTime.parse(batDau);
                LocalTime endTime = LocalTime.parse(ketThuc);

                if (!endTime.isAfter(startTime)) {
                    showWarning("Giờ kết thúc phải sau giờ bắt đầu!");
                    return;
                }

                resultHolder[0] = new SuatChieu(
                        isEdit ? old.getMaSuatChieu() : 0,
                        maPhim,
                        maPhong,
                        ngay,
                        batDau,
                        ketThuc,
                        giaVe,
                        trangThai
                );
                dialog.dispose();

            } catch (NumberFormatException ex) {
                showWarning("Giá vé phải là số hợp lệ!");
            } catch (Exception ex) {
                showWarning("Định dạng ngày hoặc giờ không hợp lệ!\n" + ex.getMessage());
            }
        });

        root.registerKeyboardAction(
                e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT
        );
        dialog.getRootPane().setDefaultButton(btnSave);

        root.add(dialogHeader, BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        root.add(dialogFooter, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(620, dialog.getHeight()));
        dialog.setLocationRelativeTo(this);
        SwingUtilities.invokeLater(cbPhim::requestFocusInWindow);
        dialog.setVisible(true);

        return resultHolder[0];
    }

    private void selectComboItemById(JComboBox<ComboItem> combo, int targetId) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            ComboItem item = combo.getItemAt(i);
            if (item != null && item.getId() == targetId) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    // ==================================================
    // COMBO ITEM MODEL (LƯU ID NGẦM & HIỂN THỊ TÊN)
    // ==================================================
    private static class ComboItem {
        private final int id;
        private final String name;

        public ComboItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() {
            return id;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    // ==================================================
    // FORM HELPERS & ROUNDED CONTROLS
    // ==================================================
    private JPanel createFormSectionTitle(String text, Color accent) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);

        JPanel dot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(accent);
                g2.fillRoundRect(0, 3, 4, 10, 3, 3);
                g2.dispose();
            }
        };
        dot.setOpaque(false);
        dot.setPreferredSize(new Dimension(10, 15));

        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lbl.setForeground(MUTED);

        left.add(dot);
        left.add(lbl);

        JPanel line = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(BORDER);
                g.drawLine(0, getHeight() / 2, getWidth(), getHeight() / 2);
            }
        };
        line.setOpaque(false);

        row.add(left, BorderLayout.WEST);
        row.add(line, BorderLayout.CENTER);
        return row;
    }

    private JPanel createLabeledField(
            String labelText,
            boolean required,
            String hintText,
            JComponent inputComponent) {

        JPanel wrap = new JPanel(new BorderLayout(0, 6));
        wrap.setOpaque(false);

        JPanel labelRow = new JPanel(new BorderLayout());
        labelRow.setOpaque(false);

        JPanel titleLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titleLeft.setOpaque(false);

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(TEXT);
        titleLeft.add(lbl);

        if (required) {
            JLabel star = new JLabel(" *");
            star.setFont(new Font("Segoe UI", Font.BOLD, 12));
            star.setForeground(RED);
            titleLeft.add(star);
        }

        labelRow.add(titleLeft, BorderLayout.WEST);

        if (hintText != null && !hintText.isEmpty()) {
            JLabel hint = new JLabel(hintText);
            hint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            hint.setForeground(MUTED);
            labelRow.add(hint, BorderLayout.EAST);
        }

        inputComponent.setPreferredSize(new Dimension(150, 40));

        wrap.add(labelRow, BorderLayout.NORTH);
        wrap.add(inputComponent, BorderLayout.CENTER);
        return wrap;
    }

    private class StyledTextField extends JTextField {
        private final String iconType;
        private final String suffixText;
        private final Color focusColor;
        private boolean focused = false;

        public StyledTextField(String iconType, String suffixText, Color focusColor) {
            this.iconType = iconType;
            this.suffixText = suffixText;
            this.focusColor = focusColor;

            setOpaque(false);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setForeground(TEXT);
            setCaretColor(TEXT);

            int leftPad = iconType != null ? 36 : 12;
            int rightPad = suffixText != null ? 46 : 12;
            setBorder(new EmptyBorder(8, leftPad, 8, rightPad));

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

            int w = getWidth();
            int h = getHeight();

            g2.setColor(focused ? new Color(33, 40, 60) : TABLE_BG);
            g2.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);

            g2.setColor(focused ? focusColor : BORDER);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);

            if (iconType != null) {
                Icon ic = new VectorIcon(iconType, focused ? focusColor : MUTED, 15);
                ic.paintIcon(this, g2, 12, (h - 15) / 2);
            }

            if (suffixText != null) {
                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                g2.setColor(MUTED);
                FontMetrics fm = g2.getFontMetrics();
                int sx = w - fm.stringWidth(suffixText) - 12;
                int sy = (h - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(suffixText, sx, sy);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    private void styleEntityComboBox(JComboBox<ComboItem> combo, String iconType, Color focusColor) {
        combo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        combo.setForeground(TEXT);
        combo.setBackground(TABLE_BG);
        combo.setOpaque(false);
        combo.setMaximumRowCount(8);
        combo.setBorder(new EmptyBorder(2, 4, 2, 4));
        combo.setCursor(new Cursor(Cursor.HAND_CURSOR));

        combo.setUI(new BasicComboBoxUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = c.getWidth();
                int h = c.getHeight();
                boolean active = combo.isPopupVisible() || combo.hasFocus();

                g2.setColor(active ? new Color(33, 40, 60) : TABLE_BG);
                g2.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);

                g2.setColor(active ? focusColor : BORDER);
                g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);

                Icon ic = new VectorIcon(iconType, active ? focusColor : MUTED, 15);
                ic.paintIcon(c, g2, 12, (h - 15) / 2);

                g2.dispose();
                super.paint(g, c);
            }

            @Override
            protected JButton createArrowButton() {
                return createComboArrowButton();
            }

            @Override
            protected ComboPopup createPopup() {
                BasicComboPopup popup = (BasicComboPopup) super.createPopup();
                popup.setBorder(new LineBorder(BORDER, 1));
                popup.getList().setBackground(TABLE_BG);
                popup.getList().setForeground(TEXT);
                return popup;
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            }
        });

        combo.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                combo.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                combo.repaint();
            }
        });

        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                String text = value != null ? value.toString() : "";
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, text, index, isSelected, cellHasFocus);

                label.setFont(new Font("Segoe UI", Font.BOLD, 13));

                if (index == -1) {
                    label.setOpaque(false);
                    label.setForeground(TEXT);
                    label.setBorder(new EmptyBorder(0, 32, 0, 4));
                } else {
                    label.setOpaque(true);
                    label.setIcon(new VectorIcon(iconType, isSelected ? Color.WHITE : MUTED, 14));
                    label.setIconTextGap(10);
                    label.setBorder(new EmptyBorder(9, 12, 9, 12));
                    if (isSelected) {
                        label.setBackground(focusColor);
                        label.setForeground(Color.WHITE);
                    } else {
                        label.setBackground(TABLE_BG);
                        label.setForeground(TEXT);
                    }
                }

                return label;
            }
        });
    }

    private void styleStatusComboBox(JComboBox<String> combo, Color focusColor) {
        combo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        combo.setForeground(TEXT);
        combo.setBackground(TABLE_BG);
        combo.setOpaque(false);
        combo.setFocusable(false);
        combo.setBorder(new EmptyBorder(2, 6, 2, 4));
        combo.setCursor(new Cursor(Cursor.HAND_CURSOR));

        combo.setUI(new BasicComboBoxUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = c.getWidth();
                int h = c.getHeight();

                g2.setColor(TABLE_BG);
                g2.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);

                g2.setColor(combo.isPopupVisible() ? focusColor : BORDER);
                g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);

                g2.dispose();
                super.paint(g, c);
            }

            @Override
            protected JButton createArrowButton() {
                return createComboArrowButton();
            }

            @Override
            protected ComboPopup createPopup() {
                BasicComboPopup popup = (BasicComboPopup) super.createPopup();
                popup.setBorder(new LineBorder(BORDER, 1));
                popup.getList().setBackground(TABLE_BG);
                popup.getList().setForeground(TEXT);
                return popup;
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            }
        });

        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                String text = value != null ? value.toString() : "";
                Color dotColor = resolveStatusColor(text);

                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, text, index, isSelected, cellHasFocus);

                label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                label.setIcon(new StatusDotIcon(isSelected ? Color.WHITE : dotColor, 8));
                label.setIconTextGap(9);

                if (index == -1) {
                    label.setOpaque(false);
                    label.setForeground(dotColor);
                    label.setBorder(new EmptyBorder(0, 6, 0, 4));
                } else {
                    label.setOpaque(true);
                    label.setBorder(new EmptyBorder(9, 12, 9, 12));
                    if (isSelected) {
                        label.setBackground(focusColor);
                        label.setForeground(Color.WHITE);
                    } else {
                        label.setBackground(TABLE_BG);
                        label.setForeground(TEXT);
                    }
                }

                return label;
            }
        });
    }

    private JButton createComboArrowButton() {
        JButton arrow = new JButton() {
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
        arrow.setPreferredSize(new Dimension(28, 28));
        arrow.setFocusPainted(false);
        arrow.setBorderPainted(false);
        arrow.setContentAreaFilled(false);
        arrow.setOpaque(false);
        arrow.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return arrow;
    }

    private static class StatusDotIcon implements Icon {
        private final Color color;
        private final int size;

        public StatusDotIcon(Color color, int size) {
            this.color = color;
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 60));
            g2.fillOval(x - 2, y - 2, size + 4, size + 4);
            g2.setColor(color);
            g2.fillOval(x, y, size, size);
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

    // ==================================================
    // CUSTOM ROUNDED CARD
    // ==================================================
    private class RoundedCard extends JPanel {
        private final int radius;
        private final Color baseBg;
        private final Color baseBorder;
        private final Color glowAccent;
        private boolean hovered = false;

        public RoundedCard(int radius, Color baseBg, Color baseBorder, Color glowAccent) {
            this.radius = radius;
            this.baseBg = baseBg;
            this.baseBorder = baseBorder;
            this.glowAccent = glowAccent;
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
            Color stroke = hovered ? (glowAccent != null ? glowAccent : BORDER_LIGHT) : baseBorder;

            RoundRectangle2D shape = new RoundRectangle2D.Float(0, 0, w - 1, h - 1, radius, radius);
            g2.setColor(fill);
            g2.fill(shape);

            if (glowAccent != null) {
                Shape oldClip = g2.getClip();
                g2.setClip(shape);
                float[] dist = {0.0f, 1.0f};
                Color[] colors = {
                        new Color(glowAccent.getRed(), glowAccent.getGreen(), glowAccent.getBlue(), hovered ? 48 : 30),
                        new Color(glowAccent.getRed(), glowAccent.getGreen(), glowAccent.getBlue(), 0)
                };
                RadialGradientPaint rgp = new RadialGradientPaint(
                        new Point2D.Float(w - 28, 28), 100f, dist, colors);
                g2.setPaint(rgp);
                g2.fillRect(0, 0, w, h);
                g2.setClip(oldClip);
            }

            if (stroke != null) {
                g2.setColor(stroke);
                g2.draw(shape);
            }

            g2.setColor(new Color(255, 255, 255, 14));
            g2.drawLine(radius, 1, w - radius, 1);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ==================================================
    // CUSTOM SEARCH TEXT FIELD (ICON KÍNH LÚP + PLACEHOLDER)
    // ==================================================
    private class SearchTextField extends JTextField {
        private final String placeholder;
        private boolean focused = false;

        public SearchTextField(String placeholder) {
            this.placeholder = placeholder;
            setOpaque(false);
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
            setForeground(TEXT);
            setCaretColor(TEXT);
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

            g2.setColor(TABLE_BG);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

            g2.setColor(focused ? BLUE : BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

            g2.setColor(focused ? BLUE : MUTED);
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

    // ==================================================
    // DARK SCROLLBAR UI
    // ==================================================
    private class DarkScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(58, 68, 92);
            trackColor = TABLE_BG;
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
            g.setColor(TABLE_BG);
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

    // ==================================================
    // VECTOR ICON GRAPHICS2D
    // ==================================================
    private static class VectorIcon implements Icon {
        private final String type;
        private final Color color;
        private final int size;

        public VectorIcon(String type, Color color, int size) {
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
                case "search":
                    g2.drawOval(1, 1, s - 5, s - 5);
                    g2.drawLine(s - 5, s - 5, s - 2, s - 2);
                    break;
                case "refresh":
                    g2.drawArc(2, 2, s - 5, s - 5, 35, 285);
                    g2.drawLine(s - 3, 2, s - 3, 6);
                    g2.drawLine(s - 7, 6, s - 3, 6);
                    break;
                case "edit":
                    g2.drawLine(3, s - 3, 6, s - 3);
                    g2.drawLine(3, s - 3, 3, s - 6);
                    g2.drawLine(3, s - 6, s - 5, 2);
                    g2.drawLine(6, s - 3, s - 2, 5);
                    g2.drawLine(s - 5, 2, s - 2, 5);
                    break;
                case "delete":
                    g2.drawLine(2, 4, s - 3, 4);
                    g2.drawLine(5, 2, s - 6, 2);
                    g2.drawRoundRect(4, 4, s - 9, s - 6, 2, 2);
                    break;
                case "close":
                    g2.drawLine(3, 3, s - 4, s - 4);
                    g2.drawLine(s - 4, 3, 3, s - 4);
                    break;
                case "ticket":
                    g2.drawRoundRect(1, 3, s - 3, s - 7, 3, 3);
                    g2.drawLine(s / 2 + 1, 4, s / 2 + 1, s - 5);
                    break;
                case "movie":
                    g2.drawRoundRect(1, 2, s - 3, s - 5, 3, 3);
                    g2.drawLine(4, 2, 4, s - 3);
                    g2.drawLine(s - 5, 2, s - 5, s - 3);
                    g2.drawLine(1, s / 2, 4, s / 2);
                    g2.drawLine(s - 5, s / 2, s - 2, s / 2);
                    break;
                case "room":
                    g2.drawRoundRect(1, 2, s - 3, s - 6, 3, 3);
                    g2.drawLine(4, s - 2, s - 5, s - 2);
                    break;
                case "calendar":
                    g2.drawRoundRect(1, 2, s - 3, s - 4, 3, 3);
                    g2.drawLine(1, 6, s - 2, 6);
                    g2.drawLine(5, 1, 5, 4);
                    g2.drawLine(s - 6, 1, s - 6, 4);
                    break;
                case "clock":
                    g2.drawOval(1, 1, s - 3, s - 3);
                    g2.drawLine(s / 2, 4, s / 2, s / 2);
                    g2.drawLine(s / 2, s / 2, s - 4, s / 2 + 2);
                    break;
                case "money":
                    g2.drawOval(1, 1, s - 3, s - 3);
                    g2.drawLine(s / 2, 3, s / 2, s - 4);
                    g2.drawArc(4, 4, s - 9, (s - 8) / 2, 40, 230);
                    g2.drawArc(4, s / 2, s - 9, (s - 8) / 2, -140, 230);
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

    private JComponent createVectorIcon(String type, Color color, int size) {
        JComponent icon = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Icon ic = new VectorIcon(type.equals("film") ? "clock" : type, color, size);
                ic.paintIcon(this, g, 0, 0);
            }
        };
        icon.setPreferredSize(new Dimension(size, size));
        icon.setOpaque(false);
        return icon;
    }

    // ==================================================
    // ĐỊNH DẠNG & THÔNG BÁO
    // ==================================================
    private String normalizeTime(String time) {
        if (time.length() == 5) {
            return time + ":00";
        }
        return time;
    }

    private String formatTime(String time) {
        if (time == null || time.isEmpty()) {
            return "";
        }

        try {
            return LocalTime.parse(time)
                    .format(DateTimeFormatter.ofPattern("HH:mm"));
        } catch (Exception e) {
            return time;
        }
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Thông báo",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Lỗi",
                JOptionPane.ERROR_MESSAGE
        );
    }
}