package Frontend;

import Backend.NhanVien;
import Backend.NhanVienService;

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
import java.time.LocalDate;
import java.util.List;

public class NhanVienPanel extends JPanel {

    // ==================================================
    // COLORS (ĐỒNG BỘ HỆ THỐNG DARK CINEMA)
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

    // ==================================================
    // SERVICE
    // ==================================================

    private final NhanVienService service = new NhanVienService();

    // ==================================================
    // COMPONENTS
    // ==================================================

    private JTable table;
    private DefaultTableModel model;

    private JTextField txtSearch;

    private JLabel lblTotal;
    private JLabel lblWorking;
    private JLabel lblInactive;

    private JButton btnAdd;
    private JButton btnEdit;
    private JButton btnDelete;
    private JButton btnSearch;
    private JButton btnRefresh;

    private int selectedId = -1;
    private int hoveredRow = -1;

    // ==================================================
    // CONSTRUCTOR
    // ==================================================

    public NhanVienPanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(BG);

        initUI();
        loadData();
    }

    // ==================================================
    // INITIALIZE UI
    // ==================================================

    private void initUI() {
        JPanel main = new JPanel(new BorderLayout(0, 18));
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(20, 24, 20, 24));

        // ================= HEADER ĐỒNG BỘ PHONG CÁCH MỚI =================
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

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);

        JLabel lblTitle = new JLabel("QUẢN LÝ NHÂN VIÊN");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(TEXT);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSubtitle = new JLabel("Quản lý thông tin, chức vụ và trạng thái làm việc của nhân viên");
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

        titleWrap.add(iconWrap, BorderLayout.WEST);
        titleWrap.add(textWrap, BorderLayout.CENTER);

        // Cụm phải: Nút Thêm nhân viên nổi khối
        btnAdd = createElevatedAddButton("Thêm nhân viên");

        JPanel headerRight = new JPanel(new GridBagLayout());
        headerRight.setOpaque(false);
        headerRight.add(btnAdd);

        header.add(titleWrap, BorderLayout.CENTER);
        header.add(headerRight, BorderLayout.EAST);

        // ================= STATISTICS =================
        JPanel statistics = new JPanel(new GridLayout(1, 3, 16, 0));
        statistics.setOpaque(false);

        lblTotal = new JLabel("0");
        lblWorking = new JLabel("0");
        lblInactive = new JLabel("0");

        statistics.add(createStatCard("TỔNG NHÂN VIÊN", lblTotal, BLUE, "users"));
        statistics.add(createStatCard("ĐANG LÀM", lblWorking, GREEN, "user-check"));
        statistics.add(createStatCard("ĐÃ NGHỈ", lblInactive, YELLOW, "user-off"));

        // ================= SEARCH PANEL =================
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

        // ================= TABLE =================
        String[] columns = {
                "Mã NV",
                "Họ và tên",
                "Giới tính",
                "Ngày sinh",
                "Số điện thoại",
                "Email",
                "Địa chỉ",
                "Chức vụ",
                "Ngày vào làm",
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
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        scrollPane.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        scrollPane.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 8));
        scrollPane.getHorizontalScrollBar().setUI(new DarkScrollBarUI());

        // ================= BOTTOM PANEL =================
        JPanel bottom = new JPanel(new BorderLayout(12, 0));
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(4, 0, 0, 0));

        JPanel hintWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 9));
        hintWrap.setOpaque(false);

        JLabel hintIcon = new JLabel(new VectorIcon("info", MUTED, 14));
        JLabel lblHint = new JLabel("Chọn một nhân viên trong bảng (hoặc nhấp đúp) để chỉnh sửa hoặc xóa");
        lblHint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblHint.setForeground(MUTED);

        hintWrap.add(hintIcon);
        hintWrap.add(lblHint);

        btnEdit = createModernButton("Sửa nhân viên", BLUE, "edit");
        btnDelete = createModernButton("Xóa nhân viên", RED, "trash");

        JPanel actionButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionButtons.setOpaque(false);
        actionButtons.add(btnEdit);
        actionButtons.add(btnDelete);

        bottom.add(hintWrap, BorderLayout.CENTER);
        bottom.add(actionButtons, BorderLayout.EAST);

        // ================= TABLE CARD =================
        JPanel tableCard = createRoundedCard();
        tableCard.setLayout(new BorderLayout(0, 12));
        tableCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        tableCard.add(searchPanel, BorderLayout.NORTH);
        tableCard.add(scrollPane, BorderLayout.CENTER);
        tableCard.add(bottom, BorderLayout.SOUTH);

        // ================= CENTER =================
        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);
        center.add(statistics, BorderLayout.NORTH);
        center.add(tableCard, BorderLayout.CENTER);

        main.add(header, BorderLayout.NORTH);
        main.add(center, BorderLayout.CENTER);

        add(main, BorderLayout.CENTER);

        // ==================================================
        // EVENTS
        // ==================================================

        btnAdd.addActionListener(e -> addEmployee());
        btnEdit.addActionListener(e -> editEmployee());
        btnDelete.addActionListener(e -> deleteEmployee());
        btnSearch.addActionListener(e -> searchEmployee());

        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            selectedId = -1;
            loadData();
        });

        txtSearch.addActionListener(e -> searchEmployee());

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
                    editEmployee();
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
    // STATISTICS CARD
    // ==================================================

    private JPanel createStatCard(String title, JLabel value, Color accent, String iconType) {
        JPanel card = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);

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
    // TABLE STYLE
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
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        table.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // ================= HEADER =================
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
                boolean leftAlign = (column == 1 || column == 5 || column == 6 || column == 7);
                label.setHorizontalAlignment(leftAlign ? SwingConstants.LEFT : SwingConstants.CENTER);
                label.setBorder(new CompoundBorder(
                        new MatteBorder(0, 0, 1, 0, BORDER),
                        new EmptyBorder(0, 10, 0, 10)
                ));

                return label;
            }
        });

        // ================= CELL RENDERER =================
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
                } else if (column == 7) {
                    label.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    if (!isSelected) label.setForeground(new Color(185, 210, 245));
                    label.setHorizontalAlignment(SwingConstants.LEFT);
                } else if (column == 5 || column == 6) {
                    label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                    if (!isSelected) label.setForeground(new Color(205, 213, 230));
                    label.setHorizontalAlignment(SwingConstants.LEFT);
                } else {
                    label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                    label.setHorizontalAlignment(SwingConstants.CENTER);
                }

                label.setBorder(new EmptyBorder(0, 10, 0, 10));
                return label;
            }
        };

        // Renderer dạng badge pill cho Giới tính (cột 2) và Trạng thái (cột 9)
        TableCellRenderer pillRenderer = new TableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {

                String text = value == null ? "" : value.toString().trim();
                Color pillColor;

                if (column == 2) {
                    if ("Nam".equalsIgnoreCase(text)) {
                        pillColor = BLUE;
                    } else if ("Nữ".equalsIgnoreCase(text)) {
                        pillColor = PINK;
                    } else {
                        pillColor = YELLOW;
                    }
                } else {
                    if (text.equalsIgnoreCase("Đang làm") || text.equalsIgnoreCase("Đang hoạt động")) {
                        pillColor = GREEN;
                    } else if (text.equalsIgnoreCase("Đã nghỉ") || text.equalsIgnoreCase("Nghỉ việc")) {
                        pillColor = RED;
                    } else {
                        pillColor = YELLOW;
                    }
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

                if (!text.isEmpty()) {
                    JLabel badge = new JLabel(text) {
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
                    badge.setBorder(new EmptyBorder(3, 11, 3, 11));
                    wrap.add(badge);
                }

                return wrap;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            if (i == 2 || i == 9) {
                table.getColumnModel().getColumn(i).setCellRenderer(pillRenderer);
            } else {
                table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
            }
        }

        int[] widths = {65, 160, 82, 105, 120, 155, 125, 145, 110, 105};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    // ==================================================
    // CREATE BUTTON HIỆN ĐẠI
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
            List<NhanVien> list = service.getAll();
            displayData(list);
            updateStatistics(list);
        } catch (Exception e) {
            showError("Không thể tải danh sách nhân viên.");
            e.printStackTrace();
        }
    }

    // ==================================================
    // DISPLAY DATA
    // ==================================================

    private void displayData(List<NhanVien> list) {
        model.setRowCount(0);

        if (list == null) {
            selectedId = -1;
            return;
        }

        for (NhanVien nv : list) {
            model.addRow(new Object[]{
                    nv.getMaNhanVien(),
                    nv.getHoTen(),
                    nv.getGioiTinh(),
                    nv.getNgaySinh() == null ? "" : nv.getNgaySinh().toString(),
                    nv.getSoDienThoai(),
                    nv.getEmail(),
                    nv.getDiaChi(),
                    nv.getChucVu(),
                    nv.getNgayVaoLam() == null ? "" : nv.getNgayVaoLam().toString(),
                    nv.getTrangThai()
            });
        }

        selectedId = -1;
    }

    // ==================================================
    // UPDATE STATISTICS
    // ==================================================

    private void updateStatistics(List<NhanVien> list) {
        int total = list == null ? 0 : list.size();
        int working = 0;
        int inactive = 0;

        if (list != null) {
            for (NhanVien nv : list) {
                String status = nv.getTrangThai();
                if (status == null) {
                    continue;
                }

                String normalized = status.trim();
                if (normalized.equalsIgnoreCase("Đang làm")
                        || normalized.equalsIgnoreCase("Đang hoạt động")) {
                    working++;
                } else if (normalized.equalsIgnoreCase("Đã nghỉ")
                        || normalized.equalsIgnoreCase("Nghỉ việc")) {
                    inactive++;
                }
            }
        }

        lblTotal.setText(String.valueOf(total));
        lblWorking.setText(String.valueOf(working));
        lblInactive.setText(String.valueOf(inactive));
    }

    // ==================================================
    // SEARCH EMPLOYEE
    // ==================================================

    private void searchEmployee() {
        String keyword = txtSearch.getText().trim();

        try {
            List<NhanVien> list = keyword.isEmpty()
                    ? service.getAll()
                    : service.search(keyword);

            displayData(list);
        } catch (Exception e) {
            showError("Không thể tìm kiếm nhân viên.");
            e.printStackTrace();
        }
    }

    // ==================================================
    // ADD EMPLOYEE
    // ==================================================

    private void addEmployee() {
        NhanVien nv = showEmployeeDialog(null);

        if (nv == null) {
            return;
        }

        try {
            boolean success = service.insert(nv);

            if (success) {
                JOptionPane.showMessageDialog(
                        this,
                        "Thêm nhân viên thành công!",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE
                );
                txtSearch.setText("");
                loadData();
            } else {
                showError(
                        "Không thể thêm nhân viên!\n"
                        + "Vui lòng kiểm tra lại thông tin."
                );
            }
        } catch (Exception e) {
            showError("Có lỗi xảy ra khi thêm nhân viên.");
            e.printStackTrace();
        }
    }

    // ==================================================
    // EDIT EMPLOYEE
    // ==================================================

    private void editEmployee() {
        if (selectedId == -1) {
            showWarning("Vui lòng chọn nhân viên cần sửa!");
            return;
        }

        try {
            NhanVien old = service.getById(selectedId);

            if (old == null) {
                showError("Không tìm thấy nhân viên!");
                return;
            }

            NhanVien updated = showEmployeeDialog(old);

            if (updated == null) {
                return;
            }

            updated.setMaNhanVien(old.getMaNhanVien());

            boolean success = service.update(updated);

            if (success) {
                JOptionPane.showMessageDialog(
                        this,
                        "Cập nhật nhân viên thành công!",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE
                );
                selectedId = -1;
                loadData();
            } else {
                showError("Không thể cập nhật thông tin nhân viên!");
            }
        } catch (Exception e) {
            showError("Có lỗi xảy ra khi cập nhật nhân viên.");
            e.printStackTrace();
        }
    }

    // ==================================================
    // DELETE EMPLOYEE
    // ==================================================

    private void deleteEmployee() {
        if (selectedId == -1) {
            showWarning("Vui lòng chọn nhân viên cần xóa!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn xóa nhân viên có mã "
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
            boolean success = service.delete(selectedId);

            if (success) {
                JOptionPane.showMessageDialog(
                        this,
                        "Xóa nhân viên thành công!",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE
                );
                selectedId = -1;
                loadData();
            } else {
                showError(
                        "Không thể xóa nhân viên!\n"
                        + "Nhân viên có thể đang liên kết với dữ liệu khác."
                );
            }
        } catch (Exception e) {
            showError("Có lỗi xảy ra khi xóa nhân viên.");
            e.printStackTrace();
        }
    }

    // ==================================================
    // ADD / EDIT EMPLOYEE FORM (CUSTOM DARK DIALOG)
    // ==================================================

    private NhanVien showEmployeeDialog(NhanVien old) {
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

        JLabel lblDialogTitle = new JLabel(isEdit ? "CẬP NHẬT NHÂN VIÊN" : "THÊM NHÂN VIÊN");
        lblDialogTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblDialogTitle.setForeground(TEXT);

        JLabel lblDialogSub = new JLabel(isEdit
                ? "Chỉnh sửa thông tin, chức vụ và trạng thái nhân viên"
                : "Nhập thông tin hồ sơ nhân viên mới vào hệ thống");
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
        JTextField txtHireDate = createInput(modeColor);

        JComboBox<String> cbGender = new JComboBox<>(new String[]{
                "Nam",
                "Nữ",
                "Khác"
        });

        JComboBox<String> cbPosition = new JComboBox<>(new String[]{
                "Quản lý",
                "Nhân viên bán vé",
                "Nhân viên dịch vụ",
                "Nhân viên kỹ thuật"
        });

        JComboBox<String> cbStatus = new JComboBox<>(new String[]{
                "Đang làm",
                "Đã nghỉ"
        });

        styleComboBox(cbGender, modeColor);
        styleComboBox(cbPosition, modeColor);
        styleComboBox(cbStatus, modeColor);

        // ================= FILL OLD DATA =================
        if (isEdit) {
            txtName.setText(old.getHoTen());
            txtPhone.setText(old.getSoDienThoai());
            txtEmail.setText(old.getEmail());
            txtBirth.setText(old.getNgaySinh() == null ? "" : old.getNgaySinh().toString());
            txtAddress.setText(old.getDiaChi());
            txtHireDate.setText(old.getNgayVaoLam() == null ? "" : old.getNgayVaoLam().toString());

            if (old.getGioiTinh() != null) {
                cbGender.setSelectedItem(old.getGioiTinh());
            }

            if (old.getChucVu() != null) {
                cbPosition.setSelectedItem(old.getChucVu());
                if (cbPosition.getSelectedIndex() == -1) {
                    cbPosition.addItem(old.getChucVu());
                    cbPosition.setSelectedItem(old.getChucVu());
                }
            }

            if (old.getTrangThai() != null) {
                cbStatus.setSelectedItem(old.getTrangThai());
                if (cbStatus.getSelectedIndex() == -1) {
                    cbStatus.addItem(old.getTrangThai());
                    cbStatus.setSelectedItem(old.getTrangThai());
                }
            }
        } else {
            txtHireDate.setText(LocalDate.now().toString());
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD);
        form.setBorder(new EmptyBorder(18, 24, 16, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addFormRow(form, gbc, 0, "Họ và tên *", txtName);
        addFormRow(form, gbc, 1, "Số điện thoại *", txtPhone);
        addFormRow(form, gbc, 2, "Email", txtEmail);
        addFormRow(form, gbc, 3, "Ngày sinh (yyyy-MM-dd)", txtBirth);
        addFormRow(form, gbc, 4, "Giới tính", cbGender);
        addFormRow(form, gbc, 5, "Địa chỉ", txtAddress);
        addFormRow(form, gbc, 6, "Chức vụ *", cbPosition);
        addFormRow(form, gbc, 7, "Ngày vào làm (yyyy-MM-dd)", txtHireDate);
        addFormRow(form, gbc, 8, "Trạng thái", cbStatus);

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
                isEdit ? "Lưu thay đổi" : "Thêm nhân viên",
                modeColor,
                isEdit ? "edit" : "add"
        );

        footerButtons.add(btnCancel);
        footerButtons.add(btnSave);

        dialogFooter.add(lblRequired, BorderLayout.WEST);
        dialogFooter.add(footerButtons, BorderLayout.EAST);

        final NhanVien[] resultHolder = {null};

        btnCancel.addActionListener(e -> dialog.dispose());

        btnSave.addActionListener(e -> {
            String name = txtName.getText().trim();
            String phone = txtPhone.getText().trim();
            String email = txtEmail.getText().trim();
            String birth = txtBirth.getText().trim();
            String address = txtAddress.getText().trim();
            String hireDate = txtHireDate.getText().trim();

            if (name.isEmpty()) {
                showWarning("Họ và tên không được để trống!");
                txtName.requestFocusInWindow();
                return;
            }

            if (phone.isEmpty()) {
                showWarning("Số điện thoại không được để trống!");
                txtPhone.requestFocusInWindow();
                return;
            }

            if (cbPosition.getSelectedItem() == null) {
                showWarning("Vui lòng chọn chức vụ!");
                return;
            }

            if (hireDate.isEmpty()) {
                showWarning("Ngày vào làm không được để trống!");
                txtHireDate.requestFocusInWindow();
                return;
            }

            try {
                NhanVien nv = new NhanVien();

                nv.setHoTen(name);
                nv.setSoDienThoai(phone);
                nv.setEmail(email);
                nv.setDiaChi(address);
                nv.setGioiTinh(cbGender.getSelectedItem().toString());
                nv.setChucVu(cbPosition.getSelectedItem().toString());
                nv.setTrangThai(cbStatus.getSelectedItem().toString());

                if (birth.isEmpty()) {
                    nv.setNgaySinh(null);
                } else {
                    nv.setNgaySinh(LocalDate.parse(birth));
                }

                nv.setNgayVaoLam(LocalDate.parse(hireDate));

                resultHolder[0] = nv;
                dialog.dispose();

            } catch (Exception ex) {
                showWarning(
                        "Ngày tháng không hợp lệ!\n"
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

        component.setPreferredSize(new Dimension(280, 36));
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
                case "user-check":
                    g2.drawOval(3, 2, 6, 6);
                    g2.drawArc(1, 10, 10, 7, 0, 180);
                    g2.drawPolyline(new int[]{12, 14, 18}, new int[]{8, 10, 6}, 3);
                    break;
                case "user-off":
                    g2.drawOval(3, 2, 6, 6);
                    g2.drawArc(1, 10, 10, 7, 0, 180);
                    g2.drawLine(13, 6, 18, 11);
                    g2.drawLine(18, 6, 13, 11);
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