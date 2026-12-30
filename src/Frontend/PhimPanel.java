package Frontend;

import Backend.Phim;
import Backend.PhimService;
import Backend.TheLoai;
import Backend.TheLoaiDAO;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.ComboPopup;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PhimPanel extends JPanel {

    private final PhimService phimService = new PhimService();
    private final TheLoaiDAO theLoaiDAO = new TheLoaiDAO();

    private final Color BG = new Color(15, 18, 30);
    private final Color CARD = new Color(25, 30, 46);
    private final Color CARD_HOVER = new Color(32, 39, 59);
    private final Color INPUT_BG = new Color(29, 35, 52);
    private final Color RED = new Color(229, 43, 67);
    private final Color BLUE = new Color(49, 145, 220);
    private final Color GREEN = new Color(20, 180, 130);
    private final Color YELLOW = new Color(235, 170, 45);
    private final Color MUTED_BTN = new Color(65, 75, 98);
    private final Color WHITE = new Color(240, 243, 250);
    private final Color MUTED = new Color(155, 166, 190);
    private final Color BORDER = new Color(48, 56, 76);
    private final Color BORDER_LIGHT = new Color(72, 84, 114);

    private static final int GAP = 18;
    private static final int MIN_CARD_W = 200;
    private static final int INFO_H = 104;
    private static final double POSTER_RATIO = 1.48;

    private final Map<String, BufferedImage> posterCache = new HashMap<>();

    private JPanel movieContainer;
    private SearchTextField txtSearch;
    private JLabel lblCount;

    public PhimPanel() {
        setLayout(new BorderLayout());
        setOpaque(true);
        setBackground(BG);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        initUI();
        loadMovies();
    }

    // =====================================================
    // GIAO DIỆN CHÍNH
    // =====================================================

    private void initUI() {

        // HEADER ĐỒNG BỘ PHONG CÁCH MỚI
        JPanel top = new JPanel(new BorderLayout(16, 0)) {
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
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(2, 2, 16, 2));

        // Cụm trái: Squircle Icon + Tiêu đề + Mô tả
        JPanel left = new JPanel(new BorderLayout(16, 0));
        left.setOpaque(false);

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
                new VectorIcon("movie", WHITE, 22).paintIcon(this, g, 0, 0);
            }
        };
        iconComp.setPreferredSize(new Dimension(22, 22));
        iconComp.setOpaque(false);
        heroIcon.add(iconComp);

        JPanel iconWrap = new JPanel(new GridBagLayout());
        iconWrap.setOpaque(false);
        iconWrap.add(heroIcon);

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setOpaque(false);

        JLabel title = new JLabel("KHÁM PHÁ PHIM");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "Quản lý thư viện phim, thông tin phát hành và poster"
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        heading.add(title);
        heading.add(Box.createVerticalStrut(4));
        heading.add(subtitle);

        JPanel textWrap = new JPanel(new GridBagLayout());
        textWrap.setOpaque(false);
        GridBagConstraints tGbc = new GridBagConstraints();
        tGbc.gridx = 0;
        tGbc.gridy = 0;
        tGbc.weightx = 1.0;
        tGbc.fill = GridBagConstraints.HORIZONTAL;
        tGbc.anchor = GridBagConstraints.WEST;
        textWrap.add(heading, tGbc);

        left.add(iconWrap, BorderLayout.WEST);
        left.add(textWrap, BorderLayout.CENTER);

        // Cụm phải: Tìm kiếm + Nút Thêm phim nổi khối
        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );
        actions.setOpaque(false);

        txtSearch = new SearchTextField("Nhập tên phim cần tìm...");
        txtSearch.setPreferredSize(new Dimension(240, 40));
        txtSearch.setToolTipText("Nhập tên phim cần tìm");

        JButton btnSearch = createModernButton("Tìm kiếm", BLUE, "search");
        JButton btnAdd = createElevatedAddButton("Thêm phim");

        actions.add(txtSearch);
        actions.add(btnSearch);
        actions.add(btnAdd);

        JPanel rightWrap = new JPanel(new GridBagLayout());
        rightWrap.setOpaque(false);
        rightWrap.add(actions);

        top.add(left, BorderLayout.CENTER);
        top.add(rightWrap, BorderLayout.EAST);

        // SECTION HEADER
        JPanel sectionHeader = new JPanel(new BorderLayout());
        sectionHeader.setOpaque(false);
        sectionHeader.setBorder(new EmptyBorder(16, 2, 14, 2));

        JPanel sectionLeft = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 0)
        );
        sectionLeft.setOpaque(false);

        JLabel sectionTitle = new JLabel("Tất cả phim");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        sectionTitle.setForeground(WHITE);

        lblCount = new JLabel("0 phim") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(
                        BLUE.getRed(), BLUE.getGreen(), BLUE.getBlue(), 28
                ));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(),
                        getHeight(), getHeight());
                g2.setColor(new Color(
                        BLUE.getRed(), BLUE.getGreen(), BLUE.getBlue(), 95
                ));
                g2.drawRoundRect(0, 0, getWidth() - 1,
                        getHeight() - 1, getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };

        lblCount.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblCount.setForeground(BLUE);
        lblCount.setBorder(new EmptyBorder(4, 11, 4, 11));

        sectionLeft.add(sectionTitle);
        sectionLeft.add(lblCount);
        sectionHeader.add(sectionLeft, BorderLayout.WEST);

        // headerArea có nền đặc để che sạch mọi thứ vẽ tràn phía sau
        JPanel headerArea = new JPanel(new BorderLayout());
        headerArea.setOpaque(true);
        headerArea.setBackground(BG);
        headerArea.add(top, BorderLayout.NORTH);
        headerArea.add(sectionHeader, BorderLayout.CENTER);

        add(headerArea, BorderLayout.NORTH);

        movieContainer = new GridPanel();
        movieContainer.setOpaque(true);
        movieContainer.setLayout(new ResponsiveGridLayout(
                GAP, GAP, MIN_CARD_W, POSTER_RATIO, INFO_H
        ));
        movieContainer.setBackground(BG);

        JScrollPane scroll = new JScrollPane(
                movieContainer,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );

        scroll.setBorder(null);
        scroll.setOpaque(true);
        scroll.setBackground(BG);
        scroll.getViewport().setOpaque(true);
        scroll.getViewport().setBackground(BG);
        // Buộc Swing vẽ lại toàn bộ vùng khi cuộn, tránh để lại vệt ảnh cũ
        scroll.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        scroll.getVerticalScrollBar().setPreferredSize(
                new Dimension(8, 0)
        );
        scroll.getVerticalScrollBar().setUI(new DarkScrollBarUI());

        add(scroll, BorderLayout.CENTER);

        btnSearch.addActionListener(e -> searchMovies());
        txtSearch.addActionListener(e -> searchMovies());
        btnAdd.addActionListener(e -> openMovieDialog(null));
    }

    // =====================================================
    // NÚT HIỆN ĐẠI
    // =====================================================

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

    private JButton createModernButton(
            String text, Color baseColor, String iconType
    ) {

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

                Color fill = hovered
                        ? brighten(baseColor, 0.14f)
                        : baseColor;

                g2.setColor(fill);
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
        int r = Math.min(255,
                (int) (c.getRed() + (255 - c.getRed()) * factor));
        int g = Math.min(255,
                (int) (c.getGreen() + (255 - c.getGreen()) * factor));
        int b = Math.min(255,
                (int) (c.getBlue() + (255 - c.getBlue()) * factor));
        return new Color(r, g, b);
    }

    // =====================================================
    // NÚT SỬA / XÓA
    // =====================================================

    private JButton createSmallButton(String text, Color bg, Color fg) {

        JButton b = new JButton(text) {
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
                g2.setColor(hovered ? brighten(bg, 0.16f) : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 7, 7);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1,
                        getHeight() - 1, 7, 7);
                g2.dispose();
                super.paintComponent(g);
            }
        };

        b.setUI(new BasicButtonUI());
        b.setFont(new Font("Segoe UI", Font.BOLD, 11));
        b.setForeground(fg);
        b.setBackground(bg);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(42, 24));

        return b;
    }

    // =====================================================
    // TẢI DANH SÁCH PHIM
    // =====================================================

    private void loadMovies() {

        posterCache.clear();

        try {
            showMovies(phimService.getAll());
        } catch (SQLException e) {
            showError("Không thể tải danh sách phim!\n" + e.getMessage());
        }
    }

    // =====================================================
    // TÌM KIẾM PHIM
    // =====================================================

    private void searchMovies() {
        try {
            String keyword = txtSearch.getText().trim();
            showMovies(phimService.search(keyword));
        } catch (SQLException e) {
            showError("Tìm kiếm thất bại!\n" + e.getMessage());
        }
    }

    // =====================================================
    // HIỂN THỊ DANH SÁCH PHIM
    // =====================================================

    private void showMovies(List<Phim> movies) {

        movieContainer.removeAll();
        lblCount.setText(movies.size() + " phim");

        for (Phim p : movies) {
            movieContainer.add(createMovieCard(p));
        }

        movieContainer.revalidate();
        movieContainer.repaint();
    }

    // =====================================================
    // CARD PHIM
    // =====================================================

    private JPanel createMovieCard(Phim p) {

        final boolean[] isHovered = {false};

        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isHovered[0] ? CARD_HOVER : CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isHovered[0] ? RED : BORDER);
                g2.drawRoundRect(0, 0,
                        getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
            }
        };

        card.setOpaque(false);
        card.setBorder(new EmptyBorder(1, 1, 1, 1));

        PosterPanel poster = new PosterPanel(
                loadPoster(p.getHinhAnh()),
                safe(p.getTenPhim()),
                CARD
        );

        JPanel info = new JPanel(new GridLayout(3, 1, 0, 5));
        info.setOpaque(false);
        info.setBorder(new EmptyBorder(10, 12, 11, 12));

        JLabel name = new JLabel(safe(p.getTenPhim()));
        name.setFont(new Font("Segoe UI", Font.BOLD, 14));
        name.setForeground(WHITE);

        String daoDien = safe(p.getDaoDien());
        String doTuoi = safe(p.getDoTuoi());

        String metaText = (daoDien.isEmpty() ? "Chưa rõ" : daoDien)
                + "  •  " + p.getThoiLuong() + "'"
                + (doTuoi.isEmpty() ? "" : "  •  " + doTuoi);

        JLabel sub = new JLabel(metaText);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        sub.setForeground(MUTED);

        String st = safe(p.getTrangThai());
        Color stColor;

        if ("Đang chiếu".equalsIgnoreCase(st)) {
            stColor = GREEN;
        } else if ("Sắp chiếu".equalsIgnoreCase(st)) {
            stColor = YELLOW;
        } else {
            stColor = MUTED;
        }

        JLabel status = new JLabel(st) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(
                        stColor.getRed(), stColor.getGreen(),
                        stColor.getBlue(), 28
                ));
                g2.fillRoundRect(0, 1, getWidth(),
                        getHeight() - 2, 12, 12);
                g2.setColor(stColor);
                g2.fillOval(7, (getHeight() - 5) / 2, 5, 5);
                g2.dispose();
                super.paintComponent(g);
            }
        };

        status.setFont(new Font("Segoe UI", Font.BOLD, 10));
        status.setForeground(stColor);
        status.setBorder(new EmptyBorder(2, 16, 2, 8));

        JButton btnEdit = createSmallButton(
                "Sửa", new Color(38, 46, 68), WHITE
        );

        JButton btnDelete = createSmallButton(
                "Xóa", new Color(56, 32, 44),
                new Color(255, 115, 128)
        );

        JPanel btns = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 5, 0)
        );
        btns.setOpaque(false);
        btns.add(btnEdit);
        btns.add(btnDelete);

        JPanel bottom = new JPanel(new BorderLayout(4, 0));
        bottom.setOpaque(false);
        bottom.add(status, BorderLayout.WEST);
        bottom.add(btns, BorderLayout.EAST);

        info.add(name);
        info.add(sub);
        info.add(bottom);

        card.add(poster, BorderLayout.CENTER);
        card.add(info, BorderLayout.SOUTH);

        MouseAdapter hover = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered[0] = true;
                card.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (card.getMousePosition(true) == null) {
                    isHovered[0] = false;
                    card.repaint();
                }
            }
        };

        card.addMouseListener(hover);
        poster.addMouseListener(hover);
        info.addMouseListener(hover);

        btnEdit.addActionListener(e -> openMovieDialog(p));
        btnDelete.addActionListener(e -> deleteMovie(p));

        return card;
    }

    // =====================================================
    // TẢI POSTER
    // =====================================================

    private BufferedImage loadPoster(String path) {

        if (path == null || path.trim().isEmpty()) {
            return null;
        }

        if (posterCache.containsKey(path)) {
            return posterCache.get(path);
        }

        BufferedImage img = null;

        try {
            File file = new File(path);

            if (!file.isAbsolute()) {
                file = new File(System.getProperty("user.dir"), path);
            }

            if (file.exists()) {
                img = ImageIO.read(file);
            }
        } catch (Exception ignored) {
        }

        posterCache.put(path, img);
        return img;
    }

    public void openAddDialog() {
        openMovieDialog(null);
    }

    // =====================================================
    // DIALOG THÊM / SỬA PHIM
    // =====================================================

    private void openMovieDialog(Phim oldMovie) {

        boolean isEdit = oldMovie != null;
        Color modeColor = isEdit ? BLUE : RED;

        JDialog dialog = new JDialog(
                (Frame) SwingUtilities.getWindowAncestor(this),
                isEdit ? "Cập nhật phim" : "Thêm phim mới",
                true
        );

        dialog.setUndecorated(true);
        dialog.setSize(820, 780);
        dialog.setMinimumSize(new Dimension(740, 650));
        dialog.setLocationRelativeTo(this);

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

        // =================================================
        // HEADER
        // =================================================

        JPanel header = new JPanel(new BorderLayout(14, 0));
        header.setBackground(BG);
        header.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, BORDER),
                new EmptyBorder(18, 24, 18, 20)
        ));

        JPanel headerLeft = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 14, 0)
        );
        headerLeft.setOpaque(false);

        JPanel headerIcon = createIconBadge(
                isEdit ? "edit" : "movie", modeColor, 42, 19
        );

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);

        JLabel title = new JLabel(
                isEdit ? "CẬP NHẬT PHIM" : "THÊM PHIM MỚI"
        );
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(WHITE);

        JLabel subtitle = new JLabel(
                isEdit
                        ? "Chỉnh sửa thông tin bộ phim trong hệ thống"
                        : "Điền thông tin bên dưới để thêm phim mới vào thư viện"
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(MUTED);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(3));
        titlePanel.add(subtitle);

        headerLeft.add(headerIcon);
        headerLeft.add(titlePanel);

        final boolean[] closeHovered = {false};

        JButton btnClose = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(closeHovered[0]
                        ? new Color(RED.getRed(), RED.getGreen(),
                        RED.getBlue(), 42)
                        : CARD);

                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 9, 9);
                g2.setColor(closeHovered[0] ? RED : BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1,
                        getHeight() - 1, 9, 9);

                g2.setColor(closeHovered[0] ? RED : MUTED);
                g2.setStroke(new BasicStroke(
                        1.8f, BasicStroke.CAP_ROUND,
                        BasicStroke.JOIN_ROUND
                ));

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

        header.add(headerLeft, BorderLayout.WEST);
        header.add(closeWrap, BorderLayout.EAST);

        final Point[] dragOffset = {null};

        header.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                dragOffset[0] = e.getPoint();
            }
        });

        header.addMouseMotionListener(new MouseMotionAdapter() {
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

        root.add(header, BorderLayout.NORTH);

        // =================================================
        // FORM
        // =================================================

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD);
        form.setBorder(new EmptyBorder(18, 24, 22, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 8, 7, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        JTextField txtTen = createDialogField(
                INPUT_BG, BORDER, WHITE, modeColor
        );
        JTextField txtDaoDien = createDialogField(
                INPUT_BG, BORDER, WHITE, modeColor
        );
        JTextField txtDienVien = createDialogField(
                INPUT_BG, BORDER, WHITE, modeColor
        );
        JTextField txtThoiLuong = createDialogField(
                INPUT_BG, BORDER, WHITE, modeColor
        );
        JTextField txtNgayBD = createDialogField(
                INPUT_BG, BORDER, WHITE, modeColor
        );
        JTextField txtNgayKT = createDialogField(
                INPUT_BG, BORDER, WHITE, modeColor
        );
        JTextField txtNgonNgu = createDialogField(
                INPUT_BG, BORDER, WHITE, modeColor
        );
        JTextField txtAnh = createDialogField(
                INPUT_BG, BORDER, WHITE, modeColor
        );

        JComboBox<String> cboDoTuoi = createDialogCombo(
                INPUT_BG, WHITE, modeColor,
                new String[]{"P", "K", "T13", "T16", "T18", "C"}
        );
        cboDoTuoi.setSelectedIndex(0);

        JComboBox<String> cboTrangThai = createDialogCombo(
                INPUT_BG, WHITE, modeColor,
                new String[]{"Đang chiếu", "Sắp chiếu", "Ngừng chiếu"}
        );
        cboTrangThai.setSelectedIndex(0);

        addSectionHeader(
                form, gbc, 0, "THÔNG TIN CƠ BẢN", BLUE
        );

        addDialogField(
                form, gbc, 0, 1, "Tên phim *", txtTen, WHITE
        );
        addDialogField(
                form, gbc, 1, 1, "Đạo diễn", txtDaoDien, MUTED
        );

        addDialogField(
                form, gbc, 0, 2, "Diễn viên", txtDienVien, MUTED
        );
        addDialogField(
                form, gbc, 1, 2, "Thời lượng (phút) *",
                txtThoiLuong, WHITE
        );

        addSectionHeader(
                form, gbc, 3, "LỊCH PHÁT HÀNH & PHÂN LOẠI", GREEN
        );

        addDialogField(
                form, gbc, 0, 4,
                "Ngày khởi chiếu (yyyy-MM-dd)", txtNgayBD, MUTED
        );
        addDialogField(
                form, gbc, 1, 4,
                "Ngày kết thúc (yyyy-MM-dd)", txtNgayKT, MUTED
        );

        addDialogField(
                form, gbc, 0, 5, "Ngôn ngữ", txtNgonNgu, MUTED
        );
        addDialogField(
                form, gbc, 1, 5, "Độ tuổi", cboDoTuoi, MUTED
        );

        addDialogField(
                form, gbc, 0, 6, "Trạng thái", cboTrangThai, MUTED
        );

        // =================================================
        // CHỌN NHIỀU THỂ LOẠI (THẺ PILL BO GÓC HIỆN ĐẠI)
        // =================================================

        addSectionHeader(
                form, gbc, 7, "THỂ LOẠI PHIM", YELLOW
        );

        JPanel genrePanel = new JPanel(new BorderLayout(0, 12)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0,
                        getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
            }
        };

        genrePanel.setOpaque(false);
        genrePanel.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel genreTop = new JPanel(new BorderLayout(10, 0));
        genreTop.setOpaque(false);

        JLabel lblGenreHint = new JLabel(
                "Chọn một hoặc nhiều thể loại phù hợp với phim"
        );
        lblGenreHint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblGenreHint.setForeground(MUTED);

        final int[] selectedGenreCount = {0};

        JLabel lblClearGenres = new JLabel("Bỏ chọn");
        lblClearGenres.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblClearGenres.setForeground(MUTED);
        lblClearGenres.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblClearGenres.setVisible(false);

        JLabel lblGenreCount = new JLabel("Đã chọn: 0") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                Color badgeColor = selectedGenreCount[0] > 0 ? BLUE : MUTED;
                g2.setColor(new Color(
                        badgeColor.getRed(), badgeColor.getGreen(),
                        badgeColor.getBlue(), selectedGenreCount[0] > 0 ? 32 : 20
                ));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(),
                        getHeight(), getHeight());
                g2.setColor(new Color(
                        badgeColor.getRed(), badgeColor.getGreen(),
                        badgeColor.getBlue(), selectedGenreCount[0] > 0 ? 105 : 55
                ));
                g2.drawRoundRect(0, 0, getWidth() - 1,
                        getHeight() - 1, getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lblGenreCount.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblGenreCount.setForeground(MUTED);
        lblGenreCount.setBorder(new EmptyBorder(3, 11, 3, 11));

        JPanel genreTopRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        genreTopRight.setOpaque(false);
        genreTopRight.add(lblClearGenres);
        genreTopRight.add(lblGenreCount);

        genreTop.add(lblGenreHint, BorderLayout.WEST);
        genreTop.add(genreTopRight, BorderLayout.EAST);

        JPanel genreList = new JPanel(new WrapLayout(FlowLayout.LEFT, 9, 9, 710));
        genreList.setOpaque(false);

        List<JCheckBox> genreChecks = new ArrayList<>();
        List<Integer> selectedGenreIdsWhenEdit = new ArrayList<>();

        Runnable refreshGenreCounter = () -> {
            int count = 0;
            for (JCheckBox item : genreChecks) {
                if (item.isSelected()) {
                    count++;
                }
            }
            selectedGenreCount[0] = count;
            lblGenreCount.setText("Đã chọn: " + count);
            lblGenreCount.setForeground(count > 0 ? BLUE : MUTED);
            lblGenreCount.repaint();
            lblClearGenres.setVisible(count > 0);
        };

        lblClearGenres.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                lblClearGenres.setForeground(RED);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                lblClearGenres.setForeground(MUTED);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                for (JCheckBox item : genreChecks) {
                    item.setSelected(false);
                }
                refreshGenreCounter.run();
            }
        });

        try {
            List<TheLoai> allGenres = theLoaiDAO.getAll();

            if (allGenres == null || allGenres.isEmpty()) {
                JLabel empty = new JLabel("Chưa có thể loại trong hệ thống.");
                empty.setForeground(MUTED);
                empty.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                genreList.add(empty);
            } else {
                for (TheLoai genre : allGenres) {
                    JCheckBox chip = createGenreChip(genre, BLUE);
                    chip.addItemListener(e -> refreshGenreCounter.run());
                    genreChecks.add(chip);
                    genreList.add(chip);
                }
            }

        } catch (SQLException ex) {
            showError(
                    "Không thể tải danh sách thể loại!\n" + ex.getMessage()
            );
        }

        genrePanel.add(genreTop, BorderLayout.NORTH);
        genrePanel.add(genreList, BorderLayout.CENTER);

        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        form.add(genrePanel, gbc);

        // =================================================
        // POSTER
        // =================================================

        addSectionHeader(
                form, gbc, 9, "POSTER & MÔ TẢ NỘI DUNG", YELLOW
        );

        JPanel posterSection = new JPanel(
                new BorderLayout(16, 0)
        ) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0,
                        getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
            }
        };

        posterSection.setOpaque(false);
        posterSection.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel lblPreview = new JLabel(
                "<html><center>CHƯA CÓ<br>POSTER</center></html>",
                SwingConstants.CENTER
        );

        lblPreview.setPreferredSize(new Dimension(112, 152));
        lblPreview.setOpaque(true);
        lblPreview.setBackground(INPUT_BG);
        lblPreview.setForeground(MUTED);
        lblPreview.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblPreview.setBorder(new LineBorder(BORDER, 1));

        JPanel posterRight = new JPanel();
        posterRight.setLayout(new BoxLayout(
                posterRight, BoxLayout.Y_AXIS
        ));
        posterRight.setOpaque(false);

        JLabel posterTitle = new JLabel("POSTER PHIM");
        posterTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        posterTitle.setForeground(WHITE);
        posterTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPath = new JLabel("Đường dẫn hình ảnh");
        lblPath.setForeground(MUTED);
        lblPath.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblPath.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnChoose = createModernButton(
                "Chọn poster", new Color(48, 65, 95), "image"
        );

        btnChoose.setPreferredSize(new Dimension(132, 38));

        JPanel pathPanel = new JPanel(new BorderLayout(8, 0));
        pathPanel.setOpaque(false);
        pathPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        pathPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 38)
        );

        txtAnh.setPreferredSize(new Dimension(250, 38));
        pathPanel.add(txtAnh, BorderLayout.CENTER);
        pathPanel.add(btnChoose, BorderLayout.EAST);

        JLabel hint = new JLabel(
                "Hỗ trợ định dạng ảnh JPG, JPEG, PNG • Tỷ lệ chuẩn 2:3"
        );
        hint.setForeground(MUTED);
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);

        posterRight.add(posterTitle);
        posterRight.add(Box.createVerticalStrut(10));
        posterRight.add(lblPath);
        posterRight.add(Box.createVerticalStrut(6));
        posterRight.add(pathPanel);
        posterRight.add(Box.createVerticalStrut(10));
        posterRight.add(hint);

        posterSection.add(lblPreview, BorderLayout.WEST);
        posterSection.add(posterRight, BorderLayout.CENTER);

        gbc.gridx = 0;
        gbc.gridy = 10;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        form.add(posterSection, gbc);

        // =================================================
        // MÔ TẢ
        // =================================================

        JTextArea txtMoTa = new JTextArea(4, 20);
        txtMoTa.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtMoTa.setForeground(WHITE);
        txtMoTa.setBackground(INPUT_BG);
        txtMoTa.setCaretColor(Color.WHITE);
        txtMoTa.setLineWrap(true);
        txtMoTa.setWrapStyleWord(true);
        txtMoTa.setBorder(new EmptyBorder(10, 12, 10, 12));

        JScrollPane scrollMoTa = new JScrollPane(txtMoTa);
        scrollMoTa.setPreferredSize(new Dimension(500, 96));
        scrollMoTa.setBorder(new LineBorder(BORDER, 1));
        scrollMoTa.getViewport().setBackground(INPUT_BG);
        scrollMoTa.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        scrollMoTa.getVerticalScrollBar().setPreferredSize(
                new Dimension(7, 0)
        );

        txtMoTa.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                scrollMoTa.setBorder(new LineBorder(modeColor, 1));
            }

            @Override
            public void focusLost(FocusEvent e) {
                scrollMoTa.setBorder(new LineBorder(BORDER, 1));
            }
        });

        JPanel motaPanel = new JPanel(new BorderLayout(0, 8)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0,
                        getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
            }
        };

        motaPanel.setOpaque(false);
        motaPanel.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel motaTitle = new JLabel("MÔ TẢ NỘI DUNG PHIM");
        motaTitle.setForeground(WHITE);
        motaTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));

        motaPanel.add(motaTitle, BorderLayout.NORTH);
        motaPanel.add(scrollMoTa, BorderLayout.CENTER);

        gbc.gridy = 11;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        form.add(motaPanel, gbc);

        // =================================================
        // CẬP NHẬT POSTER XEM TRƯỚC
        // =================================================

        Runnable updatePoster = () -> {

            String path = txtAnh.getText().trim();

            if (path.isEmpty()) {
                lblPreview.setIcon(null);
                lblPreview.setText(
                        "<html><center>CHƯA CÓ<br>POSTER</center></html>"
                );
                return;
            }

            File file = new File(path);

            if (!file.isAbsolute()) {
                file = new File(
                        System.getProperty("user.dir"), path
                );
            }

            if (file.exists()) {
                ImageIcon original = new ImageIcon(file.getAbsolutePath());

                Image image = original.getImage().getScaledInstance(
                        112, 152, Image.SCALE_SMOOTH
                );

                lblPreview.setText("");
                lblPreview.setIcon(new ImageIcon(image));

            } else {
                lblPreview.setIcon(null);
                lblPreview.setText(
                        "<html><center>KHÔNG TÌM<br>THẤY ẢNH</center></html>"
                );
            }
        };

        txtAnh.addActionListener(e -> updatePoster.run());

        btnChoose.addActionListener(e -> {

            JFileChooser chooser = new JFileChooser();

            chooser.setFileFilter(
                    new javax.swing.filechooser.FileNameExtensionFilter(
                            "Hình ảnh JPG, PNG",
                            "jpg", "jpeg", "png"
                    )
            );

            if (chooser.showOpenDialog(dialog)
                    == JFileChooser.APPROVE_OPTION) {

                File file = chooser.getSelectedFile();
                txtAnh.setText(file.getAbsolutePath());
                updatePoster.run();
            }
        });

        // =================================================
        // ĐỔ DỮ LIỆU KHI SỬA
        // =================================================

        if (isEdit) {

            txtTen.setText(safe(oldMovie.getTenPhim()));
            txtDaoDien.setText(safe(oldMovie.getDaoDien()));
            txtDienVien.setText(safe(oldMovie.getDienVien()));
            txtThoiLuong.setText(
                    String.valueOf(oldMovie.getThoiLuong())
            );
            txtNgayBD.setText(safe(oldMovie.getNgayKhoiChieu()));
            txtNgayKT.setText(safe(oldMovie.getNgayKetThuc()));
            txtNgonNgu.setText(safe(oldMovie.getNgonNgu()));
            txtAnh.setText(safe(oldMovie.getHinhAnh()));
            txtMoTa.setText(safe(oldMovie.getMoTa()));

            cboDoTuoi.setSelectedItem(oldMovie.getDoTuoi());
            cboTrangThai.setSelectedItem(oldMovie.getTrangThai());

            updatePoster.run();

            try {
                selectedGenreIdsWhenEdit.addAll(
                        phimService.getTheLoaiByPhim(oldMovie.getMaPhim())
                );

                Set<Integer> selectedSet = new HashSet<>(
                        selectedGenreIdsWhenEdit
                );

                for (JCheckBox check : genreChecks) {
                    Object id = check.getClientProperty("maTheLoai");

                    if (id instanceof Number) {
                        check.setSelected(
                                selectedSet.contains(
                                        ((Number) id).intValue()
                                )
                        );
                    }
                }

                refreshGenreCounter.run();

            } catch (SQLException ex) {
                showError(
                        "Không thể tải thể loại của phim!\n"
                                + ex.getMessage()
                );
            }
        }

        // =================================================
        // SCROLL FORM
        // =================================================

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        scroll.setBackground(CARD);
        scroll.getViewport().setBackground(CARD);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        scroll.getVerticalScrollBar().setPreferredSize(
                new Dimension(8, 0)
        );

        root.add(scroll, BorderLayout.CENTER);

        // =================================================
        // FOOTER
        // =================================================

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(BG);
        footer.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, BORDER),
                new EmptyBorder(14, 24, 14, 24)
        ));

        JLabel note = new JLabel(
                "* Vui lòng nhập đầy đủ thông tin bắt buộc và chọn thể loại phim"
        );
        note.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        note.setForeground(MUTED);

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );
        buttons.setOpaque(false);

        JButton btnCancel = createModernButton(
                "Hủy", MUTED_BTN, "close"
        );

        JButton btnSave = createModernButton(
                isEdit ? "Lưu thay đổi" : "Lưu phim",
                modeColor,
                isEdit ? "edit" : "add"
        );

        buttons.add(btnCancel);
        buttons.add(btnSave);

        footer.add(note, BorderLayout.WEST);
        footer.add(buttons, BorderLayout.EAST);

        root.add(footer, BorderLayout.SOUTH);

        btnCancel.addActionListener(e -> dialog.dispose());

        // =================================================
        // LƯU PHIM VÀ THỂ LOẠI
        // =================================================

        btnSave.addActionListener(e -> {

            try {

                if (txtTen.getText().trim().isEmpty()) {
                    showError("Vui lòng nhập tên phim!");
                    txtTen.requestFocus();
                    return;
                }

                if (txtThoiLuong.getText().trim().isEmpty()) {
                    showError("Vui lòng nhập thời lượng phim!");
                    txtThoiLuong.requestFocus();
                    return;
                }

                List<Integer> selectedGenreIds = new ArrayList<>();

                for (JCheckBox check : genreChecks) {
                    if (check.isSelected()) {
                        Object id = check.getClientProperty("maTheLoai");

                        if (id instanceof Number) {
                            selectedGenreIds.add(
                                    ((Number) id).intValue()
                            );
                        }
                    }
                }

                if (selectedGenreIds.isEmpty()) {
                    showError("Vui lòng chọn ít nhất một thể loại phim!");
                    return;
                }

                Phim p = isEdit ? oldMovie : new Phim();

                p.setTenPhim(txtTen.getText().trim());
                p.setDaoDien(txtDaoDien.getText().trim());
                p.setDienVien(txtDienVien.getText().trim());

                p.setThoiLuong(
                        Integer.parseInt(txtThoiLuong.getText().trim())
                );

                p.setNgayKhoiChieu(txtNgayBD.getText().trim());
                p.setNgayKetThuc(txtNgayKT.getText().trim());
                p.setNgonNgu(txtNgonNgu.getText().trim());

                p.setDoTuoi(cboDoTuoi.getSelectedItem() == null
                        ? ""
                        : cboDoTuoi.getSelectedItem().toString());

                p.setTrangThai(cboTrangThai.getSelectedItem() == null
                        ? ""
                        : cboTrangThai.getSelectedItem().toString());

                p.setHinhAnh(txtAnh.getText().trim());
                p.setMoTa(txtMoTa.getText().trim());

                if (isEdit) {

                    if (!phimService.update(p, selectedGenreIds)) {
                        showError("Cập nhật phim thất bại!");
                        return;
                    }

                    showDialogMessage(
                            dialog,
                            "CẬP NHẬT THÀNH CÔNG",
                            "Thông tin phim và thể loại đã được cập nhật.",
                            true
                    );

                } else {

                    if (!phimService.insert(p, selectedGenreIds)) {
                        showError("Thêm phim thất bại!");
                        return;
                    }

                    showDialogMessage(
                            dialog,
                            "THÊM PHIM THÀNH CÔNG",
                            "Phim mới và thể loại đã được lưu vào hệ thống.",
                            true
                    );
                }

                dialog.dispose();
                loadMovies();

            } catch (NumberFormatException ex) {
                showError("Thời lượng phải là số nguyên!");

            } catch (Exception ex) {
                showError(
                        ex.getMessage() == null
                                ? "Có lỗi xảy ra khi lưu phim!"
                                : ex.getMessage()
                );
            }
        });

        root.registerKeyboardAction(
                e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT
        );

        dialog.setContentPane(root);
        SwingUtilities.invokeLater(() -> {
            form.revalidate();
            txtTen.requestFocusInWindow();
        });
        dialog.setVisible(true);
    }

    // =====================================================
    // THẺ CHỌN THỂ LOẠI BO GÓC (CUSTOM PILL CHECKBOX)
    // =====================================================

    private JCheckBox createGenreChip(TheLoai genre, Color accent) {
        final boolean[] hovered = {false};

        JCheckBox chip = new JCheckBox(genre.getTenTheLoai()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                boolean selected = isSelected();

                Color fill;
                Color stroke;

                if (selected) {
                    fill = new Color(accent.getRed(), accent.getGreen(),
                            accent.getBlue(), hovered[0] ? 46 : 34);
                    stroke = accent;
                } else {
                    fill = hovered[0] ? new Color(36, 44, 65) : INPUT_BG;
                    stroke = hovered[0] ? BORDER_LIGHT : BORDER;
                }

                g2.setColor(fill);
                g2.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);

                g2.setColor(stroke);
                g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);

                g2.dispose();
                super.paintComponent(g);
            }
        };

        chip.putClientProperty("maTheLoai", genre.getMaTheLoai());
        chip.setOpaque(false);
        chip.setContentAreaFilled(false);
        chip.setBorderPainted(false);
        chip.setFocusPainted(false);
        chip.setCursor(new Cursor(Cursor.HAND_CURSOR));
        chip.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chip.setForeground(new Color(215, 222, 238));
        chip.setIconTextGap(8);
        chip.setBorder(new EmptyBorder(7, 11, 7, 13));
        chip.setIcon(new GenreCheckIcon(accent, hovered));

        chip.addItemListener(e -> {
            boolean sel = chip.isSelected();
            chip.setFont(new Font("Segoe UI", sel ? Font.BOLD : Font.PLAIN, 12));
            chip.setForeground(sel ? WHITE : new Color(215, 222, 238));
            chip.repaint();
        });

        chip.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered[0] = true;
                chip.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered[0] = false;
                chip.repaint();
            }
        });

        return chip;
    }

    private class GenreCheckIcon implements Icon {
        private final Color accent;
        private final boolean[] hovered;
        private static final int SIZE = 15;

        public GenreCheckIcon(Color accent, boolean[] hovered) {
            this.accent = accent;
            this.hovered = hovered;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            boolean selected = (c instanceof AbstractButton)
                    && ((AbstractButton) c).isSelected();

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            if (selected) {
                g2.setColor(accent);
                g2.fillRoundRect(x, y, SIZE, SIZE, 5, 5);

                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.85f,
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawPolyline(
                        new int[]{x + 3, x + 6, x + 12},
                        new int[]{y + 8, y + 11, y + 4},
                        3
                );
            } else {
                g2.setColor(BG);
                g2.fillRoundRect(x, y, SIZE, SIZE, 5, 5);
                g2.setColor(hovered[0] ? accent : BORDER_LIGHT);
                g2.drawRoundRect(x, y, SIZE - 1, SIZE - 1, 5, 5);
            }

            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return SIZE;
        }

        @Override
        public int getIconHeight() {
            return SIZE;
        }
    }

    // =====================================================
    // WRAP LAYOUT (TỰ XUỐNG DÒNG CHO CÁC THẺ THỂ LOẠI)
    // =====================================================

    private static class WrapLayout extends FlowLayout {
        private final int fallbackWidth;

        public WrapLayout(int align, int hgap, int vgap, int fallbackWidth) {
            super(align, hgap, vgap);
            this.fallbackWidth = fallbackWidth;
        }

        @Override
        public Dimension preferredLayoutSize(Container target) {
            return layoutSize(target, true);
        }

        @Override
        public Dimension minimumLayoutSize(Container target) {
            Dimension minimum = layoutSize(target, false);
            minimum.width -= (getHgap() + 1);
            return minimum;
        }

        private Dimension layoutSize(Container target, boolean preferred) {
            synchronized (target.getTreeLock()) {
                int targetWidth = target.getWidth();
                if (targetWidth <= 0) {
                    Container parent = target.getParent();
                    while (parent != null) {
                        if (parent.getWidth() > 0) {
                            targetWidth = parent.getWidth();
                            break;
                        }
                        parent = parent.getParent();
                    }
                }
                if (targetWidth <= 0) {
                    targetWidth = fallbackWidth;
                }

                int hgap = getHgap();
                int vgap = getVgap();
                Insets insets = target.getInsets();
                int horizontalInsetsAndGap = insets.left + insets.right + (hgap * 2);
                int maxWidth = Math.max(120, targetWidth - horizontalInsetsAndGap);

                Dimension dim = new Dimension(0, 0);
                int rowWidth = 0;
                int rowHeight = 0;

                int nmembers = target.getComponentCount();
                for (int i = 0; i < nmembers; i++) {
                    Component m = target.getComponent(i);
                    if (m.isVisible()) {
                        Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
                        if (rowWidth + d.width > maxWidth && rowWidth > 0) {
                            addRow(dim, rowWidth, rowHeight);
                            rowWidth = 0;
                            rowHeight = 0;
                        }
                        if (rowWidth != 0) {
                            rowWidth += hgap;
                        }
                        rowWidth += d.width;
                        rowHeight = Math.max(rowHeight, d.height);
                    }
                }
                addRow(dim, rowWidth, rowHeight);

                dim.width += horizontalInsetsAndGap;
                dim.height += insets.top + insets.bottom + vgap * 2;
                return dim;
            }
        }

        private void addRow(Dimension dim, int rowWidth, int rowHeight) {
            dim.width = Math.max(dim.width, rowWidth);
            if (dim.height > 0) {
                dim.height += getVgap();
            }
            dim.height += rowHeight;
        }
    }

    // =====================================================
    // TIÊU ĐỀ NHÓM
    // =====================================================

    private void addSectionHeader(
            JPanel panel,
            GridBagConstraints gbc,
            int row,
            String text,
            Color accent
    ) {

        JPanel section = new JPanel(new BorderLayout(10, 0));
        section.setOpaque(false);
        section.setBorder(new EmptyBorder(
                row == 0 ? 0 : 8, 0, 2, 0
        ));

        JPanel left = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 0)
        );
        left.setOpaque(false);

        JPanel dot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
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
                g.drawLine(
                        0, getHeight() / 2,
                        getWidth(), getHeight() / 2
                );
            }
        };

        line.setOpaque(false);

        section.add(left, BorderLayout.WEST);
        section.add(line, BorderLayout.CENTER);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.weightx = 1;

        panel.add(section, gbc);
    }

    // =====================================================
    // Ô NHẬP LIỆU
    // =====================================================

    private JTextField createDialogField(
            Color background,
            Color border,
            Color foreground,
            Color focusColor
    ) {

        JTextField txt = new JTextField() {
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
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(focused
                        ? new Color(34, 41, 61)
                        : background);
                g2.fillRoundRect(
                        0, 0, getWidth() - 1, getHeight() - 1, 10, 10
                );
                g2.setColor(focused ? focusColor : border);
                g2.drawRoundRect(
                        0, 0, getWidth() - 1, getHeight() - 1, 10, 10
                );
                g2.dispose();
                super.paintComponent(g);
            }
        };

        txt.setOpaque(false);
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txt.setForeground(foreground);
        txt.setCaretColor(Color.WHITE);
        txt.setPreferredSize(new Dimension(250, 38));
        txt.setBorder(new EmptyBorder(8, 12, 8, 12));

        return txt;
    }

    // =====================================================
    // COMBOBOX
    // =====================================================

    private JComboBox<String> createDialogCombo(
            Color background,
            Color foreground,
            Color focusColor,
            String[] values
    ) {

        JComboBox<String> combo = new JComboBox<>(values);

        combo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        combo.setBackground(background);
        combo.setForeground(foreground);
        combo.setOpaque(false);
        combo.setFocusable(false);
        combo.setPreferredSize(new Dimension(250, 38));
        combo.setBorder(new EmptyBorder(2, 6, 2, 4));
        combo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        combo.setSelectedIndex(-1);

        combo.setUI(new BasicComboBoxUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(background);
                g2.fillRoundRect(
                        0, 0, c.getWidth() - 1, c.getHeight() - 1, 10, 10
                );
                g2.setColor(combo.isPopupVisible()
                        ? focusColor : BORDER);
                g2.drawRoundRect(
                        0, 0, c.getWidth() - 1, c.getHeight() - 1, 10, 10
                );
                g2.dispose();
                super.paint(g, c);
            }

            @Override
            protected JButton createArrowButton() {
                JButton btn = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(
                                RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON
                        );
                        g2.setColor(MUTED);
                        g2.setStroke(new BasicStroke(
                                1.7f, BasicStroke.CAP_ROUND,
                                BasicStroke.JOIN_ROUND
                        ));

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
                BasicComboPopup popup =
                        (BasicComboPopup) super.createPopup();

                popup.setBorder(new LineBorder(BORDER, 1));
                popup.getList().setBackground(background);
                popup.getList().setForeground(foreground);

                return popup;
            }

            @Override
            public void paintCurrentValueBackground(
                    Graphics g, Rectangle bounds, boolean hasFocus
            ) {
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

                label.setText(value == null ? "" : value.toString());
                label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                label.setForeground(foreground);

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
                        label.setBackground(background);
                    }
                }

                return label;
            }
        });

        return combo;
    }

    // =====================================================
    // THÊM TRƯỜNG VÀO FORM
    // =====================================================

    private void addDialogField(
            JPanel panel,
            GridBagConstraints gbc,
            int column,
            int row,
            String label,
            Component component,
            Color labelColor
    ) {

        JPanel fieldPanel = new JPanel();
        fieldPanel.setLayout(new BoxLayout(
                fieldPanel, BoxLayout.Y_AXIS
        ));
        fieldPanel.setOpaque(false);

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(labelColor);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (component instanceof JComponent) {
            ((JComponent) component).setAlignmentX(
                    Component.LEFT_ALIGNMENT
            );
        }

        fieldPanel.add(lbl);
        fieldPanel.add(Box.createVerticalStrut(6));
        fieldPanel.add(component);

        gbc.gridx = column;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        panel.add(fieldPanel, gbc);
    }

    // =====================================================
    // THÔNG BÁO THÀNH CÔNG
    // =====================================================

    private void showDialogMessage(
            Component parent,
            String title,
            String message,
            boolean success
    ) {

        Color accent = success ? GREEN : RED;

        JDialog dialog = new JDialog(
                (Frame) SwingUtilities.getWindowAncestor(parent),
                title,
                true
        );

        dialog.setUndecorated(true);
        dialog.setSize(390, 225);
        dialog.setLocationRelativeTo(parent);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(
                content, BoxLayout.Y_AXIS
        ));
        content.setBackground(CARD);
        content.setBorder(new CompoundBorder(
                new LineBorder(BORDER_LIGHT, 1),
                new EmptyBorder(24, 26, 22, 26)
        ));

        JPanel badge = createIconBadge(
                success ? "check" : "close", accent, 46, 20
        );
        badge.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(WHITE);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblMessage = new JLabel(message);
        lblMessage.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblMessage.setForeground(MUTED);
        lblMessage.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnOK = createModernButton(
                "Đóng", accent, null
        );

        btnOK.setPreferredSize(new Dimension(120, 36));
        btnOK.setAlignmentX(Component.CENTER_ALIGNMENT);

        content.add(badge);
        content.add(Box.createVerticalStrut(12));
        content.add(lblTitle);
        content.add(Box.createVerticalStrut(6));
        content.add(lblMessage);
        content.add(Box.createVerticalStrut(20));
        content.add(btnOK);

        btnOK.addActionListener(e -> dialog.dispose());

        dialog.setContentPane(content);
        dialog.setVisible(true);
    }

    // =====================================================
    // XÓA PHIM
    // =====================================================

    private void deleteMovie(Phim p) {

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn xóa phim \""
                        + p.getTenPhim() + "\" không?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            if (phimService.delete(p.getMaPhim())) {

                JOptionPane.showMessageDialog(
                        this, "Xóa phim thành công!"
                );

                loadMovies();

            } else {
                showError("Xóa phim thất bại!");
            }

        } catch (SQLException e) {
            showError("Không thể xóa phim!\n" + e.getMessage());
        }
    }

    // =====================================================
    // CHUỖI AN TOÀN
    // =====================================================

    private String safe(String value) {
        return value == null ? "" : value;
    }

    // =====================================================
    // THÔNG BÁO LỖI
    // =====================================================

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Thông báo",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // =====================================================
    // SEARCH FIELD
    // =====================================================

    private class SearchTextField extends JTextField {

        private final String placeholder;
        private boolean focused = false;

        public SearchTextField(String placeholder) {

            this.placeholder = placeholder;

            setOpaque(false);
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
            setForeground(WHITE);
            setCaretColor(WHITE);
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
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(CARD);
            g2.fillRoundRect(
                    0, 0, getWidth() - 1, getHeight() - 1, 10, 10
            );

            g2.setColor(focused ? BLUE : BORDER);
            g2.drawRoundRect(
                    0, 0, getWidth() - 1, getHeight() - 1, 10, 10
            );

            g2.setColor(focused ? BLUE : MUTED);
            g2.setStroke(new BasicStroke(
                    1.6f, BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND
            ));

            int cy = getHeight() / 2;
            g2.drawOval(13, cy - 6, 10, 10);
            g2.drawLine(21, cy + 2, 25, cy + 6);

            g2.dispose();
            super.paintComponent(g);

            if (getText().isEmpty() && !focused) {
                Graphics2D gText = (Graphics2D) g.create();
                gText.setRenderingHint(
                        RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON
                );

                gText.setFont(getFont());
                gText.setColor(MUTED);

                FontMetrics fm = gText.getFontMetrics();
                int ty = (getHeight() - fm.getHeight()) / 2
                        + fm.getAscent();

                gText.drawString(placeholder, 36, ty);
                gText.dispose();
            }
        }
    }

    // =====================================================
    // DARK SCROLLBAR
    // =====================================================

    private class DarkScrollBarUI extends BasicScrollBarUI {

        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(58, 68, 92);
            trackColor = BG;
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
        protected void paintTrack(
                Graphics g, JComponent c, Rectangle trackBounds
        ) {
            g.setColor(BG);
            g.fillRect(
                    trackBounds.x, trackBounds.y,
                    trackBounds.width, trackBounds.height
            );
        }

        @Override
        protected void paintThumb(
                Graphics g, JComponent c, Rectangle thumbBounds
        ) {

            if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(thumbColor);
            g2.fillRoundRect(
                    thumbBounds.x + 1,
                    thumbBounds.y + 2,
                    thumbBounds.width - 2,
                    thumbBounds.height - 4,
                    8, 8
            );

            g2.dispose();
        }
    }

    // =====================================================
    // ICON BADGE
    // =====================================================

    private JPanel createIconBadge(
            String iconType,
            Color accent,
            int boxSize,
            int iconSize
    ) {

        JPanel iconBadge = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(new Color(
                        accent.getRed(), accent.getGreen(),
                        accent.getBlue(), 28
                ));

                g2.fillRoundRect(
                        0, 0, getWidth(), getHeight(), 11, 11
                );

                g2.setColor(new Color(
                        accent.getRed(), accent.getGreen(),
                        accent.getBlue(), 85
                ));

                g2.drawRoundRect(
                        0, 0, getWidth() - 1,
                        getHeight() - 1, 11, 11
                );

                g2.dispose();
            }
        };

        iconBadge.setOpaque(false);
        iconBadge.setPreferredSize(
                new Dimension(boxSize, boxSize)
        );
        iconBadge.setMaximumSize(
                new Dimension(boxSize, boxSize)
        );

        JComponent ic = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                new VectorIcon(
                        iconType, accent, iconSize
                ).paintIcon(this, g, 0, 0);
            }
        };

        ic.setPreferredSize(new Dimension(iconSize, iconSize));
        ic.setOpaque(false);

        iconBadge.add(ic);

        return iconBadge;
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

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(
                    RenderingHints.KEY_STROKE_CONTROL,
                    RenderingHints.VALUE_STROKE_PURE
            );

            g2.translate(x, y);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(
                    1.65f, BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND
            ));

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

                case "edit":
                    g2.drawLine(3, s - 3, 6, s - 3);
                    g2.drawLine(3, s - 3, 3, s - 6);
                    g2.drawLine(3, s - 6, s - 5, 2);
                    g2.drawLine(6, s - 3, s - 2, 5);
                    g2.drawLine(s - 5, 2, s - 2, 5);
                    break;

                case "close":
                    g2.drawLine(3, 3, s - 4, s - 4);
                    g2.drawLine(s - 4, 3, 3, s - 4);
                    break;

                case "check":
                    g2.drawPolyline(
                            new int[]{2, s / 2 - 1, s - 2},
                            new int[]{s / 2, s - 4, 3},
                            3
                    );
                    break;

                case "image":
                    g2.drawRoundRect(1, 2, s - 3, s - 5, 3, 3);
                    g2.fillOval(4, 5, 2, 2);
                    g2.drawPolyline(
                            new int[]{
                                    2, s / 2 - 1,
                                    s / 2 + 1, s - 3
                            },
                            new int[]{
                                    s - 4, s / 2 + 1,
                                    s / 2 + 3, s - 5
                            },
                            4
                    );
                    break;

                case "movie":
                    g2.drawRoundRect(1, 2, s - 3, s - 5, 3, 3);
                    g2.drawLine(4, 2, 4, s - 3);
                    g2.drawLine(s - 5, 2, s - 5, s - 3);
                    g2.drawLine(1, s / 2, 4, s / 2);
                    g2.drawLine(s - 5, s / 2, s - 2, s / 2);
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
    // POSTER PANEL
    // =====================================================

    private static class PosterPanel extends JPanel {

        private final BufferedImage img;
        private final String name;
        private final Color bottomFade;

        PosterPanel(
                BufferedImage img,
                String name,
                Color bottomFade
        ) {
            this.img = img;
            this.name = name;
            this.bottomFade = bottomFade;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC
            );
            g2.setRenderingHint(
                    RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY
            );
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );
            g2.setRenderingHint(
                    RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON
            );

            int w = getWidth();
            int h = getHeight();

            Shape clip = new RoundRectangle2D.Float(
                    0, 0, w, h + 14, 13, 13
            );

            // QUAN TRỌNG: dùng clip() (lấy giao với clip hiện có)
            // thay vì setClip() (ghi đè clip của JScrollPane -> poster
            // vẽ tràn ra ngoài viewport và đè lên header / tab khác).
            g2.clip(clip);
            g2.setColor(new Color(30, 36, 54));
            g2.fillRect(0, 0, w, h);

            if (img != null) {

                double scale = Math.max(
                        (double) w / img.getWidth(),
                        (double) h / img.getHeight()
                );

                int dw = (int) Math.ceil(img.getWidth() * scale);
                int dh = (int) Math.ceil(img.getHeight() * scale);

                int dx = (w - dw) / 2;
                int dy = (h - dh) / 2;

                g2.drawImage(img, dx, dy, dw, dh, null);

                GradientPaint fade = new GradientPaint(
                        0, h - 36,
                        new Color(
                                bottomFade.getRed(),
                                bottomFade.getGreen(),
                                bottomFade.getBlue(), 0
                        ),
                        0, h, bottomFade
                );

                g2.setPaint(fade);
                g2.fillRect(0, h - 36, w, 36);

            } else {

                new VectorIcon(
                        "movie", new Color(110, 120, 145), 26
                ).paintIcon(
                        this, g2, (w - 26) / 2, h / 2 - 32
                );

                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));

                FontMetrics fm = g2.getFontMetrics();

                g2.drawString(
                        name,
                        Math.max(8, (w - fm.stringWidth(name)) / 2),
                        h / 2 + 10
                );

                g2.setColor(new Color(145, 155, 178));
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));

                fm = g2.getFontMetrics();

                String t = "CHƯA CÓ POSTER";

                g2.drawString(
                        t, (w - fm.stringWidth(t)) / 2, h / 2 + 27
                );
            }

            g2.dispose();
        }
    }

    // =====================================================
    // RESPONSIVE GRID LAYOUT
    // =====================================================

    private static class ResponsiveGridLayout
            implements LayoutManager {

        private final int hgap;
        private final int vgap;
        private final int minW;
        private final int infoH;
        private final double ratio;

        ResponsiveGridLayout(
                int hgap,
                int vgap,
                int minW,
                double ratio,
                int infoH
        ) {
            this.hgap = hgap;
            this.vgap = vgap;
            this.minW = minW;
            this.ratio = ratio;
            this.infoH = infoH;
        }

        private int cols(int width) {
            return Math.max(
                    1, (width + hgap) / (minW + hgap)
            );
        }

        private int cardH(int cardW) {
            return (int) (cardW * ratio) + infoH;
        }

        @Override
        public void addLayoutComponent(
                String name, Component comp
        ) {
        }

        @Override
        public void removeLayoutComponent(Component comp) {
        }

        @Override
        public Dimension preferredLayoutSize(Container parent) {

            Insets in = parent.getInsets();

            int total = parent.getWidth() > 0
                    ? parent.getWidth()
                    : 1000;

            int width = total - in.left - in.right;

            int n = parent.getComponentCount();
            int cols = cols(width);

            int cardW = (width - (cols - 1) * hgap) / cols;
            int rows = (int) Math.ceil(n / (double) cols);

            int height = rows == 0
                    ? 0
                    : rows * cardH(cardW) + (rows - 1) * vgap;

            return new Dimension(
                    total, height + in.top + in.bottom
            );
        }

        @Override
        public Dimension minimumLayoutSize(Container parent) {
            return preferredLayoutSize(parent);
        }

        @Override
        public void layoutContainer(Container parent) {

            Insets in = parent.getInsets();

            int width = parent.getWidth() - in.left - in.right;

            if (width <= 0) {
                return;
            }

            int cols = cols(width);
            int cardW = (width - (cols - 1) * hgap) / cols;
            int cardH = cardH(cardW);

            for (int i = 0;
                    i < parent.getComponentCount();
                    i++) {

                int col = i % cols;
                int row = i / cols;

                int x1 = Math.round(
                        col * (width + hgap) / (float) cols
                );

                int x2 = Math.round(
                        (col + 1) * (width + hgap) / (float) cols
                ) - hgap;

                int y = in.top + row * (cardH + vgap);

                parent.getComponent(i).setBounds(
                        in.left + x1,
                        y,
                        x2 - x1,
                        cardH
                );
            }
        }
    }

    // =====================================================
    // GRID PANEL
    // =====================================================

    private static class GridPanel
            extends JPanel implements Scrollable {

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(
                Rectangle visibleRect,
                int orientation,
                int direction
        ) {
            return 24;
        }

        @Override
        public int getScrollableBlockIncrement(
                Rectangle visibleRect,
                int orientation,
                int direction
        ) {
            return 120;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}