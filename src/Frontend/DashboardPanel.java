
package Frontend;

import Backend.DashboardService;
import Backend.DashboardService.Movie;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.imageio.ImageIO;

public class DashboardPanel extends JPanel {

    private static final Color BG = new Color(11, 12, 15);
    private static final Color CARD = new Color(25, 25, 30);
    private static final Color BLUE = new Color(0, 181, 235);
    private static final Color TEXT = new Color(245, 246, 250);
    private static final Color MUTED = new Color(165, 170, 185);
    private static final Color GREEN = new Color(0, 215, 165);

    private static final Color SCROLL_TRACK = new Color(17, 19, 24);
    private static final Color SCROLL_THUMB = new Color(55, 65, 78);
    private static final Color SCROLL_HOVER = new Color(0, 181, 235);

    private static final String IMAGE_FOLDER = "images";
    private static final String BANNER_FILE = "banner.jpg";
    private static final String SIDE_BANNER_FILE = "promo.jpg";

    private static final int HOT_MOVIE_LIMIT = 7;
    private static final int MIN_POSTER_WIDTH = 175;
    private static final int POSTER_GAP = 18;
    private static final int CONTENT_PADDING = 14;
    private static final double POSTER_RATIO = 1.43;

    private final DashboardService service = new DashboardService();

    private final Map<String, BufferedImage> imageCache =
            new ConcurrentHashMap<>();

    private final ExecutorService imageExecutor =
            Executors.newFixedThreadPool(3);

    private JScrollPane mainScroll;

    private JPanel content;
    private JPanel featuredSection;
    private JPanel movieSection;
    private JPanel movieContainer;

    private JLabel lblMovieCount;
    private JButton btnRefresh;

    private BannerPanel bannerPanel;
    private SideBannerPanel sideBannerPanel;

    private List<Movie> currentMovies = new ArrayList<>();

    private int posterWidth = 190;
    private int posterHeight = 272;
    private int bannerHeight = 340;
    private int currentColumns = 1;

    public DashboardPanel() {

        setLayout(new BorderLayout());
        setOpaque(true);
        setBackground(BG);

        content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(BG);
        content.setBorder(new EmptyBorder(
                12, CONTENT_PADDING, 25, CONTENT_PADDING
        ));

        JPanel header = createFeaturedHeader();
        header.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(header);
        content.add(Box.createVerticalStrut(10));

        featuredSection = createFeaturedSection();
        featuredSection.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(featuredSection);
        content.add(Box.createVerticalStrut(18));

        movieSection = createMovieSection();
        movieSection.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(movieSection);

        mainScroll = new JScrollPane(content);
        mainScroll.setBorder(null);
        mainScroll.setBackground(BG);
        mainScroll.getViewport().setBackground(BG);
        mainScroll.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);

        mainScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        mainScroll.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        mainScroll.getVerticalScrollBar().setUnitIncrement(28);

        styleScrollBar(mainScroll.getVerticalScrollBar());

        add(mainScroll, BorderLayout.CENTER);

        mainScroll.getViewport().addComponentListener(
                new ComponentAdapter() {
                    @Override
                    public void componentResized(ComponentEvent e) {
                        updateResponsiveLayout();
                    }
                }
        );

