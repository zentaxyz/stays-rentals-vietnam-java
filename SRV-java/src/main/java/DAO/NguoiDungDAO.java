/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

import config.DBConnect;
import model.NguoiDung;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
/**
 *
 * @author Lenovo
 */
public class NguoiDungDAO {
        // Kiểm tra trùng Email hoặc Số điện thoại
    public boolean existsByEmailOrPhone(String email, String soDienThoai) {
        String sql = "SELECT 1 FROM NguoiDung WHERE email = ? OR so_dien_thoai = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, soDienThoai);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

        // Tìm người dùng bằng Email hoặc Số điện thoại (dùng cho Đăng nhập / Đổi mật khẩu / Quên mật khẩu)
    public NguoiDung findByEmailOrPhone(String account) {
        String sql = "SELECT * FROM NguoiDung WHERE (email = ? OR so_dien_thoai = ?) AND dang_hoat_dong = 1";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, account);
            ps.setString(2, account);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new NguoiDung(
                        rs.getInt("ma_nguoi_dung"),
                        rs.getString("ho_ten"),
                        rs.getString("email"),
                        rs.getString("mat_khau_hash"),
                        rs.getString("so_dien_thoai"),
                        rs.getString("vai_tro")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    // Thêm người dùng mới (dùng cho Đăng ký)
    public boolean insert(NguoiDung nd) {
     String sql = "INSERT INTO NguoiDung (ho_ten, email, mat_khau_hash, so_dien_thoai, vai_tro, dang_hoat_dong, ngay_tao) "
                + "VALUES (?, ?, ?, ?, ?,1,GETDATE())";
     try (Connection conn = DBConnect.getConnection();
          PreparedStatement ps = conn.prepareStatement(sql)) {
         ps.setString(1, nd.getHoTen());
         ps.setString(2, nd.getEmail());
         ps.setString(3, nd.getMatKhau()); // Đã băm BCrypt từ AuthService
         ps.setString(4, nd.getSoDienThoai());
         ps.setString(5, nd.getVaiTro());
         return ps.executeUpdate() > 0;
     } catch (SQLException e) {
         e.printStackTrace();
     }
     return false;
    }
    
    // Cập nhật mật khẩu
    public boolean updatePassword(int maNguoiDung, String newHashedPassword) {
    String sql = "UPDATE NguoiDung SET mat_khau_hash = ? WHERE ma_nguoi_dung = ?";
    try (Connection conn = DBConnect.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, newHashedPassword);
        ps.setInt(2, maNguoiDung);
        return ps.executeUpdate() > 0;
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return false;
    }
    
    public NguoiDung findById(int maNguoiDung) {
        String sql = "SELECT ma_nguoi_dung, ho_ten, email, mat_khau_hash, so_dien_thoai, vai_tro "
                   + "FROM NguoiDung WHERE ma_nguoi_dung = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maNguoiDung);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new NguoiDung(
                        rs.getInt("ma_nguoi_dung"),
                        rs.getString("ho_ten"),
                        rs.getString("email"),
                        rs.getString("mat_khau_hash"),
                        rs.getString("so_dien_thoai"),
                        rs.getString("vai_tro")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

}
