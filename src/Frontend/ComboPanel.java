package Frontend;

import Backend.Combo;
import Backend.ComboService;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicSpinnerUI;
import javax.swing.plaf.basic.ComboPopup;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Area;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.HashMap;

public class ComboPanel extends JPanel {

    // ================= COLORS (DARK CINEMA) =================

    private final Color BACKGROUND = new Color(15, 18, 30);
    private final Color PANEL = new Color(25, 30, 46);
    private final Color CARD = new Color(29, 35, 54);
    private final Color CARD_HOVER = new Color(36, 44, 66);
    private final Color INPUT_BACKGROUND = new Color(29, 35, 52);
    private final Color BORDER = new Color(48, 56, 76);
    private final Color BORDER_LIGHT = new Color(72, 84, 114);

    private final Color RED = new Color(229, 43, 67);
    private final Color PRIMARY = new Color(49, 145, 220);
    private final Color SUCCESS = new Color(20, 180, 130);
    private final Color WARNING = new Color(235, 170, 45);
    private final Color DANGER = new Color(229, 43, 67);
    private final Color MUTED_BUTTON = new Color(65, 75, 98);

    private final Color TEXT = new Color(240, 243, 250);
    private final Color MUTED = new Color(155, 166, 190);

    // ================= SERVICE =================

    private final ComboService comboService = new ComboService();

    // ================= HEADER STATS =================

    private JLabel lblStatTotal;
    private JLabel lblStatActive;
    private JLabel lblStatStopped;

    // ================= FORM =================

    private JTextField txtMaCombo;
    private JTextField txtTenCombo;
    private JTextArea txtMoTa;
    private JTextField txtGia;
    private JSpinner spnSoLuong;
    private JComboBox<String> cboTrangThai;

    // ================= LIST =================

    private JTextField txtTimKiem;
    private JPanel cardContainer;
    private JLabel lblTongSo;
    private JScrollPane comboScrollPane;
    private JPanel gridWrapper;
    private final Map<Integer, Image> comboImageCache = new HashMap<>();
    private String currentStatusFilter = "Tất cả";

    // ================= BUTTONS =================

    private JButton btnThem;
    private JButton btnCapNhat;
    private JButton btnXoa;
    private JButton btnLamMoi;

    // ================= DATA =================

    private List<Combo> allCombos = new ArrayList<>();
    private int selectedId = -1;

    private final DecimalFormat moneyFormat =
            new DecimalFormat(
                    "#,##0",
                    DecimalFormatSymbols.getInstance(new Locale("vi", "VN"))
            );

    private final String[] imageExtensions = {
            ".jpg", ".jpeg", ".png", ".webp"
    };

    private List<File> cachedImages = new ArrayList<>();
    private List<File> imageDirectories = new ArrayList<>();

    // ================= CONSTRUCTOR =================

    public ComboPanel() {

        setLayout(new BorderLayout());
        setBackground(BACKGROUND);

        imageDirectories = getImageDirectories();
        cachedImages = getAllImages(imageDirectories);

        initComponents();
        loadCombos();
    }

    // ================= MAIN UI =================

