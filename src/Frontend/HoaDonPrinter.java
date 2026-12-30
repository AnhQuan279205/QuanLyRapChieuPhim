package Frontend;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * In hóa đơn dạng biên lai (khổ 80mm) - dùng được với máy in nhiệt, máy in
 * thường hoặc "Microsoft Print to PDF" (để xuất file PDF).
 *
 * Cách dùng:
 *   HoaDonPrinter.Invoice inv = new HoaDonPrinter.Invoice();
 *   inv.maHoaDon = "HD001";
 *   inv.ngayLap = "04/12/2026 16:05";
 *   inv.nhanVien = "Nguyễn Văn A";
 *   inv.khachHang = "Khách lẻ";
 *   inv.items.add(new HoaDonPrinter.Item("Vé - Titanic (A5)", 2, 90000));
 *   inv.items.add(new HoaDonPrinter.Item("Combo bắp nước", 1, 79000));
 *   inv.giamGia = 10000;
 *   inv.phuongThuc = "Tiền mặt";
 *
 *   HoaDonPrinter.preview(this, inv);   // xem trước + nút In
 *   HoaDonPrinter.print(this, inv);     // in thẳng (hiện hộp thoại chọn máy in)
 *
 * Lớp này độc lập, không phụ thuộc Backend: chỉ cần đổ dữ liệu hóa đơn
 * vào Invoice rồi gọi preview() hoặc print().
 */
public class HoaDonPrinter {

    // =====================================================
    // THÔNG TIN RẠP (SỬA TẠI ĐÂY)
    // =====================================================

    private static final String SHOP_NAME = "CINEMA";
    private static final String SHOP_SUB = "RẠP CHIẾU PHIM";
    private static final String SHOP_ADDRESS = "Cần Thơ, Việt Nam";
    private static final String SHOP_PHONE = "Hotline: 0123 456 789";
    private static final String FOOTER_1 = "Cảm ơn quý khách!";
    private static final String FOOTER_2 = "Hẹn gặp lại quý khách.";

    // =====================================================
    // KHỔ GIẤY
    // =====================================================

    /** Khổ giấy 80mm = 226 point (1 point = 1/72 inch). */
    private static final double RECEIPT_WIDTH = 226;
    private static final double MARGIN = 10;

    private static final String FONT = "Segoe UI";

    private static final NumberFormat MONEY =
            NumberFormat.getInstance(new Locale("vi", "VN"));

    // =====================================================
    // DỮ LIỆU HÓA ĐƠN
    // =====================================================

    public static class Item {

        public String ten;
        public int soLuong;
        public double donGia;

        public Item(String ten, int soLuong, double donGia) {
            this.ten = ten;
            this.soLuong = soLuong;
            this.donGia = donGia;
        }

        public double thanhTien() {
            return soLuong * donGia;
        }
    }

    public static class Invoice {

        public String maHoaDon = "";
        public String ngayLap = "";
        public String nhanVien = "";
        public String khachHang = "";
        public String phuongThuc = "";
        public double giamGia = 0;

        /**
         * Tổng tiền đã ghi nhận trong CSDL. Nếu khác null, hóa đơn in đúng
         * số này ở dòng "TỔNG CỘNG" (tránh lệch do làm tròn / phụ thu).
         */
        public Double tongTienGhiNhan = null;

        public final List<Item> items = new ArrayList<>();

        public double tamTinh() {
            double sum = 0;
            for (Item it : items) {
                sum += it.thanhTien();
            }
            return sum;
        }

        public double tongCong() {
            if (tongTienGhiNhan != null) {
                return tongTienGhiNhan;
            }
            return Math.max(0, tamTinh() - giamGia);
        }
    }

    // =====================================================
    // API CÔNG KHAI
    // =====================================================

