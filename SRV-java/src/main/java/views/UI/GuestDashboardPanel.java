/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views.UI;
import model.NguoiDung;

/**
 *
 * @author Arisu
 */
public class GuestDashboardPanel extends javax.swing.JPanel {
    private NguoiDung currentUser;
    private boolean isResettingFilters = false;
    private Runnable onBookingSuccess;
    private java.util.function.Consumer<model.Phong> onRoomClick;
    private final service.PhongService phongService = new service.PhongService();
    private static final java.util.Map<String, javax.swing.ImageIcon> IMAGE_CACHE = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.text.NumberFormat VND_FORMAT = java.text.NumberFormat.getInstance(new java.util.Locale("vi", "VN"));
    private static final String PH_KEYWORD = "Tìm tên phòng, địa điểm,...";
    private static final String PH_MIN     = "Giá từ (VNĐ)";
    private static final String PH_MAX     = "Giá đến (VNĐ)";
    private static final java.awt.Color COLOR_MUTED = new java.awt.Color(153, 153, 153);
    private static final java.awt.Color COLOR_TEXT  = new java.awt.Color(30, 41, 59);

    public GuestDashboardPanel(NguoiDung currentUser) {
        this.currentUser = currentUser;
        this.onRoomClick = this::handleRoomBooking;
        initComponents();
        initRuntimeLogic();
    }

    public GuestDashboardPanel(NguoiDung currentUser, java.util.function.Consumer<model.Phong> onRoomClick) {
        this.currentUser = currentUser;
        this.onRoomClick = (onRoomClick != null) ? onRoomClick : this::handleRoomBooking;
        initComponents();
        initRuntimeLogic();
}


    /**
     * Creates new form GuestDashboardPanel
     */
    public GuestDashboardPanel() {
        this.onRoomClick = this::handleRoomBooking;
        initComponents();
        initRuntimeLogic();
    }
    
    public void setOnBookingSuccess(Runnable onBookingSuccess) {
        this.onBookingSuccess = onBookingSuccess;
    }
    
