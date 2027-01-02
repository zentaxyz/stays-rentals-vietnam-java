/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package views.UI;

/**
 *
 * @author Arisu
 */
public class RoomDetailDialog extends javax.swing.JDialog {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(RoomDetailDialog.class.getName());
    private model.NguoiDung currentUser;
    private model.Phong phong;
    private java.util.function.Consumer<model.Phong> onBookClick;
    private final DAO.KhuyenMaiDAO khuyenMaiDAO = new DAO.KhuyenMaiDAO();
    private final DAO.PhongDAO phongDAO = new DAO.PhongDAO();
    private final DAO.NguoiDungDAO nguoiDungDAO = new DAO.NguoiDungDAO();
    private final DAO.DanhGiaDAO danhGiaDAO = new DAO.DanhGiaDAO();
    private int selectedRating = 5;
    private javax.swing.JButton[] starButtons;
    private Integer idKhuyenMaiDaApDung;
    
    
    public RoomDetailDialog(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
    }
    
    public RoomDetailDialog(java.awt.Window owner,
                            model.NguoiDung currentUser,
                            model.Phong phong,
                            java.util.function.Consumer<model.Phong> onBookClick) {
        super(owner, "Chi tiết chỗ ở", ModalityType.APPLICATION_MODAL);
        this.currentUser = currentUser;
        this.phong = phong;
        this.onBookClick = onBookClick;
        initComponents();
        bindRoomData();
        bindRoomDetailsFromDb();
        initDesignPolish();
        initBookingControls();
        setSize(980, 650);
        setLocationRelativeTo(owner);
    }

        private void bindRoomData() {
        if (phong == null) return;

        lblCity.setText("Chỗ ở · " + (phong.getThanhPho() != null ? phong.getThanhPho() : "Việt Nam"));
        lblCity.setForeground(new java.awt.Color(255, 56, 92));

        lblTitle.setText(phong.getTieuDe() != null ? phong.getTieuDe() : "Phòng chưa đặt tên");
        lblTitle.setFont(lblTitle.getFont().deriveFont(java.awt.Font.BOLD, 18f));

        java.math.BigDecimal price = phong.getGiaMoiDem();
        java.text.NumberFormat vnd = java.text.NumberFormat.getInstance(new java.util.Locale("vi", "VN"));
        lblPrice.setText(price == null ? "Liên hệ" : vnd.format(price) + " đ / đêm");
        lblPrice.setFont(lblPrice.getFont().deriveFont(java.awt.Font.BOLD, 15f));

        String moTa = phong.getMoTa();
        txtDesc.setText((moTa != null && !moTa.isBlank())
                ? moTa
                : "Chỗ ở sẵn sàng đón khách. Kiểm tra thông tin và bấm Đặt phòng để tiếp tục.");
    }

    private void bindRoomDetailsFromDb() {
        if (phong == null) return;

        if (jLabel5 != null) {
            model.NguoiDung chuNha = nguoiDungDAO.findById(phong.getMaChuNha());
            if (chuNha != null) {
                String sdt = chuNha.getSoDienThoai() != null ? chuNha.getSoDienThoai() : "Đang cập nhật";
                jLabel5.setText("Chủ nhà: " + chuNha.getHoTen() + " · SĐT: " + sdt);
            } else {
                jLabel5.setText("Chủ nhà #" + phong.getMaChuNha());
            }
        }

        if (jLabel6 != null) {
            int max = getMaxGuests();
            jLabel6.setText("Tối đa " + max + " khách");
        }

        if (txtDesc != null && phong.getMoTa() != null && !phong.getMoTa().isBlank()) {
            txtDesc.setText(phong.getMoTa());
        }

        java.util.List<String> tienNghi = phongDAO.getTenTienNghiByPhong(phong.getMaPhong());
        setAmenities(tienNghi);
    }
    
