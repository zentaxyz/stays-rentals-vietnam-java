/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views.UI;

import DAO.DatPhongDAO;
import DAO.PhongDAO;
import com.formdev.flatlaf.FlatClientProperties;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.lang.reflect.Method;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.DatPhong;
import model.NguoiDung;
import model.Phong;

/**
 *
 * @author Arisu
 */
public class BookingHistoryPanel extends javax.swing.JPanel {

    private final DatPhongDAO datPhongDAO = new DatPhongDAO();
    private final PhongDAO phongDAO = new PhongDAO();
    private final DAO.ChiTietDatPhongDAO chiTietDAO = new DAO.ChiTietDatPhongDAO();
    private final DAO.DanhGiaDAO danhGiaDAO = new DAO.DanhGiaDAO();
    private final DateTimeFormatter dFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final NumberFormat moneyFmt = NumberFormat.getInstance(new Locale("vi", "VN"));

    private NguoiDung currentUser;
    private List<DatPhong> currentList = new ArrayList<>();
    private DefaultTableModel historyModel;

    /**
     * Creates new form BookingHistoryPanel
     */
    public BookingHistoryPanel() {
        initComponents();
        initCustomBindings();
    }

    private void initCustomBindings() {
        setBackground(new Color(247, 247, 247));
        setBorder(BorderFactory.createEmptyBorder(18, 24, 20, 24));

        if (jPanel1 != null) {
            jPanel1.setBackground(Color.WHITE);
            jPanel1.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(229, 231, 235), 1),
                    BorderFactory.createEmptyBorder(14, 18, 16, 18)
            ));
        }

        if (pnlTitle != null) {
            pnlTitle.setOpaque(false);
        }
        if (pnlActions != null) {
            pnlActions.setOpaque(false);
        }

        if (lblTitle != null) {
            lblTitle.setText("Lịch sử đặt phòng của tôi");
            lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
            lblTitle.setForeground(new Color(17, 24, 39));
        }
        if (lblStatus != null) {
            lblStatus.setText(" ");
            lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lblStatus.setForeground(new Color(107, 114, 128));
        }

        styleButtons();
        initTable();

        btnViewRoom.setEnabled(false);
        btnCancel.setEnabled(false);

        tblHistory.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateActionButtons();
            }
        });
        tblHistory.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = tblHistory.rowAtPoint(e.getPoint());
                int col = tblHistory.columnAtPoint(e.getPoint());
                if (row < 0 || row >= currentList.size()) {
                    return;
                }

                DatPhong dp = currentList.get(row);

                // click vào cột ("Đánh giá") để mở RoomDetailDialog để đánh giá
                if (col == 9 && e.getClickCount() == 1) {
                    if ("Đánh giá".equals(historyModel.getValueAt(row, 9))) {
                        Phong phong = findPhongById(dp.getMaPhong());
                        if (phong != null) {
                            java.awt.Window owner = javax.swing.SwingUtilities.getWindowAncestor(BookingHistoryPanel.this);
                            RoomDetailDialog dialog = new RoomDetailDialog(owner, currentUser, phong, p -> {
                            });
                            dialog.setViewOnly(true);
                            loadDialogImage(dialog.getImageLabel(), phong.getDuongDanAnh());
                            dialog.setLocationRelativeTo(owner);
                            dialog.setVisible(true);
                            btnRefresh.doClick(); // Cập nhật lại cột "Đánh giá" -> "Đã đánh giá"
                        }
                    }
                    return;
                }

                // Nhấp đúp các cột khác để mở chi tiết đơn
                if (e.getClickCount() == 2) {
                    model.ChiTietDatPhong ct = chiTietDAO.findByMaDatPhong(dp.getMaDatPhong());
                    if (ct != null) {
                        java.awt.Window owner = javax.swing.SwingUtilities.getWindowAncestor(BookingHistoryPanel.this);
                        new BookingDetailDialog(owner, ct).setVisible(true);
                    }
                }
            }
        });
    }

    private void styleButtons() {
        btnRefresh.setText("Làm mới");
        btnViewRoom.setText("Xem phòng");
        btnCancel.setText("Hủy đơn đã chọn");

        btnRefresh.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnViewRoom.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnCancel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnRefresh.putClientProperty(FlatClientProperties.STYLE, "arc: 8; focusWidth: 0");
        btnViewRoom.putClientProperty(FlatClientProperties.STYLE, "arc: 8; focusWidth: 0");
        btnCancel.putClientProperty(
                FlatClientProperties.STYLE,
                "arc: 8; background: #FFF1F2; foreground: #E11D48; borderColor: #FECDD3; focusWidth: 0; font: bold"
        );
    }

    private void initTable() {
        String[] cols = {
            "Mã đơn", "Phòng", "Thành phố", "Nhận phòng", "Trả phòng",
            "Số đêm", "Khách", "Tổng tiền", "Trạng thái", "Đánh giá"
        };
        historyModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblHistory.setModel(historyModel);
        tblHistory.setRowHeight(34);
        tblHistory.setIntercellSpacing(new Dimension(8, 0));
        tblHistory.setShowVerticalLines(false);
        tblHistory.setShowHorizontalLines(true);
        tblHistory.setGridColor(new Color(243, 244, 246));
        tblHistory.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblHistory.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblHistory.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblHistory.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(DefaultTableCellRenderer.CENTER);
        tblHistory.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tblHistory.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        tblHistory.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        tblHistory.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);
        tblHistory.getColumnModel().getColumn(6).setCellRenderer(centerRenderer);

        tblHistory.getColumnModel().getColumn(8).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String text = value != null ? value.toString() : "";
                setFont(getFont().deriveFont(Font.BOLD));
                if (isSelected) {
                    setForeground(table.getSelectionForeground());
                } else if (text.contains("Chờ")) {
                    setForeground(new Color(217, 119, 6));
                } else if (text.contains("thanh toán") || text.contains("xác nhận") || text.contains("Hoàn")) {
                    setForeground(new Color(5, 150, 105));
                } else if (text.contains("hủy")) {
                    setForeground(new Color(225, 29, 72));
                } else {
                    setForeground(new Color(55, 65, 81));
                }
                return c;
            }
        });
        tblHistory.getColumnModel().getColumn(9).setCellRenderer((table, value, isSelected, hasFocus, row, column) -> {
            String text = value != null ? value.toString() : "";
            if ("Đánh giá".equals(text)) {
                javax.swing.JButton btn = new javax.swing.JButton("Đánh giá");
                btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
                btn.setBackground(new Color(255, 56, 92));
                btn.setForeground(Color.WHITE);
                btn.setFocusPainted(false);
                return btn;
            }
            javax.swing.JLabel lbl = new javax.swing.JLabel(text, javax.swing.SwingConstants.CENTER);
            lbl.setOpaque(true);
            lbl.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lbl.setForeground("Đã đánh giá".equals(text) ? new Color(5, 150, 105) : new Color(156, 163, 175));
            return lbl;
        });

        scpHistory.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235), 1));
        scpHistory.getViewport().setBackground(Color.WHITE);
    }

    public void setCurrentUser(NguoiDung user) {
        this.currentUser = user;
        btnRefresh.doClick();
    }

    private void updateActionButtons() {
        int row = tblHistory.getSelectedRow();
        if (row < 0 || row >= currentList.size()) {
            btnViewRoom.setEnabled(false);
            btnCancel.setEnabled(false);
            return;
        }
        DatPhong dp = currentList.get(row);
        btnViewRoom.setEnabled(true);
        btnCancel.setEnabled("CHO_DUYET".equalsIgnoreCase(dp.getTrangThai()));
    }

    private Phong findPhongById(int maPhong) {
        for (String name : List.of("findById", "getById", "timTheoMa", "layTheoMa")) {
            try {
                Method m = phongDAO.getClass().getMethod(name, int.class);
                Object res = m.invoke(phongDAO, maPhong);
                if (res instanceof Phong p) {
                    return p;
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return null;
    }

    private String formatTrangThai(String status) {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case "CHO_DUYET" ->
                "Chờ chủ nhà duyệt";
            case "DA_THANH_TOAN" ->
                "Đã thanh toán";
            case "DA_HUY" ->
                "Đã hủy";
            default ->
                status;
        };
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        pnlHeader = new javax.swing.JPanel();
        pnlTitle = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblStatus = new javax.swing.JLabel();
        pnlActions = new javax.swing.JPanel();
        btnRefresh = new javax.swing.JButton();
        btnViewRoom = new javax.swing.JButton();
        btnCancel = new javax.swing.JButton();
        scpHistory = new javax.swing.JScrollPane();
        tblHistory = new javax.swing.JTable();

        setLayout(new java.awt.BorderLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204)));
        jPanel1.setLayout(new java.awt.BorderLayout());

        pnlHeader.setOpaque(false);
        pnlHeader.setPreferredSize(new java.awt.Dimension(400, 72));
        pnlHeader.setLayout(new java.awt.BorderLayout());

        pnlTitle.setLayout(new javax.swing.BoxLayout(pnlTitle, javax.swing.BoxLayout.Y_AXIS));

        lblTitle.setText("Lịch sử đặt phòng");
        pnlTitle.add(lblTitle);

        lblStatus.setText("\" \"");
        pnlTitle.add(lblStatus);

        pnlHeader.add(pnlTitle, java.awt.BorderLayout.WEST);

        pnlActions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnRefresh.setText("Làm mới");
        btnRefresh.addActionListener(this::btnRefreshActionPerformed);
        pnlActions.add(btnRefresh);

        btnViewRoom.setText("Xem phòng");
        btnViewRoom.addActionListener(this::btnViewRoomActionPerformed);
        pnlActions.add(btnViewRoom);

        btnCancel.setText("Hủy đơn đã chọn");
        btnCancel.addActionListener(this::btnCancelActionPerformed);
        pnlActions.add(btnCancel);

        pnlHeader.add(pnlActions, java.awt.BorderLayout.EAST);

        jPanel1.add(pnlHeader, java.awt.BorderLayout.NORTH);

        tblHistory.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tblHistory.setIntercellSpacing(new java.awt.Dimension(32, 32));
        tblHistory.setRowHeight(32);
        scpHistory.setViewportView(tblHistory);

        jPanel1.add(scpHistory, java.awt.BorderLayout.CENTER);

        add(jPanel1, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        historyModel.setRowCount(0);
        currentList.clear();
        btnViewRoom.setEnabled(false);
        btnCancel.setEnabled(false);

        if (currentUser == null) {
            lblStatus.setText("Vui lòng đăng nhập để xem lịch sử đặt phòng.");
            return;
        }

        currentList = datPhongDAO.findByKhach(currentUser.getMaNguoiDung());
        for (DatPhong dp : currentList) {
            long soDem = 0;
            if (dp.getNgayNhanPhong() != null && dp.getNgayTraPhong() != null) {
                soDem = Math.max(0, java.time.temporal.ChronoUnit.DAYS.between(dp.getNgayNhanPhong(), dp.getNgayTraPhong()));
            }
            String nhan = dp.getNgayNhanPhong() != null ? dp.getNgayNhanPhong().format(dFmt) : "";
            String tra = dp.getNgayTraPhong() != null ? dp.getNgayTraPhong().format(dFmt) : "";
            String tien = dp.getTongTien() != null ? moneyFmt.format(dp.getTongTien()) + " đ" : "0 đ";
            String danhGiaText;
            if (danhGiaDAO.daDanhGiaDon(dp.getMaDatPhong())) {
                danhGiaText = "Đã đánh giá";
            } else if (danhGiaDAO.donCoTheDanhGia(dp.getMaDatPhong())) {
                danhGiaText = "Đánh giá";
            } else {
                danhGiaText = "—";
            }
            historyModel.addRow(new Object[]{
                "#" + dp.getMaDatPhong(),
                dp.getTenPhong() != null ? dp.getTenPhong() : ("Phòng #" + dp.getMaPhong()),
                dp.getDiaChi() != null ? dp.getDiaChi() : "",
                nhan,
                tra,
                soDem,
                dp.getSoKhach(),
                tien,
                formatTrangThai(dp.getTrangThai()),
                danhGiaText
            });
        }
        lblStatus.setText("Tổng cộng: " + currentList.size() + " đơn đặt phòng.");
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnViewRoomActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewRoomActionPerformed
        int row = tblHistory.getSelectedRow();
        if (row < 0 || row >= currentList.size()) {
            return;
        }

        DatPhong dp = currentList.get(row);
        Phong phong = findPhongById(dp.getMaPhong());
        if (phong == null) {
            javax.swing.JOptionPane.showMessageDialog(this, "Không tìm thấy phòng #" + dp.getMaPhong());
            return;
        }

        java.awt.Window owner = javax.swing.SwingUtilities.getWindowAncestor(this);
        RoomDetailDialog dialog = new RoomDetailDialog(owner, currentUser, phong, p -> {
        });
        dialog.setViewOnly(true);
        loadDialogImage(dialog.getImageLabel(), phong.getDuongDanAnh());
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }//GEN-LAST:event_btnViewRoomActionPerformed

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        int row = tblHistory.getSelectedRow();
        if (row < 0 || row >= currentList.size() || currentUser == null) {
            return;
        }

        DatPhong dp = currentList.get(row);
        if (!"CHO_DUYET".equalsIgnoreCase(dp.getTrangThai())) {
            javax.swing.JOptionPane.showMessageDialog(this, "Chỉ đơn Chờ duyệt mới có thể hủy.");
            return;
        }

        int confirm = javax.swing.JOptionPane.showConfirmDialog(
                this, "Hủy đơn #" + dp.getMaDatPhong() + "?", "Xác nhận", javax.swing.JOptionPane.YES_NO_OPTION
        );
        if (confirm != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }

        if (datPhongDAO.huyDon(dp.getMaDatPhong(), currentUser.getMaNguoiDung())) {
            javax.swing.JOptionPane.showMessageDialog(this, "Đã hủy đơn #" + dp.getMaDatPhong());
            btnRefresh.doClick();
        } else {
            javax.swing.JOptionPane.showMessageDialog(this, "Không thể hủy đơn này.");
        }
    }//GEN-LAST:event_btnCancelActionPerformed

    private void loadDialogImage(javax.swing.JLabel lbl, String path) {
        if (lbl == null) {
            return;
        }

        if (path == null || path.isBlank()) {
            lbl.setText("Không có ảnh");
            return;
        }

        String key = path.trim().replace('\\', '/');
        java.awt.Component host = lbl.getParent();
        final int targetW = (host != null && host.getWidth() > 40) ? host.getWidth() : 540;
        final int targetH = (host != null && host.getHeight() > 40) ? host.getHeight() : 200;

        new javax.swing.SwingWorker<javax.swing.ImageIcon, Void>() {
            @Override
            protected javax.swing.ImageIcon doInBackground() {
                try {
                    java.net.URL url = getClass().getResource(key.startsWith("/") ? key : "/" + key);
                    if (url == null) {
                        return null;
                    }

                    java.awt.image.BufferedImage img = javax.imageio.ImageIO.read(url);
                    if (img == null) {
                        return null;
                    }

                    java.awt.Image scaled = img.getScaledInstance(targetW, targetH, java.awt.Image.SCALE_SMOOTH);
                    return new javax.swing.ImageIcon(scaled);
                } catch (Exception ex) {
                    return null;
                }
            }

            @Override
            protected void done() {
                try {
                    javax.swing.ImageIcon icon = get();
                    if (icon != null) {
                        lbl.setText(null);
                        lbl.setIcon(icon);
                        lbl.revalidate();
                        lbl.repaint();
                    } else {
                        lbl.setText("Không có ảnh");
                    }
                } catch (Exception ex) {
                    lbl.setText("Không có ảnh");
                }
            }
        }.execute();
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnViewRoom;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlTitle;
    private javax.swing.JScrollPane scpHistory;
    private javax.swing.JTable tblHistory;
    // End of variables declaration//GEN-END:variables
}
