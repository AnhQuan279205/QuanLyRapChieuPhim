package Frontend;

import Backend.PhongChieu;
import Backend.PhongChieuService;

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
import java.util.List;

public class PhongChieuPanel extends JPanel {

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

    private final PhongChieuService service = new PhongChieuService();

    private JTable table;
    private DefaultTableModel model;

    private SearchTextField txtSearch;

    private JLabel lblTotal;
    private JLabel lblActive;
    private JLabel lblSeats;

    private JButton btnAdd;
    private JButton btnEdit;
    private JButton btnDelete;
    private JButton btnSearch;
    private JButton btnRefresh;

    private int selectedId = -1;

    public PhongChieuPanel() {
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
                new VectorIcon("room", TEXT, 22).paintIcon(this, g, 0, 0);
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

        JLabel lblTitle = new JLabel("QUẢN LÝ PHÒNG CHIẾU");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(TEXT);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSubtitle = new JLabel("Quản lý danh sách, cấu hình và trạng thái các phòng chiếu phim");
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

        // Cụm phải: Nút Thêm phòng chiếu nổi khối
        btnAdd = createElevatedAddButton("Thêm phòng chiếu");

        JPanel rightHeader = new JPanel(new GridBagLayout());
        rightHeader.setOpaque(false);
        rightHeader.add(btnAdd);

        header.add(titleWrap, BorderLayout.CENTER);
        header.add(rightHeader, BorderLayout.EAST);

        // STATISTICS
        JPanel statistics = new JPanel(new GridLayout(1, 3, 14, 0));
        statistics.setOpaque(false);

        lblTotal = new JLabel("0");
        lblActive = new JLabel("0");
        lblSeats = new JLabel("0");

        statistics.add(createStatCard(
                "TỔNG PHÒNG CHIẾU", lblTotal, "Tất cả phòng trong rạp", BLUE, "room"));
        statistics.add(createStatCard(
                "ĐANG HOẠT ĐỘNG", lblActive, "Sẵn sàng mở suất chiếu", GREEN, "check"));
        statistics.add(createStatCard(
                "TỔNG SỐ GHẾ", lblSeats, "Tổng sức chứa toàn rạp", YELLOW, "seat"));

        // SEARCH PANEL
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setOpaque(false);

        txtSearch = new SearchTextField("Tìm theo tên phòng, loại phòng (2D, 3D, IMAX) hoặc trạng thái...");
        txtSearch.setPreferredSize(new Dimension(240, 40));
        txtSearch.setToolTipText("Tìm theo tên phòng, loại phòng hoặc trạng thái");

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
                "Mã phòng",
                "Tên phòng",
                "Loại phòng",
                "Số lượng ghế",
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

        JLabel lblHint = new JLabel("Chọn một dòng để chỉnh sửa hoặc nhấp đúp để mở form cập nhật phòng chiếu");
        lblHint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblHint.setForeground(MUTED);

        btnEdit = createModernButton("Sửa phòng chiếu", BLUE, "edit");
        btnEdit.setPreferredSize(new Dimension(148, 38));

        btnDelete = createModernButton("Xóa phòng chiếu", RED, "trash");
        btnDelete.setPreferredSize(new Dimension(148, 38));

        JPanel actionButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionButtons.setOpaque(false);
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
        btnAdd.addActionListener(e -> addRoom());
        btnEdit.addActionListener(e -> editRoom());
        btnDelete.addActionListener(e -> deleteRoom());
        btnSearch.addActionListener(e -> searchRoom());

        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            selectedId = -1;
            loadData();
        });

        txtSearch.addActionListener(e -> searchRoom());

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
                    editRoom();
                }
            }
        });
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

        value.setFont(new Font("Segoe UI", Font.BOLD, 25));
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
    // STYLE TABLE
    // ==================================================

    private void styleTable() {
        table.setBackground(TABLE_BG);
        table.setForeground(TEXT);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(42);

        table.setGridColor(new Color(40, 47, 66));
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);

        table.setSelectionBackground(new Color(62, 34, 48));
        table.setSelectionForeground(Color.WHITE);

        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader header = table.getTableHeader();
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

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {

                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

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

                if (column == 0) {
                    label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                    label.setForeground(isSelected ? Color.WHITE : BLUE);
                } else if (column == 2) {
                    label.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    label.setForeground(isSelected ? Color.WHITE : new Color(185, 200, 230));
                } else if (column == 4) {
                    String status = value == null ? "" : value.toString();
                    label.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    if (isSelected) {
                        label.setForeground(Color.WHITE);
                    } else if ("Hoạt động".equalsIgnoreCase(status)) {
                        label.setForeground(GREEN);
                    } else if ("Bảo trì".equalsIgnoreCase(status)) {
                        label.setForeground(YELLOW);
                    } else {
                        label.setForeground(RED);
                    }
                } else {
                    label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                }

                return label;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        table.getColumnModel().getColumn(0).setPreferredWidth(90);
        table.getColumnModel().getColumn(1).setPreferredWidth(210);
        table.getColumnModel().getColumn(2).setPreferredWidth(130);
        table.getColumnModel().getColumn(3).setPreferredWidth(130);
        table.getColumnModel().getColumn(4).setPreferredWidth(160);
    }

    // ==================================================
    // LOAD DATA
    // ==================================================

    private void loadData() {
        try {
            List<PhongChieu> list = service.getAll();
            displayData(list);
            updateStatistics(list);
        } catch (SQLException e) {
            showError("Không thể tải danh sách phòng chiếu!\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    // ==================================================
    // HIEN THI DU LIEU
    // ==================================================

    private void displayData(List<PhongChieu> list) {
        model.setRowCount(0);

        if (list == null) {
            return;
        }

        for (PhongChieu p : list) {
            model.addRow(new Object[]{
                    p.getMaPhong(),
                    p.getTenPhong(),
                    p.getLoaiPhong(),
                    p.getSoLuongGhe(),
                    p.getTrangThai()
            });
        }
    }

    // ==================================================
    // CAP NHAT THONG KE
    // ==================================================

    private void updateStatistics(List<PhongChieu> list) {
        int total = list == null ? 0 : list.size();
        int active = 0;
        int seats = 0;

        if (list != null) {
            for (PhongChieu p : list) {
                if ("Hoạt động".equals(p.getTrangThai())) {
                    active++;
                }
                seats += p.getSoLuongGhe();
            }
        }

        lblTotal.setText(String.valueOf(total));
        lblActive.setText(String.valueOf(active));
        lblSeats.setText(String.valueOf(seats));
    }

    // ==================================================
    // TIM KIEM
    // ==================================================

    private void searchRoom() {
        String keyword = txtSearch.getText().trim();

        try {
            List<PhongChieu> list = keyword.isEmpty()
                    ? service.getAll()
                    : service.search(keyword);

            selectedId = -1;
            displayData(list);
        } catch (SQLException e) {
            showError("Lỗi tìm kiếm!\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    // ==================================================
    // THEM PHONG CHIEU
    // ==================================================

    private void addRoom() {
        PhongChieu p = showRoomDialog(null);

        if (p == null) {
            return;
        }

        try {
            if (service.insert(p)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Thêm phòng chiếu thành công!",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE
                );
                txtSearch.setText("");
                loadData();
            } else {
                showError("Không thể lưu thông tin phòng chiếu!");
            }
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            handleSqlError(e);
        }
    }

    // ==================================================
    // SUA PHONG CHIEU
    // ==================================================

    private void editRoom() {
        if (selectedId == -1) {
            showWarning("Vui lòng chọn phòng chiếu cần sửa!");
            return;
        }

        try {
            PhongChieu old = service.getById(selectedId);

            if (old == null) {
                showError("Không tìm thấy phòng chiếu!");
                loadData();
                return;
            }

            PhongChieu updated = showRoomDialog(old);

            if (updated == null) {
                return;
            }

            updated.setMaPhong(old.getMaPhong());

            if (service.update(updated)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Cập nhật phòng chiếu thành công!",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE
                );
                selectedId = -1;
                loadData();
            } else {
                showError("Không thể lưu thông tin phòng chiếu!");
            }
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            handleSqlError(e);
        }
    }

    // ==================================================
    // XOA PHONG CHIEU
    // ==================================================

    private void deleteRoom() {
        if (selectedId == -1) {
            showWarning("Vui lòng chọn phòng chiếu cần xóa!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn xóa phòng chiếu có mã "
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
                        "Xóa phòng chiếu thành công!",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE
                );
                selectedId = -1;
                loadData();
            } else {
                showError("Không thể xóa phòng chiếu!");
            }
        } catch (SQLException e) {
            showError(
                    "Không thể xóa phòng chiếu!\n"
                    + "Phòng có thể đang được sử dụng trong suất chiếu hoặc ghế.\n"
                    + e.getMessage()
            );
        }
    }

    // ==================================================
    // FORM THEM / SUA (CUSTOM DARK DIALOG)
    // ==================================================

    private PhongChieu showRoomDialog(PhongChieu old) {
        boolean isEdit = old != null;

        Window owner = SwingUtilities.getWindowAncestor(this);

        // Dialog không viền, nền trong suốt -> bo góc mượt, không còn góc trắng
        JDialog dialog = createRoundedDialog(owner);

        JPanel root = createDialogRoot(BG, BORDER, 16);
        root.setLayout(new BorderLayout(0, 14));
        root.setBorder(new EmptyBorder(18, 20, 18, 20));

        // --- DIALOG HEADER ---
        JPanel dialogHeader = new JPanel(new BorderLayout(12, 0));
        dialogHeader.setOpaque(false);

        JPanel leftHead = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftHead.setOpaque(false);
        leftHead.add(createIconBadge("room", isEdit ? BLUE : RED, 38, 18));

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBox.setOpaque(false);

        JLabel lblDialogTitle = new JLabel(isEdit ? "CẬP NHẬT PHÒNG CHIẾU" : "THÊM PHÒNG CHIẾU");
        lblDialogTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblDialogTitle.setForeground(TEXT);

        JLabel lblDialogSub = new JLabel(isEdit
                ? "Chỉnh sửa thông tin và cấu hình phòng chiếu"
                : "Nhập thông tin phòng chiếu phim mới");
        lblDialogSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDialogSub.setForeground(MUTED);

        titleBox.add(lblDialogTitle);
        titleBox.add(lblDialogSub);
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

        // --- DIALOG BODY (FORM CARD) ---
        JTextField txtName = createRoundedInput();
        JTextField txtSeats = createRoundedInput();

        JComboBox<String> cbType = new JComboBox<>(new String[]{"2D", "3D", "IMAX"});
        JComboBox<String> cbStatus = new JComboBox<>(new String[]{"Hoạt động", "Bảo trì", "Ngừng hoạt động"});

        styleComboBox(cbType);
        styleComboBox(cbStatus);

        if (isEdit) {
            txtName.setText(old.getTenPhong());
            txtSeats.setText(String.valueOf(old.getSoLuongGhe()));

            if (old.getLoaiPhong() != null) {
                cbType.setSelectedItem(old.getLoaiPhong());
                if (cbType.getSelectedIndex() == -1) {
                    cbType.addItem(old.getLoaiPhong());
                    cbType.setSelectedItem(old.getLoaiPhong());
                }
            }

            if (old.getTrangThai() != null) {
                cbStatus.setSelectedItem(old.getTrangThai());
                if (cbStatus.getSelectedIndex() == -1) {
                    cbStatus.addItem(old.getTrangThai());
                    cbStatus.setSelectedItem(old.getTrangThai());
                }
            }
        }

        JPanel form = createRoundedCard(PANEL, BORDER, 14);
        form.setLayout(new GridBagLayout());
        form.setBorder(new EmptyBorder(16, 18, 16, 18));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 6, 7, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addFormRow(form, gbc, 0, "Tên phòng *", txtName);
        addFormRow(form, gbc, 1, "Loại phòng", cbType);
        addFormRow(form, gbc, 2, "Số lượng ghế *", txtSeats);
        addFormRow(form, gbc, 3, "Trạng thái", cbStatus);

        // --- DIALOG FOOTER ---
        JPanel dialogFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        dialogFooter.setOpaque(false);

        JButton btnCancel = createModernButton("Hủy bỏ", MUTED_BTN, null);
        btnCancel.setPreferredSize(new Dimension(98, 38));

        JButton btnSave = createModernButton(
                isEdit ? "Lưu thay đổi" : "Thêm phòng chiếu",
                isEdit ? BLUE : RED,
                isEdit ? "edit" : "add"
        );
        btnSave.setPreferredSize(new Dimension(152, 38));

        dialogFooter.add(btnCancel);
        dialogFooter.add(btnSave);

        final PhongChieu[] resultHolder = {null};

        btnCancel.addActionListener(e -> dialog.dispose());

        btnSave.addActionListener(e -> {
            try {
                String name = txtName.getText().trim();
                int seats = Integer.parseInt(txtSeats.getText().trim());

                PhongChieu p = new PhongChieu();
                if (isEdit) {
                    p.setMaPhong(old.getMaPhong());
                }

                p.setTenPhong(name);
                p.setLoaiPhong((String) cbType.getSelectedItem());
                p.setSoLuongGhe(seats);
                p.setTrangThai((String) cbStatus.getSelectedItem());

                resultHolder[0] = p;
                dialog.dispose();

            } catch (NumberFormatException ex) {
                showWarning("Số lượng ghế phải là số nguyên!");
                txtSeats.requestFocusInWindow();
            } catch (IllegalArgumentException ex) {
                showWarning(ex.getMessage());
            }
        });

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
        SwingUtilities.invokeLater(txtName::requestFocusInWindow);
        showRoundedDialog(dialog, this);

        return resultHolder[0];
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

    private JTextField createRoundedInput() {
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
                g2.setColor(focused ? BLUE : BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };

        field.setOpaque(false);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setSelectionColor(BLUE);
        field.setSelectedTextColor(Color.WHITE);
        field.setBorder(new EmptyBorder(8, 12, 8, 12));

        return field;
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

        component.setPreferredSize(new Dimension(260, 38));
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
                case "room":
                    g2.drawRoundRect(2, 2, s - 4, s - 4, 3, 3);
                    g2.drawLine(s / 2, 2, s / 2, s - 2);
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

    private void handleSqlError(SQLException e) {
        if (e.getErrorCode() == 2627 || e.getErrorCode() == 2601) {
            showError("Tên phòng chiếu đã tồn tại!");
        } else {
            showError("Lỗi cơ sở dữ liệu!\n" + e.getMessage());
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