    private void initDesignPolish() {
        java.awt.Color bgPage = new java.awt.Color(247, 248, 250);
        getContentPane().setBackground(bgPage);

        if (pnlHeader != null) {
            pnlHeader.setOpaque(true);
            pnlHeader.setBackground(java.awt.Color.WHITE);
            pnlHeader.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(229, 231, 235)),
                javax.swing.BorderFactory.createEmptyBorder(14, 24, 14, 24)
            ));
        }

        if (pnlLeft != null) {
            pnlLeft.setOpaque(false);
            pnlLeft.setLayout(new java.awt.BorderLayout(0, 14));
            pnlLeft.removeAll();

            javax.swing.JPanel imageWrapper = new javax.swing.JPanel(new java.awt.BorderLayout());
            imageWrapper.setOpaque(true);
            imageWrapper.setBackground(new java.awt.Color(241, 245, 249));
            imageWrapper.setPreferredSize(new java.awt.Dimension(540, 200));
            imageWrapper.setMinimumSize(new java.awt.Dimension(320, 180));
            imageWrapper.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 215));
            imageWrapper.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(229, 231, 235), 1, true));

            if (lblImage != null) {
                lblImage.setOpaque(false);
                lblImage.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
                lblImage.setVerticalAlignment(javax.swing.SwingConstants.CENTER);
                lblImage.setPreferredSize(null);
                lblImage.setMinimumSize(new java.awt.Dimension(0, 0));
                lblImage.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
                imageWrapper.add(lblImage, java.awt.BorderLayout.CENTER);
            }

            pnlLeft.add(imageWrapper, java.awt.BorderLayout.NORTH);

            if (pnlLeftMeta != null) {
                pnlLeftMeta.setOpaque(false);
                pnlLeftMeta.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 4, 0));

                if (jLabel5 != null) {
                    jLabel5.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
                    jLabel5.setFont(jLabel5.getFont().deriveFont(java.awt.Font.BOLD, 13f));
                    jLabel5.setForeground(new java.awt.Color(31, 41, 55));
                    jLabel5.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 4, 0));
                }
                if (jLabel6 != null) {
                    jLabel6.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
                    jLabel6.setFont(jLabel6.getFont().deriveFont(java.awt.Font.PLAIN, 12f));
                    jLabel6.setForeground(new java.awt.Color(107, 114, 128));
                    jLabel6.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 10, 0));
                }
                if (jLabel7 != null) {
                    jLabel7.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
                    jLabel7.setFont(jLabel7.getFont().deriveFont(java.awt.Font.BOLD, 14f));
                    jLabel7.setForeground(new java.awt.Color(31, 41, 55));
                    jLabel7.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 4, 0));
                }
                if (jScrollPane1 != null) {
                    jScrollPane1.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
                    jScrollPane1.setBorder(javax.swing.BorderFactory.createEmptyBorder());
                    jScrollPane1.setOpaque(false);
                    jScrollPane1.getViewport().setOpaque(false);
                    jScrollPane1.setPreferredSize(new java.awt.Dimension(540, 64));
                    jScrollPane1.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 84));
                }
                if (jLabel8 != null) {
                    jLabel8.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
                    jLabel8.setFont(jLabel8.getFont().deriveFont(java.awt.Font.BOLD, 14f));
                    jLabel8.setForeground(new java.awt.Color(31, 41, 55));
                    jLabel8.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 0, 6, 0));
                }
                if (pnlAmenities != null) {
                    pnlAmenities.setOpaque(false);
                    pnlAmenities.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
                    pnlAmenities.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 8));
                    for (java.awt.Component c : pnlAmenities.getComponents()) {
                        if (c instanceof javax.swing.JLabel chip) {
                            styleAmenityChip(chip);
                        }
                    }
                }

                javax.swing.JScrollPane leftScroll = new javax.swing.JScrollPane(pnlLeftMeta);
                leftScroll.setBorder(javax.swing.BorderFactory.createEmptyBorder());
                leftScroll.setOpaque(false);
                leftScroll.getViewport().setOpaque(false);
                leftScroll.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
                leftScroll.getVerticalScrollBar().setUnitIncrement(16);
                pnlLeft.add(leftScroll, java.awt.BorderLayout.CENTER);
                leftScroll.getViewport().addComponentListener(new java.awt.event.ComponentAdapter() {
                    @Override
                    public void componentResized(java.awt.event.ComponentEvent e) {
                        int vw = leftScroll.getViewport().getWidth();
                        if (vw > 0 && pnlLeftMeta != null) {
                            int targetW = Math.max(240, vw - 4);
                            if (pnlReviews != null) {
                                pnlReviews.setMaximumSize(new java.awt.Dimension(targetW, Short.MAX_VALUE));
                            }
                            if (scpReviewComment != null) {
                                scpReviewComment.setPreferredSize(new java.awt.Dimension(targetW, 86));
                                scpReviewComment.setMaximumSize(new java.awt.Dimension(targetW, 108));
                            }
                            pnlLeftMeta.revalidate();
                        }
                    }
                });

                initReviewBindings();
            }
        }

        if (txtDesc != null) {
            txtDesc.setOpaque(false);
            txtDesc.setBackground(bgPage);
            txtDesc.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 0, 0));
        }

        if (pnlBookingCard != null) {
            pnlBookingCard.setOpaque(true);
            pnlBookingCard.setBackground(java.awt.Color.WHITE);
            pnlBookingCard.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(229, 231, 235), 1, true),
                javax.swing.BorderFactory.createEmptyBorder(20, 20, 20, 20)
            ));
            pnlBookingCard.putClientProperty(
                com.formdev.flatlaf.FlatClientProperties.STYLE,
                "arc: 16; background: #FFFFFF"
            );
            for (java.awt.Component c : pnlBookingCard.getComponents()) {
                if (c instanceof javax.swing.JComponent jc) {
                    jc.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
                }
            }
        }

        lockCardField(lblPrice, 30);
        lockCardField(spnCheckIn, 32);
        lockCardField(spnCheckOut, 32);
        lockCardField(spnGuests, 32);
        lockCardField(txtNote, 34);
        lockCardField(pnlPromo, 34);
        lockCardField(txtMaKhuyenMai, 32);

        if (txtNote != null) {
            txtNote.putClientProperty("JTextField.placeholderText", "Ghi chú cho chủ nhà");
        }
        if (txtMaKhuyenMai != null) {
            txtMaKhuyenMai.putClientProperty("JTextField.placeholderText", "VD: SALE10, GIAM50K");
        }
        if (pnlPromo != null && pnlPromo.getLayout() instanceof java.awt.BorderLayout bl) {
            bl.setHgap(8);
        }
        if (btnApDungKM != null) {
            btnApDungKM.setPreferredSize(new java.awt.Dimension(92, 34));
            btnApDungKM.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            btnApDungKM.putClientProperty(
                com.formdev.flatlaf.FlatClientProperties.STYLE,
                "arc: 10; background: #F3F4F6; hoverBackground: #E5E7EB; focusWidth: 0"
            );
        }
        if (lblTrangThaiKM != null) {
            lblTrangThaiKM.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 12));
            lblTrangThaiKM.setForeground(new java.awt.Color(107, 114, 128));
            lblTrangThaiKM.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 0, 0));
        }

        if (pnlBookingCard != null && pnlActions != null) {
            int actIdx = java.util.Arrays.asList(pnlBookingCard.getComponents()).indexOf(pnlActions);
            if (actIdx > 0) {
                java.awt.Component prev = pnlBookingCard.getComponent(actIdx - 1);
                if (!(prev instanceof javax.swing.Box.Filler)) {
                    pnlBookingCard.add(javax.swing.Box.createVerticalStrut(12), actIdx);
                }
            }
        }

        if (pnlActions != null) {
            pnlActions.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 4, 0));
            pnlActions.setMinimumSize(new java.awt.Dimension(0, 56));
            pnlActions.setPreferredSize(new java.awt.Dimension(320, 56));
            pnlActions.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 64));
        }

        if (btnClose != null) {
            btnClose.setPreferredSize(new java.awt.Dimension(96, 38));
            btnClose.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            btnClose.putClientProperty(
                com.formdev.flatlaf.FlatClientProperties.STYLE,
                "arc: 10; background: #FFFFFF; hoverBackground: #F3F4F6; borderColor: #D1D5DB; focusWidth: 0"
            );
        }

        if (btnBook != null) {
            btnBook.setPreferredSize(new java.awt.Dimension(140, 40));
            btnBook.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            btnBook.putClientProperty(
                com.formdev.flatlaf.FlatClientProperties.STYLE,
                "arc: 10; background: #FF385C; hoverBackground: #E11D48; foreground: #FFFFFF; borderWidth: 0; focusWidth: 0; font: bold"
            );
        }

        if (pnlBody != null && pnlLeft != null && pnlBookingCard != null) {
            pnlBody.setLayout(new java.awt.GridBagLayout());
            pnlBody.setOpaque(false);
            pnlBody.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 24, 20, 24));
            pnlBody.removeAll();

            java.awt.GridBagConstraints cLeft = new java.awt.GridBagConstraints();
            cLeft.gridx = 0;
            cLeft.gridy = 0;
            cLeft.weightx = 0.62;
            cLeft.weighty = 1.0;
            cLeft.fill = java.awt.GridBagConstraints.BOTH;
            cLeft.insets = new java.awt.Insets(0, 0, 0, 24);
            pnlBody.add(pnlLeft, cLeft);

            java.awt.Container cardParent = pnlBookingCard.getParent();
            if (cardParent != null) {
                cardParent.remove(pnlBookingCard);
            }
            javax.swing.JPanel bookingWrapper = new javax.swing.JPanel(new java.awt.BorderLayout());
            bookingWrapper.setOpaque(false);
            bookingWrapper.setMinimumSize(new java.awt.Dimension(370, 0));
            bookingWrapper.setPreferredSize(new java.awt.Dimension(390, 0));

            pnlBookingCard.setPreferredSize(null);
            pnlBookingCard.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

            javax.swing.JScrollPane cardScroll = new javax.swing.JScrollPane(pnlBookingCard);
            cardScroll.setBorder(javax.swing.BorderFactory.createEmptyBorder());
            cardScroll.setOpaque(false);
            cardScroll.getViewport().setOpaque(false);
            cardScroll.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            cardScroll.getVerticalScrollBar().setUnitIncrement(16);
            bookingWrapper.add(cardScroll, java.awt.BorderLayout.CENTER);

            java.awt.GridBagConstraints cRight = new java.awt.GridBagConstraints();
            cRight.gridx = 1;
            cRight.gridy = 0;
            cRight.weightx = 0.38;
            cRight.weighty = 1.0;
            cRight.fill = java.awt.GridBagConstraints.BOTH;
            pnlBody.add(bookingWrapper, cRight);
        }

        setMinimumSize(new java.awt.Dimension(1040, 720));
        setSize(1100, 780);

        if (pnlBody != null) {
            pnlBody.revalidate();
            pnlBody.repaint();
        }
    }

    private void styleAmenityChip(javax.swing.JLabel chip) {
        chip.setOpaque(true);
        chip.setBackground(java.awt.Color.WHITE);
        chip.setForeground(new java.awt.Color(55, 65, 81));
        chip.setFont(chip.getFont().deriveFont(java.awt.Font.PLAIN, 12f));
        chip.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(new java.awt.Color(209, 213, 219), 1, true),
            javax.swing.BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
    }

    public void setAmenities(java.util.List<String> names) {
        if (pnlAmenities == null) return;
        pnlAmenities.removeAll();
        if (names == null || names.isEmpty()) {
            javax.swing.JLabel empty = new javax.swing.JLabel("Đang cập nhật tiện ích");
            empty.setForeground(new java.awt.Color(107, 114, 128));
            pnlAmenities.add(empty);
        } else {
            for (String name : names) {
                javax.swing.JLabel chip = new javax.swing.JLabel(name);
                styleAmenityChip(chip);
                pnlAmenities.add(chip);
            }
        }
        pnlAmenities.revalidate();
        pnlAmenities.repaint();
    }

    private void lockCardField(javax.swing.JComponent comp, int height) {
        if (comp == null) return;
        comp.setMinimumSize(new java.awt.Dimension(0, height));
        comp.setPreferredSize(new java.awt.Dimension(300, height));
        comp.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, height));
    }

    private javax.swing.JLabel lblBookingSummary;
    private String maKhuyenMaiDaApDung = null;
    private java.math.BigDecimal tienGiamKhuyenMai = java.math.BigDecimal.ZERO;
    private java.math.BigDecimal tongTienHienTai = java.math.BigDecimal.ZERO;
    
    private int getMaxGuests() {
        if (phong == null) return 10;
        try {
            int max = phong.getSoKhachToiDa();
            return max > 0 ? max : 10;
        } catch (Exception ex) {
            return 10;
        }
    }

    private void initBookingControls() {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
        cal.set(java.util.Calendar.MINUTE, 0);
        cal.set(java.util.Calendar.SECOND, 0);
        cal.set(java.util.Calendar.MILLISECOND, 0);
        java.util.Date today = cal.getTime();

        cal.add(java.util.Calendar.DATE, 1);
        java.util.Date tomorrow = cal.getTime();

        if (spnCheckIn != null) {
            spnCheckIn.setModel(new javax.swing.SpinnerDateModel(today, today, null, java.util.Calendar.DAY_OF_MONTH));
            javax.swing.JSpinner.DateEditor edIn = new javax.swing.JSpinner.DateEditor(spnCheckIn, "dd/MM/yyyy");
            edIn.getTextField().setHorizontalAlignment(javax.swing.JTextField.LEFT);
            spnCheckIn.setEditor(edIn);
        }
        if (spnCheckOut != null) {
            spnCheckOut.setModel(new javax.swing.SpinnerDateModel(tomorrow, today, null, java.util.Calendar.DAY_OF_MONTH));
            javax.swing.JSpinner.DateEditor edOut = new javax.swing.JSpinner.DateEditor(spnCheckOut, "dd/MM/yyyy");
            edOut.getTextField().setHorizontalAlignment(javax.swing.JTextField.LEFT);
            spnCheckOut.setEditor(edOut);
        }
        if (spnGuests != null) {
            int maxGuests = getMaxGuests();
            spnGuests.setModel(new javax.swing.SpinnerNumberModel(1, 1, maxGuests, 1));
            if (jLabel3 != null) {
                jLabel3.setText("Số khách (tối đa " + maxGuests + ")");
            }
            if (jLabel6 != null) {
                jLabel6.setText("Tối đa " + maxGuests + " khách");
            }
        }

        if (lblBookingSummary == null && pnlBookingCard != null) {
            lblBookingSummary = new javax.swing.JLabel();
            lblBookingSummary.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
            lblBookingSummary.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
            lblBookingSummary.setForeground(new java.awt.Color(17, 24, 39));
            lblBookingSummary.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 0, 4, 0));
            lblBookingSummary.setMinimumSize(new java.awt.Dimension(0, 46));
            lblBookingSummary.setPreferredSize(new java.awt.Dimension(300, 50));
            lblBookingSummary.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 54));
            int bookIdx = java.util.Arrays.asList(pnlBookingCard.getComponents()).indexOf(pnlActions);
            if (bookIdx >= 0) {
                pnlBookingCard.add(lblBookingSummary, bookIdx);
            } else {
                pnlBookingCard.add(lblBookingSummary);
            }
        }

        javax.swing.event.ChangeListener recalc = e -> {
            if (maKhuyenMaiDaApDung != null) {
                apDungKhuyenMaiTuDb(maKhuyenMaiDaApDung, false);
            }
            updateBookingSummary();
        };

        if (spnCheckIn != null) spnCheckIn.addChangeListener(recalc);
        if (spnCheckOut != null) spnCheckOut.addChangeListener(recalc);
        if (spnGuests != null) spnGuests.addChangeListener(recalc);

        updateBookingSummary();
        if (pnlBookingCard != null) {
            pnlBookingCard.revalidate();
            pnlBookingCard.repaint();
        }
    }

    private void apDungKhuyenMaiTuDb(String code, boolean hienThongBao) {
        if (phong == null || phong.getGiaMoiDem() == null || spnCheckIn == null || spnCheckOut == null) {
            return;
        }
        long diffMillis = ((java.util.Date) spnCheckOut.getValue()).getTime()
                        - ((java.util.Date) spnCheckIn.getValue()).getTime();
        long nights = Math.max(1L, diffMillis / (1000L * 60 * 60 * 24));
        java.math.BigDecimal subtotal = phong.getGiaMoiDem().multiply(java.math.BigDecimal.valueOf(nights));

        DAO.KhuyenMaiDAO.KetQuaKhuyenMai kq = khuyenMaiDAO.kiemTraVaTinhGiam(code, subtotal);
        if (kq.hopLe) {
            maKhuyenMaiDaApDung = kq.maCode;
            idKhuyenMaiDaApDung = kq.maKhuyenMai;
            tienGiamKhuyenMai = kq.soTienGiam;
            if (hienThongBao) {
                setTrangThaiKM(kq.thongBao, new java.awt.Color(22, 163, 74));
            }
        } else {
            maKhuyenMaiDaApDung = null;
            idKhuyenMaiDaApDung = null;
            tienGiamKhuyenMai = java.math.BigDecimal.ZERO;
            if (hienThongBao) {
                setTrangThaiKM(kq.thongBao, new java.awt.Color(220, 38, 38));
            }
        }
        updateBookingSummary();
    }

    private void setTrangThaiKM(String text, java.awt.Color color) {
        if (lblTrangThaiKM == null) return;
        lblTrangThaiKM.setForeground(color);
        lblTrangThaiKM.setText(text);
    }

    private void updateBookingSummary() {
        if (lblBookingSummary == null || phong == null || phong.getGiaMoiDem() == null) return;
        if (spnCheckIn == null || spnCheckOut == null) return;

        long diffMillis = ((java.util.Date) spnCheckOut.getValue()).getTime()
                        - ((java.util.Date) spnCheckIn.getValue()).getTime();
        long nights = Math.max(1L, diffMillis / (1000L * 60 * 60 * 24));

        java.math.BigDecimal subtotal = phong.getGiaMoiDem().multiply(java.math.BigDecimal.valueOf(nights));
        java.math.BigDecimal discount = tienGiamKhuyenMai != null ? tienGiamKhuyenMai : java.math.BigDecimal.ZERO;
        if (discount.compareTo(subtotal) > 0) discount = subtotal;
        tongTienHienTai = subtotal.subtract(discount);

        java.text.NumberFormat vnd = java.text.NumberFormat.getInstance(new java.util.Locale("vi", "VN"));
        if (maKhuyenMaiDaApDung != null && discount.compareTo(java.math.BigDecimal.ZERO) > 0) {
            lblBookingSummary.setText(
                "<html>" + nights + " đêm × " + vnd.format(phong.getGiaMoiDem()) + " đ - "
                + "<span style='color:#16A34A;'>" + vnd.format(discount) + " đ</span><br>"
                + "<span style='font-size:15px; font-weight:bold; color:#111827;'>Tổng: "
                + vnd.format(tongTienHienTai) + " đ</span></html>"
            );
        } else {
            lblBookingSummary.setText(
                "<html>" + nights + " đêm × " + vnd.format(phong.getGiaMoiDem()) + " đ<br>"
                + "<span style='font-size:15px; font-weight:bold; color:#111827;'>Tổng: "
                + vnd.format(subtotal) + " đ</span></html>"
            );
        }

    }

    public String getAppliedPromoCode() {
        return maKhuyenMaiDaApDung;
    }

    public java.math.BigDecimal getFinalTotal() {
        return tongTienHienTai;
    }

    public java.util.Date getCheckInDate() {
        return spnCheckIn != null ? (java.util.Date) spnCheckIn.getValue() : null;
    }

    public java.util.Date getCheckOutDate() {
        return spnCheckOut != null ? (java.util.Date) spnCheckOut.getValue() : null;
    }

    public int getGuestCount() {
        return spnGuests != null ? ((Number) spnGuests.getValue()).intValue() : 1;
    }

    public String getNoteText() {
        return txtNote != null ? txtNote.getText().trim() : "";
    }
    
    public Integer getAppliedPromoId() {
    return idKhuyenMaiDaApDung;
}

    
        public void setViewOnly(boolean viewOnly) {
        boolean editable = !viewOnly;
        if (btnBook != null) btnBook.setVisible(editable);
        if (spnCheckIn != null) spnCheckIn.setEnabled(editable);
        if (spnCheckOut != null) spnCheckOut.setEnabled(editable);
        if (spnGuests != null) spnGuests.setEnabled(editable);
        if (txtNote != null) txtNote.setEditable(editable);
        if (txtMaKhuyenMai != null) txtMaKhuyenMai.setEditable(editable);
        if (btnApDungKM != null) btnApDungKM.setEnabled(editable);
        if (pnlActions != null) {
            pnlActions.revalidate();
            pnlActions.repaint();
        }
    }
        private void initReviewBindings() {
        if (phong == null) return;

        if (pnlReviews != null) {
            pnlReviews.setOpaque(false);
            pnlReviews.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
            pnlReviews.setLayout(new javax.swing.BoxLayout(pnlReviews, javax.swing.BoxLayout.Y_AXIS));
            pnlReviews.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, new java.awt.Color(229, 231, 235)),
                javax.swing.BorderFactory.createEmptyBorder(14, 0, 12, 0)
            ));
            pnlReviews.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        }

        if (lblReviewHeader != null) {
            lblReviewHeader.setText("Đánh giá");
            lblReviewHeader.setFont(lblReviewHeader.getFont().deriveFont(java.awt.Font.BOLD, 15f));
            lblReviewHeader.setForeground(new java.awt.Color(17, 24, 39));
            lblReviewHeader.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
            lblReviewHeader.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 28));
        }

        if (pnlStarRow != null) {
            pnlStarRow.setOpaque(false);
            pnlStarRow.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
            pnlStarRow.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 6, 0));
            pnlStarRow.setMinimumSize(new java.awt.Dimension(0, 34));
            pnlStarRow.setPreferredSize(new java.awt.Dimension(320, 36));
            pnlStarRow.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 40));

            java.util.List<javax.swing.JButton> btns = new java.util.ArrayList<>();
            for (java.awt.Component c : pnlStarRow.getComponents()) {
                if (c instanceof javax.swing.JButton b) btns.add(b);
            }
            starButtons = btns.toArray(new javax.swing.JButton[0]);
            for (int i = 0; i < starButtons.length; i++) {
                final int starVal = i + 1;
                javax.swing.JButton b = starButtons[i];
                b.setText(starVal + " sao");
                b.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
                b.setMargin(new java.awt.Insets(3, 8, 3, 8));
                b.setFocusPainted(false);
                b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
                for (java.awt.event.ActionListener al : b.getActionListeners()) {
                    b.removeActionListener(al);
                }
                b.addActionListener(e -> {
                    selectedRating = starVal;
                    refreshStarButtons();
                });
            }
            refreshStarButtons();
        }
        if (txtReviewComment != null) {
            txtReviewComment.setLineWrap(true);
            txtReviewComment.setWrapStyleWord(true);
            txtReviewComment.setColumns(1);
            txtReviewComment.putClientProperty("JTextField.placeholderText", "Chia sẻ trải nghiệm của ngài về chỗ ở...");
        }
        if (scpReviewComment != null) {
            scpReviewComment.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
            scpReviewComment.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            scpReviewComment.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
            scpReviewComment.setMinimumSize(new java.awt.Dimension(0, 76));
            scpReviewComment.setPreferredSize(new java.awt.Dimension(10, 86));
            scpReviewComment.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 108));
        }


        if (pnlReviewFooter != null) {
            pnlReviewFooter.setOpaque(false);
            pnlReviewFooter.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
            pnlReviewFooter.removeAll();
            pnlReviewFooter.setLayout(new javax.swing.BoxLayout(pnlReviewFooter, javax.swing.BoxLayout.Y_AXIS));
            pnlReviewFooter.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 0, 4, 0));
            pnlReviewFooter.setMinimumSize(new java.awt.Dimension(0, 68));
            pnlReviewFooter.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 84));

            if (lblReviewHint != null) {
                lblReviewHint.setText("Chỉ khách đã có đơn xác nhận/hoàn thành mới gửi được.");
                lblReviewHint.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 12));
                lblReviewHint.setForeground(new java.awt.Color(107, 114, 128));
                lblReviewHint.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
                pnlReviewFooter.add(lblReviewHint);
            }

            pnlReviewFooter.add(javax.swing.Box.createVerticalStrut(6));

            if (btnSubmitReview != null) {
                javax.swing.JPanel btnRow = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
                btnRow.setOpaque(false);
                btnRow.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
                btnRow.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 42));

                btnSubmitReview.setText("Gửi đánh giá");
                btnSubmitReview.setPreferredSize(new java.awt.Dimension(124, 36));
                btnSubmitReview.setMinimumSize(new java.awt.Dimension(116, 36));
                btnSubmitReview.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
                btnSubmitReview.putClientProperty(
                    com.formdev.flatlaf.FlatClientProperties.STYLE,
                    "arc: 10; background: #FF385C; hoverBackground: #E11D48; foreground: #FFFFFF; borderWidth: 0; focusWidth: 0; font: bold"
                );
                for (java.awt.event.ActionListener al : btnSubmitReview.getActionListeners()) {
                    btnSubmitReview.removeActionListener(al);
                    
                }
                for (java.awt.event.ActionListener al : btnSubmitReview.getActionListeners()) {
                    btnSubmitReview.removeActionListener(al);
                }
                btnSubmitReview.addActionListener(this::btnSubmitReviewActionPerformed);

                btnRow.add(btnSubmitReview);
                pnlReviewFooter.add(btnRow);

            }
        }

        if (pnlReviewList != null) {
            pnlReviewList.setOpaque(false);
            pnlReviewList.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
            pnlReviewList.setLayout(new javax.swing.BoxLayout(pnlReviewList, javax.swing.BoxLayout.Y_AXIS));
            pnlReviewList.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        }

        reloadReviews();

        if (pnlLeftMeta != null) {
            pnlLeftMeta.revalidate();
            pnlLeftMeta.repaint();
        }
    }

    private void refreshStarButtons() {
        if (starButtons == null) return;
        for (int i = 0; i < starButtons.length; i++) {
            javax.swing.JButton b = starButtons[i];
            if (b == null) continue;
            b.setForeground((i + 1) <= selectedRating
                ? new java.awt.Color(245, 158, 11)
                : new java.awt.Color(156, 163, 175));
        }
    }

    private void reloadReviews() {
        if (pnlReviewList == null || phong == null) return;
        java.util.List<DAO.DanhGiaDAO.ReviewItem> items = danhGiaDAO.findByPhong(phong.getMaPhong());
        pnlReviewList.removeAll();

        if (items.isEmpty()) {
            if (lblReviewHeader != null) lblReviewHeader.setText("Đánh giá · Chưa có bài review");
            javax.swing.JLabel empty = new javax.swing.JLabel("Chưa có đánh giá nào cho chỗ ở này.");
            empty.setForeground(new java.awt.Color(107, 114, 128));
            empty.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
            pnlReviewList.add(empty);
        } else {
            double avg = items.stream().mapToInt(r -> r.soSao).average().orElse(0.0);
            if (lblReviewHeader != null) {
                lblReviewHeader.setText(String.format(java.util.Locale.US, "Đánh giá · %.1f/5 (%d bài review)", avg, items.size()));
            }
            for (DAO.DanhGiaDAO.ReviewItem r : items) {
                javax.swing.JPanel card = new javax.swing.JPanel();
                card.setLayout(new javax.swing.BoxLayout(card, javax.swing.BoxLayout.Y_AXIS));
                card.setOpaque(true);
                card.setBackground(java.awt.Color.WHITE);
                card.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
                card.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
                card.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                    javax.swing.BorderFactory.createLineBorder(new java.awt.Color(229, 231, 235), 1, true),
                    javax.swing.BorderFactory.createEmptyBorder(10, 12, 10, 12)
                ));
                javax.swing.JLabel meta = new javax.swing.JLabel(
                    r.tenNguoiDung + " · " + r.soSao + "/5 sao · " + r.ngayTao
                );
                meta.setFont(meta.getFont().deriveFont(java.awt.Font.BOLD, 12f));
                javax.swing.JLabel body = new javax.swing.JLabel("<html>" + r.binhLuan + "</html>");
                body.setForeground(new java.awt.Color(55, 65, 81));
                card.add(meta);
                card.add(javax.swing.Box.createVerticalStrut(4));
                card.add(body);
                pnlReviewList.add(card);
                pnlReviewList.add(javax.swing.Box.createVerticalStrut(8));
            }
        }
        pnlReviewList.revalidate();
        pnlReviewList.repaint();
    }
    
    private void handlePromoAction() {
    String code = txtMaKhuyenMai != null ? txtMaKhuyenMai.getText().trim() : "";
    if (code.isEmpty()) {
        maKhuyenMaiDaApDung = null;
        idKhuyenMaiDaApDung = null;
        tienGiamKhuyenMai = java.math.BigDecimal.ZERO;
        setTrangThaiKM("Đã bỏ mã khuyến mãi.", new java.awt.Color(107, 114, 128));
        updateBookingSummary();
        return;
    }
    apDungKhuyenMaiTuDb(code, true);
}

    
    private void submitBooking() {
    java.util.Date in = getCheckInDate();
    java.util.Date out = getCheckOutDate();
    if (in != null && out != null && !out.after(in)) {
        javax.swing.JOptionPane.showMessageDialog(
            this,
            "Ngày trả phòng phải sau ngày nhận phòng.",
            "Thông báo",
            javax.swing.JOptionPane.WARNING_MESSAGE
        );
        return;
    }

    int maxGuests = getMaxGuests();
    if (getGuestCount() > maxGuests) {
        javax.swing.JOptionPane.showMessageDialog(
            this,
            "Chỗ ở này chỉ nhận tối đa " + maxGuests + " khách.",
            "Thông báo",
            javax.swing.JOptionPane.WARNING_MESSAGE
        );
        return;
    }

    if (onBookClick != null) {
        onBookClick.accept(phong);
    }
    dispose();
}

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblCity = new javax.swing.JLabel();
        pnlBody = new javax.swing.JPanel();
        pnlLeft = new javax.swing.JPanel();
        lblImage = new javax.swing.JLabel();
        pnlLeftMeta = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtDesc = new javax.swing.JTextArea();
        jLabel8 = new javax.swing.JLabel();
        pnlAmenities = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        pnlReviews = new javax.swing.JPanel();
        lblReviewHeader = new javax.swing.JLabel();
        pnlStarRow = new javax.swing.JPanel();
        btnStar1 = new javax.swing.JButton();
        btnStar2 = new javax.swing.JButton();
        btnStar3 = new javax.swing.JButton();
        btnStar4 = new javax.swing.JButton();
        btnStar5 = new javax.swing.JButton();
        scpReviewComment = new javax.swing.JScrollPane();
        txtReviewComment = new javax.swing.JTextArea();
        pnlReviewFooter = new javax.swing.JPanel();
        lblReviewHint = new javax.swing.JLabel();
        btnSubmitReview = new javax.swing.JButton();
        pnlReviewList = new javax.swing.JPanel();
        pnlBookingCard = new javax.swing.JPanel();
        lblPrice = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        spnCheckIn = new javax.swing.JSpinner();
        jLabel2 = new javax.swing.JLabel();
        spnCheckOut = new javax.swing.JSpinner();
        jLabel3 = new javax.swing.JLabel();
        spnGuests = new javax.swing.JSpinner();
        jLabel4 = new javax.swing.JLabel();
        txtNote = new javax.swing.JTextField();
        jLabel13 = new javax.swing.JLabel();
        pnlPromo = new javax.swing.JPanel();
        txtMaKhuyenMai = new javax.swing.JTextField();
        btnApDungKM = new javax.swing.JButton();
        lblTrangThaiKM = new javax.swing.JLabel();
        pnlActions = new javax.swing.JPanel();
        btnBook = new javax.swing.JButton();
        btnClose = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Chi tiết chỗ ở");
        setModal(true);
        setPreferredSize(new java.awt.Dimension(1080, 780));
        getContentPane().setLayout(new java.awt.BorderLayout());

        pnlHeader.setLayout(new java.awt.GridLayout(2, 1, 0, 4));

        lblTitle.setText("lblTitle");
        pnlHeader.add(lblTitle);

        lblCity.setText("lblCity");
        pnlHeader.add(lblCity);

        getContentPane().add(pnlHeader, java.awt.BorderLayout.PAGE_START);

        pnlBody.setLayout(new java.awt.BorderLayout());

        pnlLeft.setLayout(new java.awt.BorderLayout(0, 12));

        lblImage.setText("Đang tải ảnh...");
        pnlLeft.add(lblImage, java.awt.BorderLayout.NORTH);

        pnlLeftMeta.setBackground(new java.awt.Color(247, 248, 250));
        pnlLeftMeta.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 4, 10, 0));
        pnlLeftMeta.setLayout(new javax.swing.BoxLayout(pnlLeftMeta, javax.swing.BoxLayout.Y_AXIS));

        jLabel5.setText("Thông tin chủ nhà/SĐT:");
        pnlLeftMeta.add(jLabel5);

        jLabel6.setText("Tối đa/Phòng ngủ/Phòng tắm:");
        pnlLeftMeta.add(jLabel6);

        jLabel7.setText("Giới thiệu về chỗ ở:");
        pnlLeftMeta.add(jLabel7);

        jScrollPane1.setBorder(null);
        jScrollPane1.setMaximumSize(new java.awt.Dimension(32767, 72));
        jScrollPane1.setPreferredSize(new java.awt.Dimension(540, 56));

        txtDesc.setEditable(false);
        txtDesc.setColumns(20);
        txtDesc.setLineWrap(true);
        txtDesc.setRows(5);
        txtDesc.setWrapStyleWord(true);
        jScrollPane1.setViewportView(txtDesc);

        pnlLeftMeta.add(jScrollPane1);

        jLabel8.setText("Tiện ích nổi bật:");
        pnlLeftMeta.add(jLabel8);

        pnlAmenities.setBackground(new java.awt.Color(247, 248, 250));
        pnlAmenities.setAlignmentX(0.0F);
        pnlAmenities.setMaximumSize(new java.awt.Dimension(32767, 140));
        pnlAmenities.setMinimumSize(new java.awt.Dimension(0, 48));

        jLabel9.setText("Wifi");
        pnlAmenities.add(jLabel9);

        jLabel10.setText("Điều hòa");
        pnlAmenities.add(jLabel10);

        jLabel11.setText("Bếp nhỏ");
        pnlAmenities.add(jLabel11);

        jLabel12.setText("Ban công");
        pnlAmenities.add(jLabel12);

        pnlLeftMeta.add(pnlAmenities);

        pnlReviews.setAlignmentX(0.0F);
        pnlReviews.setLayout(new javax.swing.BoxLayout(pnlReviews, javax.swing.BoxLayout.Y_AXIS));

        lblReviewHeader.setText("jLabel14");
        pnlReviews.add(lblReviewHeader);

        btnStar1.setText("★");

        btnStar2.setText("★");

        btnStar3.setText("★");

        btnStar4.setText("★");

        btnStar5.setText("★");

        javax.swing.GroupLayout pnlStarRowLayout = new javax.swing.GroupLayout(pnlStarRow);
        pnlStarRow.setLayout(pnlStarRowLayout);
        pnlStarRowLayout.setHorizontalGroup(
            pnlStarRowLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlStarRowLayout.createSequentialGroup()
                .addGap(138, 138, 138)
                .addComponent(btnStar1)
                .addGap(18, 18, 18)
                .addComponent(btnStar2)
                .addGap(18, 18, 18)
                .addComponent(btnStar3)
                .addGap(18, 18, 18)
                .addComponent(btnStar4)
                .addGap(18, 18, 18)
                .addComponent(btnStar5)
                .addContainerGap(379, Short.MAX_VALUE))
        );
        pnlStarRowLayout.setVerticalGroup(
            pnlStarRowLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlStarRowLayout.createSequentialGroup()
                .addGap(38, 38, 38)
                .addGroup(pnlStarRowLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnStar1)
                    .addComponent(btnStar2)
                    .addComponent(btnStar3)
                    .addComponent(btnStar4)
                    .addComponent(btnStar5))
                .addContainerGap(39, Short.MAX_VALUE))
        );

        pnlReviews.add(pnlStarRow);

        txtReviewComment.setColumns(20);
        txtReviewComment.setLineWrap(true);
        txtReviewComment.setRows(3);
        txtReviewComment.setWrapStyleWord(true);
        scpReviewComment.setViewportView(txtReviewComment);

        pnlReviews.add(scpReviewComment);

        pnlReviewFooter.setLayout(new java.awt.FlowLayout(2));

        lblReviewHint.setText("<html><div style='width:220px;'>Chỉ khách đã có đơn xác nhận/hoàn thành mới gửi được.</div></html>");
        pnlReviewFooter.add(lblReviewHint);

        btnSubmitReview.setText("Gửi đánh giá");
        btnSubmitReview.addActionListener(this::btnSubmitReviewActionPerformed);
        pnlReviewFooter.add(btnSubmitReview);

        pnlReviews.add(pnlReviewFooter);

        javax.swing.GroupLayout pnlReviewListLayout = new javax.swing.GroupLayout(pnlReviewList);
        pnlReviewList.setLayout(pnlReviewListLayout);
        pnlReviewListLayout.setHorizontalGroup(
            pnlReviewListLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 704, Short.MAX_VALUE)
        );
        pnlReviewListLayout.setVerticalGroup(
            pnlReviewListLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );

        pnlReviews.add(pnlReviewList);

        pnlLeftMeta.add(pnlReviews);

        pnlLeft.add(pnlLeftMeta, java.awt.BorderLayout.PAGE_END);

        pnlBody.add(pnlLeft, java.awt.BorderLayout.CENTER);

        pnlBookingCard.setMaximumSize(new java.awt.Dimension(380, 650));
        pnlBookingCard.setMinimumSize(new java.awt.Dimension(340, 360));
        pnlBookingCard.setPreferredSize(new java.awt.Dimension(360, 440));
        pnlBookingCard.setLayout(new javax.swing.BoxLayout(pnlBookingCard, javax.swing.BoxLayout.Y_AXIS));

        lblPrice.setText("lblPrice");
        pnlBookingCard.add(lblPrice);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel1.setText("Ngày nhận phòng");
        pnlBookingCard.add(jLabel1);

        spnCheckIn.setName(""); // NOI18N
        pnlBookingCard.add(spnCheckIn);

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setText("Ngày trả phòng");
        pnlBookingCard.add(jLabel2);
        pnlBookingCard.add(spnCheckOut);

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel3.setText("Số khách");
        pnlBookingCard.add(jLabel3);
        pnlBookingCard.add(spnGuests);

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel4.setText("Ghi chú cho chủ nhà:");
        pnlBookingCard.add(jLabel4);

        txtNote.setMaximumSize(new java.awt.Dimension(32767, 36));
        txtNote.setPreferredSize(new java.awt.Dimension(280, 36));
        txtNote.addActionListener(this::txtNoteActionPerformed);
        pnlBookingCard.add(txtNote);

        jLabel13.setText("Mã khuyến mãi:");
        pnlBookingCard.add(jLabel13);

        pnlPromo.setLayout(new java.awt.BorderLayout());

        txtMaKhuyenMai.addActionListener(this::txtMaKhuyenMaiActionPerformed);
        pnlPromo.add(txtMaKhuyenMai, java.awt.BorderLayout.CENTER);

        btnApDungKM.setText("Áp dụng");
        btnApDungKM.setPreferredSize(new java.awt.Dimension(92, 36));
        btnApDungKM.addActionListener(this::btnApDungKMActionPerformed);
        pnlPromo.add(btnApDungKM, java.awt.BorderLayout.EAST);

        pnlBookingCard.add(pnlPromo);
        pnlBookingCard.add(lblTrangThaiKM);

        pnlActions.setLayout(new java.awt.FlowLayout(1, 10, 6));

        btnBook.setText("Đặt phòng");
        btnBook.addActionListener(this::btnBookActionPerformed);
        pnlActions.add(btnBook);

        btnClose.setText("Đóng");
        btnClose.addActionListener(this::btnCloseActionPerformed);
        pnlActions.add(btnClose);

        pnlBookingCard.add(pnlActions);

        pnlBody.add(pnlBookingCard, java.awt.BorderLayout.EAST);

        getContentPane().add(pnlBody, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnBookActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBookActionPerformed
        submitBooking();
    }

    public javax.swing.JLabel getImageLabel() {
        return lblImage;
    }//GEN-LAST:event_btnBookActionPerformed

    private void btnCloseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCloseActionPerformed
        dispose();
    }//GEN-LAST:event_btnCloseActionPerformed

    private void btnApDungKMActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnApDungKMActionPerformed
        handlePromoAction();
    }//GEN-LAST:event_btnApDungKMActionPerformed

    private void btnSubmitReviewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSubmitReviewActionPerformed
        if (currentUser == null) {
        javax.swing.JOptionPane.showMessageDialog(this, "Vui lòng đăng nhập để gửi đánh giá.");
        return;
    }
    if (phong == null) {
        return;
    }
    if (selectedRating < 1 || selectedRating > 5) {
        javax.swing.JOptionPane.showMessageDialog(this, "Vui lòng chọn số sao từ 1 đến 5.");
        return;
    }
    String comment = txtReviewComment != null ? txtReviewComment.getText().trim() : "";
    if (comment.isEmpty()) {
        javax.swing.JOptionPane.showMessageDialog(this, "Vui lòng nhập nội dung đánh giá.");
        return;
    }
    Integer maDatPhong = danhGiaDAO.timMaDatPhongCoTheDanhGia(currentUser.getMaNguoiDung(), phong.getMaPhong());
    if (maDatPhong == null) {
        javax.swing.JOptionPane.showMessageDialog(this, "Chỉ khách đã có đơn xác nhận/hoàn thành mới gửi được.");
        return;
    }
    if (danhGiaDAO.insert(maDatPhong, phong.getMaPhong(), currentUser.getMaNguoiDung(), selectedRating, comment)) {
        if (txtReviewComment != null) {
            txtReviewComment.setText("");
        }
        selectedRating = 0;
        refreshStarButtons();
        reloadReviews();
        javax.swing.JOptionPane.showMessageDialog(this, "Đã gửi đánh giá.");
    } else {
        javax.swing.JOptionPane.showMessageDialog(this, "Không thể lưu đánh giá lúc này.");
    }
    }//GEN-LAST:event_btnSubmitReviewActionPerformed

    private void txtNoteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNoteActionPerformed
        if (btnBook == null || !btnBook.isVisible() || !btnBook.isEnabled()) {
        return;
    }
    submitBooking();
    }//GEN-LAST:event_txtNoteActionPerformed

    private void txtMaKhuyenMaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMaKhuyenMaiActionPerformed
        handlePromoAction();
    }//GEN-LAST:event_txtMaKhuyenMaiActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                RoomDetailDialog dialog = new RoomDetailDialog(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnApDungKM;
    private javax.swing.JButton btnBook;
    private javax.swing.JButton btnClose;
    private javax.swing.JButton btnStar1;
    private javax.swing.JButton btnStar2;
    private javax.swing.JButton btnStar3;
    private javax.swing.JButton btnStar4;
    private javax.swing.JButton btnStar5;
    private javax.swing.JButton btnSubmitReview;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblCity;
    private javax.swing.JLabel lblImage;
    private javax.swing.JLabel lblPrice;
    private javax.swing.JLabel lblReviewHeader;
    private javax.swing.JLabel lblReviewHint;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblTrangThaiKM;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JPanel pnlAmenities;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlBookingCard;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlLeft;
    private javax.swing.JPanel pnlLeftMeta;
    private javax.swing.JPanel pnlPromo;
    private javax.swing.JPanel pnlReviewFooter;
    private javax.swing.JPanel pnlReviewList;
    private javax.swing.JPanel pnlReviews;
    private javax.swing.JPanel pnlStarRow;
    private javax.swing.JScrollPane scpReviewComment;
    private javax.swing.JSpinner spnCheckIn;
    private javax.swing.JSpinner spnCheckOut;
    private javax.swing.JSpinner spnGuests;
    private javax.swing.JTextArea txtDesc;
    private javax.swing.JTextField txtMaKhuyenMai;
    private javax.swing.JTextField txtNote;
    private javax.swing.JTextArea txtReviewComment;
    // End of variables declaration//GEN-END:variables
}
