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
import java.time.format.DateTimeFormatter;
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
import model.HostBookingModel;
import model.NguoiDung;
import service.HostBookingService;

/**
 *
 * @author Arisu
 */
public class HostBookingsPanel extends javax.swing.JPanel {

    private final HostBookingService bookingService = new HostBookingService();
    private final NumberFormat moneyFmt = NumberFormat.getNumberInstance(Locale.of("vi", "VN"));
    private final DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private NguoiDung currentUser;
    private List<HostBookingModel> currentBookings = new ArrayList<>();

    private JLabel lblTotal;
    private JLabel lblPending;
    private JLabel lblConfirmed;
    private JLabel lblCompleted;

    /**
     * Creates new form HostBookingsPanel
     */
    public HostBookingsPanel() {
        this(null);
    }

    /**
     * Constructor chính khi gắn vào MainDashboard (truyền user đang đăng nhập)
     */
    public HostBookingsPanel(NguoiDung currentUser) {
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

        // Sửa model comboBox (bỏ dấu cách thừa ở "Hoàn tất " & bỏ dòng trắng)
        jComboBox1.setModel(new DefaultComboBoxModel<>(new String[]{
            "Tất cả", "Chờ duyệt", "Đã xác nhận", "Hoàn tất", "Đã hủy / Từ chối"
        }));

        // Gắn lại model bảng không cho sửa bất kỳ cột nào (fix 2 cột cuối Editable=true)
        tblBookings.setModel(new DefaultTableModel(
                new Object[][]{},
                new String[]{
                    "Mã đơn", "Phòng", "Khách hàng", "SĐT",
                    "Nhận phòng", "Trả phòng", "Số đêm", "Tổng tiền", "Mã KM", "Trạng thái"
                }
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblBookings.setRowHeight(34);
        tblBookings.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblBookings.getTableHeader().setReorderingAllowed(false);

        // Gắn 4 nhãn số KPI vào bên trong các card
        lblTotal = attachKpiNumber(cardTotal, jLabel3, new Color(17, 24, 39));
        lblPending = attachKpiNumber(cardPending, jLabel4, new Color(180, 83, 9));
        lblConfirmed = attachKpiNumber(cardConfirmed, jLabel5, new Color(29, 78, 216));
        lblCompleted = attachKpiNumber(cardCompleted, jLabel6, new Color(5, 150, 105));

        // Style FlatLaf
        String flat = FlatClientProperties.STYLE;
        cardTotal.putClientProperty(flat, "arc: 12; background: #FFFFFF; border: 1,1,1,1,#E5E7EB,1,12");
        cardPending.putClientProperty(flat, "arc: 12; background: #FFFBEB; border: 1,1,1,1,#FCD34D,1,12");
        cardConfirmed.putClientProperty(flat, "arc: 12; background: #EFF6FF; border: 1,1,1,1,#BFDBFE,1,12");
        cardCompleted.putClientProperty(flat, "arc: 12; background: #ECFDF5; border: 1,1,1,1,#A7F3D0,1,12");
        cardMain.putClientProperty(flat, "arc: 14; background: #FFFFFF; border: 1,1,1,1,#E5E7EB,1,14");

        txtSearch.putClientProperty("JTextField.placeholderText", "Tìm mã đơn, phòng, khách...");
        txtSearch.putClientProperty(flat, "arc: 8");
        btnPromo.putClientProperty(flat, "arc: 8; background: #E11D48; hoverBackground: #BE123C; foreground: #FFFFFF; borderWidth: 0; focusWidth: 0; font: bold");
        btnApprove.putClientProperty(flat, "arc: 8; background: #ECFDF5; foreground: #047857; borderColor: #A7F3D0; focusWidth: 0; font: bold");
        btnReject.putClientProperty(flat, "arc: 8; background: #FFF1F2; foreground: #E11D48; borderColor: #FECDD3; focusWidth: 0; font: bold");
        btnComplete.putClientProperty(flat, "arc: 8; background: #FFFFFF; foreground: #374151; focusWidth: 0");

        // Gắn sự kiện nút & bộ lọc
        btnPromo.addActionListener(e -> openPromoDialog());
        btnApprove.addActionListener(e -> approveSelectedBooking());
        btnReject.addActionListener(e -> rejectSelectedBooking());
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            jComboBox1.setSelectedIndex(0);
            loadData();
        });
        jComboBox1.addActionListener(e -> loadData());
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
        String status = jComboBox1.getSelectedItem() == null ? "Tất cả" : jComboBox1.getSelectedItem().toString().trim();

        try {
            currentBookings = bookingService.getBookingsByHost(currentUser.getMaNguoiDung(), keyword, status);
            DefaultTableModel model = (DefaultTableModel) tblBookings.getModel();
            model.setRowCount(0);
            for (HostBookingModel b : currentBookings) {
                String nhan = b.getNgayNhanPhong() == null ? "" : b.getNgayNhanPhong().format(dateFmt);
                String tra = b.getNgayTraPhong() == null ? "" : b.getNgayTraPhong().format(dateFmt);
                String tien = b.getTongTien() == null ? "0 đ" : moneyFmt.format(b.getTongTien()) + " đ";
                String maKm = (b.getMaGiamGia() == null || b.getMaGiamGia().isBlank()) ? "-" : b.getMaGiamGia();
                model.addRow(new Object[]{
                    b.getMaDatPhong(),
                    b.getTenPhong(),
                    b.getTenKhach(),
                    b.getSdtKhach() == null ? "" : b.getSdtKhach(),
                    nhan,
                    tra,
                    b.getSoDem(),
                    tien,
                    maKm,
                    HostBookingService.formatTrangThai(b.getTrangThaiDon())
                });
            }
            updateKpi();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi tải danh sách đơn đặt phòng: " + ex.getMessage());
        }
    }