    /** In trực tiếp: hiện hộp thoại chọn máy in của hệ thống. */
    public static void print(Component parent, Invoice invoice) {

        if (!validate(parent, invoice)) {
            return;
        }

        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Hoa don " + invoice.maHoaDon);

        PageFormat pf = job.defaultPage();

        job.setPrintable(new ReceiptPrintable(invoice), pf);

        if (!job.printDialog()) {
            return;
        }

        // Chạy ở luồng riêng để không treo giao diện
        new Thread(() -> {
            try {
                job.print();
            } catch (PrinterException ex) {
                SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(
                                parent,
                                "Không thể in hóa đơn!\n" + ex.getMessage(),
                                "Lỗi in",
                                JOptionPane.ERROR_MESSAGE
                        )
                );
            }
        }, "print-invoice").start();
    }

    /** Xem trước hóa đơn, có nút "In hóa đơn". */
    public static void preview(Component parent, Invoice invoice) {

        if (!validate(parent, invoice)) {
            return;
        }

        Window owner = parent == null
                ? null
                : SwingUtilities.getWindowAncestor(parent);

        JDialog dialog = new JDialog(owner, "Xem trước hóa đơn",
                Dialog.ModalityType.APPLICATION_MODAL);

        final double zoom = 1.6;

        double h = ReceiptRenderer.measureHeight(invoice);

        // Giấy
        JPanel paper = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS,
                        RenderingHints.VALUE_FRACTIONALMETRICS_ON);

                g2.scale(zoom, zoom);
                ReceiptRenderer.draw(g2, invoice);
                g2.dispose();
            }
        };

        paper.setBackground(Color.WHITE);
        paper.setPreferredSize(new Dimension(
                (int) Math.ceil(RECEIPT_WIDTH * zoom),
                (int) Math.ceil(h * zoom)
        ));

        JPanel paperWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        paperWrap.setBackground(new Color(60, 66, 80));
        paperWrap.setBorder(new EmptyBorder(20, 20, 20, 20));
        paperWrap.add(paper);

        JScrollPane scroll = new JScrollPane(paperWrap);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        scroll.getViewport().setBackground(new Color(60, 66, 80));

        // Nút
        JButton btnPrint = new JButton("In hóa đơn");
        JButton btnClose = new JButton("Đóng");

        btnPrint.setFont(new Font(FONT, Font.BOLD, 13));
        btnClose.setFont(new Font(FONT, Font.PLAIN, 13));

        btnPrint.addActionListener((ActionEvent e) -> print(dialog, invoice));
        btnClose.addActionListener(e -> dialog.dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttons.add(btnClose);
        buttons.add(btnPrint);

        dialog.setLayout(new BorderLayout());
        dialog.add(scroll, BorderLayout.CENTER);
        dialog.add(buttons, BorderLayout.SOUTH);

        int dialogH = (int) Math.min(
                Toolkit.getDefaultToolkit().getScreenSize().height * 0.85,
                h * zoom + 140
        );

        dialog.setSize((int) (RECEIPT_WIDTH * zoom) + 90, dialogH);
        dialog.setLocationRelativeTo(parent);

        dialog.getRootPane().setDefaultButton(btnPrint);
        dialog.getRootPane().registerKeyboardAction(
                e -> dialog.dispose(),
                KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        dialog.setVisible(true);
    }

    private static boolean validate(Component parent, Invoice invoice) {

        if (invoice == null || invoice.items.isEmpty()) {

            JOptionPane.showMessageDialog(
                    parent,
                    "Hóa đơn chưa có sản phẩm để in!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE
            );

            return false;
        }

        return true;
    }

    // =====================================================
    // PRINTABLE
    // =====================================================

    private static class ReceiptPrintable implements Printable {

        private final Invoice invoice;
        private final double contentHeight;

        ReceiptPrintable(Invoice invoice) {
            this.invoice = invoice;
            this.contentHeight = ReceiptRenderer.measureHeight(invoice);
        }

        @Override
        public int print(Graphics g, PageFormat pf, int pageIndex)
                throws PrinterException {

            double ix = pf.getImageableX();
            double iy = pf.getImageableY();
            double iw = pf.getImageableWidth();
            double ih = pf.getImageableHeight();

            // Thu nhỏ nếu khổ giấy hẹp hơn hóa đơn
            double scale = Math.min(1.0, iw / RECEIPT_WIDTH);

            double pageContentH = ih / scale;

            int pages = (int) Math.ceil(contentHeight / pageContentH);

            if (pageIndex >= Math.max(1, pages)) {
                return NO_SUCH_PAGE;
            }

            Graphics2D g2 = (Graphics2D) g.create();

            g2.translate(ix, iy);
            g2.scale(scale, scale);
            g2.clip(new Rectangle2DDouble(0, 0, RECEIPT_WIDTH, pageContentH));
            g2.translate(0, -pageIndex * pageContentH);

            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            ReceiptRenderer.draw(g2, invoice);

            g2.dispose();

            return PAGE_EXISTS;
        }
    }

    /** Rectangle2D.Double rút gọn (tránh import thêm). */
    private static class Rectangle2DDouble extends java.awt.geom.Rectangle2D.Double {
        Rectangle2DDouble(double x, double y, double w, double h) {
            super(x, y, w, h);
        }
    }

    // =====================================================
    // VẼ HÓA ĐƠN (DÙNG CHUNG CHO XEM TRƯỚC VÀ IN)
    // =====================================================

    private static class ReceiptRenderer {

        private static final Color INK = Color.BLACK;
        private static final Color SOFT = new Color(90, 90, 90);

        /** Đo chiều cao hóa đơn bằng cách "vẽ thử" trên ảnh ẩn. */
        static double measureHeight(Invoice inv) {

            BufferedImage tmp = new BufferedImage(
                    1, 1, BufferedImage.TYPE_INT_RGB
            );

            Graphics2D g2 = tmp.createGraphics();

            double h = render(g2, inv);

            g2.dispose();

            return h;
        }

        static void draw(Graphics2D g2, Invoice inv) {
            render(g2, inv);
        }

        private static double render(Graphics2D g2, Invoice inv) {

            double w = RECEIPT_WIDTH;
            double left = MARGIN;
            double right = w - MARGIN;

            double y = MARGIN + 4;

            Font fShop = new Font(FONT, Font.BOLD, 20);
            Font fSub = new Font(FONT, Font.BOLD, 10);
            Font fSmall = new Font(FONT, Font.PLAIN, 8);
            Font fTitle = new Font(FONT, Font.BOLD, 12);
            Font fText = new Font(FONT, Font.PLAIN, 9);
            Font fBold = new Font(FONT, Font.BOLD, 9);
            Font fTotal = new Font(FONT, Font.BOLD, 13);

            // ----- Tiêu đề -----
            g2.setColor(INK);

            y = centered(g2, SHOP_NAME, fShop, w, y);
            y = centered(g2, SHOP_SUB, fSub, w, y + 1);

            g2.setColor(SOFT);
            y = centered(g2, SHOP_ADDRESS, fSmall, w, y + 2);
            y = centered(g2, SHOP_PHONE, fSmall, w, y + 1);

            y += 6;
            y = dashed(g2, left, right, y);
            y += 4;

            g2.setColor(INK);
            y = centered(g2, "HÓA ĐƠN THANH TOÁN", fTitle, w, y);

            y += 6;

            // ----- Thông tin chung -----
            y = infoLine(g2, "Số HĐ:", inv.maHoaDon, fText, fBold, left, right, y);
            y = infoLine(g2, "Ngày:", inv.ngayLap, fText, fBold, left, right, y);

            if (notEmpty(inv.nhanVien)) {
                y = infoLine(g2, "Thu ngân:", inv.nhanVien, fText, fBold, left, right, y);
            }

            if (notEmpty(inv.khachHang)) {
                y = infoLine(g2, "Khách hàng:", inv.khachHang, fText, fBold, left, right, y);
            }

            y += 4;
            y = dashed(g2, left, right, y);
            y += 3;

            // ----- Tiêu đề bảng -----
            g2.setFont(fBold);
            g2.setColor(INK);

            FontMetrics fm = g2.getFontMetrics();

            g2.drawString("Sản phẩm", (float) left, (float) (y + fm.getAscent()));

            String th = "Thành tiền";
            g2.drawString(
                    th,
                    (float) (right - fm.stringWidth(th)),
                    (float) (y + fm.getAscent())
            );

            y += fm.getHeight() + 2;
            y = dashed(g2, left, right, y);
            y += 3;

            // ----- Danh sách sản phẩm -----
            for (Item it : inv.items) {

                g2.setFont(fBold);
                g2.setColor(INK);

                fm = g2.getFontMetrics();

                for (String line : wrap(it.ten, fm, right - left)) {

                    g2.drawString(
                            line,
                            (float) left,
                            (float) (y + fm.getAscent())
                    );

                    y += fm.getHeight();
                }

                g2.setFont(fText);
                g2.setColor(SOFT);

                fm = g2.getFontMetrics();

                String detail = it.soLuong + " x " + money(it.donGia);

                g2.drawString(
                        detail,
                        (float) (left + 6),
                        (float) (y + fm.getAscent())
                );

                g2.setColor(INK);

                String amount = money(it.thanhTien());

                g2.drawString(
                        amount,
                        (float) (right - fm.stringWidth(amount)),
                        (float) (y + fm.getAscent())
                );

                y += fm.getHeight() + 4;
            }

            y = dashed(g2, left, right, y);
            y += 4;

            // ----- Tổng tiền -----
            y = amountLine(g2, "Tạm tính", money(inv.tamTinh()),
                    fText, left, right, y);

            if (inv.giamGia > 0) {
                y = amountLine(g2, "Giảm giá", "-" + money(inv.giamGia),
                        fText, left, right, y);
            }

            y += 3;

            g2.setColor(INK);
            g2.setFont(fTotal);

            fm = g2.getFontMetrics();

            g2.drawString("TỔNG CỘNG", (float) left, (float) (y + fm.getAscent()));

            String total = money(inv.tongCong());

            g2.drawString(
                    total,
                    (float) (right - fm.stringWidth(total)),
                    (float) (y + fm.getAscent())
            );

            y += fm.getHeight() + 2;

            if (notEmpty(inv.phuongThuc)) {
                y = amountLine(g2, "Thanh toán", inv.phuongThuc,
                        fText, left, right, y);
            }

            y += 4;
            y = dashed(g2, left, right, y);
            y += 6;

            // ----- Chân trang -----
            g2.setColor(INK);
            y = centered(g2, FOOTER_1, fBold, w, y);

            g2.setColor(SOFT);
            y = centered(g2, FOOTER_2, fSmall, w, y + 1);

            return y + MARGIN + 6;
        }

        // ---------- helpers ----------

        private static boolean notEmpty(String s) {
            return s != null && !s.trim().isEmpty();
        }

        private static String money(double v) {
            return MONEY.format(Math.round(v)) + " đ";
        }

        private static double centered(
                Graphics2D g2, String text, Font font, double width, double y
        ) {

            g2.setFont(font);

            FontMetrics fm = g2.getFontMetrics();

            g2.drawString(
                    text,
                    (float) ((width - fm.stringWidth(text)) / 2),
                    (float) (y + fm.getAscent())
            );

            return y + fm.getHeight();
        }

        private static double dashed(
                Graphics2D g2, double x1, double x2, double y
        ) {

            Stroke old = g2.getStroke();

            g2.setColor(new Color(120, 120, 120));
            g2.setStroke(new BasicStroke(
                    0.7f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                    10f, new float[]{3f, 2f}, 0f
            ));

            g2.draw(new java.awt.geom.Line2D.Double(x1, y, x2, y));

            g2.setStroke(old);

            return y + 1;
        }

        private static double infoLine(
                Graphics2D g2, String label, String value,
                Font fLabel, Font fValue,
                double left, double right, double y
        ) {

            g2.setFont(fLabel);
            g2.setColor(SOFT);

            FontMetrics fm = g2.getFontMetrics();

            g2.drawString(label, (float) left, (float) (y + fm.getAscent()));

            g2.setFont(fValue);
            g2.setColor(INK);

            fm = g2.getFontMetrics();

            String v = value == null ? "" : value;

            // Rút gọn nếu quá dài
            double maxW = (right - left) * 0.65;

            while (fm.stringWidth(v) > maxW && v.length() > 1) {
                v = v.substring(0, v.length() - 1);
            }

            g2.drawString(
                    v,
                    (float) (right - fm.stringWidth(v)),
                    (float) (y + fm.getAscent())
            );

            return y + fm.getHeight() + 1;
        }

        private static double amountLine(
                Graphics2D g2, String label, String value,
                Font font, double left, double right, double y
        ) {

            g2.setFont(font);
            g2.setColor(INK);

            FontMetrics fm = g2.getFontMetrics();

            g2.drawString(label, (float) left, (float) (y + fm.getAscent()));

            g2.drawString(
                    value,
                    (float) (right - fm.stringWidth(value)),
                    (float) (y + fm.getAscent())
            );

            return y + fm.getHeight() + 1;
        }

        /** Xuống dòng theo chiều rộng (hỗ trợ tên sản phẩm dài). */
        private static List<String> wrap(
                String text, FontMetrics fm, double maxWidth
        ) {

            List<String> lines = new ArrayList<>();

            if (text == null || text.trim().isEmpty()) {
                lines.add("");
                return lines;
            }

            StringBuilder cur = new StringBuilder();

            for (String word : text.trim().split("\\s+")) {

                String test = cur.length() == 0
                        ? word
                        : cur + " " + word;

                if (fm.stringWidth(test) <= maxWidth) {

                    cur.setLength(0);
                    cur.append(test);

                } else {

                    if (cur.length() > 0) {
                        lines.add(cur.toString());
                    }

                    cur.setLength(0);
                    cur.append(word);
                }
            }

            if (cur.length() > 0) {
                lines.add(cur.toString());
            }

            return lines;
        }
    }

    // Không cho tạo đối tượng
    private HoaDonPrinter() {
    }
}