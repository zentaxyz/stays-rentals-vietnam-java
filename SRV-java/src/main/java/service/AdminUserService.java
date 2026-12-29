/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

import DAO.AdminUserDAO;
import model.AdminUserModel;
import java.sql.SQLException;
import java.util.List;

public class AdminUserService {
    private final AdminUserDAO dao = new AdminUserDAO();

    public List<AdminUserModel> getDanhSach(String keyword, String vaiTroLabel, String trangThaiLabel) throws SQLException {
        String vaiTroDB = "Tất cả";
        if ("Chủ nhà".equals(vaiTroLabel)) {
            vaiTroDB = "CHU_NHA";
        } else if ("Khách".equals(vaiTroLabel)) {
            vaiTroDB = "KHACH";
        }

        Boolean dangHoatDong = null;
        if ("Đang hoạt động".equals(trangThaiLabel)) {
            dangHoatDong = true;
        } else if ("Đã khóa".equals(trangThaiLabel)) {
            dangHoatDong = false;
        }
        return dao.findAll(keyword, vaiTroDB, dangHoatDong);
    }

    public String khoaTaiKhoan(int targetUserId, int currentAdminId) {
        if (targetUserId == currentAdminId) {
            return "Không thể tự khóa tài khoản Admin đang đăng nhập!";
        }
        try {
            return dao.updateTrangThai(targetUserId, false) ? "OK" : "Không tìm thấy tài khoản.";
        } catch (SQLException e) {
            return "Lỗi SQL: " + e.getMessage();
        }
    }

    public String moKhoaTaiKhoan(int targetUserId, int currentAdminId) {
        try {
            return dao.updateTrangThai(targetUserId, true) ? "OK" : "Không tìm thấy tài khoản.";
        } catch (SQLException e) {
            return "Lỗi SQL: " + e.getMessage();
        }
    }
}