    private void updateKpi() {
        try {
            int[] kpi = bookingService.getKpiByHost(currentUser.getMaNguoiDung());
            lblTotal.setText(String.valueOf(kpi[0]));
            lblPending.setText(String.valueOf(kpi[1]));
            lblConfirmed.setText(String.valueOf(kpi[2]));
            lblCompleted.setText(String.valueOf(kpi[3]));
        } catch (SQLException ex) {
            // Bỏ qua lỗi KPI phụ nếu danh sách chính đã báo lỗi
        }
    }

    private HostBookingModel getSelectedBooking() {
        int row = tblBookings.getSelectedRow();
        if (row < 0 || row >= currentBookings.size()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một đơn đặt phòng trong bảng.");
            return null;
        }
        return currentBookings.get(row);
    }

    private void approveSelectedBooking() {
        HostBookingModel b = getSelectedBooking();
        if (b == null) {
            return;
        }
        int cf = JOptionPane.showConfirmDialog(
                this,
                "Duyệt đơn #" + b.getMaDatPhong() + " của khách " + b.getTenKhach() + "?",
                "Xác nhận duyệt đơn",
                JOptionPane.YES_NO_OPTION
        );
        if (cf != JOptionPane.YES_OPTION) {
            return;
        }
        String res = bookingService.duyetDon(b, currentUser.getMaNguoiDung());
        if ("OK".equals(res)) {
            JOptionPane.showMessageDialog(this, "Đã duyệt đơn thành công!");
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, res, "Không duyệt được", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void rejectSelectedBooking() {
        HostBookingModel b = getSelectedBooking();
        if (b == null) {
            return;
        }
        int cf = JOptionPane.showConfirmDialog(
                this,
                "Từ chối đơn #" + b.getMaDatPhong() + " của khách " + b.getTenKhach() + "?",
                "Xác nhận từ chối",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (cf != JOptionPane.YES_OPTION) {
            return;
        }
        String res = bookingService.tuChoiDon(b, currentUser.getMaNguoiDung());
        if ("OK".equals(res)) {
            JOptionPane.showMessageDialog(this, "Đã từ chối đơn!");
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, res, "Không từ chối được", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void completeSelectedBooking() {
        HostBookingModel b = getSelectedBooking();
        if (b == null) {
            return;
        }
        int cf = JOptionPane.showConfirmDialog(
                this,
                "Đánh dấu hoàn tất đơn #" + b.getMaDatPhong() + "?",
                "Xác nhận hoàn tất",
                JOptionPane.YES_NO_OPTION
        );
        if (cf != JOptionPane.YES_OPTION) {
            return;
        }
        String res = bookingService.hoanTatDon(b, currentUser.getMaNguoiDung());
        if ("OK".equals(res)) {
            JOptionPane.showMessageDialog(this, "Đã hoàn tất đơn!");
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, res, "Không hoàn tất được", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void openPromoDialog() {
        java.awt.Window win = SwingUtilities.getWindowAncestor(this);
        Frame parent = (win instanceof Frame f) ? f : null;
        PromoDialog dlg = new PromoDialog(parent, true);
        dlg.setVisible(true);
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
        btnPromo = new javax.swing.JButton();
        pnlKpi = new javax.swing.JPanel();
        cardTotal = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        cardPending = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        cardConfirmed = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        cardCompleted = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        cardMain = new javax.swing.JPanel();
        txtSearch = new javax.swing.JTextField();
        jComboBox1 = new javax.swing.JComboBox<>();
        btnRefresh = new javax.swing.JButton();
        btnApprove = new javax.swing.JButton();
        btnReject = new javax.swing.JButton();
        btnComplete = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblBookings = new javax.swing.JTable();

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel1.setText("Đơn đặt phòng & Khuyến mãi");

        jLabel2.setText("Duyệt, từ chối, hoàn tất đơn & tạo sự kiện khuyến mãi");

        btnPromo.setBackground(new java.awt.Color(255, 51, 51));
        btnPromo.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnPromo.setForeground(new java.awt.Color(255, 255, 255));
        btnPromo.setText("Tạo khuyến mãi");

        pnlKpi.setLayout(new java.awt.GridLayout(1, 4, 12, 0));

        cardTotal.setBackground(new java.awt.Color(204, 204, 204));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel3.setText("Tổng đơn");

        javax.swing.GroupLayout cardTotalLayout = new javax.swing.GroupLayout(cardTotal);
        cardTotal.setLayout(cardTotalLayout);
        cardTotalLayout.setHorizontalGroup(
            cardTotalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardTotalLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3)
                .addContainerGap(162, Short.MAX_VALUE))
        );
        cardTotalLayout.setVerticalGroup(
            cardTotalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardTotalLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3)
                .addContainerGap(90, Short.MAX_VALUE))
        );

        pnlKpi.add(cardTotal);

        cardPending.setBackground(new java.awt.Color(255, 255, 204));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel4.setText("Đơn chờ duyệt");

        javax.swing.GroupLayout cardPendingLayout = new javax.swing.GroupLayout(cardPending);
        cardPending.setLayout(cardPendingLayout);
        cardPendingLayout.setHorizontalGroup(
            cardPendingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardPendingLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4)
                .addContainerGap(130, Short.MAX_VALUE))
        );
        cardPendingLayout.setVerticalGroup(
            cardPendingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardPendingLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4)
                .addContainerGap(90, Short.MAX_VALUE))
        );

