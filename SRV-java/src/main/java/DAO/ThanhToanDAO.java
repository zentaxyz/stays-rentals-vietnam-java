/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

/**
 *
 * @author JackM
 */
import config.DBConnect;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import model.DatPhong;
import model.NhatKyHeThong;
import model.ThanhToan;

public class ThanhToanDAO {

    private final NhatKyHeThongDAO nhatKyDAO = new NhatKyHeThongDAO();

    // Hàm 1: Kiểm tra đơn đặt phòng đã thanh toán thành công trước đó chưa
    public boolean daThanhToanThanhCong(int maDatPhong) {
        String sql = """
            SELECT COUNT(1)
            FROM dbo.ThanhToan
            WHERE ma_dat_phong = ? AND trang_thai = 'DA_THANH_TOAN'
            """;
        try (Connection conn = DBConnect.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maDatPhong);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Hàm 2: Thực hiện thanh toán + cập nhật đơn + ghi log trong 1 Transaction
    public boolean thucHienThanhToan(ThanhToan tt, NhatKyHeThong log) {
        String sqlInsertTT = """
            INSERT INTO dbo.ThanhToan (
                ma_dat_phong, so_tien, phuong_thuc, trang_thai, ma_giao_dich, ngay_thanh_toan, ngay_tao
            )
            VALUES (?, ?, ?, 'DA_THANH_TOAN', ?, SYSDATETIME(), SYSDATETIME())
            """;

        String sqlUpdateDP = """
            UPDATE dbo.DatPhong
            SET trang_thai = 'DA_THANH_TOAN',
                ngay_cap_nhat = SYSDATETIME()
            WHERE ma_dat_phong = ? AND trang_thai = 'CHO_DUYET'
            """;

        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            conn.setAutoCommit(false);

            // Bước 1: INSERT vào dbo.ThanhToan và lấy lại ma_thanh_toan
            try (PreparedStatement psTT = conn.prepareStatement(sqlInsertTT, Statement.RETURN_GENERATED_KEYS)) {
                psTT.setInt(1, tt.getMaDatPhong());
                psTT.setBigDecimal(2, tt.getSoTien());
                psTT.setString(3, tt.getPhuongThuc());
                psTT.setString(4, tt.getMaGiaoDich());
                psTT.executeUpdate();
                try (ResultSet rs = psTT.getGeneratedKeys()) {
                    if (rs.next()) {
                        tt.setMaThanhToan(rs.getInt(1));
                    }
                }
            }

            // Bước 2: Cập nhật trạng thái đơn DatPhong -> DA_THANH_TOAN
            try (PreparedStatement psDP = conn.prepareStatement(sqlUpdateDP)) {
                psDP.setInt(1, tt.getMaDatPhong());
                int updated = psDP.executeUpdate();
                if (updated == 0) {
                    conn.rollback();
                    return false;
                }
            }

            // Bước 3: Ghi log vào NhatKyHeThong (dùng chung conn!)
            if (log != null) {
                nhatKyDAO.insert(conn, log);
            }
            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();

                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            if(conn != null){
                try{
                    conn.setAutoCommit(true);
                    conn.close();
                }catch(SQLException ex){
                    ex.printStackTrace();
                }
            }
        }
    }

    /**
     * Transaction đặt phòng + thanh toán :
     * 1. INSERT dbo.DatPhong (trang_thai = 'CHO_DUYET') -> lấy ma_dat_phong
     * 2. UPDATE dbo.KhuyenMai (nếu có mã khuyến mãi)
     * 3. INSERT dbo.ThanhToan (trang_thai = 'DA_THANH_TOAN')
     * 4. INSERT dbo.NhatKyHeThong
     */
    public boolean datPhongVaThanhToan(DatPhong dp, ThanhToan tt, NhatKyHeThong log) {
        String sqlInsertDP = """
            INSERT INTO dbo.DatPhong (
                ma_phong, ma_khach, ngay_nhan_phong, ngay_tra_phong,
                so_khach, tong_tien, so_tien_giam, ma_khuyen_mai, trang_thai, ghi_chu, ngay_tao
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'CHO_DUYET', ?, SYSDATETIME())
            """;

        String sqlTangKM = """
            UPDATE dbo.KhuyenMai
            SET so_luot_da_dung = COALESCE(so_luot_da_dung, 0) + 1
            WHERE ma_khuyen_mai = ?
            """;

        String sqlInsertTT = """
            INSERT INTO dbo.ThanhToan (
                ma_dat_phong, so_tien, phuong_thuc, trang_thai, ma_giao_dich, ngay_thanh_toan, ngay_tao
            )
            VALUES (?, ?, ?, 'DA_THANH_TOAN', ?, SYSDATETIME(), SYSDATETIME())
            """;

        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            conn.setAutoCommit(false);

            // 1. Lưu DatPhong với trạng thái CHO_DUYET
            try (PreparedStatement psDP = conn.prepareStatement(sqlInsertDP, Statement.RETURN_GENERATED_KEYS)) {
                psDP.setInt(1, dp.getMaPhong());
                psDP.setInt(2, dp.getMaKhach());
                psDP.setDate(3, Date.valueOf(dp.getNgayNhanPhong()));
                psDP.setDate(4, Date.valueOf(dp.getNgayTraPhong()));
                psDP.setInt(5, dp.getSoKhach());
                psDP.setBigDecimal(6, dp.getTongTien());
                psDP.setBigDecimal(7, dp.getSoTienGiam() != null ? dp.getSoTienGiam() : java.math.BigDecimal.ZERO);
                if (dp.getMaKhuyenMai() != null) {
                    psDP.setInt(8, dp.getMaKhuyenMai());
                } else {
                    psDP.setNull(8, Types.INTEGER);
                }
                psDP.setString(9, dp.getGhiChu());
                psDP.executeUpdate();

                try (ResultSet rs = psDP.getGeneratedKeys()) {
                    if (rs.next()) {
                        int maDP = rs.getInt(1);
                        dp.setMaDatPhong(maDP);
                        tt.setMaDatPhong(maDP);
                    } else {
                        conn.rollback();
                        return false;
                    }
                }
            }

            // 2. Tăng lượt sử dụng mã khuyến mãi (nếu có)
            if (dp.getMaKhuyenMai() != null) {
                try (PreparedStatement psKM = conn.prepareStatement(sqlTangKM)) {
                    psKM.setInt(1, dp.getMaKhuyenMai());
                    psKM.executeUpdate();
                }
            }

            // 3. Lưu ThanhToan với trạng thái DA_THANH_TOAN
            try (PreparedStatement psTT = conn.prepareStatement(sqlInsertTT, Statement.RETURN_GENERATED_KEYS)) {
                psTT.setInt(1, tt.getMaDatPhong());
                psTT.setBigDecimal(2, tt.getSoTien());
                psTT.setString(3, tt.getPhuongThuc());
                psTT.setString(4, tt.getMaGiaoDich());
                psTT.executeUpdate();

                try (ResultSet rs = psTT.getGeneratedKeys()) {
                    if (rs.next()) {
                        tt.setMaThanhToan(rs.getInt(1));
                    }
                }
            }

            // 4. Ghi log NhatKyHeThong
            if (log != null) {
                log.setMaDoiTuong(dp.getMaDatPhong());
                log.setChiTiet("Đặt & thanh toán đơn #" + dp.getMaDatPhong()
                        + " qua " + tt.getPhuongThuc() + ", mã GD: " + tt.getMaGiaoDich());
                nhatKyDAO.insert(conn, log);
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }
}
