/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view.UI;

import java.awt.Font;
import java.net.URL;
import java.awt.Image;
import javax.swing.ImageIcon;
import java.awt.Color;
import com.formdev.flatlaf.FlatClientProperties;
import javax.swing.JOptionPane;
import model.NguoiDung;
import service.AuthService;

public class LoginForm extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(LoginForm.class.getName());

        public LoginForm() {
        initComponents();
        setTitle("Đăng nhập - SRV");
        setLocationRelativeTo(null);
        setResizable(false);
        getRootPane().setDefaultButton(btnLogin);

        // 1. Nền ngoài xám rất nhạt để làm nổi bật thẻ đăng nhập
        getContentPane().setBackground(new Color(247, 247, 247));

        // 2. Thẻ trắng bo góc + viền mảnh ở giữa (nếu đã bọc trong panelCard)
        lblLogo.putClientProperty(FlatClientProperties.STYLE,
            "arc: 20;" +
            "background: #FFFFFF;" +
            "border: 1,1,1,1,#E5E7EB,1,20"
        );

        // 3. Tiêu đề
        lblTitle.setForeground(new Color(34, 34, 34));

        // 4. Ô tài khoản (Email / SĐT)
        txtLogin.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Email hoặc số điện thoại");
        txtLogin.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        txtLogin.putClientProperty(FlatClientProperties.STYLE,
            "arc: 10;" +
            "margin: 8,12,8,12;" +
            "borderColor: #D1D5DB;" +
            "focusedBorderColor: #FF385C"
        );

        // 5. Ô mật khẩu (JPasswordField)
        txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Mật khẩu");
        // 5. Ô mật khẩu (JPasswordField)
        txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Mật khẩu");
        txtPassword.putClientProperty(FlatClientProperties.STYLE,
            "arc: 10;" +
            "margin: 8,12,8,12;" +
            "showRevealButton: true;" +
            "borderColor: #D1D5DB;" +
            "focusedBorderColor: #FF385C"
        );

        // 6. Nút Đăng nhập nổi bật
        btnLogin.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        // Tông Airbnb hồng san hô dịu mắt (khuyên dùng)
        btnLogin.putClientProperty(FlatClientProperties.STYLE,
            "arc: 12;" +
            "background: #FF5A5F;" +
            "foreground: #FFFFFF;" +
            "hoverBackground: #E84B50;" +
            "pressedBackground: #D43E43;" +
            "borderWidth: 0;" +
            "focusWidth: 0;" +
            "font: bold +1"
        );

        // 7. Nút Đăng ký dạng link gọn gàng
        btnOpenRegister.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnOpenRegister.putClientProperty(FlatClientProperties.STYLE,
            "borderWidth: 0;" +
            "background: null;" +
            "foreground: #FF385C;" +
            "hoverBackground: null;" +
            "focusWidth: 0;" +
            "font: bold"
        );
        
        btnForgotPassword.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnForgotPassword.putClientProperty(FlatClientProperties.STYLE,
            "borderWidth: 0;" +
            "background: null;" +
            "hoverBackground: null;" +
            "pressedBackground: null;" +
            "focusWidth: 0;" +
            "foreground: #6B7280;" +
            "hoverForeground: #FF5A5F;" +
            "margin: 0,0,0,0"
);
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblLogo = new javax.swing.JPanel();
        txtLogin = new javax.swing.JTextField();
        btnLogin = new javax.swing.JButton();
        btnOpenRegister = new javax.swing.JButton();
        lblTitle = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        txtPassword = new javax.swing.JPasswordField();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        btnForgotPassword = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(460, 520));
        setResizable(false);

        lblLogo.setPreferredSize(new java.awt.Dimension(360, 400));

        txtLogin.addActionListener(this::txtLoginActionPerformed);

        btnLogin.setLabel("Đăng nhập");
        btnLogin.addActionListener(this::btnLoginActionPerformed);

        btnOpenRegister.setText("Chưa có tài khoản ? Đăng ký ngay");
        btnOpenRegister.setActionCommand("");
        btnOpenRegister.addActionListener(this::btnOpenRegisterActionPerformed);

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(255, 51, 102));
        lblTitle.setText("ĐĂNG NHẬP");
        lblTitle.setToolTipText("");

        jLabel2.setBackground(new java.awt.Color(255, 0, 153));
        jLabel2.setFont(new java.awt.Font("Berlin Sans FB Demi", 1, 36)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 51, 102));
        jLabel2.setText("Stays Rentals Vietnam");
        jLabel2.setToolTipText("");
        jLabel2.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel3.setText("Email/Số điện thoại ");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel4.setText("Mật khẩu ");

        btnForgotPassword.setText("Quên mật khẩu ?");
        btnForgotPassword.addActionListener(this::btnForgotPasswordActionPerformed);

        javax.swing.GroupLayout lblLogoLayout = new javax.swing.GroupLayout(lblLogo);
        lblLogo.setLayout(lblLogoLayout);
        lblLogoLayout.setHorizontalGroup(
            lblLogoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(lblLogoLayout.createSequentialGroup()
                .addGroup(lblLogoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(lblLogoLayout.createSequentialGroup()
                        .addGap(70, 70, 70)
                        .addGroup(lblLogoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                            .addComponent(btnOpenRegister)
                            .addComponent(btnLogin, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(lblLogoLayout.createSequentialGroup()
                        .addGap(70, 70, 70)
                        .addComponent(jLabel3))
                    .addGroup(lblLogoLayout.createSequentialGroup()
                        .addGap(70, 70, 70)
                        .addComponent(jLabel4))
                    .addGroup(lblLogoLayout.createSequentialGroup()
                        .addGap(183, 183, 183)
                        .addComponent(jLabel1))
                    .addGroup(lblLogoLayout.createSequentialGroup()
                        .addGap(43, 43, 43)
                        .addGroup(lblLogoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                            .addComponent(lblTitle)
                            .addComponent(jLabel2)
                            .addComponent(txtLogin, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtPassword, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(57, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, lblLogoLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnForgotPassword)
                .addGap(71, 71, 71))
        );
        lblLogoLayout.setVerticalGroup(
            lblLogoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(lblLogoLayout.createSequentialGroup()
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addComponent(jLabel2)
                .addGap(35, 35, 35)
                .addComponent(lblTitle)
                .addGap(32, 32, 32)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtLogin, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel4)
                .addGap(5, 5, 5)
                .addComponent(txtPassword, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnForgotPassword, javax.swing.GroupLayout.PREFERRED_SIZE, 19, Short.MAX_VALUE)
                .addGap(16, 16, 16)
                .addComponent(btnLogin, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnOpenRegister)
                .addContainerGap(41, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblLogo, javax.swing.GroupLayout.DEFAULT_SIZE, 458, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblLogo, javax.swing.GroupLayout.DEFAULT_SIZE, 463, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtLoginActionPerformed
        
    }//GEN-LAST:event_txtLoginActionPerformed

    private void btnLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoginActionPerformed
        String account = txtLogin.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (account.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ email/SĐT và mật khẩu!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        AuthService auth = new AuthService();
        NguoiDung user = auth.login(account, pass);

        if (user != null) {
            JOptionPane.showMessageDialog(this, "Xin chào " + user.getHoTen() + " (" + user.getVaiTro() + ")");
            // Sau này mở Dashboard theo user.getVaiTro() rồi đóng form hiện tại:
            // this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Sai email/SĐT hoặc mật khẩu!", "Lỗi đăng nhập", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnLoginActionPerformed

    private void btnForgotPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnForgotPasswordActionPerformed
        new ForgotPasswordForm().setVisible(true);
    }//GEN-LAST:event_btnForgotPasswordActionPerformed

    private void btnOpenRegisterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOpenRegisterActionPerformed
        new RegisterForm().setVisible(true);
    }//GEN-LAST:event_btnOpenRegisterActionPerformed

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
        com.formdev.flatlaf.FlatLightLaf.setup();
        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new LoginForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnForgotPassword;
    private javax.swing.JButton btnLogin;
    private javax.swing.JButton btnOpenRegister;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel lblLogo;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JTextField txtLogin;
    private javax.swing.JPasswordField txtPassword;
    // End of variables declaration//GEN-END:variables
}
