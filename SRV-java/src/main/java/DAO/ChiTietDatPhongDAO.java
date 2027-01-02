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
import java.sql.Timestamp;
import java.util.HashSet;
import java.util.Set;
import model.ChiTietDatPhong;

public class ChiTietDatPhongDAO {

    public ChiTietDatPhong findByMaDatPhong(int maDatPhong) {
        String sql = "SELECT * FROM dbo.vw_ChiTietDatPhong WHERE ma_dat_phong = ?";
        try (Connection conn = DBConnect.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maDatPhong);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ChiTietDatPhong ct = new ChiTietDatPhong();
                    ct.setMaDatPhong(rs.getInt("ma_dat_phong"));
                    ct.setMaPhong(rs.getInt("ma_phong"));
                    ct.setTenPhong(rs.getString("ten_phong"));
                    ct.setThanhPho(rs.getString("thanh_pho"));
                    ct.setTenChuNha(rs.getString("ten_chu_nha"));

                    Date dNhan = rs.getDate("ngay_nhan_phong");
                    if (dNhan != null) {
                        ct.setNgayNhanPhong(dNhan.toLocalDate());
                    }

                    Date dTra = rs.getDate("ngay_tra_phong");
                    if (dTra != null) {
                        ct.setNgayTraPhong(dTra.toLocalDate());
                    }

                    ct.setSoDem(rs.getInt("so_dem"));
                    ct.setSoKhach(rs.getInt("so_khach"));
                    ct.setMaGiamGia(rs.getString("ma_giam_gia"));
                    ct.setSoTienGiam(rs.getBigDecimal("so_tien_giam"));
                    ct.setTongTien(rs.getBigDecimal("tong_tien"));
                    ct.setTrangThaiDon(rs.getString("trang_thai_don"));
                    ct.setPhuongThuc(rs.getString("phuong_thuc"));
                    ct.setMaGiaoDich(rs.getString("ma_giao_dich"));
                    ct.setTrangThaiThanhToan(rs.getString("trang_thai_thanh_toan"));

                    Timestamp tsTT = rs.getTimestamp("ngay_thanh_toan");
                    if (tsTT != null) {
                        ct.setNgayThanhToan(tsTT.toLocalDateTime());
                    }
                    ct.setGhiChu(rs.getString("ghi_chu"));
                    return ct;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
