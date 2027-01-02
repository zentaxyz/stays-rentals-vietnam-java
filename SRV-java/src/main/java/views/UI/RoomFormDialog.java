/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package views.UI;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.Color;
import java.awt.Image;
import java.io.File;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.SpinnerNumberModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import model.NguoiDung;
import model.Phong;
import model.TienNghi;
import service.HostRoomService;

/**
 *
 * @author Arisu
 */
public class RoomFormDialog extends javax.swing.JDialog {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(RoomFormDialog.class.getName());

    private final HostRoomService roomService = new HostRoomService();
    private NguoiDung currentUser;
    private Phong editingRoom;
    private boolean saved = false;
    private File selectedImageFile = null;
    private final Map<Integer, JCheckBox> chkTienNghiMap = new LinkedHashMap<>();

    /**
     * Creates new form RoomFormDialog
     */
    public RoomFormDialog(java.awt.Frame parent, boolean modal) {
        this(parent, modal, null, null);
    }

    /**
     * Constructor dùng khi mở từ HostRoomPanel (editingRoom = null là THÊM, != null là SỬA)
     */
    public RoomFormDialog(java.awt.Frame parent, boolean modal, NguoiDung currentUser, Phong editingRoom) {
        super(parent, modal);
        this.currentUser = currentUser;
        this.editingRoom = editingRoom;
        initComponents();
        initCustom();
    }

    public boolean isSaved() {
        return saved;
    }