        loadDashboard();
    }

    // SCROLLBAR

    private void styleScrollBar(JScrollBar scrollBar) {

        scrollBar.setUI(new BasicScrollBarUI() {

            @Override
            protected void configureScrollBarColors() {
                thumbColor = SCROLL_THUMB;
                trackColor = SCROLL_TRACK;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createEmptyButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createEmptyButton();
            }

            private JButton createEmptyButton() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                button.setMinimumSize(new Dimension(0, 0));
                button.setMaximumSize(new Dimension(0, 0));
                button.setFocusable(false);
                button.setBorderPainted(false);
                button.setOpaque(false);
                return button;
            }

            @Override
            protected void paintTrack(
                    Graphics g,
                    JComponent c,
                    Rectangle bounds
            ) {
                g.setColor(SCROLL_TRACK);
                g.fillRect(
                        bounds.x,
                        bounds.y,
                        bounds.width,
                        bounds.height
                );
            }

            @Override
            protected void paintThumb(
                    Graphics g,
                    JComponent c,
                    Rectangle bounds
            ) {
                if (bounds.isEmpty() || !scrollbar.isEnabled()) {
                    return;
                }

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(isDragging ? SCROLL_HOVER : SCROLL_THUMB);

                g2.fillRoundRect(
                        bounds.x + 2,
                        bounds.y + 2,
                        Math.max(4, bounds.width - 4),
                        Math.max(8, bounds.height - 4),
                        10,
                        10
                );

                g2.dispose();
            }

            @Override
            protected Dimension getMinimumThumbSize() {
                return new Dimension(8, 35);
            }
        });

        scrollBar.setBackground(SCROLL_TRACK);
        scrollBar.setBorder(null);
        scrollBar.setPreferredSize(new Dimension(11, 0));
    }

    // HEADER

    private JPanel createFeaturedHeader() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(1000, 34));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        JLabel title = new JLabel("PHIM NỔI BẬT");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(TEXT);

        JPanel right = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 12, 0)
        );
        right.setOpaque(false);

        lblMovieCount = new JLabel("Đang tải phim...");
        lblMovieCount.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblMovieCount.setForeground(GREEN);

        btnRefresh = new JButton("Làm mới");
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnRefresh.setForeground(TEXT);
        btnRefresh.setBackground(CARD);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setBorderPainted(false);
        btnRefresh.setCursor(Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR
        ));
        btnRefresh.setPreferredSize(new Dimension(85, 28));

        btnRefresh.addActionListener(e -> loadDashboard());

        right.add(lblMovieCount);
        right.add(btnRefresh);

        panel.add(title, BorderLayout.WEST);
        panel.add(right, BorderLayout.EAST);

        return panel;
    }

    // BANNER SECTION

    private JPanel createFeaturedSection() {

        JPanel section = new JPanel(new GridBagLayout());
        section.setOpaque(false);

        section.setPreferredSize(
                new Dimension(1200, bannerHeight)
        );

        section.setMinimumSize(
                new Dimension(500, bannerHeight)
        );

        section.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, bannerHeight)
        );

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;

        bannerPanel = new BannerPanel();

        gbc.gridx = 0;
        gbc.weightx = 0.74;
        gbc.insets = new Insets(0, 0, 0, 9);

        section.add(bannerPanel, gbc);

        sideBannerPanel = new SideBannerPanel();

        gbc.gridx = 1;
        gbc.weightx = 0.26;
        gbc.insets = new Insets(0, 0, 0, 0);

        section.add(sideBannerPanel, gbc);

        return section;
    }

    private class BannerPanel extends JPanel {

        private BufferedImage image;

        BannerPanel() {

            setOpaque(true);
            setBackground(CARD);
            setLayout(new BorderLayout());

            JPanel info = new JPanel();
            info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
            info.setOpaque(false);

            info.setBorder(new EmptyBorder(0, 24, 25, 15));

            JLabel badge = new JLabel("WELCOME TO CINEMA");
            badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
            badge.setForeground(Color.WHITE);
            badge.setOpaque(true);
            badge.setBackground(BLUE);
            badge.setBorder(new EmptyBorder(7, 12, 7, 12));
            badge.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel heading = new JLabel(
                    "<html>THẾ GIỚI ĐIỆN ẢNH<br>"
                    + "TRONG TẦM TAY</html>"
            );

            heading.setFont(new Font("Segoe UI", Font.BOLD, 30));
            heading.setForeground(Color.WHITE);
            heading.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel description = new JLabel(
                    "<html>Khám phá những bộ phim đặc sắc, "
                    + "những câu chuyện đầy cảm xúc<br>"
                    + "và trải nghiệm điện ảnh tuyệt vời.</html>"
            );

            description.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            description.setForeground(Color.WHITE);
            description.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel slogan = new JLabel(
                    "| CINEMA - NƠI CẢM XÚC THĂNG HOA |"
            );

            slogan.setFont(new Font("Segoe UI", Font.BOLD, 11));
            slogan.setForeground(BLUE);
            slogan.setAlignmentX(Component.LEFT_ALIGNMENT);

            info.add(badge);
            info.add(Box.createVerticalStrut(15));
            info.add(heading);
            info.add(Box.createVerticalStrut(10));
            info.add(description);
            info.add(Box.createVerticalStrut(12));
            info.add(slogan);

            JPanel wrapper = new JPanel(new BorderLayout());
            wrapper.setOpaque(false);
            wrapper.add(info, BorderLayout.SOUTH);

            add(wrapper, BorderLayout.WEST);
        }

        void setImage(BufferedImage image) {
            this.image = image;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR
            );

            if (image != null) {
                drawCoverImage(g2, image, 0, 0, getWidth(), getHeight());
            } else {
                paintBannerFallback(g2, getWidth(), getHeight());
            }

            g2.setPaint(new GradientPaint(
                    0, 0, new Color(0, 0, 0, 190),
                    getWidth(), 0, new Color(0, 0, 0, 5)
            ));

            g2.fillRect(0, 0, getWidth(), getHeight());

            drawRoundedBorder(g2, getWidth(), getHeight());

            g2.dispose();
        }
    }

    private class SideBannerPanel extends JPanel {

        private BufferedImage image;

        SideBannerPanel() {
            setOpaque(true);
            setBackground(new Color(35, 15, 25));
        }

        void setImage(BufferedImage image) {
            this.image = image;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            if (image != null) {
                drawCoverImage(g2, image, 0, 0, getWidth(), getHeight());
            } else {
                paintSideBannerFallback(
                        g2,
                        getWidth(),
                        getHeight()
                );
            }

            drawRoundedBorder(g2, getWidth(), getHeight());

            g2.dispose();
        }
    }

    // MOVIE SECTION

    private JPanel createMovieSection() {

        JPanel section = new JPanel(new BorderLayout(0, 12));
        section.setOpaque(false);

        JLabel title = new JLabel("DANH SÁCH PHIM HOT");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(TEXT);

        movieContainer = new JPanel();
        movieContainer.setOpaque(false);
        movieContainer.setLayout(new GridLayout(1, 7, POSTER_GAP, 22));

        section.add(title, BorderLayout.NORTH);
        section.add(movieContainer, BorderLayout.CENTER);

        section.setPreferredSize(new Dimension(1200, 450));
        section.setMinimumSize(new Dimension(500, 300));
        section.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE)
        );

        return section;
    }

    private JPanel createMovieCard(Movie movie) {

        JPanel card = new JPanel(new BorderLayout());
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(0, 0, 5, 0));

        PosterPanel poster = new PosterPanel(movie.hinhAnh);

        poster.setPreferredSize(
                new Dimension(posterWidth, posterHeight)
        );

        poster.setMinimumSize(
                new Dimension(100, posterHeight)
        );

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        info.setBorder(new EmptyBorder(8, 3, 0, 3));

        String movieName = movie.tenPhim == null
                ? "Chưa có tên"
                : movie.tenPhim;

        JLabel name = new JLabel(movieName);
        name.setFont(new Font("Segoe UI", Font.BOLD, 13));
        name.setForeground(TEXT);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);

        String director = movie.daoDien == null
                || movie.daoDien.trim().isEmpty()
                ? "Chưa cập nhật đạo diễn"
                : movie.daoDien;

        JLabel directorLabel = new JLabel(director);
        directorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        directorLabel.setForeground(MUTED);
        directorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel duration = new JLabel(movie.thoiLuong + " phút");
        duration.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        duration.setForeground(MUTED);
        duration.setAlignmentX(Component.LEFT_ALIGNMENT);

        info.add(name);
        info.add(Box.createVerticalStrut(5));
        info.add(directorLabel);
        info.add(Box.createVerticalStrut(4));
        info.add(duration);

        card.add(poster, BorderLayout.NORTH);
        card.add(info, BorderLayout.CENTER);

        return card;
    }

    private class PosterPanel extends JPanel {

        private BufferedImage image;

        PosterPanel(String path) {

            setOpaque(true);
            setBackground(CARD);

            loadImageAsync(path, img -> {
                image = img;
                repaint();
            });
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR
            );

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            if (image != null) {

                drawCoverImage(
                        g2,
                        image,
                        0,
                        0,
                        getWidth(),
                        getHeight()
                );

            } else {

                g2.setColor(CARD);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(MUTED);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));

                drawCenteredString(
                        g2,
                        "NO POSTER",
                        getWidth(),
                        getHeight() / 2
                );
            }

            g2.setColor(new Color(255, 255, 255, 65));

            g2.drawRect(
                    0,
                    0,
                    Math.max(0, getWidth() - 1),
                    Math.max(0, getHeight() - 1)
            );

            g2.dispose();
        }
    }

    // RESPONSIVE

    private void updateResponsiveLayout() {

        if (mainScroll == null) {
            return;
        }

        int width = mainScroll.getViewport().getWidth();
        int height = mainScroll.getViewport().getHeight();

        if (width < 400 || height < 200) {
            return;
        }

        int availableWidth = Math.max(
                400,
                width - CONTENT_PADDING * 2
        );

        int newBannerHeight = Math.max(
                300,
                Math.min(440, (int) (height * 0.40))
        );

        int movieCount = Math.max(
                1,
                Math.min(HOT_MOVIE_LIMIT, currentMovies.size())
        );

        int calculatedColumns = Math.max(
                1,
                (availableWidth + POSTER_GAP)
                / (MIN_POSTER_WIDTH + POSTER_GAP)
        );

        int newColumns = Math.min(
                HOT_MOVIE_LIMIT,
                Math.min(movieCount, calculatedColumns)
        );

        int cellWidth = (
                availableWidth
                - (newColumns - 1) * POSTER_GAP
        ) / newColumns;

        int newPosterWidth = Math.max(100, cellWidth);

        int newPosterHeight = (int) (
                newPosterWidth * POSTER_RATIO
        );

        boolean changed =
                newBannerHeight != bannerHeight
                || newPosterWidth != posterWidth
                || newPosterHeight != posterHeight
                || newColumns != currentColumns;

        if (!changed) {
            return;
        }

        bannerHeight = newBannerHeight;
        posterWidth = newPosterWidth;
        posterHeight = newPosterHeight;
        currentColumns = newColumns;

        featuredSection.setPreferredSize(
                new Dimension(availableWidth, bannerHeight)
        );

        featuredSection.setMinimumSize(
                new Dimension(400, bannerHeight)
        );

        featuredSection.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, bannerHeight)
        );

        rebuildMovieCards();

        revalidate();
        repaint();
    }

    private void rebuildMovieCards() {

        if (movieContainer == null) {
            return;
        }

        movieContainer.removeAll();

        int count = currentMovies == null
                ? 0
                : Math.min(HOT_MOVIE_LIMIT, currentMovies.size());

        int width = mainScroll == null
                ? 1000
                : mainScroll.getViewport().getWidth();

        int availableWidth = Math.max(
                400,
                width - CONTENT_PADDING * 2
        );

        int calculatedColumns = Math.max(
                1,
                (availableWidth + POSTER_GAP)
                / (MIN_POSTER_WIDTH + POSTER_GAP)
        );

        int columns = Math.max(
                1,
                Math.min(
                        HOT_MOVIE_LIMIT,
                        Math.min(Math.max(1, count), calculatedColumns)
                )
        );

        currentColumns = columns;

        movieContainer.setLayout(
                new GridLayout(0, columns, POSTER_GAP, 22)
        );

        if (count == 0) {

            JLabel empty = new JLabel("Hiện chưa có phim hot");
            empty.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            empty.setForeground(MUTED);

            movieContainer.add(empty);

        } else {

            for (int i = 0; i < count; i++) {
                movieContainer.add(
                        createMovieCard(currentMovies.get(i))
                );
            }
        }

        int rows = Math.max(
                1,
                (int) Math.ceil(count / (double) columns)
        );

        int totalHeight =
                rows * (posterHeight + 90)
                + Math.max(0, rows - 1) * 22;

        movieContainer.setPreferredSize(
                new Dimension(availableWidth, totalHeight)
        );

        movieContainer.setMinimumSize(
                new Dimension(0, totalHeight)
        );

        int sectionHeight = totalHeight + 45;

        movieSection.setPreferredSize(
                new Dimension(availableWidth, sectionHeight)
        );

        movieSection.setMinimumSize(
                new Dimension(400, sectionHeight)
        );

        movieSection.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, sectionHeight)
        );

        movieContainer.revalidate();
        movieContainer.repaint();

        movieSection.revalidate();
        movieSection.repaint();
    }

    // ASYNC IMAGE LOADING + CACHE

    private void loadImageAsync(
            String path,
            java.util.function.Consumer<BufferedImage> callback
    ) {

        if (path == null || path.trim().isEmpty()) {
            callback.accept(null);
            return;
        }

        String normalized = path.trim().replace("\\", "/");

        String cacheKey = normalized;

        BufferedImage cached = imageCache.get(cacheKey);

        if (cached != null) {
            callback.accept(cached);
            return;
        }

        imageExecutor.execute(() -> {

            BufferedImage image = imageCache.get(cacheKey);

            if (image == null) {

                try {

                    File supplied = new File(normalized);

                    File file = supplied.isFile()
                            ? supplied
                            : new File(
                                    IMAGE_FOLDER,
                                    supplied.getName()
                            );

                    if (file.isFile()) {
                        image = ImageIO.read(file);
                    }

                } catch (IOException e) {

                    System.out.println(
                            "Lỗi đọc ảnh: " + e.getMessage()
                    );
                }

                if (image != null) {
                    imageCache.put(cacheKey, image);
                }
            }

            BufferedImage result = image;

            SwingUtilities.invokeLater(
                    () -> callback.accept(result)
            );
        });
    }

    private void loadBannerAsync(
            String fileName,
            java.util.function.Consumer<BufferedImage> callback
    ) {

        loadImageAsync(
                IMAGE_FOLDER + "/" + fileName,
                callback
        );
    }

    // DRAW IMAGE

    private void drawCoverImage(
            Graphics2D g2,
            BufferedImage image,
            int x,
            int y,
            int width,
            int height
    ) {

        if (image == null || width <= 0 || height <= 0) {
            return;
        }

        double scale = Math.max(
                (double) width / image.getWidth(),
                (double) height / image.getHeight()
        );

        int scaledWidth = (int) Math.ceil(
                image.getWidth() * scale
        );

        int scaledHeight = (int) Math.ceil(
                image.getHeight() * scale
        );

        int drawX = x + (width - scaledWidth) / 2;
        int drawY = y + (height - scaledHeight) / 2;

        Graphics2D copy = (Graphics2D) g2.create();

        copy.clipRect(x, y, width, height);

        copy.drawImage(
                image,
                drawX,
                drawY,
                scaledWidth,
                scaledHeight,
                null
        );

        copy.dispose();
    }

    private void paintBannerFallback(
            Graphics2D g,
            int w,
            int h
    ) {

        g.setPaint(new GradientPaint(
                0, 0, new Color(12, 35, 55),
                w, h, new Color(5, 8, 15)
        ));

        g.fillRect(0, 0, w, h);
    }

    private void paintSideBannerFallback(
            Graphics2D g,
            int w,
            int h
    ) {

        g.setPaint(new GradientPaint(
                0, 0, new Color(67, 20, 37),
                w, h, new Color(13, 12, 20)
        ));

        g.fillRect(0, 0, w, h);

        g.setColor(new Color(245, 190, 150));

        g.setFont(new Font(
                "Serif",
                Font.BOLD | Font.ITALIC,
                Math.max(22, h / 7)
        ));

        drawCenteredString(g, "Enjoy", w, h / 3);
        drawCenteredString(g, "The Movie", w, h / 2);

        g.setFont(new Font("Segoe UI", Font.BOLD, 13));
        g.setColor(Color.WHITE);

        drawCenteredString(g, "AT CINEMA", w, h * 3 / 5);
    }

    private void drawCenteredString(
            Graphics2D g,
            String text,
            int width,
            int y
    ) {

        FontMetrics fm = g.getFontMetrics();

        g.drawString(
                text,
                (width - fm.stringWidth(text)) / 2,
                y
        );
    }

    private void drawRoundedBorder(
            Graphics2D g,
            int w,
            int h
    ) {

        g.setColor(new Color(255, 255, 255, 45));

        g.drawRoundRect(
                0,
                0,
                Math.max(0, w - 1),
                Math.max(0, h - 1),
                9,
                9
        );
    }

    // LOAD DASHBOARD

    private void loadDashboard() {

        if (btnRefresh != null) {
            btnRefresh.setEnabled(false);
        }

        if (lblMovieCount != null) {
            lblMovieCount.setText("Đang tải dữ liệu...");
        }

        SwingWorker<List<Movie>, Void> worker =
                new SwingWorker<List<Movie>, Void>() {

            @Override
            protected List<Movie> doInBackground()
                    throws Exception {

                return service.getNowShowingMovies();
            }

            @Override
            protected void done() {

                btnRefresh.setEnabled(true);

                try {

                    updateDashboard(get());

                } catch (Exception e) {

                    lblMovieCount.setText("Lỗi tải dữ liệu");

                    JOptionPane.showMessageDialog(
                            DashboardPanel.this,
                            "Không thể tải danh sách phim.\n"
                            + e.getMessage(),
                            "Lỗi",
                            JOptionPane.ERROR_MESSAGE
                    );

                    e.printStackTrace();
                }
            }
        };

        worker.execute();
    }

    private void updateDashboard(List<Movie> movies) {

        currentMovies = new ArrayList<>();

        if (movies != null) {

            int limit = Math.min(
                    HOT_MOVIE_LIMIT,
                    movies.size()
            );

            currentMovies.addAll(
                    movies.subList(0, limit)
            );
        }

        lblMovieCount.setText(
                currentMovies.size() + " phim hot"
        );

        loadBannerAsync(
                BANNER_FILE,
                bannerPanel::setImage
        );

        loadBannerAsync(
                SIDE_BANNER_FILE,
                sideBannerPanel::setImage
        );

        updateResponsiveLayout();

        rebuildMovieCards();

        revalidate();
        repaint();
    }
}