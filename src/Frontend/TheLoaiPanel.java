package Frontend;

import Backend.Phim;
import Backend.PhimService;
import Backend.TheLoai;
import Backend.TheLoaiService;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.sql.SQLException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Trang thể loại: mỗi thể loại là một "dải" gồm tiêu đề + hàng card phim trải ngang.
 * - Mỗi dải có nút ‹ › để lướt sang các phim tiếp theo
 * - Sửa / Xóa thể loại ngay trên tiêu đề của dải
 * - Tìm kiếm theo tên thể loại hoặc tên phim (không phân biệt dấu)
 */
public class TheLoaiPanel extends JPanel {

    // ================= MÀU SẮC / HẰNG SỐ =================

    private static final Color BG = new Color(15, 18, 30);
    private static final Color CARD = new Color(25, 30, 46);
    private static final Color CARD_HOVER = new Color(32, 39, 59);
    private static final Color INPUT_BG = new Color(29, 35, 52);
    private static final Color RED = new Color(229, 43, 67);
    private static final Color BLUE = new Color(49, 145, 220);
    private static final Color GREEN = new Color(20, 180, 130);
    private static final Color YELLOW = new Color(235, 170, 45);
    private static final Color MUTED_BTN = new Color(65, 75, 98);
    private static final Color WHITE = new Color(240, 243, 250);
    private static final Color GRAY = new Color(155, 166, 190);
    private static final Color LINE = new Color(48, 56, 76);
    private static final Color LINE_LIGHT = new Color(72, 84, 114);

    private static final String FONT = "Segoe UI";

    private static final int GAP = 18;
    private static final int MIN_CARD_W = 195;
    private static final int INFO_H = 92;
    private static final double POSTER_RATIO = 1.48;

    // ================= DỮ LIỆU =================

    private final TheLoaiService service = new TheLoaiService();
    private final PhimService phimService = new PhimService();

    private final Map<String, BufferedImage> posterCache =
            Collections.synchronizedMap(new HashMap<>());

    private List<GenreData> allData = new ArrayList<>();
    private int loadSeq = 0;

    private static class GenreData {
        final TheLoai genre;
        final List<Phim> movies;

        GenreData(TheLoai genre, List<Phim> movies) {
            this.genre = genre;
            this.movies = movies;
        }
    }

    // ================= GIAO DIỆN =================

    private SearchTextField txtTimKiem;
    private JLabel lblSub;
    private JLabel lblGenreTotal;
    private GridPanel listPanel;
    private JScrollPane pageScroll;
    private Timer searchTimer;

    public TheLoaiPanel() {
        setLayout(new BorderLayout());
        setOpaque(true);
        setBackground(BG);

        initComponents();
        loadData(false);
    }

    // =====================================================
    // BỐ CỤC CHÍNH
    // =====================================================

    private void initComponents() {

        JPanel main = new JPanel(new BorderLayout(0, 18));
        main.setOpaque(true);
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(20, 24, 12, 24));

        main.add(createHeader(), BorderLayout.NORTH);

        listPanel = new GridPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(true);
        listPanel.setBackground(BG);
        listPanel.setBorder(new EmptyBorder(2, 0, 32, 8));

        pageScroll = new JScrollPane(
                listPanel,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );
        pageScroll.setBorder(null);
        pageScroll.setOpaque(true);
        pageScroll.setBackground(BG);
        pageScroll.getViewport().setOpaque(true);
        pageScroll.getViewport().setBackground(BG);
        // Buộc Swing vẽ lại toàn bộ vùng khi cuộn, tránh để lại vệt ảnh cũ
        pageScroll.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        styleScrollBar(pageScroll);

        main.add(pageScroll, BorderLayout.CENTER);