    private void handleRoomBooking(model.Phong phong) {
        if (phong == null) return;

        java.awt.Window owner = javax.swing.SwingUtilities.getWindowAncestor(this);
        final RoomDetailDialog[] holder = new RoomDetailDialog[1];

        RoomDetailDialog dialog = new RoomDetailDialog(owner, currentUser, phong, selectedRoom -> {
            RoomDetailDialog d = holder[0];
            if (d == null) return;

            if (currentUser == null) {
                javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng đăng nhập để đặt phòng.",
                    "Thông báo",
                    javax.swing.JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            java.util.Date checkIn = d.getCheckInDate();
            java.util.Date checkOut = d.getCheckOutDate();
            int guests = d.getGuestCount();
            String note = d.getNoteText();

            java.time.ZoneId zone = java.time.ZoneId.systemDefault();
            java.time.LocalDate dIn = (checkIn != null)
                ? checkIn.toInstant().atZone(zone).toLocalDate()
                : java.time.LocalDate.now();
            java.time.LocalDate dOut = (checkOut != null)
                ? checkOut.toInstant().atZone(zone).toLocalDate()
                : dIn.plusDays(1);

            if (!dOut.isAfter(dIn)) {
                javax.swing.JOptionPane.showMessageDialog(this, "Ngày trả phòng phải sau ngày nhận phòng.");
                return;
            }

            DAO.DatPhongDAO dpDao = new DAO.DatPhongDAO();
            if (dpDao.isTrungLich(selectedRoom.getMaPhong(), dIn, dOut)) {
                javax.swing.JOptionPane.showMessageDialog(this, "Phòng đã có đơn đặt trùng khoảng ngày này.");
                return;
            }

            long soDem = Math.max(1, java.time.temporal.ChronoUnit.DAYS.between(dIn, dOut));
            java.math.BigDecimal donGia = selectedRoom.getGiaMoiDem() != null
                ? selectedRoom.getGiaMoiDem()
                : java.math.BigDecimal.ZERO;
            java.math.BigDecimal tamTinh = donGia.multiply(java.math.BigDecimal.valueOf(soDem));

            java.math.BigDecimal finalTotal = d.getFinalTotal();
            java.math.BigDecimal tongTienLuu = (finalTotal != null && finalTotal.compareTo(java.math.BigDecimal.ZERO) > 0)
                ? finalTotal
                : tamTinh;

            java.math.BigDecimal soTienGiam = tamTinh.subtract(tongTienLuu);
            if (soTienGiam.compareTo(java.math.BigDecimal.ZERO) < 0) {
                soTienGiam = java.math.BigDecimal.ZERO;
            }

            Integer maKm = d.getAppliedPromoId();

            model.DatPhong dp = new model.DatPhong();
            dp.setMaPhong(selectedRoom.getMaPhong());
            dp.setMaKhach(currentUser.getMaNguoiDung());
            dp.setNgayNhanPhong(dIn);
            dp.setNgayTraPhong(dOut);
            dp.setSoKhach(guests);
            dp.setTongTien(tongTienLuu);
            dp.setSoTienGiam(soTienGiam);
            dp.setMaKhuyenMai(maKm);
            dp.setTrangThai("CHO_DUYET");
            dp.setGhiChu(note);

            if (!dpDao.insert(dp)) {
                javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Lưu đơn đặt phòng thất bại. Kiểm tra log Output để xem lỗi SQL.",
                    "Lỗi",
                    javax.swing.JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            if (maKm != null) {
                new DAO.KhuyenMaiDAO().tangLuotSuDungById(maKm);
            }

            javax.swing.JOptionPane.showMessageDialog(
                this,
                "Đã đặt phòng: " + selectedRoom.getTieuDe()
                + "\nSố đêm: " + soDem + " | Khách: " + guests
                + (note == null || note.isBlank() ? "" : "\nGhi chú: " + note),
                "Xác nhận",
                javax.swing.JOptionPane.INFORMATION_MESSAGE
            );

            if (onBookingSuccess != null) {
                onBookingSuccess.run();
            }
        });

        holder[0] = dialog;

        javax.swing.JLabel imgLbl = dialog.getImageLabel();
        loadDialogImage(imgLbl, phong.getDuongDanAnh());
        if (imgLbl != null) {
            imgLbl.addComponentListener(new java.awt.event.ComponentAdapter() {
                private int lastW = -1;

                @Override
                public void componentResized(java.awt.event.ComponentEvent e) {
                    int w = imgLbl.getWidth();
                    if (w >= 300 && lastW > 0 && Math.abs(w - lastW) > 60) {
                        lastW = w;
                        loadDialogImage(imgLbl, phong.getDuongDanAnh());
                    } else if (w >= 300 && lastW < 0) {
                        lastW = w;
                    }
                }
            });
        }

        dialog.setVisible(true);
    }
    
    private void loadDialogImage(javax.swing.JLabel lbl, String path) {
        if (lbl == null) return;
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
                    if (url == null) return null;
                    java.awt.image.BufferedImage img = javax.imageio.ImageIO.read(url);
                    if (img == null) return null;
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
    
    private void resetField(javax.swing.JTextField field, String placeholder) {
        field.setText(placeholder);
        field.setForeground(COLOR_MUTED);
    }
    
    private void initRuntimeLogic() {
        java.awt.Color bgCanvas = new java.awt.Color(238, 241, 245);

        scrollRooms.getVerticalScrollBar().setUnitIncrement(18);
        scrollRooms.setBorder(javax.swing.BorderFactory.createEmptyBorder());
        scrollRooms.setOpaque(false);
        scrollRooms.getViewport().setOpaque(false);
        scrollRooms.getViewport().setBackground(bgCanvas);

        pnlCenter.setOpaque(true);
        pnlCenter.setBackground(bgCanvas);
        pnlCenter.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 36, 24, 36));
        lblCount.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 2, 12, 2));

