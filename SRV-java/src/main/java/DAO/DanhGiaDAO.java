package DAO;

import config.DBConnect;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DanhGiaDAO {

    public static class ReviewItem {

        public final String tenNguoiDung;
        public final int soSao;
        public final String binhLuan;
        public final String ngayTao;

        public ReviewItem(String tenNguoiDung, int soSao, String binhLuan, String ngayTao) {
            this.tenNguoiDung = tenNguoiDung;
            this.soSao = soSao;
            this.binhLuan = binhLuan;
            this.ngayTao = ngayTao;
        }
    }

    public List<ReviewItem> findByPhong(int maPhong) {
        List<ReviewItem> list = new ArrayList<>();
        String sql = "SELECT TOP 20 nd.ho_ten, dg.so_sao, dg.binh_luan, "
                + "CONVERT(varchar(10), dg.ngay_tao, 103) AS ngay_tao "
                + "FROM dbo.DanhGia dg "
                + "JOIN dbo.NguoiDung nd ON dg.ma_khach = nd.ma_nguoi_dung "
                + "WHERE dg.ma_phong = ? "
                + "ORDER BY dg.ma_danh_gia DESC";
        try (Connection conn = DBConnect.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maPhong);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ReviewItem(
                            rs.getString("ho_ten"),
                            rs.getInt("so_sao"),
                            rs.getString("binh_luan"),
                            rs.getString("ngay_tao")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Tìm 1 đơn đặt phòng hợp lệ (DA_XAC_NHAN / HOAN_THANH) của khách cho phòng
     * này mà chưa từng đánh giá. Trả về ma_dat_phong, hoặc null nếu không đủ
     * điều kiện.
     */
    public Integer timMaDatPhongCoTheDanhGia(int maKhach, int maPhong) {
        String sql = "SELECT TOP 1 dp.ma_dat_phong "
                + "FROM dbo.DatPhong dp "
                + "WHERE dp.ma_khach = ? AND dp.ma_phong = ? "
                + "AND dp.trang_thai = 'DA_THANH_TOAN' "
                + "AND EXISTS (SELECT 1 FROM dbo.ThanhToan tt WHERE tt.ma_dat_phong = dp.ma_dat_phong AND tt.trang_thai = 'DA_THANH_TOAN') "
                + "AND NOT EXISTS (SELECT 1 FROM dbo.DanhGia dg WHERE dg.ma_dat_phong = dp.ma_dat_phong) "
                + "ORDER BY dp.ma_dat_phong DESC";
        try (Connection conn = DBConnect.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maKhach);
            ps.setInt(2, maPhong);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("ma_dat_phong");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean insert(int maDatPhong, int maPhong, int maKhach, int soSao, String binhLuan) {
        String sql = "INSERT INTO dbo.DanhGia (ma_dat_phong, ma_phong, ma_khach, so_sao, binh_luan, ngay_tao) "
                + "VALUES (?, ?, ?, ?, ?, SYSDATETIME())";
        try (Connection conn = DBConnect.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maDatPhong);
            ps.setInt(2, maPhong);
            ps.setInt(3, maKhach);
            ps.setInt(4, soSao);
            ps.setString(5, binhLuan);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean daDanhGiaDon(int maDatPhong) {
        String sql = "SELECT COUNT(1) FROM dbo.DanhGia WHERE ma_dat_phong = ?";
        // TODO 1: Mở Connection + PreparedStatement + ResultSet (y hệt daThanhToanThanhCong ở ThanhToanDAO)
        //         return rs.next() && rs.getInt(1) > 0;
        try (Connection conn = DBConnect.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setInt(1, maDatPhong);
            try(ResultSet rs = ps.executeQuery()){
                return rs.next() && rs.getInt(1) > 0;    
            }
        }catch(SQLException e){
            e.printStackTrace();
        }   
        return false;
    }

    public boolean donCoTheDanhGia(int maDatPhong) {
        String sql = """
        SELECT COUNT(1)
        FROM dbo.DatPhong dp
        WHERE dp.ma_dat_phong = ?
          AND dp.trang_thai = 'DA_THANH_TOAN'
          AND EXISTS (
              SELECT 1 FROM dbo.ThanhToan tt
              WHERE tt.ma_dat_phong = dp.ma_dat_phong AND tt.trang_thai = 'DA_THANH_TOAN'
          )
          AND NOT EXISTS (
              SELECT 1 FROM dbo.DanhGia dg
              WHERE dg.ma_dat_phong = dp.ma_dat_phong
          )
        """;
        // TODO 2: Tương tự TODO 1 -> return rs.next() && rs.getInt(1) > 0;
        try (Connection conn = DBConnect.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setInt(1, maDatPhong);
            try(ResultSet rs = ps.executeQuery()){
                return rs.next() && rs.getInt(1) > 0;    
            }
        }catch(SQLException e){
            e.printStackTrace();
        }
        return false;
    }
}
