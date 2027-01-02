/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views.UI;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Frame;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import model.NguoiDung;
import model.Phong;
import service.HostRoomService;

/**
 *
 * @author Arisu
 */
public class HostRoomPanel extends javax.swing.JPanel {

    private final HostRoomService roomService = new HostRoomService();
    private final NumberFormat moneyFmt = NumberFormat.getNumberInstance(Locale.of("vi", "VN"));
    private NguoiDung currentUser;
    private List<Phong> currentRooms = new ArrayList<>();

    private JLabel lblTotal;
    private JLabel lblApproved;
    private JLabel lblPending;
    private JLabel lblHidden;

    /**
     * Creates new form HostRoomPanel
     */
    public HostRoomPanel() {
        this(null);
    }

    /**
     * Constructor chính khi gắn vào MainDashboard (truyền user đang đăng nhập)
     */
    public HostRoomPanel(NguoiDung currentUser) {
        this.currentUser = currentUser;
        initComponents();
        initCustom();
        if (currentUser != null) {
            loadData();
        }
    }

    public void setCurrentUser(NguoiDung user) {
        this.currentUser = user;
        loadData();
    }

    private void initCustom() {
        setBackground(new Color(247, 247, 247));
        pnlKpi.setOpaque(false);
        jPanel1.setVisible(false);
        jPanel2.setVisible(false);

        // Sửa lỗi chính tả & xóa dòng trắng dư trong comboBox (không làm hỏng tab Design)
        jLabel2.setText("Thêm, sửa, ẩn/xóa phòng và quản lý ảnh & tiện nghi");
        jButton2.setText("Ảnh & tiện nghi");
        cboStatus.setModel(new DefaultComboBoxModel<>(new String[]{
            "Tất cả", "Chờ duyệt", "Đã duyệt", "Đã ẩn", "Từ chối"
        }));

        // Gắn 4 nhãn số KPI vào bên trong các card
        lblTotal = attachKpiNumber(cardTotal, jLabel3, new Color(17, 24, 39));
        lblApproved = attachKpiNumber(cardApproved, jLabel4, new Color(5, 150, 105));
        lblPending = attachKpiNumber(cardPending, jLabel5, new Color(180, 83, 9));
        lblHidden = attachKpiNumber(cardHidden, jLabel6, new Color(75, 85, 99));

        // Style FlatLaf
        String flat = FlatClientProperties.STYLE;
        cardTotal.putClientProperty(flat, "arc: 12; background: #FFFFFF; border: 1,1,1,1,#E5E7EB,1,12");
        cardApproved.putClientProperty(flat, "arc: 12; background: #ECFDF5; border: 1,1,1,1,#A7F3D0,1,12");
        cardPending.putClientProperty(flat, "arc: 12; background: #FFFBEB; border: 1,1,1,1,#FDE68A,1,12");
        cardHidden.putClientProperty(flat, "arc: 12; background: #F3F4F6; border: 1,1,1,1,#D1D5DB,1,12");
        cardMain.putClientProperty(flat, "arc: 14; background: #FFFFFF; border: 1,1,1,1,#E5E7EB,1,14");

        txtSearch.putClientProperty("JTextField.placeholderText", "Tìm tiêu đề, địa chỉ, thành phố...");
        txtSearch.putClientProperty(flat, "arc: 8");
        btnAdd.putClientProperty(flat, "arc: 8; background: #E11D48; hoverBackground: #BE123C; foreground: #FFFFFF; borderWidth: 0; focusWidth: 0; font: bold");
        jButton4.putClientProperty(flat, "arc: 8; background: #FFF1F2; foreground: #E11D48; borderColor: #FECDD3; focusWidth: 0; font: bold");

        tblRooms.setRowHeight(34);
        tblRooms.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblRooms.getTableHeader().setReorderingAllowed(false);

        // Xóa các dòng null mặc định
        ((DefaultTableModel) tblRooms.getModel()).setRowCount(0);

        // Gắn sự kiện cho các nút & bộ lọc
        btnAdd.addActionListener(e -> openRoomDialog(null));
        jButton1.addActionListener(e -> editSelectedRoom());
        jButton2.addActionListener(e -> editSelectedRoom());
        jButton3.addActionListener(e -> toggleHideSelectedRoom());
        jButton4.addActionListener(e -> deleteSelectedRoom());
        btnReFresh.addActionListener(e -> {
            txtSearch.setText("");
            cboStatus.setSelectedIndex(0);
            loadData();
        });
        txtSearch.addActionListener(e -> loadData());
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { loadData(); }
            @Override
            public void removeUpdate(DocumentEvent e) { loadData(); }
            @Override
            public void changedUpdate(DocumentEvent e) { loadData(); }
        });
    }

    private JLabel attachKpiNumber(JPanel card, JLabel titleLabel, Color numberColor) {
        card.removeAll();
        card.setLayout(new BorderLayout(0, 6));
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        titleLabel.setForeground(new Color(107, 114, 128));
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JLabel lblNum = new JLabel("0");
        lblNum.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblNum.setForeground(numberColor);
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(lblNum, BorderLayout.CENTER);
        return lblNum;
    }

    public void loadData() {
        if (currentUser == null) {
            return;
        }
        String keyword = txtSearch.getText().trim();
        String status = cboStatus.getSelectedItem() == null ? "Tất cả" : cboStatus.getSelectedItem().toString().trim();

        try {
            currentRooms = roomService.getRoomsByHost(currentUser.getMaNguoiDung(), keyword, status);
            DefaultTableModel model = (DefaultTableModel) tblRooms.getModel();
            model.setRowCount(0);
            for (Phong p : currentRooms) {
                String gia = p.getGiaMoiDem() == null ? "0 đ" : moneyFmt.format(p.getGiaMoiDem()) + " đ";
                String anh = (p.getDuongDanAnh() != null && !p.getDuongDanAnh().isBlank()) ? "Có ảnh" : "Chưa có";
                model.addRow(new Object[]{
                    p.getMaPhong(),
                    p.getTieuDe(),
                    p.getThanhPho(),
                    gia,
                    p.getSoKhachToiDa(),
                    anh,
                    HostRoomService.formatTrangThai(p.getTrangThai())
                });
            }
            updateKpi();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi tải danh sách phòng: " + ex.getMessage());
        }
    }

    private void updateKpi() {
        try {
            List<Phong> all = roomService.getRoomsByHost(currentUser.getMaNguoiDung(), "", "Tất cả");
            int total = all.size();
            int approved = 0, pending = 0, hidden = 0;
            for (Phong p : all) {
                switch (p.getTrangThai() == null ? "" : p.getTrangThai()) {
                    case "DA_DUYET" -> approved++;
                    case "CHO_DUYET" -> pending++;
                    case "DA_AN" -> hidden++;
                }
            }
            lblTotal.setText(String.valueOf(total));
            lblApproved.setText(String.valueOf(approved));
            lblPending.setText(String.valueOf(pending));
            lblHidden.setText(String.valueOf(hidden));
        } catch (SQLException ex) {
            // Bỏ qua lỗi KPI phụ nếu danh sách chính đã báo lỗi
        }
    }

    private Phong getSelectedRoom() {
        int row = tblRooms.getSelectedRow();
        if (row < 0 || row >= currentRooms.size()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một phòng trong bảng.");
            return null;
        }
        return currentRooms.get(row);
    }

    private void openRoomDialog(Phong editing) {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this, "Chưa có thông tin chủ nhà.");
            return;
        }
        java.awt.Window win = SwingUtilities.getWindowAncestor(this);
        Frame parent = (win instanceof Frame f) ? f : null;
        RoomFormDialog dlg = new RoomFormDialog(parent, true, currentUser, editing);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            loadData();
        }
    }

    private void editSelectedRoom() {
        Phong p = getSelectedRoom();
        if (p != null) {
            openRoomDialog(p);
        }
    }

    private void toggleHideSelectedRoom() {
        Phong p = getSelectedRoom();
        if (p == null) {
            return;
        }
        String action = "DA_AN".equals(p.getTrangThai()) ? "HIỆN (gửi chờ duyệt lại)" : "ẨN";
        int cf = JOptionPane.showConfirmDialog(
                this,
                "Bạn muốn " + action + " phòng \"" + p.getTieuDe() + "\" (#" + p.getMaPhong() + ")?",
                "Xác nhận",
                JOptionPane.YES_NO_OPTION
        );
        if (cf != JOptionPane.YES_OPTION) {
            return;
        }
        String res = roomService.toggleHideRoom(p);
        if ("OK".equals(res)) {
            JOptionPane.showMessageDialog(this, "Đã cập nhật trạng thái phòng!");
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, res, "Lỗi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void deleteSelectedRoom() {
        Phong p = getSelectedRoom();
        if (p == null) {
            return;
        }
        int cf = JOptionPane.showConfirmDialog(
                this,
                "Xóa phòng \"" + p.getTieuDe() + "\" (#" + p.getMaPhong() + ")?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (cf != JOptionPane.YES_OPTION) {
            return;
        }
        String res = roomService.deleteRoom(p.getMaPhong(), currentUser.getMaNguoiDung());
        if ("OK".equals(res)) {
            JOptionPane.showMessageDialog(this, "Đã xóa phòng!");
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, res, "Không xóa được", JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        btnAdd = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        pnlKpi = new javax.swing.JPanel();
        cardTotal = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        cardApproved = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        cardPending = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        cardHidden = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        cardMain = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblRooms = new javax.swing.JTable();
        txtSearch = new javax.swing.JTextField();
        cboStatus = new javax.swing.JComboBox<>();
        btnReFresh = new javax.swing.JButton();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel1.setText("Quản lý phòng của tôi");

        jLabel2.setText("Thêm, sửa, ấn/xóa phòng và quản lý ảnh & tiện nghi");

        btnAdd.setBackground(new java.awt.Color(255, 51, 51));
        btnAdd.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnAdd.setForeground(new java.awt.Color(255, 255, 255));
        btnAdd.setText("Thêm phòng mới");

        jPanel1.setBackground(new java.awt.Color(204, 204, 255));
        jPanel1.setLayout(new java.awt.GridLayout(1, 4, 12, 0));

        jPanel2.setLayout(new java.awt.GridLayout(1, 4, 12, 0));

        pnlKpi.setLayout(new java.awt.GridLayout(1, 4, 12, 0));

        jLabel3.setText("Tổng số phòng");

        javax.swing.GroupLayout cardTotalLayout = new javax.swing.GroupLayout(cardTotal);
        cardTotal.setLayout(cardTotalLayout);
        cardTotalLayout.setHorizontalGroup(
            cardTotalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardTotalLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3)
                .addContainerGap(160, Short.MAX_VALUE))
        );
        cardTotalLayout.setVerticalGroup(
            cardTotalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardTotalLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3)
                .addContainerGap(78, Short.MAX_VALUE))
        );

        pnlKpi.add(cardTotal);
        cardTotal.getAccessibleContext().setAccessibleName("cardTotal");

        cardApproved.setBackground(new java.awt.Color(204, 255, 204));

        jLabel4.setText("Đã duyệt");

        javax.swing.GroupLayout cardApprovedLayout = new javax.swing.GroupLayout(cardApproved);
        cardApproved.setLayout(cardApprovedLayout);
        cardApprovedLayout.setHorizontalGroup(
            cardApprovedLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardApprovedLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4)
                .addContainerGap(194, Short.MAX_VALUE))
        );
        cardApprovedLayout.setVerticalGroup(
            cardApprovedLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardApprovedLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4)
                .addContainerGap(78, Short.MAX_VALUE))
        );

        pnlKpi.add(cardApproved);
        cardApproved.getAccessibleContext().setAccessibleName("cardApproved");

        cardPending.setBackground(new java.awt.Color(255, 255, 153));

        jLabel5.setText("Chờ duyệt");

        javax.swing.GroupLayout cardPendingLayout = new javax.swing.GroupLayout(cardPending);
        cardPending.setLayout(cardPendingLayout);
        cardPendingLayout.setHorizontalGroup(
            cardPendingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardPendingLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5)
                .addContainerGap(186, Short.MAX_VALUE))
        );
        cardPendingLayout.setVerticalGroup(
            cardPendingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardPendingLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5)
                .addContainerGap(78, Short.MAX_VALUE))
        );

        pnlKpi.add(cardPending);
        cardPending.getAccessibleContext().setAccessibleName("cardPending");

        cardHidden.setBackground(new java.awt.Color(204, 204, 204));

        jLabel6.setText("Đã ẩn");

        javax.swing.GroupLayout cardHiddenLayout = new javax.swing.GroupLayout(cardHidden);
        cardHidden.setLayout(cardHiddenLayout);
        cardHiddenLayout.setHorizontalGroup(
            cardHiddenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardHiddenLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6)
                .addContainerGap(211, Short.MAX_VALUE))
        );
        cardHiddenLayout.setVerticalGroup(
            cardHiddenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardHiddenLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6)
                .addContainerGap(78, Short.MAX_VALUE))
        );

        pnlKpi.add(cardHidden);
        cardHidden.getAccessibleContext().setAccessibleName("cardHidden");

        cardMain.setBackground(new java.awt.Color(255, 255, 255));

        tblRooms.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Mã phòng ", "Tiêu đề", "Thành phố", "Giá / đêm", "Khách", "Ảnh", "Trạng thái"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblRooms);
        tblRooms.getAccessibleContext().setAccessibleName("tblRooms");

        cboStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Chờ duyệt", "Đã duyệt", "Đã ẩn", "Từ chối", " " }));
        cboStatus.addActionListener(this::cboStatusActionPerformed);

        btnReFresh.setText("Làm mới");

        jButton1.setText("Sửa phòng");

        jButton2.setText("Ảng & tiện nghi");

        jButton3.setText("Ẩn/Hiện");

        jButton4.setForeground(new java.awt.Color(255, 0, 0));
        jButton4.setText("Xóa phòng");

        javax.swing.GroupLayout cardMainLayout = new javax.swing.GroupLayout(cardMain);
        cardMain.setLayout(cardMainLayout);
        cardMainLayout.setHorizontalGroup(
            cardMainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardMainLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(cardMainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 970, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(cardMainLayout.createSequentialGroup()
                        .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 259, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(27, 27, 27)
                        .addComponent(cboStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnReFresh, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(82, 82, 82)
                        .addComponent(jButton1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton4)))
                .addContainerGap(48, Short.MAX_VALUE))
        );
        cardMainLayout.setVerticalGroup(
            cardMainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, cardMainLayout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(cardMainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtSearch)
                    .addComponent(cboStatus)
                    .addGroup(cardMainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(btnReFresh, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 334, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(51, Short.MAX_VALUE))
        );

        btnReFresh.getAccessibleContext().setAccessibleName("");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(pnlKpi, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 257, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 286, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnAdd, javax.swing.GroupLayout.PREFERRED_SIZE, 197, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(cardMain, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))))
                .addGap(67, 67, 67))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnAdd, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel2)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlKpi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(112, 112, 112)
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(cardMain, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(55, Short.MAX_VALUE))
        );

        jPanel1.getAccessibleContext().setAccessibleName("pnlKpi");
        cardMain.getAccessibleContext().setAccessibleName("cardMain");
    }// </editor-fold>//GEN-END:initComponents

    private void cboStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboStatusActionPerformed
        loadData();
    }//GEN-LAST:event_cboStatusActionPerformed

    public static void main(String[] args) {
        try {
            com.formdev.flatlaf.FlatLightLaf.setup();
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> {
            NguoiDung host = new NguoiDung();
            host.setMaNguoiDung(17);
            host.setHoTen("Host Test");
            host.setVaiTro("CHU_NHA");

            JFrame f = new JFrame("Test HostRoomPanel");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setSize(1080, 680);
            f.setLocationRelativeTo(null);
            f.setContentPane(new HostRoomPanel(host));
            f.setVisible(true);
        });
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnReFresh;
    private javax.swing.JPanel cardApproved;
    private javax.swing.JPanel cardHidden;
    private javax.swing.JPanel cardMain;
    private javax.swing.JPanel cardPending;
    private javax.swing.JPanel cardTotal;
    private javax.swing.JComboBox<String> cboStatus;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JPanel pnlKpi;
    private javax.swing.JTable tblRooms;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