        pnlGrid.setOpaque(true);
        pnlGrid.setBackground(bgCanvas);
        pnlGrid.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 4, 12, 4));

        javax.swing.JPanel gridWrapper = new javax.swing.JPanel(new java.awt.BorderLayout());
        gridWrapper.setOpaque(true);
        gridWrapper.setBackground(bgCanvas);
        gridWrapper.add(pnlGrid, java.awt.BorderLayout.NORTH);
        scrollRooms.setViewportView(gridWrapper);

        installPlaceholder(txtKeyword, PH_KEYWORD);
        installPlaceholder(txtMinPrice, PH_MIN);
        installPlaceholder(txtMaxPrice, PH_MAX);

        loadRooms(null, null, null, null);
    }


    public void loadRooms(String keyword, String city, java.math.BigDecimal minPrice, java.math.BigDecimal maxPrice) {
        lblCount.setText("Đang tải danh sách chỗ ở...");
        pnlGrid.revalidate();
        pnlGrid.repaint();

        new javax.swing.SwingWorker<java.util.List<model.Phong>, Void>() {
            @Override
            protected java.util.List<model.Phong> doInBackground() {
                return phongService.searchRooms(keyword, city, null, minPrice, maxPrice);
            }

            @Override
            protected void done() {
                try {
                    renderRooms(get());
                } catch (Exception ex) {
                    lblCount.setText("Không thể tải danh sách phòng.");
                }
            }
        }.execute();
    }

    private void renderRooms(java.util.List<model.Phong> rooms) {
        pnlGrid.removeAll();
        if (rooms == null || rooms.isEmpty()) {
            lblCount.setText("Không tìm thấy chỗ ở phù hợp.");
        } else {
            lblCount.setText("Tìm thấy " + rooms.size() + " chỗ ở sẵn sàng đặt");
            for (model.Phong p : rooms) {
                pnlGrid.add(createRoomCard(p));
            }
        }
        pnlGrid.revalidate();
        pnlGrid.repaint();
    }

        private javax.swing.JPanel createRoomCard(model.Phong p) {
        final java.awt.Color pinkBorder = new java.awt.Color(244, 143, 177);
        final java.awt.Color pinkHover  = new java.awt.Color(236, 64, 122);
        final java.awt.Color[] currentBorder = { pinkBorder };

        javax.swing.JPanel card = new javax.swing.JPanel(new java.awt.BorderLayout(0, 6)) {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);

                int arc = 18;
                int w = getWidth();
                int h = getHeight();

                g2.setColor(java.awt.Color.WHITE);
                g2.fill(new java.awt.geom.RoundRectangle2D.Float(1, 1, w - 2, h - 2, arc, arc));

                g2.setColor(currentBorder[0]);
                g2.setStroke(new java.awt.BasicStroke(1.5f));
                g2.draw(new java.awt.geom.RoundRectangle2D.Float(1, 1, w - 2, h - 2, arc, arc));

                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        card.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));

        card.setPreferredSize(new java.awt.Dimension(320, 265));
        card.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 265));

        card.add(createRoomImageLabel(p.getDuongDanAnh()), java.awt.BorderLayout.NORTH);

        javax.swing.JPanel info = new javax.swing.JPanel(new java.awt.GridLayout(3, 1, 0, 2));
        info.setOpaque(false);
        info.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 6, 4, 6));

        javax.swing.JLabel lblCity = new javax.swing.JLabel("Chỗ ở · " + (p.getThanhPho() != null ? p.getThanhPho() : "Việt Nam"));
        lblCity.setForeground(new java.awt.Color(255, 56, 92));

        javax.swing.JLabel lblTitle = new javax.swing.JLabel(p.getTieuDe() != null ? p.getTieuDe() : "Phòng chưa đặt tên");
        lblTitle.setFont(lblTitle.getFont().deriveFont(java.awt.Font.BOLD, 14f));

        String price = p.getGiaMoiDem() == null ? "Liên hệ" : VND_FORMAT.format(p.getGiaMoiDem()) + " đ / đêm";
        javax.swing.JLabel lblPrice = new javax.swing.JLabel(price);
        lblPrice.setFont(lblPrice.getFont().deriveFont(java.awt.Font.BOLD, 13.5f));

        info.add(lblCity);
        info.add(lblTitle);
        info.add(lblPrice);
        card.add(info, java.awt.BorderLayout.CENTER);

        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (onRoomClick != null) onRoomClick.accept(p);
            }

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                currentBorder[0] = pinkHover;
                card.repaint();
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                currentBorder[0] = pinkBorder;
                card.repaint();
            }
        });
        return card;
    }


    private javax.swing.JLabel createRoomImageLabel(String path) {
        int w = 300, h = 165;
        javax.swing.JLabel lbl = new javax.swing.JLabel("Đang tải ảnh...", javax.swing.SwingConstants.CENTER);
        lbl.setPreferredSize(new java.awt.Dimension(w, h));
        lbl.setOpaque(true);
        lbl.setBackground(new java.awt.Color(241, 245, 249));

        if (path == null || path.isBlank()) {
            lbl.setText("Không có ảnh");
            return lbl;
        }

        String key = path.trim().replace('\\', '/');
        javax.swing.ImageIcon cached = IMAGE_CACHE.get(key);
        if (cached != null) {
            lbl.setText(null);
            lbl.setIcon(cached);
            return lbl;
        }

        new javax.swing.SwingWorker<javax.swing.ImageIcon, Void>() {
            @Override
            protected javax.swing.ImageIcon doInBackground() {
                try {
                    java.net.URL url = getClass().getResource(key.startsWith("/") ? key : "/" + key);
                    if (url == null) return null;
                    java.awt.image.BufferedImage img = javax.imageio.ImageIO.read(url);
                    if (img == null) return null;
                    return new javax.swing.ImageIcon(img.getScaledInstance(w, h, java.awt.Image.SCALE_SMOOTH));
                } catch (Exception e) {
                    return null;
                }
            }

            @Override
            protected void done() {
                try {
                    javax.swing.ImageIcon icon = get();
                    if (icon != null) {
                        IMAGE_CACHE.put(key, icon);
                        lbl.setText(null);
                        lbl.setIcon(icon);
                    } else {
                        lbl.setText("Không có ảnh");
                    }
                } catch (Exception e) {
                    lbl.setText("Không có ảnh");
                }
            }
        }.execute();
        return lbl;
    }
    
        private void installPlaceholder(javax.swing.JTextField field, String placeholder) {
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (placeholder.equals(field.getText())) {
                    field.setText("");
                    field.setForeground(COLOR_TEXT);
                }
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (field.getText().trim().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(COLOR_MUTED);
                } else {
                    field.setForeground(COLOR_TEXT);
                }
            }
        });
    }
        
        private java.math.BigDecimal parsePrice(javax.swing.JTextField field, String placeholder) {
            if (field == null) return null;
            String raw = field.getText();
            if (raw == null || raw.isBlank() || raw.equals(placeholder)) return null;
            String digits = raw.replaceAll("[^0-9]", "");
            return digits.isEmpty() ? null : new java.math.BigDecimal(digits);
}

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlFilter = new javax.swing.JPanel();
        txtKeyword = new javax.swing.JTextField();
        cboCity = new javax.swing.JComboBox<>();
        txtMinPrice = new javax.swing.JTextField();
        txtMaxPrice = new javax.swing.JTextField();
        btnSearch = new javax.swing.JButton();
        btnReset = new javax.swing.JButton();
        pnlCenter = new javax.swing.JPanel();
        lblCount = new javax.swing.JLabel();
        scrollRooms = new javax.swing.JScrollPane();
        pnlGrid = new javax.swing.JPanel();
        pnlGrid.putClientProperty(com.formdev.flatlaf.FlatClientProperties.STYLE, "arc: 18; background: #F7F8FA");

        setLayout(new java.awt.BorderLayout());

        pnlFilter.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 10));

        txtKeyword.setColumns(16);
        txtKeyword.setForeground(new java.awt.Color(153, 153, 153));
        txtKeyword.setText("Tìm tên phòng, địa điểm,...");
        txtKeyword.addActionListener(this::txtKeywordActionPerformed);
        pnlFilter.add(txtKeyword);

        cboCity.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Hà Nội", "Đà Nẵng", "Đà Lạt", "TP.HCM" }));
        cboCity.addActionListener(this::cboCityActionPerformed);
        pnlFilter.add(cboCity);

        txtMinPrice.setColumns(8);
        txtMinPrice.setForeground(new java.awt.Color(153, 153, 153));
        txtMinPrice.setText("Giá từ (VNĐ)");
        txtMinPrice.addActionListener(this::txtMinPriceActionPerformed);
        pnlFilter.add(txtMinPrice);

        txtMaxPrice.setColumns(8);
        txtMaxPrice.setForeground(new java.awt.Color(153, 153, 153));
        txtMaxPrice.setText("Giá đến (VNĐ)");
        txtMaxPrice.addActionListener(this::txtMaxPriceActionPerformed);
        pnlFilter.add(txtMaxPrice);

        btnSearch.setText("Tìm kiếm");
        btnSearch.addActionListener(this::btnSearchActionPerformed);
        pnlFilter.add(btnSearch);

        btnReset.setText("Đặt lại");
        btnReset.addActionListener(this::btnResetActionPerformed);
        pnlFilter.add(btnReset);

        add(pnlFilter, java.awt.BorderLayout.PAGE_START);

        pnlCenter.setLayout(new java.awt.BorderLayout());

        lblCount.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblCount.setText("Đang tải danh sách chỗ ở...");
        pnlCenter.add(lblCount, java.awt.BorderLayout.PAGE_START);

        pnlGrid.setForeground(new java.awt.Color(153, 153, 153));
        pnlGrid.setLayout(new java.awt.GridLayout(0, 3, 18, 18));
        scrollRooms.setViewportView(pnlGrid);

        pnlCenter.add(scrollRooms, java.awt.BorderLayout.CENTER);

        add(pnlCenter, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    
    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        String kw = txtKeyword.getText().trim();
        if (kw.isEmpty() || kw.equals(PH_KEYWORD)) kw = null;
        String city = (String) cboCity.getSelectedItem();
        if ("Tất cả".equals(city)) city = null;
        java.math.BigDecimal minP = parsePrice(txtMinPrice, PH_MIN);
        java.math.BigDecimal maxP = parsePrice(txtMaxPrice, PH_MAX);
        loadRooms(kw, city, minP, maxP);
    }//GEN-LAST:event_btnSearchActionPerformed

    private void txtKeywordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtKeywordActionPerformed
        btnSearch.doClick();
    }//GEN-LAST:event_txtKeywordActionPerformed

    private void cboCityActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboCityActionPerformed
        if (!isResettingFilters) {
            btnSearch.doClick();
        }
    }//GEN-LAST:event_cboCityActionPerformed

    private void txtMinPriceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMinPriceActionPerformed
        btnSearch.doClick();
    }//GEN-LAST:event_txtMinPriceActionPerformed

    private void txtMaxPriceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMaxPriceActionPerformed
        btnSearch.doClick();
    }//GEN-LAST:event_txtMaxPriceActionPerformed

    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetActionPerformed
        isResettingFilters = true;
        try {
            resetField(txtKeyword, PH_KEYWORD);
            resetField(txtMinPrice, PH_MIN);
            resetField(txtMaxPrice, PH_MAX);
            cboCity.setSelectedIndex(0);
        } finally {
            isResettingFilters = false;
        }
        loadRooms(null, null, null, null);
    }//GEN-LAST:event_btnResetActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnSearch;
    private javax.swing.JComboBox<String> cboCity;
    private javax.swing.JLabel lblCount;
    private javax.swing.JPanel pnlCenter;
    private javax.swing.JPanel pnlFilter;
    private javax.swing.JPanel pnlGrid;
    private javax.swing.JScrollPane scrollRooms;
    private javax.swing.JTextField txtKeyword;
    private javax.swing.JTextField txtMaxPrice;
    private javax.swing.JTextField txtMinPrice;
    // End of variables declaration//GEN-END:variables
}