    private void initCustom() {
        getContentPane().setBackground(Color.WHITE);
        pnlFooter.setBackground(new Color(249, 250, 251));
        setLocationRelativeTo(getParent());

        String flat = FlatClientProperties.STYLE;
        txtTitle.putClientProperty(flat, "arc: 8");
        txtCity.putClientProperty(flat, "arc: 8");
        txtAddress.putClientProperty(flat, "arc: 8");
        txtPrice.putClientProperty(flat, "arc: 8");
        jTextField5.putClientProperty(flat, "arc: 8");
        txtImgPath.putClientProperty(flat, "arc: 8");
        btnSave.putClientProperty(flat, "arc: 8; background: #E11D48; hoverBackground: #BE123C; foreground: #FFFFFF; borderWidth: 0; focusWidth: 0; font: bold");
        btnCancel.putClientProperty(flat, "arc: 8; focusWidth: 0");
        btnChooseImg.putClientProperty(flat, "arc: 8; focusWidth: 0");

        spnGuests.setModel(new SpinnerNumberModel(2, 1, 50, 1));
        lblPreview.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219)));

        btnChooseImg.addActionListener(e -> chooseImage());
        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> saveRoom());

        loadAmenities();

        if (editingRoom != null) {
            setTitle("Sửa phòng #" + editingRoom.getMaPhong());
            btnSave.setText("Cập nhật");
            txtTitle.setText(editingRoom.getTieuDe());
            txtCity.setText(editingRoom.getThanhPho());
            txtAddress.setText(editingRoom.getDiaChi());
            if (editingRoom.getGiaMoiDem() != null) {
                txtPrice.setText(editingRoom.getGiaMoiDem().toPlainString());
            }
            spnGuests.setValue(Math.max(1, editingRoom.getSoKhachToiDa()));
            jTextField5.setText(editingRoom.getMoTa() == null ? "" : editingRoom.getMoTa());
            if (editingRoom.getDuongDanAnh() != null && !editingRoom.getDuongDanAnh().isBlank()) {
                txtImgPath.setText(editingRoom.getDuongDanAnh());
                showPreviewFromResource(editingRoom.getDuongDanAnh());
            }
            checkExistingAmenities(editingRoom.getMaPhong());
        } else {
            setTitle("Thêm phòng mới");
            btnSave.setText("Lưu phòng");
        }
    }

    private void loadAmenities() {
        pnlAmenities.removeAll();
        chkTienNghiMap.clear();
        try {
            List<TienNghi> list = roomService.getAllTienNghi();
            for (TienNghi tn : list) {
                JCheckBox cb = new JCheckBox(tn.getTenTienNghi());
                cb.setOpaque(false);
                chkTienNghiMap.put(tn.getMaTienNghi(), cb);
                pnlAmenities.add(cb);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Không tải được danh sách tiện nghi: " + ex.getMessage());
        }
        pnlAmenities.revalidate();
        pnlAmenities.repaint();
    }

    private void checkExistingAmenities(int maPhong) {
        try {
            List<Integer> ids = roomService.getTienNghiIdsByPhong(maPhong);
            for (Integer id : ids) {
                JCheckBox cb = chkTienNghiMap.get(id);
                if (cb != null) {
                    cb.setSelected(true);
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Không tải được tiện nghi của phòng: " + ex.getMessage());
        }
    }

    private void chooseImage() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Hình ảnh (jpg, jpeg, png, webp)", "jpg", "jpeg", "png", "webp"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedImageFile = fc.getSelectedFile();
            txtImgPath.setText(selectedImageFile.getName());
            setScaledPreview(new ImageIcon(selectedImageFile.getAbsolutePath()));
        }
    }

    private void showPreviewFromResource(String relativePath) {
        java.net.URL url = getClass().getClassLoader().getResource(relativePath);
        if (url != null) {
            setScaledPreview(new ImageIcon(url));
        } else {
            File f = new File("src/main/resources/" + relativePath);
            if (f.exists()) {
                setScaledPreview(new ImageIcon(f.getAbsolutePath()));
            }
        }
    }

    private void setScaledPreview(ImageIcon icon) {
        int w = lblPreview.getWidth() > 0 ? lblPreview.getWidth() : 100;
        int h = lblPreview.getHeight() > 0 ? lblPreview.getHeight() : 100;
        Image img = icon.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
        lblPreview.setText("");
        lblPreview.setIcon(new ImageIcon(img));
    }

    private void saveRoom() {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this, "Chưa có thông tin chủ nhà (currentUser = null).");
            return;
        }
        BigDecimal price;
        try {
            price = new BigDecimal(txtPrice.getText().trim().replace(",", ""));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Giá mỗi đêm không hợp lệ (chỉ nhập số).");
            txtPrice.requestFocus();
            return;
        }

        Phong p = (editingRoom == null) ? new Phong() : editingRoom;
        p.setMaChuNha(currentUser.getMaNguoiDung());
        p.setTieuDe(txtTitle.getText().trim());
        p.setThanhPho(txtCity.getText().trim());
        p.setDiaChi(txtAddress.getText().trim());
        p.setGiaMoiDem(price);
        p.setSoKhachToiDa((Integer) spnGuests.getValue());
        p.setMoTa(jTextField5.getText().trim());

        if (selectedImageFile != null) {
            try {
                p.setDuongDanAnh(roomService.copyImageToResources(selectedImageFile));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi lưu ảnh: " + ex.getMessage());
                return;
            }
        }

        List<Integer> selectedAmenities = new ArrayList<>();
        for (Map.Entry<Integer, JCheckBox> entry : chkTienNghiMap.entrySet()) {
            if (entry.getValue().isSelected()) {
                selectedAmenities.add(entry.getKey());
            }
        }

        String res = (editingRoom == null)
                ? roomService.addRoom(p, selectedAmenities)
                : roomService.updateRoom(p, selectedAmenities);

        if ("OK".equals(res)) {
            saved = true;
            JOptionPane.showMessageDialog(this,
                    editingRoom == null ? "Thêm phòng thành công (chờ admin duyệt)!" : "Cập nhật phòng thành công!");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, res, "Không lưu được", JOptionPane.WARNING_MESSAGE);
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
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        txtTitle = new javax.swing.JTextField();
        txtCity = new javax.swing.JTextField();
        txtAddress = new javax.swing.JTextField();
        txtPrice = new javax.swing.JTextField();
        spnGuests = new javax.swing.JSpinner();
        jTextField5 = new javax.swing.JTextField();
        txtImgPath = new javax.swing.JTextField();
        btnChooseImg = new javax.swing.JButton();
        lblPreview = new javax.swing.JLabel();
        scrollPane1 = new java.awt.ScrollPane();
        pnlAmenities = new javax.swing.JPanel();
        pnlFooter = new javax.swing.JPanel();
        btnCancel = new javax.swing.JButton();
        btnSave = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Thêm / Sửa phòng");
        setModal(true);
        setResizable(false);

        jLabel1.setText("Tiêu đề");

        jLabel2.setText("Thành phố");

        jLabel3.setText("Địa chỉ");

        jLabel4.setText("Giá mỗi đêm(VND)");

        jLabel5.setText("Số khách tối đa");

        jLabel6.setText("Mô tả");

        jLabel7.setText("Ảnh phòng");

        jLabel8.setText("Tiện nghi");

        txtTitle.addActionListener(this::txtTitleActionPerformed);

        txtAddress.addActionListener(this::txtAddressActionPerformed);

        txtImgPath.setEditable(false);

        btnChooseImg.setText("Chọn ảnh");

        lblPreview.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblPreview.setText("Chưa có ảnh");

        scrollPane1.setForeground(new java.awt.Color(255, 255, 255));

        pnlAmenities.setBackground(new java.awt.Color(255, 255, 255));
        pnlAmenities.setLayout(new java.awt.GridLayout(0, 3, 8, 6));
        scrollPane1.add(pnlAmenities);

        btnCancel.setText("Hủy");

        btnSave.setBackground(new java.awt.Color(255, 51, 51));
        btnSave.setForeground(new java.awt.Color(255, 255, 255));
        btnSave.setText("Lưu phòng");

        javax.swing.GroupLayout pnlFooterLayout = new javax.swing.GroupLayout(pnlFooter);
        pnlFooter.setLayout(pnlFooterLayout);
        pnlFooterLayout.setHorizontalGroup(
            pnlFooterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlFooterLayout.createSequentialGroup()
                .addContainerGap(325, Short.MAX_VALUE)
                .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addComponent(btnSave)
                .addContainerGap())
        );
        pnlFooterLayout.setVerticalGroup(
            pnlFooterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlFooterLayout.createSequentialGroup()
                .addContainerGap(14, Short.MAX_VALUE)
                .addGroup(pnlFooterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCancel)
                    .addComponent(btnSave))
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(32, 32, 32)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jTextField5, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                        .addComponent(txtImgPath, javax.swing.GroupLayout.PREFERRED_SIZE, 158, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(btnChooseImg)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 22, Short.MAX_VALUE)
                                        .addComponent(lblPreview, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(56, 56, 56))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(txtAddress, javax.swing.GroupLayout.DEFAULT_SIZE, 380, Short.MAX_VALUE)
                                        .addComponent(txtCity)
                                        .addComponent(txtTitle)
                                        .addComponent(txtPrice)
                                        .addComponent(spnGuests))
                                    .addComponent(scrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 402, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(pnlFooter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(34, 34, 34))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(txtTitle, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(22, 22, 22)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtCity, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2))
                .addGap(21, 21, 21)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtAddress, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(25, 25, 25)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtPrice, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(31, 31, 31)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5)
                    .addComponent(spnGuests, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(29, 29, 29)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel6)
                    .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel7)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtImgPath, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnChooseImg))
                    .addComponent(lblPreview, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(21, 21, 21)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel8)
                    .addComponent(scrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 186, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(pnlFooter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(63, 63, 63))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtTitleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTitleActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTitleActionPerformed

    private void txtAddressActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtAddressActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtAddressActionPerformed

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
            NguoiDung host = new NguoiDung();
            host.setMaNguoiDung(17);
            host.setHoTen("Host Test");
            host.setVaiTro("CHU_NHA");

            RoomFormDialog dialog = new RoomFormDialog(new javax.swing.JFrame(), true, host, null);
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
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnChooseImg;
    private javax.swing.JButton btnSave;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JTextField jTextField5;
    private javax.swing.JLabel lblPreview;
    private javax.swing.JPanel pnlAmenities;
    private javax.swing.JPanel pnlFooter;
    private java.awt.ScrollPane scrollPane1;
    private javax.swing.JSpinner spnGuests;
    private javax.swing.JTextField txtAddress;
    private javax.swing.JTextField txtCity;
    private javax.swing.JTextField txtImgPath;
    private javax.swing.JTextField txtPrice;
    private javax.swing.JTextField txtTitle;
    // End of variables declaration//GEN-END:variables
}
