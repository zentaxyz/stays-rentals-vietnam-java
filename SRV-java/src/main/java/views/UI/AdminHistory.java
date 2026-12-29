/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views.UI;

/**
 *
 * @author HP
 */
public class AdminHistory extends javax.swing.JPanel {
private final service.AdminHistoryService historyService = new service.AdminHistoryService();
    private java.util.List<model.AdminHistoryModel> currentList = new java.util.ArrayList<>();

    public AdminHistory() {
        initComponents();
        setupTableStyle();
        loadData();
    }

    private void setupTableStyle() {
        tblLog.setRowHeight(36);
        tblLog.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblLog.getTableHeader().setReorderingAllowed(false);

        // Độ rộng khớp 6 cột: Mã nhật kí, Người thực hiện, Hành động, Loại đối tượng, Chi tiết, Ngày tạo
        javax.swing.table.TableColumnModel cm = tblLog.getColumnModel();
        cm.getColumn(0).setPreferredWidth(85);
        cm.getColumn(1).setPreferredWidth(180);
        cm.getColumn(2).setPreferredWidth(140);
        cm.getColumn(3).setPreferredWidth(140);
        cm.getColumn(4).setPreferredWidth(320);
        cm.getColumn(5).setPreferredWidth(155);

       
        javax.swing.table.DefaultTableCellRenderer centerRenderer = new javax.swing.table.DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        cm.getColumn(0).setCellRenderer(centerRenderer);
        cm.getColumn(5).setCellRenderer(centerRenderer);

        
        cm.getColumn(2).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(
                    javax.swing.JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                java.awt.Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
                if (!isSelected && row < currentList.size()) {
                    String code = currentList.get(row).getHanhDong() != null
                            ? currentList.get(row).getHanhDong().toUpperCase() : "";
                    if (code.contains("DUYET") || code.contains("MO_KHOA") || code.contains("DANG")) {
                        c.setForeground(new java.awt.Color(21, 128, 61));
                    } else if (code.contains("RUT_TIEN") || code.contains("THANH_TOAN")) {
                        c.setForeground(new java.awt.Color(180, 83, 9));
                    } else if (code.contains("KHOA") || code.contains("AN") || code.contains("TU_CHOI") || code.contains("XOA")) {
                        c.setForeground(new java.awt.Color(185, 28, 28));
                    } else {
                        c.setForeground(java.awt.Color.BLACK);
                    }
                }
                setFont(getFont().deriveFont(java.awt.Font.BOLD));
                return c;
            }
        });
    }

    private String formatHanhDong(String code) {
        if (code == null) return "";
        switch (code.toUpperCase()) {
            case "DUYET_PHONG": return "Duyệt phòng";
            case "TU_CHOI_PHONG": return "Từ chối phòng";
            case "AN_PHONG": return "Ẩn phòng";
            case "DANG_PHONG": return "Đăng phòng";
            case "RUT_TIEN": return "Rút tiền";
            case "KHOA_TAI_KHOAN": return "Khóa tài khoản";
            case "MO_KHOA_TAI_KHOAN": return "Mở khóa tài khoản";
            default: return code;
        }
    }

    private String formatLoaiDoiTuong(String code) {
        if (code == null) return "";
        switch (code.toUpperCase()) {
            case "PHONG": return "Phòng";
            case "VI_CHU_NHA": return "Ví chủ nhà";
            case "NGUOI_DUNG": return "Người dùng";
            case "DAT_PHONG": return "Đặt phòng";
            default: return code;
        }
    }

    public void loadData() {
        try {
            currentList = historyService.getDanhSach();
            javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tblLog.getModel();
            model.setRowCount(0);

            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss");

            for (model.AdminHistoryModel log : currentList) {
                String nguoiThucHien;
                if (log.getMaNguoiDung() == null) {
                    nguoiThucHien = "Hệ thống";
                } else if (log.getTenNguoiDung() != null && !log.getTenNguoiDung().isEmpty()) {
                    nguoiThucHien = log.getTenNguoiDung() + " (ID: " + log.getMaNguoiDung() + ")";
                } else {
                    nguoiThucHien = "ID: " + log.getMaNguoiDung();
                }

                String doiTuong = formatLoaiDoiTuong(log.getLoaiDoiTuong());
                if (log.getMaDoiTuong() != null) {
                    doiTuong += " (#" + log.getMaDoiTuong() + ")";
                }

                model.addRow(new Object[]{
                    log.getMaNhatKy(),
                    nguoiThucHien,
                    formatHanhDong(log.getHanhDong()),
                    doiTuong,
                    log.getChiTiet() != null ? log.getChiTiet() : "",
                    log.getNgayTao() != null ? sdf.format(log.getNgayTao()) : ""
                });
            }
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Lỗi tải nhật ký hệ thống: " + e.getMessage());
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

        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblLog = new javax.swing.JTable();
        btnRefresh = new javax.swing.JButton();

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(jTable1);

        setBackground(new java.awt.Color(255, 239, 239));

        tblLog.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Mã nhật kí", "Người thực hiện", "Hành động", "Loại đối tường", "Chi tiết", "Ngày tạo"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, true, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tblLog);

        btnRefresh.setText("Làm mới");
        btnRefresh.addActionListener(this::btnRefreshActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(36, 36, 36)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 1065, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(44, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(32, 32, 32)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 373, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(49, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        // TODO add your handling code here:
        loadData();
    }//GEN-LAST:event_btnRefreshActionPerformed
    public static void main(String[] args) {
        com.formdev.flatlaf.FlatLightLaf.setup();
        javax.swing.SwingUtilities.invokeLater(() -> {
            javax.swing.JFrame f = new javax.swing.JFrame("Test Nhật ký hệ thống");
            f.setDefaultCloseOperation(javax.swing.JFrame.EXIT_ON_CLOSE);
            f.setSize(1080, 600);
            f.setLocationRelativeTo(null);
            f.add(new AdminHistory());
            f.setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnRefresh;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable tblLog;
    // End of variables declaration//GEN-END:variables
}
