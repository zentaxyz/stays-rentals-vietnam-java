/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views.UI;

/**
 *
 * @author HP
 */
public class DuyetPhong extends javax.swing.JPanel {

    private final service.AdminRoomService roomService = new service.AdminRoomService();
    private java.util.List<model.AdminRoomModel> currentList = new java.util.ArrayList<>();


    /**
     * Creates new form DuyetPhong
     */
    public DuyetPhong() {
        initComponents();
        tblRoom.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        txtSearch.setText("");
        txtSearch.putClientProperty("JTextField.placeholderText", "Tìm theo tiêu đề, địa chỉ, thành phố, chủ nhà...");
        txtSearch.addActionListener(e -> loadData());
       
        cboStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{
            "Tất cả", "Chờ duyệt", "Đã duyệt", "Đã ẩn"
        }));
        loadData();
    }
    private String formatTrangThai(String status) {
        if ("CHO_DUYET".equals(status)) return "Chờ duyệt";
        if ("DA_DUYET".equals(status)) return "Đã duyệt";
        if ("DA_AN".equals(status)) return "Đã ẩn";
        if ("TU_CHOI".equals(status)) return "Từ chối";
        return status != null ? status : "";
    }
    public void loadData() {
        String keyword = txtSearch.getText().trim();
        String status = cboStatus.getSelectedItem() != null ? cboStatus.getSelectedItem().toString() : "Tất cả";
        loadData(keyword, status);
    }
    private void loadData(String keyword, String status) {
        try {
            currentList = roomService.getDanhSach(keyword, status);
            javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tblRoom.getModel();
            model.setRowCount(0);

            java.text.NumberFormat vnd = java.text.NumberFormat.getInstance(new java.util.Locale("vi", "VN"));
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm");

            int approved = 0, pending = 0;

            for (model.AdminRoomModel r : currentList) {
                if ("DA_DUYET".equals(r.getTrangThai())) approved++;
                else if ("CHO_DUYET".equals(r.getTrangThai())) pending++;

                String chuNha = r.getTenChuNha() != null ? r.getTenChuNha() : ("ID: " + r.getMaChuNha());
                String gia = r.getGiaMoiDem() != null ? vnd.format(r.getGiaMoiDem()) + " đ" : "0 đ";

                model.addRow(new Object[]{
                    r.getMaPhong(),
                    r.getTieuDe(),
                    chuNha,
                    r.getThanhPho(),
                    gia,
                    r.getSoKhachToiDa() + " khách",
                    formatTrangThai(r.getTrangThai()),
                    r.getNgayTao() != null ? sdf.format(r.getNgayTao()) : ""
                });
            }

            lblTotal.setText(String.valueOf(currentList.size()));
            lblApproved.setText(String.valueOf(approved));
            lblPending.setText(String.valueOf(pending));
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Lỗi tải danh sách phòng: " + e.getMessage());
        }
    }

    private void handleUpdateStatus(String newStatusDB, String actionLabel) {
        int row = tblRoom.getSelectedRow();
        if (row == -1) {
            javax.swing.JOptionPane.showMessageDialog(this, "Vui lòng chọn một phòng trong bảng!");
            return;
        }

        model.AdminRoomModel r = currentList.get(row);

       
        if (newStatusDB.equals(r.getTrangThai())) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Phòng \"" + r.getTieuDe() + "\" đã ở trạng thái " + formatTrangThai(newStatusDB) + " rồi!",
                    "Thông báo",
                    javax.swing.JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }
        int confirm = javax.swing.JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn " + actionLabel + " phòng \"" + r.getTieuDe() + "\" (Mã: " + r.getMaPhong() + ")?",
                "Xác nhận " + actionLabel,
                javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.QUESTION_MESSAGE
        );
        if (confirm != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }

        
        String res = roomService.capNhatTrangThai(r.getMaPhong(), newStatusDB);
        if ("OK".equals(res)) {
            javax.swing.JOptionPane.showMessageDialog(this, "Đã " + actionLabel.toLowerCase() + " phòng thành công!");
            loadData();
        } else {
            javax.swing.JOptionPane.showMessageDialog(this, res, "Lỗi", javax.swing.JOptionPane.ERROR_MESSAGE);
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

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        lblApproved = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        lblPending = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblRoom = new javax.swing.JTable();
        btnFilter = new javax.swing.JButton();
        txtSearch = new javax.swing.JTextField();
        btnRefresh = new javax.swing.JButton();
        btnApprove = new javax.swing.JButton();
        btnHide = new javax.swing.JButton();
        cboStatus = new javax.swing.JComboBox<>();

        setBackground(new java.awt.Color(255, 249, 249));

        jPanel1.setBackground(new java.awt.Color(255, 239, 239));

        jLabel1.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        jLabel1.setText("TỔNG SỐ PHÒNG :");

        lblTotal.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        lblTotal.setText("0");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel1))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(89, 89, 89)
                        .addComponent(lblTotal)))
                .addContainerGap(82, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblTotal)
                .addContainerGap(12, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(255, 239, 239));

        jLabel2.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        jLabel2.setText("ĐÃ DUYỆT :");

        lblApproved.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        lblApproved.setText("0");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel2))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(97, 97, 97)
                        .addComponent(lblApproved)))
                .addContainerGap(101, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblApproved)
                .addContainerGap(12, Short.MAX_VALUE))
        );

        jPanel3.setBackground(new java.awt.Color(255, 239, 239));

        jLabel3.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        jLabel3.setText("CHỜ DUYỆT :");

        lblPending.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        lblPending.setText("0");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lblPending)
                    .addComponent(jLabel3))
                .addContainerGap(102, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblPending)
                .addGap(12, 12, 12))
        );

        tblRoom.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        tblRoom.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Mã phòng", "Tiêu đề", "Chủ nhà", "Thành phố", "Giá/Đêm", "Số người tối đa", "Trạng thái", "Ngày tạo"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, true, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblRoom);

        btnFilter.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        btnFilter.setText("Lọc kết quả");
        btnFilter.addActionListener(this::btnFilterActionPerformed);

        btnRefresh.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        btnRefresh.setText("Làm mới");
        btnRefresh.addActionListener(this::btnRefreshActionPerformed);

        btnApprove.setBackground(new java.awt.Color(96, 255, 137));
        btnApprove.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        btnApprove.setText("Duyệt phòng");
        btnApprove.addActionListener(this::btnApproveActionPerformed);

        btnHide.setBackground(new java.awt.Color(255, 143, 143));
        btnHide.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        btnHide.setText("Ẩn phòng");
        btnHide.addActionListener(this::btnHideActionPerformed);

        cboStatus.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        cboStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Đã duyệt", "Chờ duyệt", "Đã ẩn" }));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(97, 97, 97)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addGap(0, 0, Short.MAX_VALUE)
                                .addComponent(btnHide, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(47, 47, 47)
                                .addComponent(btnApprove, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 317, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(57, 57, 57)
                                        .addComponent(cboStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(89, 89, 89)
                                        .addComponent(btnFilter))
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(233, 233, 233)
                                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(37, 37, 37)
                                        .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(0, 0, Short.MAX_VALUE))))))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap(64, Short.MAX_VALUE)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 1211, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(61, 61, 61))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(44, 44, 44)
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jPanel3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(50, 50, 50)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnFilter, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(1, 1, 1)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnHide, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnApprove, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(33, 33, 33)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 278, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(43, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnFilterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFilterActionPerformed
        // TODO add your handling code here:
        String keyword = txtSearch.getText().trim();
        String status = cboStatus.getSelectedItem() != null ? cboStatus.getSelectedItem().toString() : "Tất cả";
        loadData(keyword, status);
    }//GEN-LAST:event_btnFilterActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        // TODO add your handling code here:
        txtSearch.setText("");
        cboStatus.setSelectedIndex(0);
        loadData();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnHideActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHideActionPerformed
        // TODO add your handling code here:
        handleUpdateStatus("DA_AN", "ẨN");
    }//GEN-LAST:event_btnHideActionPerformed

    private void btnApproveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnApproveActionPerformed
        // TODO add your handling code here:
        handleUpdateStatus("DA_DUYET", "DUYỆT");
    }//GEN-LAST:event_btnApproveActionPerformed

public static void main(String[] args) {
        com.formdev.flatlaf.FlatLightLaf.setup();
        javax.swing.SwingUtilities.invokeLater(() -> {
            javax.swing.JFrame f = new javax.swing.JFrame("Test Duyệt phòng");
            f.setDefaultCloseOperation(javax.swing.JFrame.EXIT_ON_CLOSE);
            f.setSize(1080, 650);
            f.setLocationRelativeTo(null);
            f.add(new DuyetPhong());
            f.setVisible(true);
        });
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnApprove;
    private javax.swing.JButton btnFilter;
    private javax.swing.JButton btnHide;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JComboBox<String> cboStatus;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblApproved;
    private javax.swing.JLabel lblPending;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JTable tblRoom;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