        pnlKpi.add(cardPending);

        cardConfirmed.setBackground(new java.awt.Color(153, 255, 204));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel5.setText("Đã xác nhận");

        javax.swing.GroupLayout cardConfirmedLayout = new javax.swing.GroupLayout(cardConfirmed);
        cardConfirmed.setLayout(cardConfirmedLayout);
        cardConfirmedLayout.setHorizontalGroup(
            cardConfirmedLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardConfirmedLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5)
                .addContainerGap(146, Short.MAX_VALUE))
        );
        cardConfirmedLayout.setVerticalGroup(
            cardConfirmedLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardConfirmedLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5)
                .addContainerGap(90, Short.MAX_VALUE))
        );

        pnlKpi.add(cardConfirmed);

        cardCompleted.setBackground(new java.awt.Color(204, 255, 204));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel6.setText("Hoàn tất");

        javax.swing.GroupLayout cardCompletedLayout = new javax.swing.GroupLayout(cardCompleted);
        cardCompleted.setLayout(cardCompletedLayout);
        cardCompletedLayout.setHorizontalGroup(
            cardCompletedLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardCompletedLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6)
                .addContainerGap(167, Short.MAX_VALUE))
        );
        cardCompletedLayout.setVerticalGroup(
            cardCompletedLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardCompletedLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6)
                .addContainerGap(90, Short.MAX_VALUE))
        );

        pnlKpi.add(cardCompleted);

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Chờ duyệt", "Đã xác nhận", "Hoàn tất ", "Đã hủy / Từ chối", " " }));

        btnRefresh.setText("Làm mới");

        btnApprove.setText("Duyệt đơn");

        btnReject.setText("Từ chối");

        btnComplete.setText("Hoàn tất đơn");
        btnComplete.addActionListener(this::btnCompleteActionPerformed);

        tblBookings.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Mã đơn", "Phòng", "Khách hàng", "SDT", "Nhận phòng", "Trả phòng", "Số đêm", "Tổng tiền", "Mã KM", "Trạng thái"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, true, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblBookings);

        javax.swing.GroupLayout cardMainLayout = new javax.swing.GroupLayout(cardMain);
        cardMain.setLayout(cardMainLayout);
        cardMainLayout.setHorizontalGroup(
            cardMainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardMainLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(cardMainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addGroup(cardMainLayout.createSequentialGroup()
                        .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 337, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnRefresh)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnApprove)
                        .addGap(18, 18, 18)
                        .addComponent(btnReject)
                        .addGap(18, 18, 18)
                        .addComponent(btnComplete)))
                .addContainerGap())
        );
        cardMainLayout.setVerticalGroup(
            cardMainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardMainLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(cardMainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnApprove, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnReject, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnComplete, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 403, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(30, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(cardMain, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlKpi, javax.swing.GroupLayout.DEFAULT_SIZE, 946, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnPromo, javax.swing.GroupLayout.PREFERRED_SIZE, 158, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(126, 126, 126))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(10, 10, 10)
                        .addComponent(btnPromo, javax.swing.GroupLayout.DEFAULT_SIZE, 54, Short.MAX_VALUE)))
                .addGap(18, 18, 18)
                .addComponent(pnlKpi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(cardMain, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnCompleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCompleteActionPerformed
        completeSelectedBooking();
    }//GEN-LAST:event_btnCompleteActionPerformed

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

            JFrame f = new JFrame("Test HostBookingsPanel");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setSize(1120, 680);
            f.setLocationRelativeTo(null);
            f.setContentPane(new HostBookingsPanel(host));
            f.setVisible(true);
        });
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnApprove;
    private javax.swing.JButton btnComplete;
    private javax.swing.JButton btnPromo;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnReject;
    private javax.swing.JPanel cardCompleted;
    private javax.swing.JPanel cardConfirmed;
    private javax.swing.JPanel cardMain;
    private javax.swing.JPanel cardPending;
    private javax.swing.JPanel cardTotal;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JPanel pnlKpi;
    private javax.swing.JTable tblBookings;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
