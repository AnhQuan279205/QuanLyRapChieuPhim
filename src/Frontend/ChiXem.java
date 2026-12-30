package Frontend;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

// Trang chỉ xem: khóa nút Thêm/Sửa/Xóa, chặn nhấp đúp và menu chuột phải
public class ChiXem {
    private static final String CAM = "(?iu).*(thêm|sửa|xóa|xoá|lưu|cập nhật|hủy vé|huỷ|khóa|thanh toán|✎|✏|🗑).*";

    public static void apDung(Component c) {
        if (c instanceof AbstractButton b
                && (b.getText() + " " + b.getToolTipText()).matches(CAM)) {
            b.setEnabled(false);
            b.addPropertyChangeListener("enabled", e -> {
                if (b.isEnabled()) b.setEnabled(false);
            });
        }
        if (!(c instanceof AbstractButton)) chanNhapDup(c);
        if (c instanceof JComponent jc) jc.setComponentPopupMenu(null);
        if (c instanceof JTable t) t.setDefaultEditor(Object.class, null);
        if (c instanceof Container ct) {
            for (Component con : ct.getComponents()) apDung(con);
            ct.addContainerListener(new ContainerAdapter() {
                @Override
                public void componentAdded(ContainerEvent e) { apDung(e.getChild()); }
            });
        }
    }

    private static void chanNhapDup(Component c) {
        for (MouseListener goc : c.getMouseListeners()) {
            // Chỉ lọc sự kiện do code giao diện của mình gắn vào
            if (goc instanceof Loc || !goc.getClass().getName().startsWith("Frontend.")) continue;
            c.removeMouseListener(goc);
            c.addMouseListener(new Loc(goc));
        }
    }

    // Chỉ cho nhấp đơn đi qua
    private static class Loc extends MouseAdapter {
        private final MouseListener goc;

        Loc(MouseListener goc) { this.goc = goc; }

        private boolean choPhep(MouseEvent e) {
            return e.getClickCount() < 2 && !e.isPopupTrigger();
        }

        @Override public void mouseClicked(MouseEvent e) { if (choPhep(e)) goc.mouseClicked(e); }
        @Override public void mousePressed(MouseEvent e) { if (choPhep(e)) goc.mousePressed(e); }
        @Override public void mouseReleased(MouseEvent e) { if (choPhep(e)) goc.mouseReleased(e); }
        @Override public void mouseEntered(MouseEvent e) { goc.mouseEntered(e); }
        @Override public void mouseExited(MouseEvent e) { goc.mouseExited(e); }
    }
}