/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package views.UI;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import model.NguoiDung;

public class MainDashboard extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(MainDashboard.class.getName());
    private final NguoiDung currentUser;
    private BookingHistoryPanel historyPanel;
    private CardLayout cardLayout;
    private JButton[] allTabs;

    private static final String TAB_ACTIVE =
        "arc: 999; background: #FFF0F0; foreground: #E11D48; borderWidth: 0; focusWidth: 0; font: bold; margin: 6,16,6,16";
    private static final String TAB_INACTIVE =
        "arc: 999; background: null; hoverBackground: #F3F4F6; foreground: #374151; borderWidth: 0; focusWidth: 0; font: plain; margin: 6,16,6,16";

    // Constructor mặc định (để NetBeans/preview không báo lỗi)
    public MainDashboard() {
        this(null);
    }

    // Constructor chính nhận user từ LoginForm
    public MainDashboard(NguoiDung user) {
        this.currentUser = user;
        initComponents();
        initStyle();
        if (currentUser != null) {
            setupUserAndRole();
            initPages();
        }
    }

    private void initStyle() {
        setTitle("SRV — Ứng dụng đặt phòng");
        setMinimumSize(new Dimension(1024, 650));
        setLocationRelativeTo(null);

        getContentPane().setBackground(new Color(247, 247, 247));
        panelContent.setBackground(new Color(247, 247, 247));

        panelHeader.putClientProperty(FlatClientProperties.STYLE,
            "background: #FFFFFF; border: 0,0,1,0,#E5E7EB"
        );
        panelHeader.setBorder(BorderFactory.createEmptyBorder(10, 24, 10, 24));
        panelTabs.setOpaque(false);
        panelUser.setOpaque(false);

        lblRole.setOpaque(true);
        lblRole.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));

        btnLogout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogout.putClientProperty(FlatClientProperties.STYLE,
            "arc: 10; background: #FFFFFF; hoverBackground: #F3F4F6; "
          + "borderColor: #D1D5DB; focusWidth: 0; font: bold; margin: 6,14,6,14"
        );

        allTabs = new JButton[] {
            btnTabExplore, btnTabHistory,
            btnTabHostRooms, btnTabHostBookings,
            btnTabAdminStats, btnTabAdminApprove, btnTabAdminUsers, btnAdminHistory
        };
    }

    private void setupUserAndRole() {
        lblUserName.setText(currentUser.getHoTen());
        String role = currentUser.getVaiTro() != null
            ? currentUser.getVaiTro().trim().toUpperCase()
            : "GUEST";

        for (JButton btn : allTabs) {
            btn.setVisible(false);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        switch (role) {
            case "CHU_NHA":
                lblRole.setText("Chủ nhà");
                lblRole.putClientProperty(FlatClientProperties.STYLE,
                    "arc: 999; background: #FFF0F0; foreground: #E11D48; font: bold 12"
                );
                btnTabHostRooms.setVisible(true);
                btnTabHostBookings.setVisible(true);
                break;

            case "QUAN_TRI":
                lblRole.setText("Quản trị viên");
                lblRole.putClientProperty(FlatClientProperties.STYLE,
                    "arc: 999; background: #F3E8FF; foreground: #7E22CE; font: bold 12"
                );
                btnTabAdminStats.setVisible(true);
                btnTabAdminApprove.setVisible(true);
                btnTabAdminUsers.setVisible(true);
                btnAdminHistory.setVisible(true);
                break;

            default: // GUEST
                lblRole.setText("Khách thuê");
                lblRole.putClientProperty(FlatClientProperties.STYLE,
                    "arc: 999; background: #E0F2FE; foreground: #0369A1; font: bold 12"
                );
                btnTabExplore.setVisible(true);
                btnTabHistory.setVisible(true);
                break;
        }
    }

    private void initPages() {
        cardLayout = (CardLayout) panelContent.getLayout();
        panelContent.removeAll();
        String role = currentUser.getVaiTro() != null
            ? currentUser.getVaiTro().trim().toUpperCase()
            : "GUEST";

        switch (role) {
            case "CHU_NHA":
                panelContent.add(new JPanel(), "HOST_ROOMS");    // TODO: new HostRoomsPanel(currentUser)
                panelContent.add(new JPanel(), "HOST_BOOKINGS"); // TODO: new HostBookingsPanel(currentUser)
                switchTab("HOST_ROOMS", btnTabHostRooms);
                break;

            case "QUAN_TRI":
                panelContent.add(new JPanel(), "ADMIN_STATS");   // TODO: new AdminStatsPanel(currentUser)
                panelContent.add(new DuyetPhong(), "ADMIN_APPROVE");
                panelContent.add(new adminuser(), "ADMIN_USERS");
                panelContent.add(new AdminHistory(), "ADMIN_HISTORY");
                switchTab("ADMIN_APPROVE", btnTabAdminApprove);
                break;

            default: // GUEST
                GuestDashboardPanel guestDashboardPanel = new GuestDashboardPanel(currentUser);
                guestDashboardPanel.setOnBookingSuccess(() -> {
                    refreshHistoryTab();
                    switchTab("HISTORY", btnTabHistory);
                });
                panelContent.add(guestDashboardPanel, "EXPLORE");
                historyPanel = new BookingHistoryPanel();
                historyPanel.setCurrentUser(currentUser);
                panelContent.add(historyPanel, "HISTORY");
                switchTab("EXPLORE", btnTabExplore);
                break;
        }
    }

    private void switchTab(String cardName, JButton activeBtn) {
        for (JButton btn : allTabs) {
            btn.putClientProperty(FlatClientProperties.STYLE, TAB_INACTIVE);
        }
        activeBtn.putClientProperty(FlatClientProperties.STYLE, TAB_ACTIVE);
        cardLayout.show(panelContent, cardName);
        panelContent.revalidate();
        panelContent.repaint();
    }
    
    private JPanel createWhiteCard() {
        JPanel wrapper = new JPanel(new java.awt.BorderLayout());
        wrapper.setBackground(new Color(247, 247, 247));
        wrapper.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel card = new JPanel();
        card.putClientProperty(FlatClientProperties.STYLE,
            "arc: 16; background: #FFFFFF; border: 1,1,1,1,#E5E7EB,1,16"
        );
        wrapper.add(card, java.awt.BorderLayout.CENTER);
        return wrapper;
    }
    
    private void refreshHistoryTab() {
        if (historyPanel != null) {
            historyPanel.setCurrentUser(currentUser); 
        }
        panelContent.revalidate();
        panelContent.repaint();
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        panelHeader = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        panelUser = new javax.swing.JPanel();
        lblRole = new javax.swing.JLabel();
        lblUserName = new javax.swing.JLabel();
        btnLogout = new javax.swing.JButton();
        panelTabs = new javax.swing.JPanel();
        btnTabExplore = new javax.swing.JButton();
        btnTabHistory = new javax.swing.JButton();
        btnTabHostRooms = new javax.swing.JButton();
        btnTabHostBookings = new javax.swing.JButton();
        btnTabAdminStats = new javax.swing.JButton();
        btnTabAdminApprove = new javax.swing.JButton();
        btnTabAdminUsers = new javax.swing.JButton();
        btnAdminHistory = new javax.swing.JButton();
        panelContent = new javax.swing.JPanel();

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        panelHeader.setLayout(new java.awt.BorderLayout());

        lblLogo.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblLogo.setForeground(new java.awt.Color(255, 102, 153));
        lblLogo.setText("• SRV");
        panelHeader.add(lblLogo, java.awt.BorderLayout.LINE_START);

        lblRole.setText("Khách thuê");

        lblUserName.setText("Tên người dùng");

        btnLogout.setText("Đăng xuất");
        btnLogout.addActionListener(this::btnLogoutActionPerformed);

        javax.swing.GroupLayout panelUserLayout = new javax.swing.GroupLayout(panelUser);
        panelUser.setLayout(panelUserLayout);
        panelUserLayout.setHorizontalGroup(
            panelUserLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelUserLayout.createSequentialGroup()
                .addComponent(lblRole)
                .addGap(18, 18, 18)
                .addComponent(lblUserName)
                .addGap(12, 12, 12)
                .addComponent(btnLogout)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        panelUserLayout.setVerticalGroup(
            panelUserLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelUserLayout.createSequentialGroup()
                .addContainerGap(23, Short.MAX_VALUE)
                .addGroup(panelUserLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblRole)
                    .addComponent(lblUserName)
                    .addComponent(btnLogout))
                .addGap(20, 20, 20))
        );

        panelHeader.add(panelUser, java.awt.BorderLayout.LINE_END);

        panelTabs.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 8, 18));

        btnTabExplore.setText("Khám phá phòng");
        btnTabExplore.addActionListener(this::btnTabExploreActionPerformed);
        panelTabs.add(btnTabExplore);

        btnTabHistory.setText("Lịch sử đặt phòng");
        btnTabHistory.addActionListener(this::btnTabHistoryActionPerformed);
        panelTabs.add(btnTabHistory);

        btnTabHostRooms.setText("Phòng của tôi");
        btnTabHostRooms.addActionListener(this::btnTabHostRoomsActionPerformed);
        panelTabs.add(btnTabHostRooms);

        btnTabHostBookings.setText("Đơn khách đặt");
        btnTabHostBookings.addActionListener(this::btnTabHostBookingsActionPerformed);
        panelTabs.add(btnTabHostBookings);

        btnTabAdminStats.setText("Thống kê");
        btnTabAdminStats.addActionListener(this::btnTabAdminStatsActionPerformed);
        panelTabs.add(btnTabAdminStats);

        btnTabAdminApprove.setText("Duyệt phòng");
        btnTabAdminApprove.addActionListener(this::btnTabAdminApproveActionPerformed);
        panelTabs.add(btnTabAdminApprove);

        btnTabAdminUsers.setText("Tài khoản");
        btnTabAdminUsers.addActionListener(this::btnTabAdminUsersActionPerformed);
        panelTabs.add(btnTabAdminUsers);

        btnAdminHistory.setText("Nhật ký hệ thống");
        btnAdminHistory.addActionListener(this::btnAdminHistoryActionPerformed);
        panelTabs.add(btnAdminHistory);
        panelHeader.add(panelTabs, java.awt.BorderLayout.CENTER);

        getContentPane().add(panelHeader, java.awt.BorderLayout.PAGE_START);

        panelContent.setLayout(new java.awt.CardLayout());
        getContentPane().add(panelContent, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnTabExploreActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTabExploreActionPerformed
        switchTab("EXPLORE", btnTabExplore);
    }//GEN-LAST:event_btnTabExploreActionPerformed

    private void btnTabHistoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTabHistoryActionPerformed
        refreshHistoryTab();
        switchTab("HISTORY", btnTabHistory);
    }//GEN-LAST:event_btnTabHistoryActionPerformed

    private void btnTabHostRoomsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTabHostRoomsActionPerformed
        switchTab("HOST_ROOMS", btnTabHostRooms);
    }//GEN-LAST:event_btnTabHostRoomsActionPerformed

    private void btnTabHostBookingsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTabHostBookingsActionPerformed
        switchTab("HOST_BOOKINGS", btnTabHostBookings);
    }//GEN-LAST:event_btnTabHostBookingsActionPerformed

    private void btnTabAdminStatsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTabAdminStatsActionPerformed
        switchTab("ADMIN_STATS", btnTabAdminStats);
    }//GEN-LAST:event_btnTabAdminStatsActionPerformed

    private void btnTabAdminApproveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTabAdminApproveActionPerformed
        switchTab("ADMIN_APPROVE", btnTabAdminApprove);
    }//GEN-LAST:event_btnTabAdminApproveActionPerformed

    private void btnTabAdminUsersActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTabAdminUsersActionPerformed
        switchTab("ADMIN_USERS", btnTabAdminUsers);
    }//GEN-LAST:event_btnTabAdminUsersActionPerformed

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        int confirm = JOptionPane.showConfirmDialog(
            this, "Bạn có chắc muốn đăng xuất?", "Đăng xuất", JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            new LoginForm().setVisible(true);
            this.dispose();
        }
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void btnAdminHistoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdminHistoryActionPerformed
        switchTab("ADMIN_HISTORY", btnAdminHistory);
    }//GEN-LAST:event_btnAdminHistoryActionPerformed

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

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new MainDashboard().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdminHistory;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnTabAdminApprove;
    private javax.swing.JButton btnTabAdminStats;
    private javax.swing.JButton btnTabAdminUsers;
    private javax.swing.JButton btnTabExplore;
    private javax.swing.JButton btnTabHistory;
    private javax.swing.JButton btnTabHostBookings;
    private javax.swing.JButton btnTabHostRooms;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblUserName;
    private javax.swing.JPanel panelContent;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelTabs;
    private javax.swing.JPanel panelUser;
    // End of variables declaration//GEN-END:variables
}
