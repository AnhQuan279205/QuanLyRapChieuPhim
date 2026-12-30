package Frontend;

import Backend.KhachHang;
import Backend.KhachHangService;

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
import java.sql.Date;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class KhachHangPanel extends JPanel {

    // ==================================================
    // BANG MAU DONG BO HE THONG
    // ==================================================
    private final Color BG = new Color(15, 18, 30);
    private final Color CARD = new Color(25, 30, 46);
    private final Color TABLE_BG = new Color(25, 30, 46);
    private final Color TABLE_ALT = new Color(29, 35, 54);
    private final Color TABLE_HOVER = new Color(36, 44, 66);
    private final Color INPUT_BG = new Color(29, 35, 52);
    private final Color RED = new Color(229, 43, 67);
    private final Color BLUE = new Color(49, 145, 220);
    private final Color GREEN = new Color(20, 180, 130);
    private final Color YELLOW = new Color(235, 170, 45);
    private final Color PINK = new Color(236, 95, 145);
    private final Color MUTED_BTN = new Color(65, 75, 98);
    private final Color TEXT = new Color(240, 243, 250);
    private final Color MUTED = new Color(155, 166, 190);
    private final Color BORDER = new Color(48, 56, 76);
    private final Color BORDER_LIGHT = new Color(72, 84, 114);

    private final KhachHangService service = new KhachHangService();

    private JTable table;
    private DefaultTableModel model;

    private JTextField txtSearch;

    private JLabel lblTotal;
    private JLabel lblNew;
    private JLabel lblManaging;

    private JButton btnAdd;
    private JButton btnEdit;
    private JButton btnDelete;
    private JButton btnSearch;
    private JButton btnRefresh;

    private int selectedId = -1;
    private int hoveredRow = -1;

    public KhachHangPanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(BG);

        initUI();
        loadData();
    }

    // ==================================================
    // KHOI TAO GIAO DIEN
    // ==================================================

    private void initUI() {
        JPanel main = new JPanel(new BorderLayout(0, 18));
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(20, 24, 20, 24));

        // HEADER
        JPanel header = createHeader();

        // STATISTICS
        JPanel statistics = new JPanel(new GridLayout(1, 3, 16, 0));
        statistics.setOpaque(false);

        lblTotal = new JLabel("0");
        lblNew = new JLabel("0");
        lblManaging = new JLabel("0");

        statistics.add(createStatCard("TỔNG KHÁCH HÀNG", lblTotal, BLUE, "users"));
        statistics.add(createStatCard("KHÁCH HÀNG MỚI (THÁNG NÀY)", lblNew, GREEN, "user-plus"));
        statistics.add(createStatCard("ĐANG QUẢN LÝ", lblManaging, YELLOW, "shield"));

        // SEARCH PANEL
        JPanel searchPanel = new JPanel(new BorderLayout(12, 0));
        searchPanel.setOpaque(false);
        searchPanel.setBorder(new EmptyBorder(0, 0, 4, 0));

        txtSearch = new SearchTextField("Tìm theo mã, họ tên, số điện thoại hoặc email...");
        txtSearch.setPreferredSize(new Dimension(260, 40));
        txtSearch.setToolTipText("Tìm theo mã, họ tên, số điện thoại hoặc email");

        btnSearch = createModernButton("Tìm kiếm", BLUE, "search");
        btnRefresh = createModernButton("Làm mới", MUTED_BTN, "refresh");

        JPanel searchButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchButtons.setOpaque(false);
        searchButtons.add(btnSearch);
        searchButtons.add(btnRefresh);

        searchPanel.add(txtSearch, BorderLayout.CENTER);
        searchPanel.add(searchButtons, BorderLayout.EAST);

        // TABLE
        String[] columns = {
                "Mã KH",
                "Họ và tên",
                "Số điện thoại",
                "Email",
                "Ngày sinh",
                "Giới tính",
                "Địa chỉ",
                "Ngày đăng ký"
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
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        scrollPane.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        scrollPane.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 8));
        scrollPane.getHorizontalScrollBar().setUI(new DarkScrollBarUI());

        // BOTTOM PANEL
        JPanel bottom = new JPanel(new BorderLayout(12, 0));
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(4, 0, 0, 0));

        JPanel hintWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 9));
        hintWrap.setOpaque(false);

        JLabel hintIcon = new JLabel(new VectorIcon("info", MUTED, 14));
        JLabel lblHint = new JLabel("Chọn một khách hàng trong bảng (hoặc nhấp đúp) để chỉnh sửa hoặc xóa");
        lblHint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblHint.setForeground(MUTED);

        hintWrap.add(hintIcon);
        hintWrap.add(lblHint);

        btnEdit = createModernButton("Sửa khách hàng", BLUE, "edit");
        btnDelete = createModernButton("Xóa khách hàng", RED, "trash");

        JPanel actionButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionButtons.setOpaque(false);
        actionButtons.add(btnEdit);
        actionButtons.add(btnDelete);

        bottom.add(hintWrap, BorderLayout.CENTER);
        bottom.add(actionButtons, BorderLayout.EAST);

        // TABLE CARD
        JPanel tableCard = createRoundedCard();
        tableCard.setLayout(new BorderLayout(0, 12));
        tableCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        tableCard.add(searchPanel, BorderLayout.NORTH);
        tableCard.add(scrollPane, BorderLayout.CENTER);
        tableCard.add(bottom, BorderLayout.SOUTH);

        // CENTER
        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);
        center.add(statistics, BorderLayout.NORTH);
        center.add(tableCard, BorderLayout.CENTER);

        main.add(header, BorderLayout.NORTH);
        main.add(center, BorderLayout.CENTER);

        add(main, BorderLayout.CENTER);

        // EVENTS
        btnAdd.addActionListener(e -> addCustomer());
        btnEdit.addActionListener(e -> editCustomer());
        btnDelete.addActionListener(e -> deleteCustomer());
        btnSearch.addActionListener(e -> searchCustomer());

        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            selectedId = -1;
            loadData();
        });

        txtSearch.addActionListener(e -> searchCustomer());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    int modelRow = table.convertRowIndexToModel(row);
                    selectedId = Integer.parseInt(model.getValueAt(modelRow, 0).toString());
                } else {
                    selectedId = -1;
                }
            }
        });

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    editCustomer();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (hoveredRow != -1) {
                    hoveredRow = -1;
                    table.repaint();
                }
            }
        });

        table.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int r = table.rowAtPoint(e.getPoint());
                if (r != hoveredRow) {
                    hoveredRow = r;
                    table.repaint();
                }
            }
        });
    }

    // ==================================================
    // HEADER
    // ==================================================

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Vung toa sang do/xanh nhe o goc trai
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

                // Duong ke ngang phan tach chuyen sac phia duoi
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

        // Cum trai: Squircle Icon + Tieu de + Mo ta
        JPanel left = new JPanel(new BorderLayout(16, 0));
        left.setOpaque(false);

        JPanel heroIcon = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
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
                new VectorIcon("users", TEXT, 22).paintIcon(this, g, 0, 0);
            }
        };
        iconComp.setPreferredSize(new Dimension(22, 22));
        iconComp.setOpaque(false);
        heroIcon.add(iconComp);

        JPanel iconWrap = new JPanel(new GridBagLayout());
        iconWrap.setOpaque(false);
        iconWrap.add(heroIcon);

        // Text stack (da bo dong chu do, can giua doc voi icon)
        JPanel textStack = new JPanel();
        textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));
        textStack.setOpaque(false);

        JLabel lblTitle = new JLabel("QUẢN LÝ KHÁCH HÀNG");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(TEXT);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSubtitle = new JLabel("Theo dõi thông tin liên hệ, phân loại thành viên và lịch sử đăng ký tại rạp");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubtitle.setForeground(MUTED);
        lblSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        textStack.add(lblTitle);
        textStack.add(Box.createVerticalStrut(4));
        textStack.add(lblSubtitle);

        JPanel textWrap = new JPanel(new GridBagLayout());
        textWrap.setOpaque(false);
        GridBagConstraints tGbc = new GridBagConstraints();
        tGbc.gridx = 0;
        tGbc.gridy = 0;
        tGbc.weightx = 1.0;
        tGbc.fill = GridBagConstraints.HORIZONTAL;
        tGbc.anchor = GridBagConstraints.WEST;
        textWrap.add(textStack, tGbc);

        left.add(iconWrap, BorderLayout.WEST);
        left.add(textWrap, BorderLayout.CENTER);

        // Cum phai: Chip ngay hien tai + Nut Them khach hang
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        JPanel statusPill = createStatusPill("Hôm nay  •  " + today);

        btnAdd = createElevatedAddButton("Thêm khách hàng");

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightActions.setOpaque(false);
        rightActions.add(statusPill);
        rightActions.add(btnAdd);

        JPanel rightWrap = new JPanel(new GridBagLayout());
        rightWrap.setOpaque(false);
        rightWrap.add(rightActions);

        header.add(left, BorderLayout.CENTER);
        header.add(rightWrap, BorderLayout.EAST);

        return header;
    }

    private JPanel createStatusPill(String text) {
        JPanel pill = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2.dispose();
            }
        };
        pill.setOpaque(false);
        pill.setBorder(new EmptyBorder(9, 13, 9, 15));

        JPanel greenDot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(GREEN.getRed(), GREEN.getGreen(), GREEN.getBlue(), 65));
                g2.fillOval(0, 1, 12, 12);
                g2.setColor(GREEN);
                g2.fillOval(3, 4, 6, 6);
                g2.dispose();
            }
        };
        greenDot.setOpaque(false);
        greenDot.setPreferredSize(new Dimension(12, 14));

        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(MUTED);

        pill.add(greenDot);
        pill.add(lbl);
        return pill;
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
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Bong do mem phia duoi nut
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

    // ==================================================
    // THONG KE
    // ==================================================

    private JPanel createStatCard(String title, JLabel value, Color accent, String iconType) {
        JPanel card = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);

                // Thanh nhan mau ben trai
                g2.setColor(accent);
                g2.fillRoundRect(0, 14, 4, getHeight() - 28, 4, 4);

                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(16, 20, 16, 18));

        JPanel textCol = new JPanel(new GridLayout(2, 1, 0, 6));
        textCol.setOpaque(false);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTitle.setForeground(MUTED);

        value.setFont(new Font("Segoe UI", Font.BOLD, 26));
        value.setForeground(TEXT);

        textCol.add(lblTitle);
        textCol.add(value);

        JPanel badgeWrap = new JPanel(new GridBagLayout());
        badgeWrap.setOpaque(false);
        badgeWrap.add(createIconBadge(iconType, accent, 44, 20));

        card.add(textCol, BorderLayout.CENTER);
        card.add(badgeWrap, BorderLayout.EAST);

        return card;
    }

    // ==================================================
    // STYLE TABLE
    // ==================================================

    private void styleTable() {
        table.setBackground(TABLE_BG);
        table.setForeground(TEXT);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(44);

        table.setGridColor(new Color(38, 45, 64));
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);

        table.setSelectionBackground(new Color(88, 38, 60));
        table.setSelectionForeground(Color.WHITE);

        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(0, 44));
        header.setBackground(new Color(32, 39, 58));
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
                label.setBackground(new Color(32, 39, 58));
                label.setForeground(MUTED);
                label.setFont(new Font("Segoe UI", Font.BOLD, 12));
                label.setHorizontalAlignment(column == 1 || column == 3 || column == 6
                        ? SwingConstants.LEFT
                        : SwingConstants.CENTER);
                label.setBorder(new CompoundBorder(
                        new MatteBorder(0, 0, 1, 0, BORDER),
                        new EmptyBorder(0, 12, 0, 12)
                ));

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
                } else if (row == hoveredRow) {
                    label.setBackground(TABLE_HOVER);
                    label.setForeground(TEXT);
                } else {
                    label.setBackground(row % 2 == 0 ? TABLE_BG : TABLE_ALT);
                    label.setForeground(TEXT);
                }

                if (column == 0) {
                    label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                    if (!isSelected) label.setForeground(BLUE);
                    label.setHorizontalAlignment(SwingConstants.CENTER);
                } else if (column == 1) {
                    label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                    label.setHorizontalAlignment(SwingConstants.LEFT);
                } else if (column == 3 || column == 6) {
                    label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                    if (!isSelected) label.setForeground(new Color(205, 213, 230));
                    label.setHorizontalAlignment(SwingConstants.LEFT);
                } else {
                    label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                    label.setHorizontalAlignment(SwingConstants.CENTER);
                }

                label.setBorder(new EmptyBorder(0, 12, 0, 12));
                return label;
            }
        };

        // Renderer dang badge pill cho cot Gioi tinh (cot 5)
        TableCellRenderer genderRenderer = new TableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {

                String gender = value == null ? "" : value.toString().trim();
                Color pillColor;
                if ("Nam".equalsIgnoreCase(gender)) {
                    pillColor = BLUE;
                } else if ("Nữ".equalsIgnoreCase(gender)) {
                    pillColor = PINK;
                } else {
                    pillColor = YELLOW;
                }

                Color rowBg;
                if (isSelected) {
                    rowBg = table.getSelectionBackground();
                } else if (row == hoveredRow) {
                    rowBg = TABLE_HOVER;
                } else {
                    rowBg = row % 2 == 0 ? TABLE_BG : TABLE_ALT;
                }

                JPanel wrap = new JPanel(new GridBagLayout());
                wrap.setOpaque(true);
                wrap.setBackground(rowBg);

                if (!gender.isEmpty()) {
                    JLabel badge = new JLabel(gender) {
                        @Override
                        protected void paintComponent(Graphics g) {
                            Graphics2D g2 = (Graphics2D) g.create();
                            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                            g2.setColor(new Color(pillColor.getRed(), pillColor.getGreen(), pillColor.getBlue(), 34));
                            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                            g2.setColor(new Color(pillColor.getRed(), pillColor.getGreen(), pillColor.getBlue(), 110));
                            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                            g2.dispose();
                            super.paintComponent(g);
                        }
                    };
                    badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
                    badge.setForeground(isSelected ? Color.WHITE : pillColor);
                    badge.setBorder(new EmptyBorder(3, 12, 3, 12));
                    wrap.add(badge);
                }

                return wrap;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            if (i == 5) {
                table.getColumnModel().getColumn(i).setCellRenderer(genderRenderer);
            } else {
                table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
            }
        }

        table.getColumnModel().getColumn(0).setPreferredWidth(68);
        table.getColumnModel().getColumn(1).setPreferredWidth(170);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
        table.getColumnModel().getColumn(3).setPreferredWidth(175);
        table.getColumnModel().getColumn(4).setPreferredWidth(110);
        table.getColumnModel().getColumn(5).setPreferredWidth(90);
        table.getColumnModel().getColumn(6).setPreferredWidth(135);
        table.getColumnModel().getColumn(7).setPreferredWidth(115);
    }

    // ==================================================
    // TAO BUTTON HIEN DAI
    // ==================================================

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

        if (iconType != null) {
            button.setIcon(new VectorIcon(iconType, Color.WHITE, 14));
            button.setIconTextGap(8);
        }

        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        button.setBorder(new EmptyBorder(10, 16, 10, 18));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private Color brighten(Color c, float factor) {
        int r = Math.min(255, (int) (c.getRed() + (255 - c.getRed()) * factor));
        int g = Math.min(255, (int) (c.getGreen() + (255 - c.getGreen()) * factor));
        int b = Math.min(255, (int) (c.getBlue() + (255 - c.getBlue()) * factor));
        return new Color(r, g, b);
    }

    private JPanel createRoundedCard() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        return panel;
    }

    // ==================================================
    // LOAD DATA
    // ==================================================

    private void loadData() {
        try {
            List<KhachHang> list = service.getAll();
            displayData(list);
            updateStatistics(list);
        } catch (Exception e) {
            showError("Không thể tải danh sách khách hàng.");
            e.printStackTrace();
        }
    }

    // ==================================================
    // HIEN THI DU LIEU
    // ==================================================

    private void displayData(List<KhachHang> list) {
        model.setRowCount(0);

        if (list == null) {
            return;
        }

        for (KhachHang kh : list) {
            model.addRow(new Object[]{
                    kh.getMaKhachHang(),
                    kh.getHoTen(),
                    kh.getSoDienThoai(),
                    kh.getEmail(),
                    kh.getNgaySinh() == null ? "" : kh.getNgaySinh().toString(),
                    kh.getGioiTinh(),
                    kh.getDiaChi(),
                    kh.getNgayDangKy() == null ? "" : kh.getNgayDangKy().toString()
            });
        }
    }

    // ==================================================
    // CAP NHAT THONG KE
    // ==================================================

    private void updateStatistics(List<KhachHang> list) {
        int total = list == null ? 0 : list.size();
        int newCustomers = 0;

        YearMonth currentMonth = YearMonth.now();

        if (list != null) {
            for (KhachHang kh : list) {
                if (kh.getNgayDangKy() != null) {
                    LocalDate date = kh.getNgayDangKy().toLocalDate();
                    if (YearMonth.from(date).equals(currentMonth)) {
                        newCustomers++;
                    }
                }
            }
        }

        lblTotal.setText(String.valueOf(total));
        lblNew.setText(String.valueOf(newCustomers));
        lblManaging.setText(String.valueOf(total));
    }

    // ==================================================
    // TIM KIEM
    // ==================================================

    private void searchCustomer() {
        String keyword = txtSearch.getText().trim();

        try {
            List<KhachHang> list = keyword.isEmpty()
                    ? service.getAll()
                    : service.search(keyword);

            selectedId = -1;
            displayData(list);
        } catch (Exception e) {
            showError("Không thể tìm kiếm khách hàng.");
            e.printStackTrace();
        }
    }

    // ==================================================
    // THEM KHACH HANG
    // ==================================================

    private void addCustomer() {
        KhachHang kh = showCustomerDialog(null);

        if (kh == null) {
            return;
        }

        String result = service.insert(kh);

        if (result == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Thêm khách hàng thành công!",
                    "Thông báo",
                    JOptionPane.INFORMATION_MESSAGE
            );
            txtSearch.setText("");
            loadData();
        } else {
            showError(result);
        }
    }

    // ==================================================
    // SUA KHACH HANG
    // ==================================================

    private void editCustomer() {
        if (selectedId == -1) {
            showWarning("Vui lòng chọn khách hàng cần sửa!");
            return;
        }

        KhachHang old = null;
        List<KhachHang> list = service.getAll();

        for (KhachHang kh : list) {
            if (kh.getMaKhachHang() == selectedId) {
                old = kh;
                break;
            }
        }

        if (old == null) {
            showError("Không tìm thấy khách hàng!");
            return;
        }

        KhachHang updated = showCustomerDialog(old);

        if (updated == null) {
            return;
        }

        updated.setMaKhachHang(old.getMaKhachHang());
        updated.setNgayDangKy(old.getNgayDangKy());

        String result = service.update(updated);

        if (result == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Cập nhật khách hàng thành công!",
                    "Thông báo",
                    JOptionPane.INFORMATION_MESSAGE
            );
            selectedId = -1;
            loadData();
        } else {
            showError(result);
        }
    }

    // ==================================================
    // XOA KHACH HANG
    // ==================================================

    private void deleteCustomer() {
        if (selectedId == -1) {
            showWarning("Vui lòng chọn khách hàng cần xóa!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn xóa khách hàng có mã "
                        + selectedId + " không?\n"
                        + "Thao tác này không thể hoàn tác.",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        boolean success = service.delete(selectedId);

        if (success) {
            JOptionPane.showMessageDialog(
                    this,
                    "Xóa khách hàng thành công!",
                    "Thông báo",
                    JOptionPane.INFORMATION_MESSAGE
            );
            selectedId = -1;
            loadData();
        } else {
            showError(
                    "Không thể xóa khách hàng!\n"
                    + "Khách hàng có thể đang liên kết với hóa đơn."
            );
        }
    }

    // ==================================================
    // FORM THEM / SUA (CUSTOM DARK DIALOG)
    // ==================================================

    private KhachHang showCustomerDialog(KhachHang old) {
        boolean isEdit = old != null;
        Color modeColor = isEdit ? BLUE : RED;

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

        // --- DIALOG HEADER ---
        JPanel dialogHeader = new JPanel(new BorderLayout(14, 0));
        dialogHeader.setBackground(BG);
        dialogHeader.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, BORDER),
                new EmptyBorder(18, 22, 18, 18)
        ));

        JPanel headerLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        headerLeft.setOpaque(false);

        JPanel iconBadge = createIconBadge(isEdit ? "edit" : "user-plus", modeColor, 40, 18);

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);

        JLabel lblDialogTitle = new JLabel(isEdit ? "CẬP NHẬT KHÁCH HÀNG" : "THÊM KHÁCH HÀNG");
        lblDialogTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblDialogTitle.setForeground(TEXT);

        JLabel lblDialogSub = new JLabel(isEdit
                ? "Chỉnh sửa thông tin và hồ sơ khách hàng"
                : "Nhập thông tin hồ sơ khách hàng mới vào hệ thống");
        lblDialogSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDialogSub.setForeground(MUTED);

        titleBox.add(lblDialogTitle);
        titleBox.add(Box.createVerticalStrut(3));
        titleBox.add(lblDialogSub);

        headerLeft.add(iconBadge);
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

        // --- DIALOG BODY (FORM) ---
        JTextField txtName = createInput(modeColor);
        JTextField txtPhone = createInput(modeColor);
        JTextField txtEmail = createInput(modeColor);
        JTextField txtBirth = createInput(modeColor);
        JTextField txtAddress = createInput(modeColor);

        JComboBox<String> cbGender = new JComboBox<>(new String[]{"Nam", "Nữ", "Khác"});
        styleComboBox(cbGender, modeColor);

        if (isEdit) {
            txtName.setText(old.getHoTen());
            txtPhone.setText(old.getSoDienThoai());
            txtEmail.setText(old.getEmail());
            txtBirth.setText(old.getNgaySinh() == null ? "" : old.getNgaySinh().toString());
            txtAddress.setText(old.getDiaChi());

            if (old.getGioiTinh() != null) {
                cbGender.setSelectedItem(old.getGioiTinh());
            }
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD);
        form.setBorder(new EmptyBorder(20, 24, 18, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 6, 7, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addFormRow(form, gbc, 0, "Họ và tên *", txtName);
        addFormRow(form, gbc, 1, "Số điện thoại *", txtPhone);
        addFormRow(form, gbc, 2, "Email", txtEmail);
        addFormRow(form, gbc, 3, "Ngày sinh (yyyy-MM-dd)", txtBirth);
        addFormRow(form, gbc, 4, "Giới tính", cbGender);
        addFormRow(form, gbc, 5, "Địa chỉ", txtAddress);

        // --- DIALOG FOOTER ---
        JPanel dialogFooter = new JPanel(new BorderLayout());
        dialogFooter.setBackground(BG);
        dialogFooter.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 0, 0, 0, BORDER),
                new EmptyBorder(14, 24, 14, 24)
        ));

        JLabel lblRequired = new JLabel("* Trường thông tin bắt buộc");
        lblRequired.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblRequired.setForeground(MUTED);

        JPanel footerButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footerButtons.setOpaque(false);

        JButton btnCancel = createModernButton("Hủy", MUTED_BTN, "close");
        JButton btnSave = createModernButton(
                isEdit ? "Lưu thay đổi" : "Thêm khách hàng",
                modeColor,
                isEdit ? "edit" : "add"
        );

        footerButtons.add(btnCancel);
        footerButtons.add(btnSave);

        dialogFooter.add(lblRequired, BorderLayout.WEST);
        dialogFooter.add(footerButtons, BorderLayout.EAST);

        final KhachHang[] resultHolder = {null};

        btnCancel.addActionListener(e -> dialog.dispose());

        btnSave.addActionListener(e -> {
            try {
                KhachHang kh = new KhachHang();

                kh.setHoTen(txtName.getText().trim());
                kh.setSoDienThoai(txtPhone.getText().trim());
                kh.setEmail(txtEmail.getText().trim());

                String birth = txtBirth.getText().trim();
                if (birth.isEmpty()) {
                    kh.setNgaySinh(null);
                } else {
                    kh.setNgaySinh(Date.valueOf(birth));
                }

                kh.setGioiTinh(cbGender.getSelectedItem().toString());
                kh.setDiaChi(txtAddress.getText().trim());

                resultHolder[0] = kh;
                dialog.dispose();

            } catch (IllegalArgumentException ex) {
                showWarning(
                        "Ngày sinh không hợp lệ!\n"
                        + "Vui lòng nhập theo định dạng yyyy-MM-dd."
                );
            }
        });

        // Phím tắt ESC để đóng, Enter để lưu
        root.registerKeyboardAction(
                e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT
        );
        dialog.getRootPane().setDefaultButton(btnSave);

        root.add(dialogHeader, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(dialogFooter, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        SwingUtilities.invokeLater(txtName::requestFocusInWindow);
        dialog.setVisible(true);

        return resultHolder[0];
    }

    // ==================================================
    // FORM COMPONENTS
    // ==================================================

    private JTextField createInput(Color focusColor) {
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
                g2.setColor(focused ? new Color(34, 41, 61) : INPUT_BG);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(focused ? focusColor : BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };

        field.setOpaque(false);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setBorder(new EmptyBorder(8, 12, 8, 12));

        return field;
    }

    private void styleComboBox(JComboBox<String> combo, Color focusColor) {
        combo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        combo.setForeground(TEXT);
        combo.setBackground(INPUT_BG);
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
                g2.setColor(combo.isPopupVisible() ? focusColor : BORDER);
                g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 10, 10);
                g2.dispose();
                super.paint(g, c);
            }

            @Override
            protected JButton createArrowButton() {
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
                arrow.setBorder(BorderFactory.createEmptyBorder());
                arrow.setFocusPainted(false);
                arrow.setBorderPainted(false);
                arrow.setContentAreaFilled(false);
                arrow.setOpaque(false);
                arrow.setCursor(new Cursor(Cursor.HAND_CURSOR));
                return arrow;
            }

            @Override
            protected ComboPopup createPopup() {
                BasicComboPopup popup = (BasicComboPopup) super.createPopup();
                popup.setBorder(new LineBorder(BORDER, 1));
                popup.getList().setBackground(INPUT_BG);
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

                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                label.setForeground(TEXT);

                if (index == -1) {
                    label.setOpaque(false);
                    label.setBorder(new EmptyBorder(0, 6, 0, 4));
                } else {
                    label.setOpaque(true);
                    label.setBorder(new EmptyBorder(8, 12, 8, 12));
                    if (isSelected) {
                        label.setBackground(focusColor);
                        label.setForeground(Color.WHITE);
                    } else {
                        label.setBackground(INPUT_BG);
                    }
                }

                return label;
            }
        });
    }

    private void addFormRow(
            JPanel panel,
            GridBagConstraints gbc,
            int row,
            String title,
            Component component) {

        gbc.gridy = row;

        gbc.gridx = 0;
        gbc.weightx = 0.35;

        JLabel label = new JLabel(title);
        label.setForeground(title.endsWith("*") ? TEXT : MUTED);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;

        component.setPreferredSize(new Dimension(280, 38));
        panel.add(component, gbc);
    }

    // ==================================================
    // UI HELPERS (SEARCH FIELD, SCROLLBAR, VECTOR ICONS)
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

            g2.setColor(INPUT_BG);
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

    private class DarkScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(65, 75, 100);
            trackColor = TABLE_BG;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return zeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return zeroButton();
        }

        private JButton zeroButton() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            b.setOpaque(false);
            b.setBorder(null);
            return b;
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
                    8
            );
            g2.dispose();
        }
    }

    private JPanel createIconBadge(String iconType, Color accent, int boxSize, int iconSize) {
        JPanel iconBadge = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 28));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 11, 11);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 85));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 11, 11);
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
                case "search":
                    g2.drawOval(1, 1, s - 5, s - 5);
                    g2.drawLine(s - 5, s - 5, s - 2, s - 2);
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
                case "close":
                    g2.drawLine(3, 3, s - 4, s - 4);
                    g2.drawLine(s - 4, 3, 3, s - 4);
                    break;
                case "info":
                    g2.drawOval(1, 1, s - 3, s - 3);
                    g2.drawLine(s / 2, s / 2, s / 2, s - 4);
                    g2.fillOval(s / 2 - 1, 4, 2, 2);
                    break;
                case "users":
                    g2.drawOval(3, 2, 6, 6);
                    g2.drawArc(1, 10, 10, 7, 0, 180);
                    g2.drawOval(11, 4, 5, 5);
                    g2.drawArc(10, 11, 8, 6, 0, 180);
                    break;
                case "user-plus":
                    g2.drawOval(3, 2, 6, 6);
                    g2.drawArc(1, 10, 10, 7, 0, 180);
                    g2.drawLine(15, 5, 15, 11);
                    g2.drawLine(12, 8, 18, 8);
                    break;
                case "shield":
                    g2.drawPolygon(
                            new int[]{s / 2, s - 3, s - 3, s / 2, 3, 3},
                            new int[]{2, 4, s / 2 + 2, s - 2, s / 2 + 2, 4},
                            6
                    );
                    g2.drawPolyline(
                            new int[]{s / 2 - 3, s / 2 - 1, s / 2 + 4},
                            new int[]{s / 2, s / 2 + 2, s / 2 - 3},
                            3
                    );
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

    // ==================================================
    // MESSAGE
    // ==================================================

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