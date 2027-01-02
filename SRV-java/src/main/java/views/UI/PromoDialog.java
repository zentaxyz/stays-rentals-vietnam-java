/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package views.UI;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.Color;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import model.KhuyenMai;
import service.HostKhuyenMaiService;

/**
 *
 * @author Arisu
 */
public class PromoDialog extends javax.swing.JDialog {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(PromoDialog.class.getName());

    private final HostKhuyenMaiService promoService = new HostKhuyenMaiService();
    private final NumberFormat moneyFmt = NumberFormat.getNumberInstance(Locale.of("vi", "VN"));
    private final DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private List<KhuyenMai> currentPromos = new ArrayList<>();

    /**
     * Creates new form PromoDialog
     */
    public PromoDialog(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        initCustom();
    }

    private void initCustom() {
        getContentPane().setBackground(new Color(247, 247, 247));
        jPanel1.setBackground(new Color(249, 250, 251));
        setLocationRelativeTo(getParent());

        // Sửa lỗi chính tả & thêm tiêu đề viền an toàn (không lỗi createTitledBorder)
        jLabel3.setText("Ngày bắt đầu");
        pnlForm.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 235)),
                "Tạo mã khuyến mãi mới"
        ));

        // Style FlatLaf
        String flat = FlatClientProperties.STYLE;
        txtCode.putClientProperty("JTextField.placeholderText", "VD: SUMMER2027");
        txtMaxDiscount.putClientProperty("JTextField.placeholderText", "Để trống nếu không giới hạn");
        txtMinOrder.putClientProperty("JTextField.placeholderText", "Để trống nếu không yêu cầu");
        txtMaxUses.putClientProperty("JTextField.placeholderText", "Để trống nếu không giới hạn");
        txtStart.putClientProperty("JTextField.placeholderText", "yyyy-MM-dd");
        txtEnd.putClientProperty("JTextField.placeholderText", "yyyy-MM-dd");
        btnCreate.putClientProperty(flat, "arc: 8; background: #E11D48; hoverBackground: #BE123C; foreground: #FFFFFF; borderWidth: 0; focusWidth: 0; font: bold");
        btnToggleActive.putClientProperty(flat, "arc: 8; focusWidth: 0");
        btnClose.putClientProperty(flat, "arc: 8; focusWidth: 0");

        // Giá trị mặc định
        spnPercent.setModel(new SpinnerNumberModel(10, 1, 100, 1));
        chkActive.setSelected(true);
        LocalDate today = LocalDate.now();
        txtStart.setText(today.format(dateFmt));
        txtEnd.setText(today.plusDays(30).format(dateFmt));

        tblPromo.setRowHeight(32);
        tblPromo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPromo.getTableHeader().setReorderingAllowed(false);

        // Gắn sự kiện nút
        btnCreate.addActionListener(e -> createPromo());
        btnToggleActive.addActionListener(e -> toggleSelectedPromo());
        btnClose.addActionListener(e -> dispose());

        loadData();
    }

    private void loadData() {
        try {
            currentPromos = promoService.getAll();
            DefaultTableModel model = (DefaultTableModel) tblPromo.getModel();
            model.setRowCount(0);
            for (KhuyenMai km : currentPromos) {
                String maxDisc = km.getGiamToiDa() == null ? "Không giới hạn" : moneyFmt.format(km.getGiamToiDa()) + " đ";
                String minOrd = km.getDonToiThieu() == null ? "0 đ" : moneyFmt.format(km.getDonToiThieu()) + " đ";
                String bd = km.getNgayBatDau() == null ? "" : km.getNgayBatDau().toLocalDate().format(dateFmt);
                String kt = km.getNgayKetThuc() == null ? "" : km.getNgayKetThuc().toLocalDate().format(dateFmt);
                String used = km.getSoLuotDaDung() + (km.getSoLuotToiDa() == null ? " / ∞" : " / " + km.getSoLuotToiDa());
                String status = km.isDangHoatDong() ? "Đang hoạt động" : "Đã tắt";

                model.addRow(new Object[]{
                    km.getMaKhuyenMai(),
                    km.getMaCode(),
                    km.getPhanTramGiam() + "%",
                    maxDisc,
                    minOrd,
                    bd,
                    kt,
                    used,
                    status
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi tải danh sách khuyến mãi: " + ex.getMessage());
        }
    }

    private void createPromo() {
        KhuyenMai km = new KhuyenMai();
        km.setMaCode(txtCode.getText().trim().toUpperCase());
        km.setPhanTramGiam((Integer) spnPercent.getValue());
        km.setDangHoatDong(chkActive.isSelected());

        try {
            String maxDiscStr = txtMaxDiscount.getText().trim().replace(",", "");
            if (!maxDiscStr.isEmpty()) {
                BigDecimal val = new BigDecimal(maxDiscStr);
                if (val.compareTo(BigDecimal.ZERO) < 0) {
                    JOptionPane.showMessageDialog(this, "Giảm tối đa phải >= 0.");
                    return;
                }
                km.setGiamToiDa(val);
            }

            String minOrdStr = txtMinOrder.getText().trim().replace(",", "");
            if (!minOrdStr.isEmpty()) {
                BigDecimal val = new BigDecimal(minOrdStr);
                if (val.compareTo(BigDecimal.ZERO) < 0) {
                    JOptionPane.showMessageDialog(this, "Đơn tối thiểu phải >= 0.");
                    return;
                }
                km.setDonToiThieu(val);
            }

            String maxUsesStr = txtMaxUses.getText().trim();
            if (!maxUsesStr.isEmpty()) {
                int maxUses = Integer.parseInt(maxUsesStr);
                if (maxUses <= 0) {
                    JOptionPane.showMessageDialog(this, "Số lượt tối đa phải > 0.");
                    return;
                }
                km.setSoLuotToiDa(maxUses);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Các ô tiền / số lượt chỉ được nhập số hợp lệ.");
            return;
        }

        try {
            String startStr = txtStart.getText().trim();
            if (!startStr.isEmpty()) {
                LocalDateTime start = LocalDate.parse(startStr, dateFmt).atStartOfDay();
                km.setNgayBatDau(start);
            }
            String endStr = txtEnd.getText().trim();
            if (!endStr.isEmpty()) {
                LocalDateTime end = LocalDate.parse(endStr, dateFmt).atTime(23, 59, 59);
                km.setNgayKetThuc(end);
            }
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Ngày bắt đầu / kết thúc phải theo định dạng yyyy-MM-dd (VD: 2027-01-31).");
            return;
        }

        String res = promoService.create(km);
        if ("OK".equals(res)) {
            JOptionPane.showMessageDialog(this, "Tạo mã khuyến mãi \"" + km.getMaCode() + "\" thành công!");
            txtCode.setText("");
            txtMaxDiscount.setText("");
            txtMinOrder.setText("");
            txtMaxUses.setText("");
            spnPercent.setValue(10);
            chkActive.setSelected(true);
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, res, "Không tạo được mã", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void toggleSelectedPromo() {
        int row = tblPromo.getSelectedRow();
        if (row < 0 || row >= currentPromos.size()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một mã khuyến mãi trong bảng.");
            return;
        }
        KhuyenMai km = currentPromos.get(row);
        boolean nextState = !km.isDangHoatDong();
        String res = promoService.toggleActive(km.getMaKhuyenMai(), nextState);
        if ("OK".equals(res)) {
            JOptionPane.showMessageDialog(this,
                    "Đã " + (nextState ? "BẬT" : "TẮT") + " mã \"" + km.getMaCode() + "\".");
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, res, "Lỗi", JOptionPane.WARNING_MESSAGE);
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
        pnlForm = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtCode = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        txtMaxDiscount = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtStart = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtMaxUses = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        chkActive = new javax.swing.JCheckBox();
        btnCreate = new javax.swing.JButton();
        spnPercent = new javax.swing.JSpinner();
        txtMinOrder = new javax.swing.JTextField();
        txtEnd = new javax.swing.JTextField();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblPromo = new javax.swing.JTable();
        jPanel1 = new javax.swing.JPanel();
        btnToggleActive = new javax.swing.JButton();
        btnClose = new javax.swing.JButton();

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

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Quản lý & Tạo sự kiện khuyến mãi");
        setModal(true);

        pnlForm.setBackground(new java.awt.Color(255, 255, 255));

        jLabel1.setText("Mã code (*)");

        jLabel2.setText("Giảm tối đa (VND)");

        txtMaxDiscount.addActionListener(this::txtMaxDiscountActionPerformed);

        jLabel3.setText("Ngaỳ bắt đầu");

        jLabel4.setText("Số lượt tối đa");

        txtMaxUses.addActionListener(this::txtMaxUsesActionPerformed);

        jLabel5.setText("% giảm (*)");

        jLabel6.setText("Đơn tối thiểu");

        jLabel7.setText("Ngày kết thúc");

        chkActive.setText("Kích hoạt ngay");

        btnCreate.setBackground(new java.awt.Color(255, 51, 51));
        btnCreate.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnCreate.setForeground(new java.awt.Color(255, 255, 255));
        btnCreate.setText("+ Tạo mã");

        javax.swing.GroupLayout pnlFormLayout = new javax.swing.GroupLayout(pnlForm);
        pnlForm.setLayout(pnlFormLayout);
        pnlFormLayout.setHorizontalGroup(
            pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtMaxUses, javax.swing.GroupLayout.PREFERRED_SIZE, 273, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtMaxDiscount, javax.swing.GroupLayout.PREFERRED_SIZE, 273, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCode, javax.swing.GroupLayout.PREFERRED_SIZE, 273, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtStart, javax.swing.GroupLayout.PREFERRED_SIZE, 273, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(65, 65, 65)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlFormLayout.createSequentialGroup()
                        .addComponent(chkActive, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 106, Short.MAX_VALUE)
                        .addComponent(btnCreate, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlFormLayout.createSequentialGroup()
                        .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel5)
                            .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, 77, Short.MAX_VALUE)
                            .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(38, 38, 38)
                        .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(spnPercent)
                            .addComponent(txtMinOrder)
                            .addComponent(txtEnd))))
                .addGap(54, 54, 54))
        );
        pnlFormLayout.setVerticalGroup(
            pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtCode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel5)
                    .addComponent(spnPercent, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 27, Short.MAX_VALUE)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtMaxDiscount, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6)
                    .addComponent(txtMinOrder, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(26, 26, 26)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtStart, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7)
                    .addComponent(txtEnd, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(30, 30, 30)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtMaxUses, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4)
                    .addComponent(jLabel8)
                    .addComponent(chkActive)
                    .addComponent(btnCreate))
                .addGap(35, 35, 35))
        );

        tblPromo.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Mã code", "% giảm", "Giảm tối đa", "Đơn tối thiểu", "Bắt đầu", "Kết thúc", "Đã dùng", "Trạng thái"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tblPromo);

        btnToggleActive.setText("Bật / Tắt mã đã chọn");

        btnClose.setText("Đóng");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnToggleActive)
                .addGap(30, 30, 30)
                .addComponent(btnClose)
                .addGap(26, 26, 26))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnClose)
                    .addComponent(btnToggleActive))
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(pnlForm, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jScrollPane2)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlForm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 352, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 30, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtMaxUsesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMaxUsesActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMaxUsesActionPerformed

    private void txtMaxDiscountActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMaxDiscountActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMaxDiscountActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        try {
            com.formdev.flatlaf.FlatLightLaf.setup();
        } catch (Exception ex) {
            logger.log(java.util.logging.Level.WARNING, null, ex);
        }

        java.awt.EventQueue.invokeLater(() -> {
            PromoDialog dialog = new PromoDialog(new javax.swing.JFrame(), true);
            dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    System.exit(0);
                }
            });
            dialog.setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnClose;
    private javax.swing.JButton btnCreate;
    private javax.swing.JButton btnToggleActive;
    private javax.swing.JCheckBox chkActive;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JSpinner spnPercent;
    private javax.swing.JTable tblPromo;
    private javax.swing.JTextField txtCode;
    private javax.swing.JTextField txtEnd;
    private javax.swing.JTextField txtMaxDiscount;
    private javax.swing.JTextField txtMaxUses;
    private javax.swing.JTextField txtMinOrder;
    private javax.swing.JTextField txtStart;
    // End of variables declaration//GEN-END:variables
}