        add(main, BorderLayout.CENTER);
    }

    // =====================================================
    // HEADER ĐỒNG BỘ PHONG CÁCH MỚI
    // =====================================================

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
                                LINE,
                                new Color(LINE.getRed(), LINE.getGreen(), LINE.getBlue(), 0)
                        }
                );
                g2.setPaint(divider);
                g2.fillRect(0, h - 1, w, 1);

                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(2, 2, 16, 2));

        // Cụm trái: Squircle Icon + Tiêu đề + Badge + Mô tả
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
                new VectorIcon("tag", WHITE, 22).paintIcon(this, g, 0, 0);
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

        JPanel titleRow = new JPanel();
        titleRow.setLayout(new BoxLayout(titleRow, BoxLayout.X_AXIS));
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("THỂ LOẠI PHIM");
        title.setFont(new Font(FONT, Font.BOLD, 24));
        title.setForeground(WHITE);
        title.setAlignmentY(Component.CENTER_ALIGNMENT);

        lblGenreTotal = createPillBadge("0 thể loại", BLUE);
        lblGenreTotal.setAlignmentY(Component.CENTER_ALIGNMENT);

        titleRow.add(title);
        titleRow.add(Box.createHorizontalStrut(12));
        titleRow.add(lblGenreTotal);

        lblSub = new JLabel("Duyệt và quản lý danh mục phim theo từng thể loại");
        lblSub.setFont(new Font(FONT, Font.PLAIN, 12));
        lblSub.setForeground(GRAY);
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        heading.add(titleRow);
        heading.add(Box.createVerticalStrut(4));
        heading.add(lblSub);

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

        // Cụm phải: Tìm kiếm + Làm mới + Nút Thêm thể loại nổi khối
        txtTimKiem = new SearchTextField("Tìm thể loại hoặc tên phim...");
        txtTimKiem.setPreferredSize(new Dimension(250, 40));

        JButton btnRefresh = createActionButton(
                "Làm mới", new Color(40, 48, 70), "refresh"
        );

        JButton btnAdd = createElevatedAddButton("Thêm thể loại");

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(txtTimKiem);
        actions.add(btnRefresh);
        actions.add(btnAdd);

        JPanel rightWrap = new JPanel(new GridBagLayout());
        rightWrap.setOpaque(false);
        rightWrap.add(actions);

        header.add(left, BorderLayout.CENTER);
        header.add(rightWrap, BorderLayout.EAST);

        // Tìm kiếm trực tiếp
        searchTimer = new Timer(200, e -> render(false));
        searchTimer.setRepeats(false);

        txtTimKiem.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                searchTimer.restart();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                searchTimer.restart();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                searchTimer.restart();
            }
        });

        btnAdd.addActionListener(e -> openGenreDialog(null));
        btnRefresh.addActionListener(e -> loadData(true));

        return header;
    }

    // =====================================================
    // TẢI DỮ LIỆU (NỀN)
    // =====================================================

    private void loadData(boolean keepScroll) {

        final int id = ++loadSeq;

        if (allData.isEmpty()) {
            listPanel.removeAll();
            listPanel.add(createMessage("Đang tải dữ liệu..."));
            listPanel.revalidate();
            listPanel.repaint();
        }

        new SwingWorker<List<GenreData>, Void>() {

            @Override
            protected List<GenreData> doInBackground() throws Exception {

                List<GenreData> result = new ArrayList<>();

                for (TheLoai tl : service.getAll()) {

                    List<Phim> movies = phimService.getByTheLoai(
                            tl.getMaTheLoai()
                    );

                    for (Phim p : movies) {
                        loadPoster(p.getHinhAnh());
                    }

                    result.add(new GenreData(tl, movies));
                }

                return result;
            }

            @Override
            protected void done() {

                if (id != loadSeq) {
                    return;
                }

                try {
                    allData = get();
                } catch (Exception ex) {
                    Throwable c = ex.getCause() != null
                            ? ex.getCause() : ex;

                    showError("Không thể tải dữ liệu: " + c.getMessage());
                    return;
                }

                render(keepScroll);
            }

        }.execute();
    }

    // =====================================================
    // DỰNG DANH SÁCH CÁC DẢI THỂ LOẠI
    // =====================================================

    private void render(boolean keepScroll) {

        Point pos = pageScroll.getViewport().getViewPosition();

        String kw = norm(txtTimKiem.getText());

        listPanel.removeAll();

        int shown = 0;

        for (GenreData d : allData) {

            List<Phim> movies;

            if (kw.isEmpty() || norm(d.genre.getTenTheLoai()).contains(kw)) {
                movies = d.movies;
            } else {
                movies = new ArrayList<>();

                for (Phim p : d.movies) {
                    if (norm(p.getTenPhim()).contains(kw)) {
                        movies.add(p);
                    }
                }

                if (movies.isEmpty()) {
                    continue;
                }
            }

            if (shown > 0) {
                listPanel.add(Box.createVerticalStrut(28));
            }

            listPanel.add(createSection(d.genre, movies));
            shown++;
        }

        if (shown == 0) {
            listPanel.add(createMessage(
                    allData.isEmpty()
                            ? "Chưa có thể loại nào. Nhấn \"Thêm thể loại\" để bắt đầu."
                            : "Không tìm thấy thể loại hoặc phim phù hợp"
            ));
        }

        lblGenreTotal.setText(shown + " thể loại");
        lblGenreTotal.repaint();

        listPanel.revalidate();
        listPanel.repaint();

        final Point target = keepScroll ? pos : new Point(0, 0);

        SwingUtilities.invokeLater(() ->
                SwingUtilities.invokeLater(() ->
                        pageScroll.getViewport().setViewPosition(target)
                )
        );
    }

    private JLabel createMessage(String text) {

        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(new Font(FONT, Font.PLAIN, 14));
        lbl.setForeground(GRAY);
        lbl.setPreferredSize(new Dimension(0, 200));
        lbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        return lbl;
    }

    // =====================================================
    // MỘT DẢI THỂ LOẠI
    // =====================================================

    private JPanel createSection(TheLoai tl, List<Phim> movies) {

        JPanel section = new JPanel() {
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(
                        Integer.MAX_VALUE,
                        getPreferredSize().height
                );
            }
        };

        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setOpaque(false);
        section.setAlignmentX(Component.LEFT_ALIGNMENT);

        // ---------- Tiêu đề dải ----------

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);

        JPanel dot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(YELLOW);
                g2.fillRoundRect(0, 4, 4, 14, 3, 3);
                g2.dispose();
            }
        };
        dot.setOpaque(false);
        dot.setPreferredSize(new Dimension(10, 22));

        JLabel lblName = new JLabel(tl.getTenTheLoai());
        lblName.setFont(new Font(FONT, Font.BOLD, 18));
        lblName.setForeground(WHITE);

        JLabel lblCount = createPillBadge(
                movies.size() + " phim",
                movies.isEmpty() ? GRAY : BLUE
        );

        JPanel line1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        line1.setOpaque(false);
        line1.setAlignmentX(Component.LEFT_ALIGNMENT);
        line1.add(dot);
        line1.add(lblName);
        line1.add(Box.createHorizontalStrut(10));
        line1.add(lblCount);

        titleBox.add(line1);

        String moTa = tl.getMoTa() == null
                ? "" : tl.getMoTa().trim();

        if (!moTa.isEmpty()) {
            JLabel lblDesc = new JLabel(moTa);
            lblDesc.setFont(new Font(FONT, Font.PLAIN, 12));
            lblDesc.setForeground(GRAY);
            lblDesc.setBorder(new EmptyBorder(4, 10, 0, 0));
            lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
            titleBox.add(lblDesc);
        }

        JButton btnEdit = createSmallTextButton(
                "Sửa", new Color(38, 46, 68), WHITE
        );

        JButton btnDelete = createSmallTextButton(
                "Xóa", new Color(56, 32, 44),
                new Color(255, 115, 128)
        );

        JButton btnPrev = createNavButton("prev");
        JButton btnNext = createNavButton("next");

        btnEdit.addActionListener(e -> openGenreDialog(tl));
        btnDelete.addActionListener(e -> deleteGenre(tl));

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 6, 0)
        );
        actions.setOpaque(false);
        actions.add(btnEdit);
        actions.add(btnDelete);
        actions.add(Box.createHorizontalStrut(6));
        actions.add(btnPrev);
        actions.add(btnNext);

        JPanel actionsWrap = new JPanel(new GridBagLayout());
        actionsWrap.setOpaque(false);
        actionsWrap.add(actions);

        header.add(titleBox, BorderLayout.WEST);
        header.add(actionsWrap, BorderLayout.EAST);

        section.add(header);
        section.add(Box.createVerticalStrut(12));

        // ---------- Hàng phim ----------

        if (movies.isEmpty()) {

            btnPrev.setVisible(false);
            btnNext.setVisible(false);

            RoundedPanel empty = new RoundedPanel(CARD, LINE, 12);
            empty.setLayout(new BorderLayout());

            JLabel lbl = new JLabel(
                    "Chưa có phim nào thuộc thể loại này",
                    SwingConstants.CENTER
            );
            lbl.setFont(new Font(FONT, Font.PLAIN, 13));
            lbl.setForeground(GRAY);

            empty.add(lbl, BorderLayout.CENTER);

            empty.setPreferredSize(new Dimension(0, 76));
            empty.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);

            section.add(empty);

        } else {

            MovieRow row = new MovieRow(
                    GAP, MIN_CARD_W, POSTER_RATIO, INFO_H
            );
            row.setAlignmentX(Component.LEFT_ALIGNMENT);

            for (Phim p : movies) {
                row.add(createMovieCard(p));
            }

            row.setOnChange(() -> {
                boolean prev = row.canScroll(-1);
                boolean next = row.canScroll(1);
                boolean any = prev || next;

                btnPrev.setVisible(any);
                btnNext.setVisible(any);
                btnPrev.setEnabled(prev);
                btnNext.setEnabled(next);
            });

            btnPrev.addActionListener(e -> row.scrollPage(-1));
            btnNext.addActionListener(e -> row.scrollPage(1));

            section.add(row);
        }

        return section;
    }

    // =====================================================
    // THẺ PHIM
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
                g2.setColor(isHovered[0] ? RED : LINE);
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

        JPanel info = new JPanel(new GridLayout(3, 1, 0, 4));
        info.setOpaque(false);
        info.setBorder(new EmptyBorder(9, 12, 10, 12));

        JLabel name = new JLabel(safe(p.getTenPhim()));
        name.setFont(new Font(FONT, Font.BOLD, 13));
        name.setForeground(WHITE);

        String daoDien = safe(p.getDaoDien());
        String doTuoi = safe(p.getDoTuoi());

        String metaText = (daoDien.isEmpty() ? "Chưa rõ" : daoDien)
                + "  •  " + p.getThoiLuong() + "'"
                + (doTuoi.isEmpty() ? "" : "  •  " + doTuoi);

        JLabel sub = new JLabel(metaText);
        sub.setFont(new Font(FONT, Font.PLAIN, 11));
        sub.setForeground(GRAY);

        String st = safe(p.getTrangThai());
        Color stColor;

        if ("Đang chiếu".equalsIgnoreCase(st)) {
            stColor = GREEN;
        } else if ("Sắp chiếu".equalsIgnoreCase(st)) {
            stColor = YELLOW;
        } else {
            stColor = GRAY;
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

        status.setFont(new Font(FONT, Font.BOLD, 10));
        status.setForeground(stColor);
        status.setBorder(new EmptyBorder(2, 16, 2, 8));

        JPanel statusWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        statusWrap.setOpaque(false);
        statusWrap.add(status);

        info.add(name);
        info.add(sub);
        info.add(statusWrap);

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

        String tip = tooltip(p.getMoTa());
        if (tip != null) {
            card.setToolTipText(tip);
            poster.setToolTipText(tip);
            info.setToolTipText(tip);
        }

        return card;
    }

    private String tooltip(String text) {

        if (text == null || text.trim().isEmpty()) {
            return null;
        }

        return "<html><div style='width:260px'>"
                + text.replace("&", "&amp;")
                      .replace("<", "&lt;")
                      .replace(">", "&gt;")
                + "</div></html>";
    }

    // =====================================================
    // POSTER (CÓ CACHE)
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

    // =====================================================
    // DIALOG THÊM / SỬA THỂ LOẠI
    // =====================================================

    private void openGenreDialog(TheLoai old) {

        boolean isEdit = old != null;
        Color modeColor = isEdit ? BLUE : RED;

        JDialog dialog = new JDialog(
                (Frame) SwingUtilities.getWindowAncestor(this),
                isEdit ? "Cập nhật thể loại" : "Thêm thể loại mới",
                true
        );

        dialog.setUndecorated(true);
        dialog.setSize(470, 440);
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
        root.setBorder(new LineBorder(LINE_LIGHT, 1));

        // ---------- Header ----------
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(BG);
        header.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, LINE),
                new EmptyBorder(16, 22, 16, 18)
        ));

        JPanel headerLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        headerLeft.setOpaque(false);

        JPanel headerIcon = createIconBadge(
                isEdit ? "edit" : "tag", modeColor, 40, 18
        );

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);

        JLabel title = new JLabel(
                isEdit ? "CẬP NHẬT THỂ LOẠI" : "THÊM THỂ LOẠI MỚI"
        );
        title.setFont(new Font(FONT, Font.BOLD, 17));
        title.setForeground(WHITE);

        JLabel sub = new JLabel(
                isEdit
                        ? "Chỉnh sửa thông tin thể loại #" + old.getMaTheLoai()
                        : "Tạo danh mục phân loại mới cho thư viện phim"
        );
        sub.setFont(new Font(FONT, Font.PLAIN, 12));
        sub.setForeground(GRAY);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(2));
        titlePanel.add(sub);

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
                        ? new Color(RED.getRed(), RED.getGreen(), RED.getBlue(), 42)
                        : CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 9, 9);
                g2.setColor(closeHovered[0] ? RED : LINE);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 9, 9);

                g2.setColor(closeHovered[0] ? RED : GRAY);
                g2.setStroke(new BasicStroke(
                        1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND
                ));
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                g2.drawLine(cx - 5, cy - 5, cx + 5, cy + 5);
                g2.drawLine(cx + 5, cy - 5, cx - 5, cy + 5);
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

        // ---------- Body ----------
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(CARD);
        body.setBorder(new EmptyBorder(20, 24, 20, 24));

        JTextField txtTen = createDialogField(modeColor);
        txtTen.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtTen.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea txtMoTa = new JTextArea(4, 20);
        txtMoTa.setFont(new Font(FONT, Font.PLAIN, 13));
        txtMoTa.setForeground(WHITE);
        txtMoTa.setBackground(INPUT_BG);
        txtMoTa.setCaretColor(WHITE);
        txtMoTa.setLineWrap(true);
        txtMoTa.setWrapStyleWord(true);
        txtMoTa.setBorder(new EmptyBorder(10, 12, 10, 12));

        JScrollPane scrollMoTa = new JScrollPane(txtMoTa);
        scrollMoTa.setBorder(new LineBorder(LINE, 1));
        scrollMoTa.getViewport().setBackground(INPUT_BG);
        scrollMoTa.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        scrollMoTa.setAlignmentX(Component.LEFT_ALIGNMENT);
        styleScrollBar(scrollMoTa);

        txtMoTa.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                scrollMoTa.setBorder(new LineBorder(modeColor, 1));
            }

            @Override
            public void focusLost(FocusEvent e) {
                scrollMoTa.setBorder(new LineBorder(LINE, 1));
            }
        });

        if (isEdit) {
            txtTen.setText(safe(old.getTenTheLoai()));
            txtMoTa.setText(safe(old.getMoTa()));
            txtMoTa.setCaretPosition(0);
        }

        body.add(createLabel("Tên thể loại *"));
        body.add(Box.createVerticalStrut(7));
        body.add(txtTen);
        body.add(Box.createVerticalStrut(18));
        body.add(createLabel("Mô tả thể loại"));
        body.add(Box.createVerticalStrut(7));
        body.add(scrollMoTa);

        root.add(body, BorderLayout.CENTER);

        // ---------- Footer ----------
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(BG);
        footer.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, LINE),
                new EmptyBorder(14, 22, 14, 22)
        ));

        JLabel note = new JLabel("* Tên thể loại là bắt buộc");
        note.setFont(new Font(FONT, Font.ITALIC, 11));
        note.setForeground(GRAY);

        JButton btnCancel = createActionButton("Hủy", MUTED_BTN, "close");
        JButton btnSave = createActionButton(
                isEdit ? "Lưu thay đổi" : "Lưu thể loại",
                modeColor,
                isEdit ? "edit" : "add"
        );

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(btnCancel);
        buttons.add(btnSave);

        footer.add(note, BorderLayout.WEST);
        footer.add(buttons, BorderLayout.EAST);

        root.add(footer, BorderLayout.SOUTH);

        btnCancel.addActionListener(e -> dialog.dispose());

        Runnable saveAction = () -> {
            String ten = txtTen.getText().trim();
            String moTa = txtMoTa.getText().trim();

            if (ten.isEmpty()) {
                JOptionPane.showMessageDialog(
                        dialog,
                        "Vui lòng nhập tên thể loại!",
                        "Thông báo",
                        JOptionPane.ERROR_MESSAGE
                );
                txtTen.requestFocusInWindow();
                return;
            }

            try {
                boolean ok = isEdit
                        ? service.update(
                                new TheLoai(old.getMaTheLoai(), ten, moTa)
                        )
                        : service.insert(new TheLoai(0, ten, moTa));

                if (!ok) {
                    JOptionPane.showMessageDialog(
                            dialog,
                            isEdit
                                    ? "Không tìm thấy thể loại!"
                                    : "Thêm thể loại thất bại!",
                            "Thông báo",
                            JOptionPane.ERROR_MESSAGE
                    );
                    return;
                }

                dialog.dispose();
                loadData(true);

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(
                        dialog,
                        "Lỗi lưu thể loại: " + ex.getMessage(),
                        "Thông báo",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        };

        btnSave.addActionListener(e -> saveAction.run());
        txtTen.addActionListener(e -> saveAction.run());

        root.registerKeyboardAction(
                e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT
        );

        dialog.setContentPane(root);
        SwingUtilities.invokeLater(txtTen::requestFocusInWindow);
        dialog.setVisible(true);
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font(FONT, Font.BOLD, 12));
        lbl.setForeground(WHITE);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    // =====================================================
    // XÓA THỂ LOẠI
    // =====================================================

    private void deleteGenre(TheLoai tl) {

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn xóa thể loại \""
                        + tl.getTenTheLoai() + "\" không?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            if (service.delete(tl.getMaTheLoai())) {
                loadData(true);
            } else {
                showError("Không tìm thấy thể loại!");
            }

        } catch (SQLException e) {
            showError(
                    "Không thể xóa thể loại. Có thể thể loại đang được sử dụng!\n"
                            + e.getMessage()
            );
        }
    }

    // =====================================================
    // TIỆN ÍCH & COMPONENT TÙY BIẾN
    // =====================================================

    private String safe(String value) {
        return value == null ? "" : value;
    }

    /** Chuẩn hóa chuỗi để tìm kiếm không phân biệt hoa thường và dấu tiếng Việt. */
    private static String norm(String s) {

        if (s == null) {
            return "";
        }

        String t = Normalizer.normalize(s, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replace('đ', 'd')
                .replace('Đ', 'D');

        return t.toLowerCase().trim();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Thông báo",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private JLabel createPillBadge(String text, Color accent) {
        JLabel badge = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(
                        accent.getRed(), accent.getGreen(),
                        accent.getBlue(), 28
                ));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(),
                        getHeight(), getHeight());
                g2.setColor(new Color(
                        accent.getRed(), accent.getGreen(),
                        accent.getBlue(), 95
                ));
                g2.drawRoundRect(0, 0, getWidth() - 1,
                        getHeight() - 1, getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setFont(new Font(FONT, Font.BOLD, 11));
        badge.setForeground(accent);
        badge.setBorder(new EmptyBorder(4, 11, 4, 11));
        return badge;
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
        button.setFont(new Font(FONT, Font.BOLD, 13));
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

    private JButton createActionButton(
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

                Color fill = hovered ? brighten(baseColor, 0.14f) : baseColor;
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(new Color(255, 255, 255, 38));
                g2.drawLine(5, 1, getWidth() - 6, 1);

                g2.dispose();
                super.paintComponent(g);
            }
        };

        button.setUI(new BasicButtonUI());
        button.setFont(new Font(FONT, Font.BOLD, 12));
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

    private JButton createSmallTextButton(String text, Color bg, Color fg) {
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
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(LINE);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };

        b.setUI(new BasicButtonUI());
        b.setFont(new Font(FONT, Font.BOLD, 11));
        b.setForeground(fg);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(46, 28));

        return b;
    }

    private JButton createNavButton(String directionIcon) {
        JButton b = new JButton() {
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

                boolean enabled = isEnabled();
                Color bg = !enabled
                        ? new Color(22, 26, 40)
                        : hovered
                                ? new Color(48, 57, 82)
                                : new Color(34, 41, 60);

                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(enabled && hovered ? LINE_LIGHT : LINE);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);

                Color iconColor = enabled ? WHITE : new Color(85, 94, 116);
                new VectorIcon(directionIcon, iconColor, 13)
                        .paintIcon(this, g2,
                                (getWidth() - 13) / 2,
                                (getHeight() - 13) / 2);

                g2.dispose();
            }
        };

        b.setUI(new BasicButtonUI());
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(32, 28));

        return b;
    }

    private JTextField createDialogField(Color focusColor) {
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
                g2.setColor(focused ? new Color(34, 41, 61) : INPUT_BG);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(focused ? focusColor : LINE);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };

        txt.setOpaque(false);
        txt.setFont(new Font(FONT, Font.PLAIN, 13));
        txt.setForeground(WHITE);
        txt.setCaretColor(WHITE);
        txt.setPreferredSize(new Dimension(250, 40));
        txt.setBorder(new EmptyBorder(8, 12, 8, 12));
        return txt;
    }

    private JPanel createIconBadge(
            String iconType, Color accent, int boxSize, int iconSize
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
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 11, 11);
                g2.setColor(new Color(
                        accent.getRed(), accent.getGreen(),
                        accent.getBlue(), 85
                ));
                g2.drawRoundRect(0, 0, getWidth() - 1,
                        getHeight() - 1, 11, 11);
                g2.dispose();
            }
        };

        iconBadge.setOpaque(false);
        iconBadge.setPreferredSize(new Dimension(boxSize, boxSize));
        iconBadge.setMaximumSize(new Dimension(boxSize, boxSize));

        JComponent ic = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                new VectorIcon(iconType, accent, iconSize)
                        .paintIcon(this, g, 0, 0);
            }
        };
        ic.setPreferredSize(new Dimension(iconSize, iconSize));
        ic.setOpaque(false);

        iconBadge.add(ic);
        return iconBadge;
    }

    private static Color brighten(Color c, float factor) {
        int r = Math.min(255, (int) (c.getRed() + (255 - c.getRed()) * factor));
        int g = Math.min(255, (int) (c.getGreen() + (255 - c.getGreen()) * factor));
        int b = Math.min(255, (int) (c.getBlue() + (255 - c.getBlue()) * factor));
        return new Color(r, g, b);
    }

    private void styleScrollBar(JScrollPane scroll) {

        scroll.getVerticalScrollBar().setPreferredSize(
                new Dimension(8, 0)
        );
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        scroll.getVerticalScrollBar().setOpaque(false);

        scroll.getVerticalScrollBar().setUI(new BasicScrollBarUI() {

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

            @Override
            protected void paintTrack(
                    Graphics g, JComponent c, Rectangle r
            ) {
            }

            @Override
            protected void paintThumb(
                    Graphics g, JComponent c, Rectangle r
            ) {
                if (r.isEmpty()) {
                    return;
                }

                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(thumbColor);
                g2.fillRoundRect(
                        r.x + 1, r.y + 2,
                        r.width - 2, r.height - 4,
                        8, 8
                );

                g2.dispose();
            }

            private JButton zeroButton() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                return b;
            }
        });
    }

    // =====================================================
    // VECTOR ICON (TRÁNH LỖI FONT UNICODE)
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
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,
                    RenderingHints.VALUE_STROKE_PURE);

            g2.translate(x, y);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(
                    1.65f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND
            ));

            int s = size;

            switch (type) {
                case "add":
                    g2.drawLine(s / 2, 2, s / 2, s - 3);
                    g2.drawLine(2, s / 2, s - 3, s / 2);
                    break;

                case "refresh":
                    g2.drawArc(2, 2, s - 5, s - 5, 35, 290);
                    g2.drawPolyline(
                            new int[]{s - 6, s - 2, s - 2},
                            new int[]{2, 2, 6},
                            3
                    );
                    break;

                case "prev":
                    g2.drawPolyline(
                            new int[]{s / 2 + 2, s / 2 - 3, s / 2 + 2},
                            new int[]{2, s / 2, s - 3},
                            3
                    );
                    break;

                case "next":
                    g2.drawPolyline(
                            new int[]{s / 2 - 2, s / 2 + 3, s / 2 - 2},
                            new int[]{2, s / 2, s - 3},
                            3
                    );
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

                case "tag":
                    g2.drawPolygon(
                            new int[]{2, s / 2, s - 2, s - 2, s / 2, 2},
                            new int[]{2, 2, s / 2, s - 2, s - 2, s / 2},
                            6
                    );
                    g2.fillOval(5, 5, 2, 2);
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
    // HÀNG PHIM TRẢI NGANG
    // =====================================================

    private static class MovieRow extends JPanel {

        private final int gap, minW, infoH;
        private final double ratio;

        private int firstIndex = 0;
        private int cols = 1;
        private int prefH = 340;
        private float step = 200f;
        private float offset = 0f;

        private Timer anim;
        private Runnable onChange;

        MovieRow(int gap, int minW, double ratio, int infoH) {
            this.gap = gap;
            this.minW = minW;
            this.ratio = ratio;
            this.infoH = infoH;

            setOpaque(false);

            setLayout(new LayoutManager() {
                @Override
                public void addLayoutComponent(String name, Component comp) {
                }

                @Override
                public void removeLayoutComponent(Component comp) {
                }

                @Override
                public Dimension preferredLayoutSize(Container parent) {
                    return new Dimension(100, prefH);
                }

                @Override
                public Dimension minimumLayoutSize(Container parent) {
                    return new Dimension(100, prefH);
                }

                @Override
                public void layoutContainer(Container parent) {
                    doRowLayout();
                }
            });
        }

        void setOnChange(Runnable r) {
            this.onChange = r;
        }

        private void doRowLayout() {

            Insets in = getInsets();
            int w = getWidth() - in.left - in.right;

            if (w <= 0) {
                return;
            }

            int n = getComponentCount();

            cols = Math.max(1, (w + gap) / (minW + gap));
            step = (w + gap) / (float) cols;

            int cardW = Math.round(step) - gap;
            int cardH = (int) (cardW * ratio) + infoH;

            int maxFirst = Math.max(0, n - cols);

            if (firstIndex > maxFirst) {
                firstIndex = maxFirst;
            }

            if (anim == null || !anim.isRunning()) {
                offset = firstIndex * step;
            }

            for (int i = 0; i < n; i++) {

                float x = i * step - offset;

                int x1 = Math.round(x);
                int x2 = Math.round(x + step) - gap;

                getComponent(i).setBounds(
                        in.left + x1,
                        in.top,
                        x2 - x1,
                        cardH
                );
            }

            int needed = cardH + in.top + in.bottom;

            if (needed != prefH) {
                prefH = needed;
                SwingUtilities.invokeLater(this::revalidate);
            }

            if (onChange != null) {
                onChange.run();
            }
        }

        boolean canScroll(int dir) {
            return dir < 0
                    ? firstIndex > 0
                    : firstIndex < Math.max(
                            0, getComponentCount() - cols
                    );
        }

        /** Lướt sang trang trước (-1) hoặc trang sau (+1). */
        void scrollPage(int dir) {

            int n = getComponentCount();
            int maxFirst = Math.max(0, n - cols);

            int target = Math.max(
                    0,
                    Math.min(maxFirst, firstIndex + dir * cols)
            );

            if (target == firstIndex) {
                return;
            }

            firstIndex = target;

            final float to = target * step;

            if (anim != null) {
                anim.stop();
            }

            anim = new Timer(15, e -> {

                offset += (to - offset) * 0.28f;

                if (Math.abs(to - offset) < 0.6f) {
                    offset = to;
                    ((Timer) e.getSource()).stop();
                }

                doRowLayout();
                repaint();
            });

            anim.start();
        }
    }

    // =====================================================
    // POSTER
    // =====================================================

    private static class PosterPanel extends JPanel {

        private final BufferedImage img;
        private final String name;
        private final Color bottomFade;

        PosterPanel(BufferedImage img, String name, Color bottomFade) {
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
            // thay vì setClip() (ghi đè clip của JScrollPane / MovieRow
            // -> poster vẽ tràn ra ngoài vùng hiển thị và đè lên chỗ khác).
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
                        0, h - 34,
                        new Color(
                                bottomFade.getRed(),
                                bottomFade.getGreen(),
                                bottomFade.getBlue(), 0
                        ),
                        0, h, bottomFade
                );
                g2.setPaint(fade);
                g2.fillRect(0, h - 34, w, 34);

            } else {

                new VectorIcon("movie", new Color(110, 120, 145), 26)
                        .paintIcon(this, g2, (w - 26) / 2, h / 2 - 32);

                g2.setColor(Color.WHITE);
                g2.setFont(new Font(FONT, Font.BOLD, 12));

                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(
                        name,
                        Math.max(8, (w - fm.stringWidth(name)) / 2),
                        h / 2 + 10
                );

                g2.setColor(new Color(145, 155, 178));
                g2.setFont(new Font(FONT, Font.PLAIN, 10));
                fm = g2.getFontMetrics();

                String t = "CHƯA CÓ POSTER";
                g2.drawString(
                        t,
                        (w - fm.stringWidth(t)) / 2,
                        h / 2 + 27
                );
            }

            g2.dispose();
        }
    }

    // =====================================================
    // PANEL THEO CHIỀU RỘNG VIEWPORT
    // =====================================================

    private static class GridPanel extends JPanel implements Scrollable {

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(
                Rectangle visibleRect, int orientation, int direction
        ) {
            return 24;
        }

        @Override
        public int getScrollableBlockIncrement(
                Rectangle visibleRect, int orientation, int direction
        ) {
            return 160;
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

    // =====================================================
    // THÀNH PHẦN TUỲ BIẾN
    // =====================================================

    private static class RoundedPanel extends JPanel {

        private final Color fill;
        private final Color line;
        private final int arc;

        RoundedPanel(Color fill, Color line, int arc) {
            this.fill = fill;
            this.line = line;
            this.arc = arc;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(fill);
            g2.fillRoundRect(
                    0, 0,
                    getWidth() - 1,
                    getHeight() - 1,
                    arc, arc
            );

            if (line != null) {
                g2.setColor(line);
                g2.drawRoundRect(
                        0, 0,
                        getWidth() - 1,
                        getHeight() - 1,
                        arc, arc
                );
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    private class SearchTextField extends JTextField {

        private final String placeholder;
        private boolean focused = false;

        SearchTextField(String placeholder) {
            this.placeholder = placeholder;

            setOpaque(false);
            setFont(new Font(FONT, Font.PLAIN, 13));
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
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(CARD);
            g2.fillRoundRect(
                    0, 0,
                    getWidth() - 1,
                    getHeight() - 1,
                    10, 10
            );

            g2.setColor(focused ? BLUE : LINE);
            g2.drawRoundRect(
                    0, 0,
                    getWidth() - 1,
                    getHeight() - 1,
                    10, 10
            );

            g2.setColor(focused ? BLUE : GRAY);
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
                gText.setColor(GRAY);

                FontMetrics fm = gText.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2
                        + fm.getAscent();

                gText.drawString(placeholder, 36, y);
                gText.dispose();
            }
        }
    }
}