    private void initComponents() {

        JPanel mainPanel = new JPanel(new BorderLayout(0, 18));
        mainPanel.setBackground(BACKGROUND);
        mainPanel.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel header = createHeader();

        JPanel contentPanel = new JPanel(new BorderLayout(16, 0));
        contentPanel.setBackground(BACKGROUND);

        JPanel formPanel = createFormPanel();
        JPanel listPanel = createListPanel();

        contentPanel.add(formPanel, BorderLayout.WEST);
        contentPanel.add(listPanel, BorderLayout.CENTER);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);
    }

    // ================= HEADER ĐỒNG BỘ PHONG CÁCH MỚI =================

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
                                new Color(BACKGROUND.getRed(), BACKGROUND.getGreen(), BACKGROUND.getBlue(), 0)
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
                new VectorIcon("combo", TEXT, 22).paintIcon(this, g, 0, 0);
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

        JLabel lblTitle = new JLabel("QUẢN LÝ COMBO");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(TEXT);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDescription = new JLabel(
                "Quản lý danh sách combo bắp nước, giá bán và tồn kho phục vụ tại rạp"
        );
        lblDescription.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDescription.setForeground(MUTED);
        lblDescription.setAlignmentX(Component.LEFT_ALIGNMENT);

        titleText.add(lblTitle);
        titleText.add(Box.createVerticalStrut(4));
        titleText.add(lblDescription);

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

        // Cụm phải: Các thẻ thống kê nhanh
        JPanel miniStats = new JPanel(new GridLayout(1, 3, 10, 0));
        miniStats.setOpaque(false);

        lblStatTotal = new JLabel("0");
        lblStatActive = new JLabel("0");
        lblStatStopped = new JLabel("0");

        miniStats.add(createHeaderStatPill("TỔNG COMBO", lblStatTotal, PRIMARY));
        miniStats.add(createHeaderStatPill("ĐANG BÁN", lblStatActive, SUCCESS));
        miniStats.add(createHeaderStatPill("NGỪNG BÁN", lblStatStopped, WARNING));

        JPanel rightHeaderWrap = new JPanel(new GridBagLayout());
        rightHeaderWrap.setOpaque(false);
        rightHeaderWrap.add(miniStats);

        header.add(titleWrap, BorderLayout.CENTER);
        header.add(rightHeaderWrap, BorderLayout.EAST);

        return header;
    }

    private JPanel createHeaderStatPill(String label, JLabel valueLabel, Color accent) {
        JPanel pill = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(PANEL);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(accent);
                g2.fillRoundRect(0, 10, 3, getHeight() - 20, 3, 3);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
            }
        };
        pill.setOpaque(false);
        pill.setBorder(new EmptyBorder(8, 14, 8, 16));
        pill.setPreferredSize(new Dimension(126, 48));

        JPanel textCol = new JPanel(new GridLayout(2, 1, 0, 1));
        textCol.setOpaque(false);

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lbl.setForeground(MUTED);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        valueLabel.setForeground(TEXT);

        textCol.add(lbl);
        textCol.add(valueLabel);

        pill.add(textCol, BorderLayout.CENTER);
        return pill;
    }

    // ================= FORM PANEL =================

    private JPanel createFormPanel() {

        JPanel outerCard = createRoundedCard(PANEL, BORDER, 14);
        outerCard.setLayout(new BorderLayout());
        outerCard.setPreferredSize(new Dimension(310, 0));
        outerCard.setMinimumSize(new Dimension(290, 0));

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(18, 18, 18, 18));

        JPanel formHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        formHeader.setOpaque(false);
        formHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        formHeader.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JPanel badge = createIconBadge("combo", RED, 34, 16);

        JPanel headerLabels = new JPanel(new GridLayout(2, 1, 0, 1));
        headerLabels.setOpaque(false);

        JLabel lblTitle = new JLabel("Thông tin Combo");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(TEXT);

        JLabel lblSub = new JLabel("Thêm mới hoặc chỉnh sửa combo");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSub.setForeground(MUTED);

        headerLabels.add(lblTitle);
        headerLabels.add(lblSub);

        formHeader.add(badge);
        formHeader.add(headerLabels);

        panel.add(formHeader);
        panel.add(Box.createVerticalStrut(14));

        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER);
        sep.setBackground(BORDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(sep);
        panel.add(Box.createVerticalStrut(14));

        // MA COMBO
        txtMaCombo = createTextField(false);
        txtMaCombo.setText("Tự động");
        txtMaCombo.setEditable(false);
        txtMaCombo.setForeground(MUTED);
        txtMaCombo.setFont(new Font("Segoe UI", Font.BOLD, 13));

        addFormField(panel, "Mã combo", txtMaCombo);

        // TEN COMBO
        txtTenCombo = createTextField(true);
        addFormField(panel, "Tên combo *", txtTenCombo);

        // MO TA
        txtMoTa = new JTextArea(3, 20);
        txtMoTa.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtMoTa.setForeground(TEXT);
        txtMoTa.setBackground(INPUT_BACKGROUND);
        txtMoTa.setCaretColor(TEXT);
        txtMoTa.setSelectionColor(PRIMARY);
        txtMoTa.setSelectedTextColor(Color.WHITE);
        txtMoTa.setLineWrap(true);
        txtMoTa.setWrapStyleWord(true);
        txtMoTa.setBorder(new EmptyBorder(8, 10, 8, 10));

        final boolean[] moTaFocused = {false};
        JScrollPane scrollMoTa = new JScrollPane(txtMoTa) {
            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(moTaFocused[0] ? PRIMARY : BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
            }
        };
        txtMoTa.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                moTaFocused[0] = true;
                scrollMoTa.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                moTaFocused[0] = false;
                scrollMoTa.repaint();
            }
        });

        scrollMoTa.setBorder(new EmptyBorder(1, 1, 1, 1));
        scrollMoTa.setOpaque(false);
        scrollMoTa.getViewport().setBackground(INPUT_BACKGROUND);
        scrollMoTa.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollMoTa.setPreferredSize(new Dimension(260, 74));
        scrollMoTa.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));

        styleDarkScrollBar(scrollMoTa.getVerticalScrollBar());
        styleDarkScrollBar(scrollMoTa.getHorizontalScrollBar());

        addFormField(panel, "Mô tả", scrollMoTa);

        // GIA
        txtGia = createTextField(true);
        addFormField(panel, "Giá bán (VNĐ) *", txtGia);

        // SO LUONG
        spnSoLuong = new JSpinner(
                new SpinnerNumberModel(1, 0, 1000000, 1)
        );
        styleDarkSpinner(spnSoLuong);
        addFormField(panel, "Số lượng *", spnSoLuong);

        // TRANG THAI
        cboTrangThai = new JComboBox<>(
                new String[]{"Đang bán", "Ngừng bán"}
        );
        styleDarkComboBox(cboTrangThai);
        addFormField(panel, "Trạng thái", cboTrangThai);

        panel.add(Box.createVerticalStrut(4));

        // BUTTONS
        btnThem = createModernButton("Thêm combo", SUCCESS, "add");
        btnCapNhat = createModernButton("Cập nhật thông tin", PRIMARY, "edit");
        btnXoa = createModernButton("Xóa combo", DANGER, "trash");
        btnLamMoi = createModernButton("Làm mới form", MUTED_BUTTON, "refresh");

        btnThem.addActionListener(e -> addCombo());
        btnCapNhat.addActionListener(e -> updateCombo());
        btnXoa.addActionListener(e -> deleteCombo());
        btnLamMoi.addActionListener(e -> clearForm());

        panel.add(btnThem);
        panel.add(Box.createVerticalStrut(8));
        panel.add(btnCapNhat);
        panel.add(Box.createVerticalStrut(8));
        panel.add(btnXoa);
        panel.add(Box.createVerticalStrut(8));
        panel.add(btnLamMoi);

        panel.add(Box.createVerticalGlue());

        JScrollPane formScroll = new JScrollPane(
                panel,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        formScroll.setBorder(null);
        formScroll.setOpaque(false);
        formScroll.getViewport().setOpaque(false);
        formScroll.getVerticalScrollBar().setUnitIncrement(16);
        styleDarkScrollBar(formScroll.getVerticalScrollBar());

        outerCard.add(formScroll, BorderLayout.CENTER);

        return outerCard;
    }

    // ================= FORM HELPERS =================

    private JTextField createTextField(boolean editable) {

        JTextField field = new JTextField() {
            private boolean focused = false;

            {
                if (editable) {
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
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(editable ? INPUT_BACKGROUND : new Color(22, 27, 42));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(focused ? PRIMARY : BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };

        field.setOpaque(false);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setSelectionColor(PRIMARY);
        field.setSelectedTextColor(Color.WHITE);
        field.setBorder(new EmptyBorder(8, 12, 8, 12));
        field.setPreferredSize(new Dimension(260, 38));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        return field;
    }

    private void styleDarkSpinner(JSpinner spinner) {
        spinner.setFont(new Font("Segoe UI", Font.BOLD, 13));
        spinner.setOpaque(false);
        spinner.setPreferredSize(new Dimension(260, 38));
        spinner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        spinner.setAlignmentX(Component.LEFT_ALIGNMENT);
        spinner.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(1, 2, 1, 2)
        ));
        spinner.setBackground(INPUT_BACKGROUND);

        spinner.setUI(new BasicSpinnerUI() {
            @Override
            protected Component createNextButton() {
                JButton btn = createSpinnerStepButton(true);
                btn.setName("Spinner.nextButton");
                installNextButtonListeners(btn);
                return btn;
            }

            @Override
            protected Component createPreviousButton() {
                JButton btn = createSpinnerStepButton(false);
                btn.setName("Spinner.previousButton");
                installPreviousButtonListeners(btn);
                return btn;
            }
        });

        JSpinner.DefaultEditor spinnerEditor =
                (JSpinner.DefaultEditor) spinner.getEditor();
        spinnerEditor.setBackground(INPUT_BACKGROUND);

        JTextField spinnerTextField = spinnerEditor.getTextField();
        spinnerTextField.setBackground(INPUT_BACKGROUND);
        spinnerTextField.setForeground(TEXT);
        spinnerTextField.setFont(new Font("Segoe UI", Font.BOLD, 13));
        spinnerTextField.setCaretColor(TEXT);
        spinnerTextField.setSelectionColor(PRIMARY);
        spinnerTextField.setSelectedTextColor(Color.WHITE);
        spinnerTextField.setHorizontalAlignment(SwingConstants.LEFT);
        spinnerTextField.setBorder(new EmptyBorder(6, 10, 6, 8));
    }

    private JButton createSpinnerStepButton(boolean up) {
        JButton btn = new JButton() {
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
                g2.setColor(hovered ? CARD_HOVER : INPUT_BACKGROUND);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(hovered ? TEXT : MUTED);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                if (up) {
                    g2.drawPolyline(new int[]{cx - 4, cx, cx + 4}, new int[]{cy + 2, cy - 2, cy + 2}, 3);
                } else {
                    g2.drawPolyline(new int[]{cx - 4, cx, cx + 4}, new int[]{cy - 2, cy + 2, cy - 2}, 3);
                }
                g2.dispose();
            }
        };
        btn.setPreferredSize(new Dimension(28, 17));
        btn.setBorder(new MatteBorder(up ? 0 : 1, 1, 0, 0, BORDER));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void styleDarkComboBox(JComboBox<String> combo) {
        combo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        combo.setForeground(TEXT);
        combo.setBackground(INPUT_BACKGROUND);
        combo.setOpaque(false);
        combo.setFocusable(false);
        combo.setEditable(false);
        combo.setBorder(new EmptyBorder(2, 6, 2, 4));
        combo.setPreferredSize(new Dimension(260, 38));
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        combo.setAlignmentX(Component.LEFT_ALIGNMENT);
        combo.setCursor(new Cursor(Cursor.HAND_CURSOR));

        combo.setUI(new BasicComboBoxUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(INPUT_BACKGROUND);
                g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 10, 10);
                g2.setColor(combo.isPopupVisible() ? PRIMARY : BORDER);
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
                popup.getList().setBackground(INPUT_BACKGROUND);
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
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus
            ) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus
                );

                label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                label.setForeground(TEXT);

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
                        label.setBackground(INPUT_BACKGROUND);
                    }
                }

                return label;
            }
        });
    }

    private void addFormField(
            JPanel panel,
            String title,
            JComponent component
    ) {
        JLabel label = new JLabel(title);

        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(title.endsWith("*") ? TEXT : MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        component.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
        panel.add(component);
        panel.add(Box.createVerticalStrut(11));
    }

    // ================= LIST PANEL =================

    private JPanel createListPanel() {

        JPanel panel = createRoundedCard(PANEL, BORDER, 14);
        panel.setLayout(new BorderLayout(0, 12));
        panel.setBorder(new EmptyBorder(16, 18, 16, 18));

        // SEARCH BAR
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setOpaque(false);

        txtTimKiem = new SearchTextField("Tìm theo mã, tên combo hoặc mô tả...");
        txtTimKiem.setPreferredSize(new Dimension(240, 40));

        JButton btnTimKiem = createModernButton("Tìm kiếm", PRIMARY, "search");
        btnTimKiem.setPreferredSize(new Dimension(112, 40));
        btnTimKiem.setMaximumSize(new Dimension(112, 40));
        btnTimKiem.addActionListener(e -> searchCombos());

        searchPanel.add(txtTimKiem, BorderLayout.CENTER);
        searchPanel.add(btnTimKiem, BorderLayout.EAST);

        // COUNT + QUICK STATUS FILTER
        lblTongSo = new JLabel("Tổng số: 0 combo");
        lblTongSo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTongSo.setForeground(MUTED);

        JPanel filterTabs = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        filterTabs.setOpaque(false);

        ButtonGroup filterGroup = new ButtonGroup();
        filterTabs.add(createFilterPill("Tất cả", filterGroup, true));
        filterTabs.add(createFilterPill("Đang bán", filterGroup, false));
        filterTabs.add(createFilterPill("Ngừng bán", filterGroup, false));

        JPanel infoPanel = new JPanel(new BorderLayout(10, 0));
        infoPanel.setOpaque(false);
        infoPanel.add(lblTongSo, BorderLayout.WEST);
        infoPanel.add(filterTabs, BorderLayout.EAST);

        JPanel topPanel = new JPanel(new BorderLayout(0, 10));
        topPanel.setOpaque(false);
        topPanel.add(searchPanel, BorderLayout.NORTH);
        topPanel.add(infoPanel, BorderLayout.SOUTH);

        // CARD CONTAINER
        cardContainer = new JPanel(new GridLayout(0, 3, 14, 14));
        cardContainer.setOpaque(false);
        cardContainer.setBorder(new EmptyBorder(2, 2, 6, 4));

        gridWrapper = new JPanel();
        gridWrapper.setLayout(new BoxLayout(gridWrapper, BoxLayout.Y_AXIS));
        gridWrapper.setOpaque(false);
        cardContainer.setAlignmentX(Component.LEFT_ALIGNMENT);
        gridWrapper.add(cardContainer);

        comboScrollPane = new JScrollPane(
                gridWrapper,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        comboScrollPane.setBorder(null);
        comboScrollPane.setOpaque(false);
        comboScrollPane.getViewport().setBackground(PANEL);
        comboScrollPane.getViewport().setOpaque(true);
        comboScrollPane.setWheelScrollingEnabled(true);
        comboScrollPane.setViewportBorder(null);

        comboScrollPane.getVerticalScrollBar().setUnitIncrement(22);
        comboScrollPane.getHorizontalScrollBar().setUnitIncrement(22);

        styleDarkScrollBar(comboScrollPane.getVerticalScrollBar());
        styleDarkScrollBar(comboScrollPane.getHorizontalScrollBar());

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(comboScrollPane, BorderLayout.CENTER);

        // SEARCH LISTENER
        txtTimKiem.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        searchCombos();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        searchCombos();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        searchCombos();
                    }
                }
        );

        return panel;
    }

    private JToggleButton createFilterPill(String label, ButtonGroup group, boolean selected) {
        JToggleButton btn = new JToggleButton(label, selected) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color pillAccent = "Đang bán".equals(label)
                        ? SUCCESS
                        : ("Ngừng bán".equals(label) ? WARNING : PRIMARY);

                if (isSelected()) {
                    g2.setColor(new Color(pillAccent.getRed(), pillAccent.getGreen(), pillAccent.getBlue(), 42));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                    g2.setColor(pillAccent);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                } else {
                    g2.setColor(INPUT_BACKGROUND);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                    g2.setColor(BORDER);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setForeground(selected ? TEXT : MUTED);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(4, 12, 4, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addChangeListener(e -> btn.setForeground(btn.isSelected() ? TEXT : MUTED));
        btn.addActionListener(e -> {
            currentStatusFilter = label;
            searchCombos();
        });

        group.add(btn);
        return btn;
    }

    // ================= DARK SCROLLBAR =================

    private void styleDarkScrollBar(JScrollBar scrollBar) {

        scrollBar.setPreferredSize(new Dimension(8, 8));
        scrollBar.setBackground(PANEL);
        scrollBar.setForeground(new Color(65, 75, 100));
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

    // ================= BUTTON =================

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
                    bg = new Color(55, 62, 76);
                } else if (getModel().isPressed()) {
                    bg = color.darker();
                } else if (hovered) {
                    bg = brighten(color, 0.14f);
                } else {
                    bg = color;
                }

                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

                g2.setColor(new Color(255, 255, 255, 38));
                g2.drawLine(5, 1, getWidth() - 6, 1);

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
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        button.setPreferredSize(new Dimension(150, 38));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setBorder(new EmptyBorder(8, 14, 8, 14));

        return button;
    }

    private Color brighten(Color c, float factor) {
        int r = Math.min(255, (int) (c.getRed() + (255 - c.getRed()) * factor));
        int g = Math.min(255, (int) (c.getGreen() + (255 - c.getGreen()) * factor));
        int b = Math.min(255, (int) (c.getBlue() + (255 - c.getBlue()) * factor));
        return new Color(r, g, b);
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

    // ================= LOAD =================

    private void loadCombos() {

        try {

            allCombos = comboService.getAll();
            comboImageCache.clear();

            if (allCombos == null) {
                allCombos = new ArrayList<>();
            }

            updateHeaderStats();
            displayCombos(allCombos);

        } catch (Exception e) {

            showError(
                    "Không thể tải danh sách combo:\n"
                            + e.getMessage()
            );
        }
    }

    private void updateHeaderStats() {
        int total = allCombos == null ? 0 : allCombos.size();
        int active = 0;
        int stopped = 0;

        if (allCombos != null) {
            for (Combo c : allCombos) {
                if ("Đang bán".equalsIgnoreCase(c.getTrangThai())) {
                    active++;
                } else {
                    stopped++;
                }
            }
        }

        if (lblStatTotal != null) lblStatTotal.setText(String.valueOf(total));
        if (lblStatActive != null) lblStatActive.setText(String.valueOf(active));
        if (lblStatStopped != null) lblStatStopped.setText(String.valueOf(stopped));
    }

    // ================= SEARCH =================

    private void searchCombos() {

        if (txtTimKiem == null || cardContainer == null) {
            return;
        }

        String keyword = txtTimKiem.getText()
                .trim()
                .toLowerCase();

        List<Combo> filtered = new ArrayList<>();

        for (Combo combo : allCombos) {

            if (!"Tất cả".equalsIgnoreCase(currentStatusFilter)) {
                String status = combo.getTrangThai() == null ? "" : combo.getTrangThai().trim();
                if (!status.equalsIgnoreCase(currentStatusFilter)) {
                    continue;
                }
            }

            String ma = String.valueOf(combo.getMaCombo()).toLowerCase();

            String ten = combo.getTenCombo() == null
                    ? ""
                    : combo.getTenCombo().toLowerCase();

            String moTa = combo.getMoTa() == null
                    ? ""
                    : combo.getMoTa().toLowerCase();

            if (keyword.isEmpty()
                    || ma.contains(keyword)
                    || ten.contains(keyword)
                    || moTa.contains(keyword)) {

                filtered.add(combo);
            }
        }

        displayCombos(filtered);
    }

    // ================= DISPLAY CARDS =================

    private void displayCombos(List<Combo> list) {
        cardContainer.removeAll();
        cardContainer.setOpaque(false);
        cardContainer.setBorder(new EmptyBorder(2, 2, 8, 4));

        if (list == null || list.isEmpty()) {
            cardContainer.setLayout(new BorderLayout());
            JLabel empty = new JLabel("Không tìm thấy combo nào phù hợp", SwingConstants.CENTER);
            empty.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            empty.setForeground(MUTED);
            cardContainer.add(empty, BorderLayout.CENTER);
            cardContainer.setPreferredSize(new Dimension(200, 220));
        } else {
            cardContainer.setLayout(new BoxLayout(cardContainer, BoxLayout.Y_AXIS));

            // Chia card theo từng hàng cố định để tránh GridLayout tự kéo giãn chiều cao.
            for (int i = 0; i < list.size(); i += 3) {
                JPanel row = new JPanel(new GridLayout(1, 3, 14, 14));
                row.setOpaque(false);
                row.setAlignmentX(Component.LEFT_ALIGNMENT);
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 250));

                int end = Math.min(i + 3, list.size());
                for (int j = i; j < end; j++) {
                    JPanel card = createComboCard(list.get(j));
                    card.setPreferredSize(new Dimension(250, 250));
                    row.add(card);
                }
                cardContainer.add(row);
                if (end < list.size()) {
                    cardContainer.add(Box.createVerticalStrut(14));
                }
            }
        }

        lblTongSo.setText("Hiển thị: " + (list == null ? 0 : list.size()) + " combo");
        cardContainer.revalidate();
        cardContainer.repaint();
        gridWrapper.revalidate();
        gridWrapper.repaint();
        comboScrollPane.revalidate();
    }

    // ================= COMBO CARD =================

    private JPanel createComboCard(Combo combo) {

        boolean selected = combo.getMaCombo() == selectedId;
        final boolean[] hovered = {false};

        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color fill = selected
                        ? new Color(36, 48, 74)
                        : (hovered[0] ? CARD_HOVER : CARD);

                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (selected) {
                    g2.setColor(PRIMARY);
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 14, 14);
                } else {
                    g2.setColor(hovered[0] ? BORDER_LIGHT : BORDER);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                }
                g2.dispose();
            }
        };

        card.setOpaque(false);
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // IMAGE
        ImagePanel imagePanel = new ImagePanel(
                findComboImage(combo),
                combo.getMaCombo(),
                combo.getTrangThai()
        );
        imagePanel.setPreferredSize(new Dimension(250, 142));
        imagePanel.setMinimumSize(new Dimension(0, 142));
        imagePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 142));

        // INFORMATION
        JPanel info = new JPanel(new BorderLayout(0, 8));
        info.setOpaque(false);
        info.setBorder(new EmptyBorder(11, 13, 12, 13));

        JPanel topInfo = new JPanel();
        topInfo.setLayout(new BoxLayout(topInfo, BoxLayout.Y_AXIS));
        topInfo.setOpaque(false);

        JLabel lblTen = new JLabel(
                combo.getTenCombo() == null ? "" : combo.getTenCombo()
        );
        lblTen.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTen.setForeground(TEXT);
        lblTen.setAlignmentX(Component.LEFT_ALIGNMENT);

        String descText = (combo.getMoTa() == null || combo.getMoTa().trim().isEmpty())
                ? "Không có mô tả chi tiết"
                : combo.getMoTa().trim();

        JLabel lblMoTa = new JLabel(
                "<html><div style='width:185px;'>"
                        + escapeHtml(descText)
                        + "</div></html>"
        );
        lblMoTa.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblMoTa.setForeground(MUTED);
        lblMoTa.setAlignmentX(Component.LEFT_ALIGNMENT);

        topInfo.add(lblTen);
        topInfo.add(Box.createVerticalStrut(4));
        topInfo.add(lblMoTa);

        // BOTTOM INFORMATION
        JPanel bottomWrap = new JPanel(new BorderLayout(0, 8));
        bottomWrap.setOpaque(false);

        JPanel divider = new JPanel();
        divider.setBackground(new Color(44, 53, 74));
        divider.setPreferredSize(new Dimension(0, 1));

        JPanel bottomInfo = new JPanel(new BorderLayout(8, 0));
        bottomInfo.setOpaque(false);

        BigDecimal giaVal = combo.getGia() == null ? BigDecimal.ZERO : combo.getGia();
        JLabel lblGia = new JLabel(moneyFormat.format(giaVal) + " VNĐ");
        lblGia.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblGia.setForeground(SUCCESS);

        JLabel lblSoLuong = new JLabel("Kho: " + combo.getSoLuong()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(20, 25, 40));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lblSoLuong.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblSoLuong.setForeground(MUTED);
        lblSoLuong.setBorder(new EmptyBorder(3, 9, 3, 9));

        bottomInfo.add(lblGia, BorderLayout.WEST);
        bottomInfo.add(lblSoLuong, BorderLayout.EAST);

        bottomWrap.add(divider, BorderLayout.NORTH);
        bottomWrap.add(bottomInfo, BorderLayout.SOUTH);

        info.add(topInfo, BorderLayout.NORTH);
        info.add(bottomWrap, BorderLayout.SOUTH);

        card.add(imagePanel, BorderLayout.NORTH);
        card.add(info, BorderLayout.CENTER);

        MouseAdapter listener = new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {
                selectCombo(combo);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                hovered[0] = true;
                card.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered[0] = false;
                card.repaint();
            }
        };

        attachClickAndHoverRecursive(card, listener);

        return card;
    }

    private void attachClickAndHoverRecursive(Component comp, MouseAdapter listener) {
        comp.addMouseListener(listener);
        if (comp instanceof Container) {
            for (Component child : ((Container) comp).getComponents()) {
                attachClickAndHoverRecursive(child, listener);
            }
        }
    }

    // ================= SELECT COMBO =================

    private void selectCombo(Combo combo) {

        selectedId = combo.getMaCombo();

        txtMaCombo.setText("#" + combo.getMaCombo());
        txtMaCombo.setForeground(PRIMARY);
        txtTenCombo.setText(combo.getTenCombo());
        txtMoTa.setText(combo.getMoTa());
        txtGia.setText(moneyFormat.format(combo.getGia()));
        spnSoLuong.setValue(combo.getSoLuong());
        cboTrangThai.setSelectedItem(combo.getTrangThai());

        searchCombos();
    }

    // ================= ADD =================

    private void addCombo() {

        try {

            Combo combo = getComboFromForm();

            comboService.insert(combo);

            JOptionPane.showMessageDialog(
                    this,
                    "Thêm combo thành công!",
                    "Thông báo",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearForm();
            refreshData();

        } catch (IllegalArgumentException e) {

            showWarning(e.getMessage());

        } catch (Exception e) {

            showError("Không thể thêm combo:\n" + e.getMessage());
        }
    }

    // ================= UPDATE =================

    private void updateCombo() {

        if (selectedId <= 0) {
            showWarning("Vui lòng chọn combo cần cập nhật!");
            return;
        }

        try {

            Combo combo = getComboFromForm();

            comboService.update(combo);

            JOptionPane.showMessageDialog(
                    this,
                    "Cập nhật combo thành công!",
                    "Thông báo",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearForm();
            refreshData();

        } catch (IllegalArgumentException e) {

            showWarning(e.getMessage());

        } catch (Exception e) {

            showError("Không thể cập nhật combo:\n" + e.getMessage());
        }
    }

    // ================= DELETE =================

    private void deleteCombo() {

        if (selectedId <= 0) {
            showWarning("Vui lòng chọn combo cần xóa!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn xóa combo này?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            comboService.delete(selectedId);

            JOptionPane.showMessageDialog(
                    this,
                    "Xóa combo thành công!",
                    "Thông báo",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearForm();
            refreshData();

        } catch (Exception e) {

            showError(
                    "Không thể xóa combo. Có thể combo đang được sử dụng.\n"
                            + e.getMessage()
            );
        }
    }

    // ================= GET FORM DATA =================

    private Combo getComboFromForm() {

        String ten = txtTenCombo.getText().trim();
        String moTa = txtMoTa.getText().trim();

        if (ten.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập tên combo!");
        }

        BigDecimal gia = parsePrice(txtGia.getText());

        if (gia.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Giá combo phải lớn hơn 0!");
        }

        int soLuong = (Integer) spnSoLuong.getValue();

        String trangThai = cboTrangThai.getSelectedItem().toString();

        return new Combo(
                selectedId > 0 ? selectedId : 0,
                ten,
                moTa,
                gia,
                soLuong,
                trangThai
        );
    }

    // ================= PARSE PRICE =================

    private BigDecimal parsePrice(String value) {

        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập giá combo!");
        }

        try {

            String clean = value.trim()
                    .replace(".", "")
                    .replace(",", "")
                    .replace(" ", "");

            return new BigDecimal(clean);

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException("Giá combo không hợp lệ!");
        }
    }

    // ================= CLEAR FORM =================

    private void clearForm() {

        selectedId = -1;

        txtMaCombo.setText("Tự động");
        txtMaCombo.setForeground(MUTED);
        txtTenCombo.setText("");
        txtMoTa.setText("");
        txtGia.setText("");

        spnSoLuong.setValue(1);
        cboTrangThai.setSelectedIndex(0);

        searchCombos();
        txtTenCombo.requestFocusInWindow();
    }

    // ================= REFRESH =================

    private void refreshData() {

        String keyword = txtTimKiem.getText().trim();

        loadCombos();

        if (!keyword.isEmpty() || !"Tất cả".equalsIgnoreCase(currentStatusFilter)) {
            searchCombos();
        }
    }

    // =========================================================
    // FIND COMBO IMAGE
    // =========================================================

    private Image findComboImage(Combo combo) {
        if (combo == null) return null;
        int id = combo.getMaCombo();
        if (comboImageCache.containsKey(id)) return comboImageCache.get(id);
        Image image = findComboImageUncached(combo);
        comboImageCache.put(id, image);
        return image;
    }

    private Image findComboImageUncached(Combo combo) {

        if (combo == null) {
            return null;
        }

        String id = String.valueOf(combo.getMaCombo());

        String rawName = combo.getTenCombo() == null
                ? ""
                : combo.getTenCombo().trim();

        String normalizedName = normalizeFileName(rawName);

        List<String> fileNames = new ArrayList<>();

        fileNames.add("combo_" + id);
        fileNames.add("combo" + id);
        fileNames.add("Combo_" + id);
        fileNames.add(id);

        if (!normalizedName.isEmpty()) {
            fileNames.add(normalizedName);
            fileNames.add("combo_" + normalizedName);
        }

        for (File directory : imageDirectories) {

            for (String fileName : fileNames) {

                for (String ext : imageExtensions) {

                    File file = new File(directory, fileName + ext);

                    if (file.exists() && file.isFile()) {
                        Image image = loadImage(file);

                        if (image != null) {
                            return image;
                        }
                    }
                }
            }
        }

        for (File directory : imageDirectories) {

            File[] files = directory.listFiles();

            if (files == null) {
                continue;
            }

            for (File file : files) {

                if (!file.isFile()) {
                    continue;
                }

                String lowerFile = file.getName().toLowerCase();

                for (String baseName : fileNames) {

                    String lowerBase = baseName.toLowerCase();

                    for (String ext : imageExtensions) {

                        if (lowerFile.equals(lowerBase + ext)) {

                            Image image = loadImage(file);

                            if (image != null) {
                                return image;
                            }
                        }
                    }
                }
            }
        }

        if (!normalizedName.isEmpty()) {

            String searchName = normalizedName.toLowerCase();

            for (File directory : imageDirectories) {

                File[] files = directory.listFiles();

                if (files == null) {
                    continue;
                }

                Arrays.sort(files, Comparator.comparing(
                        File::getName,
                        String.CASE_INSENSITIVE_ORDER
                ));

                for (File file : files) {

                    if (!file.isFile() || !isImageFile(file)) {
                        continue;
                    }

                    String fileName = getFileNameWithoutExtension(file)
                            .toLowerCase();

                    if (fileName.startsWith(searchName)
                            || fileName.contains(searchName)) {

                        Image image = loadImage(file);

                        if (image != null) {
                            return image;
                        }
                    }
                }
            }
        }

        if (cachedImages != null && !cachedImages.isEmpty()) {

            int index = Math.floorMod(
                    combo.getMaCombo(),
                    cachedImages.size()
            );

            return loadImage(cachedImages.get(index));
        }

        return null;
    }

    // ================= FIND IMAGE DIRECTORIES =================

    private List<File> getImageDirectories() {

        List<File> directories = new ArrayList<>();

        String[] folderNames = {
                "images",
                "image",
                "src/images",
                "src/image",
                "resources/images",
                "src/resources/images",
                "src/main/resources/images",
                "src/Frontend/images"
        };

        File current = new File(System.getProperty("user.dir"));

        for (int level = 0; current != null && level <= 5; level++) {

            for (String folderName : folderNames) {

                File directory = new File(current, folderName);

                addDirectoryIfNotExists(directories, directory);
            }

            current = current.getParentFile();
        }

        File projectDirectory = new File(System.getProperty("user.dir"));

        File directImages = new File(projectDirectory, "images");

        addDirectoryIfNotExists(directories, directImages);

        return directories;
    }

    // ================= ADD IMAGE DIRECTORY =================

    private void addDirectoryIfNotExists(
            List<File> directories,
            File directory
    ) {

        if (directory == null
                || !directory.exists()
                || !directory.isDirectory()) {
            return;
        }

        try {

            File canonical = directory.getCanonicalFile();

            for (File existing : directories) {

                if (existing.getCanonicalFile().equals(canonical)) {
                    return;
                }
            }

            directories.add(canonical);

        } catch (Exception e) {

            if (!directories.contains(directory)) {
                directories.add(directory);
            }
        }
    }

    // ================= LOAD IMAGE =================

    private Image loadImage(File file) {

        if (file == null
                || !file.exists()
                || !file.isFile()) {
            return null;
        }

        try {

            ImageIcon icon = new ImageIcon(file.getAbsolutePath());

            if (icon.getIconWidth() <= 0
                    || icon.getIconHeight() <= 0) {
                return null;
            }

            return icon.getImage();

        } catch (Exception e) {

            return null;
        }
    }

    // ================= GET ALL IMAGES =================

    private List<File> getAllImages(List<File> directories) {

        List<File> images = new ArrayList<>();

        for (File directory : directories) {

            File[] files = directory.listFiles();

            if (files == null) {
                continue;
            }

            for (File file : files) {

                if (file.isFile() && isImageFile(file)) {

                    boolean exists = false;

                    try {

                        File canonical = file.getCanonicalFile();

                        for (File current : images) {

                            if (current.getCanonicalFile().equals(canonical)) {
                                exists = true;
                                break;
                            }
                        }

                        if (!exists) {
                            images.add(canonical);
                        }

                    } catch (Exception e) {

                        if (!images.contains(file)) {
                            images.add(file);
                        }
                    }
                }
            }
        }

        images.sort(
                Comparator.comparing(
                        File::getName,
                        String.CASE_INSENSITIVE_ORDER
                )
        );

        return images;
    }

    // ================= CHECK IMAGE =================

    private boolean isImageFile(File file) {

        if (file == null) {
            return false;
        }

        String name = file.getName().toLowerCase();

        for (String ext : imageExtensions) {

            if (name.endsWith(ext)) {
                return true;
            }
        }

        return false;
    }

    // ================= GET FILE NAME =================

    private String getFileNameWithoutExtension(File file) {

        String name = file.getName();

        int dot = name.lastIndexOf('.');

        if (dot > 0) {
            return name.substring(0, dot);
        }

        return name;
    }

    // ================= NORMALIZE FILE NAME =================

    private String normalizeFileName(String name) {

        if (name == null) {
            return "";
        }

        return name.trim()
                .replaceAll("[\\\\/:*?\"<>|]", "_")
                .replaceAll("\\s+", "_");
    }

    // ================= ESCAPE HTML =================

    private String escapeHtml(String value) {

        if (value == null) {
            return "";
        }

        return value.replace("&", "&" + "amp;")
                .replace("<", "&" + "lt;")
                .replace(">", "&" + "gt;")
                .replace("\"", "&" + "quot;");
    }

    // ================= IMAGE PANEL =================

    private class ImagePanel extends JPanel {

        private final Image image;
        private final int maCombo;
        private final String trangThai;

        public ImagePanel(Image image, int maCombo, String trangThai) {

            this.image = image;
            this.maCombo = maCombo;
            this.trangThai = trangThai == null ? "" : trangThai.trim();

            setOpaque(false);
            setPreferredSize(new Dimension(220, 142));
            setMinimumSize(new Dimension(0, 142));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 142));
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            int width = getWidth();
            int height = getHeight();

            if (width <= 0 || height <= 0) {
                g2.dispose();
                return;
            }

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );
            g2.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR
            );
            g2.setRenderingHint(
                    RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY
            );

            Area topRoundedClip = new Area(
                    new RoundRectangle2D.Float(1, 1, width - 2, height + 14, 13, 13)
            );
            topRoundedClip.intersect(
                    new Area(new Rectangle(1, 1, width - 2, height - 1))
            );
            g2.setClip(topRoundedClip);

            if (image != null) {

                int imgWidth = image.getWidth(this);
                int imgHeight = image.getHeight(this);

                if (imgWidth > 0 && imgHeight > 0) {

                    double scale = Math.max(
                            (double) width / imgWidth,
                            (double) height / imgHeight
                    );

                    int drawWidth = (int) Math.ceil(imgWidth * scale);
                    int drawHeight = (int) Math.ceil(imgHeight * scale);

                    int x = (width - drawWidth) / 2;
                    int y = (height - drawHeight) / 2;

                    g2.drawImage(
                            image,
                            x,
                            y,
                            drawWidth,
                            drawHeight,
                            this
                    );

                    GradientPaint topShade = new GradientPaint(
                            0, 0, new Color(10, 14, 24, 135),
                            0, 44, new Color(10, 14, 24, 0)
                    );
                    g2.setPaint(topShade);
                    g2.fillRect(0, 0, width, 44);
                }

            } else {

                g2.setColor(new Color(34, 42, 64));
                g2.fillRect(0, 0, width, height);

                int circleSize = 58;
                int cx = width / 2;
                int cy = height / 2 - 6;

                g2.setColor(new Color(49, 61, 90));
                g2.fillOval(cx - circleSize / 2, cy - circleSize / 2, circleSize, circleSize);

                g2.setColor(MUTED);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawPolygon(
                        new int[]{cx - 12, cx + 2, cx, cx - 10},
                        new int[]{cy - 4, cy - 4, cy + 12, cy + 12},
                        4
                );
                g2.drawRect(cx + 5, cy - 6, 8, 18);
                g2.drawLine(cx + 9, cy - 11, cx + 9, cy - 6);

                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                g2.setColor(MUTED);
                String text = "Chưa có hình ảnh";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(
                        text,
                        (width - fm.stringWidth(text)) / 2,
                        height - 10
                );
            }

            // Badge Ma combo
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            FontMetrics fmCode = g2.getFontMetrics();
            String codeLabel = "#" + maCombo;
            int codeW = fmCode.stringWidth(codeLabel) + 16;
            int badgeH = 22;

            g2.setColor(new Color(15, 19, 32, 205));
            g2.fillRoundRect(10, 10, codeW, badgeH, 11, 11);
            g2.setColor(new Color(255, 255, 255, 45));
            g2.drawRoundRect(10, 10, codeW - 1, badgeH - 1, 11, 11);
            g2.setColor(TEXT);
            g2.drawString(codeLabel, 18, 10 + (badgeH + fmCode.getAscent() - fmCode.getDescent()) / 2);

            // Badge Trang thai
            if (!trangThai.isEmpty()) {
                boolean active = "Đang bán".equalsIgnoreCase(trangThai);
                Color stColor = active ? SUCCESS : WARNING;
                int stW = fmCode.stringWidth(trangThai) + 18;
                int stX = width - stW - 10;

                g2.setColor(new Color(15, 19, 32, 215));
                g2.fillRoundRect(stX, 10, stW, badgeH, 11, 11);
                g2.setColor(new Color(stColor.getRed(), stColor.getGreen(), stColor.getBlue(), 160));
                g2.drawRoundRect(stX, 10, stW - 1, badgeH - 1, 11, 11);

                g2.setColor(stColor);
                g2.drawString(trangThai, stX + 9, 10 + (badgeH + fmCode.getAscent() - fmCode.getDescent()) / 2);
            }

            g2.dispose();
        }
    }

    // ================= UI HELPERS =================

    private class SearchTextField extends JTextField {
        private final String placeholder;
        private boolean focused = false;

        public SearchTextField(String placeholder) {
            this.placeholder = placeholder;
            setOpaque(false);
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
            setForeground(TEXT);
            setCaretColor(TEXT);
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

            g2.setColor(INPUT_BACKGROUND);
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
                case "combo": {
                    float scale = s / 16f;
                    int x1 = Math.round(2 * scale);
                    int x2 = Math.round(9 * scale);
                    int x3 = Math.round(8 * scale);
                    int x4 = Math.round(3 * scale);
                    int yTop = Math.round(6 * scale);
                    int yBot = s - Math.round(2 * scale);
                    g2.drawPolygon(
                            new int[]{x1, x2, x3, x4},
                            new int[]{yTop, yTop, yBot, yBot},
                            4
                    );
                    int cupX = Math.round(11 * scale);
                    int cupW = Math.max(4, Math.round(4 * scale));
                    int cupY = Math.round(5 * scale);
                    g2.drawLine(cupX, cupY, cupX + cupW, cupY);
                    g2.drawRect(cupX, cupY, cupW, yBot - cupY);
                    int strawX = cupX + cupW / 2;
                    g2.drawLine(strawX, Math.round(2 * scale), strawX, cupY);
                    break;
                }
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

    // ================= MESSAGE =================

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