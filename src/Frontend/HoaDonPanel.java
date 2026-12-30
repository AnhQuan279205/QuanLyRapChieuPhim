package Frontend;

import Backend.ChiTietHoaDon;
import Backend.HoaDon;
import Backend.HoaDonService;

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
import java.awt.geom.RoundRectangle2D;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HoaDonPanel extends JPanel {

    private static final String PAID = "Đã thanh toán";

    // ================= COLORS (DARK CINEMA) =================

    private final Color BG = new Color(15, 18, 30);
    private final Color PANEL = new Color(25, 30, 46);
    private final Color CARD = new Color(29, 35, 54);
    private final Color INPUT_BG = new Color(29, 35, 52);
    private final Color TABLE_BG = new Color(29, 35, 52);
    private final Color TABLE_ALT = new Color(25, 31, 47);
    private final Color SIDEBAR = new Color(20, 24, 38);
    private final Color BORDER = new Color(48, 56, 76);

    private final Color RED = new Color(229, 43, 67);
    private final Color BLUE = new Color(49, 145, 220);
    private final Color GREEN = new Color(20, 180, 130);
    private final Color YELLOW = new Color(235, 170, 45);
    private final Color MUTED_BTN = new Color(65, 75, 98);

    private final Color TEXT = new Color(240, 243, 250);
    private final Color MUTED = new Color(155, 166, 190);

    private final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final HoaDonService service = new HoaDonService();

    private JTable table;
    private DefaultTableModel model;

    private SearchTextField txtSearch;

    private JLabel lblTotal;
    private JLabel lblToday;
    private JLabel lblRevenue;

    private JButton btnView;
    private JButton btnPrint;
    private JButton btnEdit;
    private JButton btnDelete;
    private JButton btnSearch;
    private JButton btnRefresh;

    private int selectedId = -1;

    public HoaDonPanel() {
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

        // HEADER ĐỒNG BỘ PHONG CÁCH MỚI
        JPanel header = createHeader();

        // STATISTICS
        JPanel statistics = new JPanel(new GridLayout(1, 3, 14, 0));
        statistics.setOpaque(false);

        lblTotal = new JLabel("0");
        lblToday = new JLabel("0");
        lblRevenue = new JLabel("0 VNĐ");

        statistics.add(createStatCard(
                "TỔNG HÓA ĐƠN", lblTotal, "Tất cả hóa đơn đã ghi nhận", BLUE, "receipt"));
        statistics.add(createStatCard(
                "HÓA ĐƠN HÔM NAY", lblToday, "Giao dịch phát sinh trong ngày", GREEN, "calendar"));
        statistics.add(createStatCard(
                "DOANH THU (ĐÃ THANH TOÁN)", lblRevenue, "Tổng tiền hóa đơn hoàn tất", YELLOW, "money"));

        // SEARCH PANEL
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setOpaque(false);

        txtSearch = new SearchTextField(
                "Tìm theo mã HĐ, nhân viên, khách hàng, phương thức hoặc trạng thái...");
        txtSearch.setPreferredSize(new Dimension(240, 40));
        txtSearch.setToolTipText(
                "Tìm theo mã hóa đơn, nhân viên, khách hàng, phương thức hoặc trạng thái");

        btnSearch = createModernButton("Tìm kiếm", BLUE, "search");
        btnSearch.setPreferredSize(new Dimension(118, 40));

        btnRefresh = createModernButton("Làm mới", MUTED_BTN, "refresh");
        btnRefresh.setPreferredSize(new Dimension(112, 40));

        JPanel searchButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchButtons.setOpaque(false);
        searchButtons.add(btnSearch);
        searchButtons.add(btnRefresh);

        searchPanel.add(txtSearch, BorderLayout.CENTER);
        searchPanel.add(searchButtons, BorderLayout.EAST);

        // TABLE
        String[] columns = {
                "Mã HĐ",
                "Ngày lập",
                "Nhân viên",
                "Khách hàng",
                "Thanh toán",
                "Tổng tiền",
                "Trạng thái"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        styleTable(table, 42);

        table.getColumnModel().getColumn(0).setPreferredWidth(75);
        table.getColumnModel().getColumn(1).setPreferredWidth(145);
        table.getColumnModel().getColumn(2).setPreferredWidth(160);
        table.getColumnModel().getColumn(3).setPreferredWidth(160);
        table.getColumnModel().getColumn(4).setPreferredWidth(115);
        table.getColumnModel().getColumn(5).setPreferredWidth(130);
        table.getColumnModel().getColumn(6).setPreferredWidth(135);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new LineBorder(BORDER, 1, true));
        scrollPane.setBackground(TABLE_BG);
        scrollPane.getViewport().setBackground(TABLE_BG);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(16);
        styleDarkScrollBar(scrollPane.getVerticalScrollBar());
        styleDarkScrollBar(scrollPane.getHorizontalScrollBar());

        // BOTTOM PANEL
        JPanel bottom = new JPanel(new BorderLayout(12, 0));
        bottom.setOpaque(false);

        JLabel lblHint = new JLabel(
                "Chọn một hóa đơn trong bảng hoặc nhấp đúp để xem chi tiết vé & dịch vụ");
        lblHint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblHint.setForeground(MUTED);

        btnView = createModernButton("Xem chi tiết", BLUE, "eye");
        btnView.setPreferredSize(new Dimension(132, 38));

        btnPrint = createModernButton("In hóa đơn", GREEN, "print");
        btnPrint.setPreferredSize(new Dimension(130, 38));

        btnEdit = createModernButton("Cập nhật", MUTED_BTN, "edit");
        btnEdit.setPreferredSize(new Dimension(122, 38));

        btnDelete = createModernButton("Xóa hóa đơn", RED, "trash");
        btnDelete.setPreferredSize(new Dimension(138, 38));

        JPanel actionButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionButtons.setOpaque(false);
        actionButtons.add(btnView);
        actionButtons.add(btnPrint);
        actionButtons.add(btnEdit);
        actionButtons.add(btnDelete);

        bottom.add(lblHint, BorderLayout.WEST);
        bottom.add(actionButtons, BorderLayout.EAST);

        // TABLE CARD
        JPanel tableCard = createRoundedCard(PANEL, BORDER, 14);
        tableCard.setLayout(new BorderLayout(0, 14));
        tableCard.setBorder(new EmptyBorder(16, 16, 16, 16));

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
        btnView.addActionListener(e -> viewDetail());
        btnPrint.addActionListener(e -> printInvoice());
        btnEdit.addActionListener(e -> editInvoice());
        btnDelete.addActionListener(e -> deleteInvoice());
        btnSearch.addActionListener(e -> searchInvoice());

        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            selectedId = -1;
            loadData();
        });

        txtSearch.addActionListener(e -> searchInvoice());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    int modelRow = table.convertRowIndexToModel(row);
                    selectedId = Integer.parseInt(
                            model.getValueAt(modelRow, 0).toString());
                } else {
                    selectedId = -1;
                }
            }
        });

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    viewDetail();
                }
            }
        });
    }

    private JPanel createHeader() {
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
                new VectorIcon("receipt", TEXT, 22).paintIcon(this, g, 0, 0);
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

        JLabel lblTitle = new JLabel("QUẢN LÝ HÓA ĐƠN");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(TEXT);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSubtitle = new JLabel("Theo dõi hóa đơn bán vé, combo dịch vụ và doanh thu của rạp");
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

        header.add(titleWrap, BorderLayout.CENTER);

        return header;
    }

    // Gọi mỗi khi quay lại tab Hóa đơn
    public void refresh() {
        txtSearch.setText("");
        selectedId = -1;
        loadData();
    }

    // ==================================================
    // THONG KE
    // ==================================================

    private JPanel createStatCard(
            String title, JLabel value, String description, Color accent, String iconType) {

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
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTitle.setForeground(MUTED);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        value.setFont(new Font("Segoe UI", Font.BOLD, 24));
        value.setForeground(TEXT);
        value.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDesc = new JLabel(description);
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblDesc.setForeground(MUTED);
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        textCol.add(lblTitle);
        textCol.add(Box.createVerticalStrut(3));
        textCol.add(value);
        textCol.add(Box.createVerticalStrut(2));
        textCol.add(lblDesc);

        JPanel iconWrap = new JPanel(new GridBagLayout());
        iconWrap.setOpaque(false);
        iconWrap.add(createIconBadge(iconType, accent, 42, 18));

        card.add(textCol, BorderLayout.CENTER);
        card.add(iconWrap, BorderLayout.EAST);

        return card;
    }

    // ==================================================
    // STYLE TABLE (dung chung cho bang chinh va bang chi tiet)
    // ==================================================

    private void styleTable(JTable t, int rowHeight) {
        t.setBackground(TABLE_BG);
        t.setForeground(TEXT);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setRowHeight(rowHeight);

        t.setGridColor(new Color(40, 47, 66));
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);

        t.setSelectionBackground(new Color(62, 34, 48));
        t.setSelectionForeground(Color.WHITE);

        t.setFillsViewportHeight(true);
        t.setAutoCreateRowSorter(true);
        t.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader header = t.getTableHeader();
        header.setPreferredSize(new Dimension(0, 40));
        header.setBackground(SIDEBAR);
        header.setForeground(MUTED);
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
                label.setBackground(SIDEBAR);
                label.setForeground(MUTED);
                label.setFont(new Font("Segoe UI", Font.BOLD, 12));
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setBorder(new MatteBorder(0, 0, 1, 0, BORDER));

                return label;
            }
        });

        final int colCount = t.getColumnCount();

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {

                // Gia tri so / thoi gian luu dang goc de sap xep dung,
                // chi dinh dang khi hien thi.
                Object shown = value;

                if (value instanceof Double) {
                    shown = String.format("%,.0f VNĐ", (Double) value);
                } else if (value instanceof Timestamp) {
                    shown = ((Timestamp) value).toLocalDateTime()
                            .format(DATE_FMT);
                }

                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, shown, isSelected, hasFocus, row, column);

                label.setOpaque(true);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setBorder(new EmptyBorder(0, 10, 0, 10));

                if (isSelected) {
                    label.setBackground(new Color(62, 34, 48));
                    label.setForeground(Color.WHITE);
                } else {
                    label.setBackground(row % 2 == 0 ? TABLE_BG : TABLE_ALT);
                    label.setForeground(TEXT);
                }

                // Bảng hóa đơn chính có 7 cột; bảng chi tiết có 4 cột
                if (colCount == 7) {
                    if (column == 0) {
                        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                        label.setForeground(isSelected ? Color.WHITE : BLUE);
                    } else if (column == 5) {
                        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                        label.setForeground(isSelected ? Color.WHITE : YELLOW);
                    } else if (column == 6) {
                        String st = value == null ? "" : value.toString();
                        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
                        if (isSelected) {
                            label.setForeground(Color.WHITE);
                        } else if (PAID.equalsIgnoreCase(st)) {
                            label.setForeground(GREEN);
                        } else if ("Đã hủy".equalsIgnoreCase(st)) {
                            label.setForeground(RED);
                        } else {
                            label.setForeground(YELLOW);
                        }
                    } else {
                        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                    }
                } else if (colCount == 4) {
                    if (column == 3) {
                        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                        label.setForeground(isSelected ? Color.WHITE : GREEN);
                    } else {
                        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                    }
                }

                return label;
            }
        };

        t.setDefaultRenderer(Object.class, renderer);
        t.setDefaultRenderer(Double.class, renderer);
        t.setDefaultRenderer(Integer.class, renderer);
        t.setDefaultRenderer(Timestamp.class, renderer);

        for (int i = 0; i < t.getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
    }

    // ==================================================
    // LOAD DATA
    // ==================================================

    private void loadData() {
        try {
            List<HoaDon> list = service.getAll();
            displayData(list);
            updateStatistics(list);
        } catch (SQLException e) {
            showError("Không thể tải danh sách hóa đơn!\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void displayData(List<HoaDon> list) {
        model.setRowCount(0);

        for (HoaDon h : list) {
            model.addRow(new Object[]{
                    h.getMaHoaDon(),
                    h.getNgayLap(),
                    h.getTenNhanVien(),
                    h.getTenKhachHang() == null
                            ? "Khách lẻ"
                            : h.getTenKhachHang(),
                    h.getPhuongThucThanhToan(),
                    h.getTongTien(),
                    h.getTrangThai()
            });
        }
    }

    private void updateStatistics(List<HoaDon> list) {
        int today = 0;
        double revenue = 0;

        LocalDate now = LocalDate.now();

        for (HoaDon h : list) {
            if (h.getNgayLap() != null
                    && h.getNgayLap().toLocalDateTime()
                            .toLocalDate().equals(now)) {
                today++;
            }

            if (PAID.equals(h.getTrangThai())) {
                revenue += h.getTongTien();
            }
        }

        lblTotal.setText(String.valueOf(list.size()));
        lblToday.setText(String.valueOf(today));
        lblRevenue.setText(String.format("%,.0f VNĐ", revenue));
    }

    // ==================================================
    // TIM KIEM
    // ==================================================

    private void searchInvoice() {
        try {
            List<HoaDon> list = service.search(txtSearch.getText());
            selectedId = -1;
            displayData(list);
        } catch (SQLException e) {
            showError("Lỗi tìm kiếm!\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    // ==================================================
    // IN HOA DON
    // ==================================================

    /** In hóa đơn đang chọn trong bảng (mở cửa sổ xem trước + nút In). */
    private void printInvoice() {
        if (selectedId == -1) {
            showWarning("Vui lòng chọn hóa đơn cần in!");
            return;
        }

        try {
            HoaDon h = service.getById(selectedId);

            if (h == null) {
                showError("Không tìm thấy hóa đơn!");
                loadData();
                return;
            }

            printInvoice(this, h, service.getChiTiet(selectedId));

        } catch (SQLException e) {
            showError("Không thể tải dữ liệu để in hóa đơn!\n" + e.getMessage());
        }
    }

    /** Dùng chung cho nút ở bảng chính và nút trong hộp thoại chi tiết. */
    private void printInvoice(Component parent, HoaDon h, List<ChiTietHoaDon> items) {

        if (items == null || items.isEmpty()) {
            JOptionPane.showMessageDialog(
                    parent,
                    "Hóa đơn này chưa có chi tiết (vé / dịch vụ) để in!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // Hóa đơn đã hủy: hỏi lại trước khi in
        if ("Đã hủy".equalsIgnoreCase(h.getTrangThai())) {
            int confirm = JOptionPane.showConfirmDialog(
                    parent,
                    "Hóa đơn #" + h.getMaHoaDon() + " đã bị hủy.\n"
                            + "Bạn vẫn muốn in hóa đơn này?",
                    "Xác nhận in",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
        }

        HoaDonPrinter.preview(parent, buildInvoice(h, items));
    }

    /** Chuyển dữ liệu HoaDon + ChiTietHoaDon sang đối tượng in. */
    private HoaDonPrinter.Invoice buildInvoice(HoaDon h, List<ChiTietHoaDon> items) {

        HoaDonPrinter.Invoice inv = new HoaDonPrinter.Invoice();

        inv.maHoaDon = String.valueOf(h.getMaHoaDon());

        inv.ngayLap = h.getNgayLap() == null
                ? ""
                : h.getNgayLap().toLocalDateTime().format(DATE_FMT);

        inv.nhanVien = h.getTenNhanVien() == null ? "" : h.getTenNhanVien();

        inv.khachHang = h.getTenKhachHang() == null
                ? "Khách lẻ"
                : h.getTenKhachHang();

        String method = h.getPhuongThucThanhToan() == null
                ? ""
                : h.getPhuongThucThanhToan();

        String status = h.getTrangThai() == null ? "" : h.getTrangThai();

        // Hóa đơn chưa thanh toán / đã hủy: ghi rõ trạng thái trên biên lai
        inv.phuongThuc = PAID.equalsIgnoreCase(status) || status.isEmpty()
                ? method
                : (method.isEmpty() ? status : method + " - " + status);

        double sum = 0;

        for (ChiTietHoaDon ct : items) {

            int qty = (int) ct.getSoLuong();
            double price = (double) ct.getDonGia();

            inv.items.add(new HoaDonPrinter.Item(
                    ct.getTenHang() == null ? "" : ct.getTenHang(),
                    qty,
                    price
            ));

            sum += qty * price;
        }

        // Tổng tiền in ra luôn đúng bằng tổng tiền lưu trong CSDL;
        // phần chênh lệch (nếu có) hiển thị là "Giảm giá".
        inv.tongTienGhiNhan = h.getTongTien();
        inv.giamGia = Math.max(0, Math.round(sum - h.getTongTien()));

        return inv;
    }

    // ==================================================
    // XEM CHI TIET
    // ==================================================

    private void viewDetail() {
        if (selectedId == -1) {
            showWarning("Vui lòng chọn hóa đơn cần xem!");
            return;
        }

        try {
            HoaDon h = service.getById(selectedId);

            if (h == null) {
                showError("Không tìm thấy hóa đơn!");
                loadData();
                return;
            }

            List<ChiTietHoaDon> items = service.getChiTiet(selectedId);

            Window owner = SwingUtilities.getWindowAncestor(this);
            JDialog dialog = createRoundedDialog(owner);

            JPanel root = createDialogRoot(BG, BORDER, 16);
            root.setLayout(new BorderLayout(0, 14));
            root.setBorder(new EmptyBorder(18, 20, 18, 20));

            // Header
            JPanel dialogHeader = createDialogHeader(
                    dialog,
                    "CHI TIẾT HÓA ĐƠN #" + h.getMaHoaDon(),
                    "Thông tin giao dịch, vé chiếu phim và dịch vụ đính kèm",
                    "receipt",
                    BLUE
            );

            // Thông tin chung dạng lưới thẻ
            JPanel info = new JPanel(new GridLayout(3, 2, 10, 8));
            info.setOpaque(false);

            addInfoCard(info, "Ngày lập",
                    h.getNgayLap() == null ? "-"
                            : h.getNgayLap().toLocalDateTime().format(DATE_FMT),
                    TEXT);
            addInfoCard(info, "Nhân viên",
                    h.getTenNhanVien() == null ? "-" : h.getTenNhanVien(),
                    TEXT);
            addInfoCard(info, "Khách hàng",
                    h.getTenKhachHang() == null ? "Khách lẻ" : h.getTenKhachHang(),
                    TEXT);
            addInfoCard(info, "Thanh toán",
                    h.getPhuongThucThanhToan() == null ? "-" : h.getPhuongThucThanhToan(),
                    BLUE);

            String st = h.getTrangThai() == null ? "-" : h.getTrangThai();
            Color stColor = PAID.equalsIgnoreCase(st)
                    ? GREEN
                    : ("Đã hủy".equalsIgnoreCase(st) ? RED : YELLOW);
            addInfoCard(info, "Trạng thái", st, stColor);

            addInfoCard(info, "Tổng tiền",
                    String.format("%,.0f VNĐ", h.getTongTien()),
                    YELLOW);

            // Bảng chi tiết
            String[] cols = {"Mặt hàng", "SL", "Đơn giá", "Thành tiền"};
            DefaultTableModel detailModel = new DefaultTableModel(cols, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            for (ChiTietHoaDon ct : items) {
                detailModel.addRow(new Object[]{
                        ct.getTenHang(),
                        ct.getSoLuong(),
                        ct.getDonGia(),
                        ct.getThanhTien()
                });
            }

            JTable detailTable = new JTable(detailModel);
            styleTable(detailTable, 36);

            detailTable.getColumnModel().getColumn(0).setPreferredWidth(250);
            detailTable.getColumnModel().getColumn(1).setPreferredWidth(55);
            detailTable.getColumnModel().getColumn(2).setPreferredWidth(115);
            detailTable.getColumnModel().getColumn(3).setPreferredWidth(125);

            JScrollPane detailScroll = new JScrollPane(detailTable);
            detailScroll.setBorder(new LineBorder(BORDER, 1, true));
            detailScroll.setBackground(TABLE_BG);
            detailScroll.getViewport().setBackground(TABLE_BG);
            detailScroll.setPreferredSize(new Dimension(560, 210));
            styleDarkScrollBar(detailScroll.getVerticalScrollBar());
            styleDarkScrollBar(detailScroll.getHorizontalScrollBar());

            JPanel bodyCard = createRoundedCard(PANEL, BORDER, 14);
            bodyCard.setLayout(new BorderLayout(0, 12));
            bodyCard.setBorder(new EmptyBorder(14, 14, 14, 14));
            bodyCard.add(info, BorderLayout.NORTH);
            bodyCard.add(detailScroll, BorderLayout.CENTER);

            JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            footer.setOpaque(false);

            JButton btnPrintDetail = createModernButton("In hóa đơn", GREEN, "print");
            btnPrintDetail.setPreferredSize(new Dimension(130, 36));
            btnPrintDetail.addActionListener(
                    e -> printInvoice(dialog, h, items));

            JButton btnClose = createModernButton("Đóng", MUTED_BTN, null);
            btnClose.setPreferredSize(new Dimension(96, 36));
            btnClose.addActionListener(e -> dialog.dispose());

            footer.add(btnPrintDetail);
            footer.add(btnClose);

            root.registerKeyboardAction(
                    e -> dialog.dispose(),
                    KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                    JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT
            );

            root.add(dialogHeader, BorderLayout.NORTH);
            root.add(bodyCard, BorderLayout.CENTER);
            root.add(footer, BorderLayout.SOUTH);

            dialog.setContentPane(root);
            showRoundedDialog(dialog, this);

        } catch (SQLException e) {
            showError("Không thể tải chi tiết hóa đơn!\n" + e.getMessage());
        }
    }

    private void addInfoCard(JPanel panel, String title, String value, Color valueColor) {
        JPanel box = new JPanel(new BorderLayout(0, 2)) {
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
        box.setBorder(new EmptyBorder(7, 11, 7, 11));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblTitle.setForeground(MUTED);

        JLabel lblValue = new JLabel(value == null ? "" : value);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblValue.setForeground(valueColor);

        box.add(lblTitle, BorderLayout.NORTH);
        box.add(lblValue, BorderLayout.CENTER);

        panel.add(box);
    }

    // ==================================================
    // CAP NHAT
    // ==================================================

    private void editInvoice() {
        if (selectedId == -1) {
            showWarning("Vui lòng chọn hóa đơn cần cập nhật!");
            return;
        }

        try {
            HoaDon old = service.getById(selectedId);

            if (old == null) {
                showError("Không tìm thấy hóa đơn!");
                loadData();
                return;
            }

            JComboBox<String> cbMethod = new JComboBox<>(
                    new String[]{"Tiền mặt", "Chuyển khoản", "Thẻ"});

            JComboBox<String> cbStatus = new JComboBox<>(
                    new String[]{PAID, "Chờ thanh toán", "Đã hủy"});

            selectOrAdd(cbMethod, old.getPhuongThucThanhToan());
            selectOrAdd(cbStatus, old.getTrangThai());

            styleComboBox(cbMethod);
            styleComboBox(cbStatus);

            Window owner = SwingUtilities.getWindowAncestor(this);
            JDialog dialog = createRoundedDialog(owner);

            JPanel root = createDialogRoot(BG, BORDER, 16);
            root.setLayout(new BorderLayout(0, 14));
            root.setBorder(new EmptyBorder(18, 20, 18, 20));

            JPanel dialogHeader = createDialogHeader(
                    dialog,
                    "CẬP NHẬT HÓA ĐƠN #" + old.getMaHoaDon(),
                    "Thay đổi phương thức thanh toán hoặc trạng thái hóa đơn",
                    "edit",
                    BLUE
            );

            JPanel form = createRoundedCard(PANEL, BORDER, 14);
            form.setLayout(new GridBagLayout());
            form.setBorder(new EmptyBorder(16, 18, 16, 18));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(8, 6, 8, 6);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            addFormRow(form, gbc, 0, "Phương thức", cbMethod);
            addFormRow(form, gbc, 1, "Trạng thái", cbStatus);

            JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            footer.setOpaque(false);

            JButton btnCancel = createModernButton("Hủy bỏ", MUTED_BTN, null);
            btnCancel.setPreferredSize(new Dimension(96, 38));

            JButton btnSave = createModernButton("Lưu thay đổi", BLUE, "edit");
            btnSave.setPreferredSize(new Dimension(136, 38));

            footer.add(btnCancel);
            footer.add(btnSave);

            final boolean[] confirmed = {false};

            btnCancel.addActionListener(e -> dialog.dispose());
            btnSave.addActionListener(e -> {
                confirmed[0] = true;
                dialog.dispose();
            });

            root.registerKeyboardAction(
                    e -> dialog.dispose(),
                    KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                    JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT
            );
            dialog.getRootPane().setDefaultButton(btnSave);

            root.add(dialogHeader, BorderLayout.NORTH);
            root.add(form, BorderLayout.CENTER);
            root.add(footer, BorderLayout.SOUTH);

            dialog.setContentPane(root);
            showRoundedDialog(dialog, this);

            if (!confirmed[0]) {
                return;
            }

            boolean ok = service.update(
                    old.getMaHoaDon(),
                    (String) cbMethod.getSelectedItem(),
                    (String) cbStatus.getSelectedItem()
            );

            if (ok) {
                JOptionPane.showMessageDialog(
                        this,
                        "Cập nhật hóa đơn thành công!",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE
                );
                selectedId = -1;
                loadData();
            } else {
                showError("Không thể cập nhật hóa đơn!");
            }

        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            showError("Lỗi cơ sở dữ liệu!\n" + e.getMessage());
        }
    }

    private void selectOrAdd(JComboBox<String> combo, String value) {
        if (value == null) {
            return;
        }

        boolean found = false;

        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).equals(value)) {
                found = true;
                break;
            }
        }

        if (!found) {
            combo.addItem(value);
        }

        combo.setSelectedItem(value);
    }

    // ==================================================
    // XOA
    // ==================================================

    private void deleteInvoice() {
        if (selectedId == -1) {
            showWarning("Vui lòng chọn hóa đơn cần xóa!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn xóa hóa đơn có mã "
                        + selectedId + " không?\n"
                        + "Các vé thuộc hóa đơn sẽ bị xóa và ghế được trả lại.\n"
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
                        "Xóa hóa đơn thành công!",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE
                );
                selectedId = -1;
                loadData();
            } else {
                showError("Không thể xóa hóa đơn!");
            }
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            showError("Không thể xóa hóa đơn!\n" + e.getMessage());
        }
    }

    // ==================================================
    // DIALOG BO GOC (NEN TRONG SUOT, KHONG CON 4 GOC TRANG)
    // ==================================================

    private static final String TRANSLUCENT_KEY = "translucentOk";

    /** Tạo dialog không viền, nền trong suốt để bo góc mượt. */
    private JDialog createRoundedDialog(Window owner) {

        JDialog dialog = new JDialog(owner, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);

        boolean ok = true;

        try {
            dialog.setBackground(new Color(0, 0, 0, 0));
        } catch (UnsupportedOperationException | IllegalComponentStateException ex) {
            ok = false;
        }

        dialog.getRootPane().setOpaque(false);
        dialog.getRootPane().putClientProperty(TRANSLUCENT_KEY, ok);

        return dialog;
    }

    /** Hiển thị dialog; nếu máy không hỗ trợ nền trong suốt thì cắt hình bo góc. */
    private void showRoundedDialog(JDialog dialog, Component relativeTo) {

        dialog.pack();
        dialog.setLocationRelativeTo(relativeTo);

        Object ok = dialog.getRootPane().getClientProperty(TRANSLUCENT_KEY);

        if (Boolean.FALSE.equals(ok)) {
            try {
                dialog.setShape(new RoundRectangle2D.Double(
                        0, 0, dialog.getWidth(), dialog.getHeight(), 16, 16
                ));
            } catch (UnsupportedOperationException ignored) {
            }
        }

        dialog.setVisible(true);
    }

    /**
     * Panel gốc của dialog bo góc: xóa sạch nền (trong suốt) rồi mới vẽ
     * hình chữ nhật bo góc, nên 4 góc không còn bị trắng / lem màu.
     */
    private JPanel createDialogRoot(Color bgColor, Color borderColor, int radius) {

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setComposite(AlphaComposite.Clear);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setComposite(AlphaComposite.SrcOver);
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                        radius, radius);

                g2.dispose();
            }

            @Override
            protected void paintBorder(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(borderColor);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                        radius, radius);

                g2.dispose();
            }
        };

        panel.setOpaque(false);
        panel.setBackground(bgColor);

        return panel;
    }

    // ==================================================
    // FORM & CUSTOM UI COMPONENTS
    // ==================================================

    private JPanel createDialogHeader(
            JDialog dialog, String heading, String subheading, String iconType, Color accent) {

        JPanel dialogHeader = new JPanel(new BorderLayout(12, 0));
        dialogHeader.setOpaque(false);

        JPanel leftHead = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftHead.setOpaque(false);
        leftHead.add(createIconBadge(iconType, accent, 38, 18));

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBox.setOpaque(false);

        JLabel lblTitle = new JLabel(heading);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(TEXT);

        JLabel lblSub = new JLabel(subheading);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(MUTED);

        titleBox.add(lblTitle);
        titleBox.add(lblSub);
        leftHead.add(titleBox);

        final boolean[] closeHovered = {false};
        JButton btnClose = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (closeHovered[0]) {
                    g2.setColor(new Color(229, 43, 67, 40));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                }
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
        btnClose.setPreferredSize(new Dimension(32, 32));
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

        dialogHeader.add(leftHead, BorderLayout.CENTER);
        dialogHeader.add(btnClose, BorderLayout.EAST);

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

        return dialogHeader;
    }

    private void styleComboBox(JComboBox<String> combo) {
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
                g2.setColor(combo.isPopupVisible() ? BLUE : BORDER);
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

                label.setText(value == null ? "" : value.toString());
                label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                label.setForeground(TEXT);

                if (index == -1) {
                    label.setOpaque(false);
                    label.setBorder(new EmptyBorder(0, 6, 0, 4));
                } else {
                    label.setOpaque(true);
                    label.setBorder(new EmptyBorder(8, 12, 8, 12));
                    if (isSelected) {
                        label.setBackground(BLUE);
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
        label.setForeground(TEXT);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;

        component.setPreferredSize(new Dimension(250, 38));
        panel.add(component, gbc);
    }

    private class SearchTextField extends JTextField {
        private final String placeholder;
        private boolean focused = false;

        public SearchTextField(String placeholder) {
            this.placeholder = placeholder;
            setOpaque(false);
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
            setForeground(TEXT);
            setCaretColor(TEXT);
            setSelectionColor(BLUE);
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
                case "search":
                    g2.drawOval(1, 1, s - 6, s - 6);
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
                case "eye":
                    g2.drawOval(2, s / 2 - 4, s - 4, 8);
                    g2.fillOval(s / 2 - 2, s / 2 - 2, 4, 4);
                    break;
                case "print":
                    g2.drawRect(4, 1, s - 9, s / 3);
                    g2.drawRoundRect(1, s / 3 + 1, s - 3, s / 3 + 2, 3, 3);
                    g2.drawRect(4, (2 * s) / 3 - 1, s - 9, s / 3 - 1);
                    break;
                case "receipt":
                    g2.drawRoundRect(3, 1, s - 6, s - 2, 4, 4);
                    g2.drawLine(6, s / 3, s - 6, s / 3);
                    g2.drawLine(6, s / 2 + 1, s - 6, s / 2 + 1);
                    g2.drawLine(6, (2 * s) / 3 + 2, s - 8, (2 * s) / 3 + 2);
                    break;
                case "calendar":
                    g2.drawRoundRect(2, 3, s - 4, s - 5, 3, 3);
                    g2.drawLine(2, 7, s - 2, 7);
                    g2.drawLine(5, 1, 5, 4);
                    g2.drawLine(s - 5, 1, s - 5, 4);
                    break;
                case "money":
                    g2.drawRoundRect(2, 4, s - 4, s - 8, 3, 3);
                    g2.drawOval(s / 2 - 2, s / 2 - 2, 4, 4);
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