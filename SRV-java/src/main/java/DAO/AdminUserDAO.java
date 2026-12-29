/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

import config.DBConnect;
import model.AdminUserModel;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AdminUserDAO {

   public List<AdminUserModel> findAll(String keyword, String vaiTro, Boolean dangHoatDong) throws SQLException {
    List<AdminUserModel> list = new ArrayList<>();
    StringBuilder sql = new StringBuilder(
        "SELECT ma_nguoi_dung, ho_ten, email, mat_khau_hash, so_dien_thoai, vai_tro, dang_hoat_dong, ngay_tao " +
        "FROM dbo.NguoiDung WHERE vai_tro <> 'QUAN_TRI' "
    );
    List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (ho_ten LIKE ? OR email LIKE ? OR so_dien_thoai LIKE ?) ");
            String kw = "%" + keyword.trim() + "%";
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
        if (vaiTro != null && !vaiTro.equals("Tất cả")) {
            sql.append("AND vai_tro = ? ");
            params.add(vaiTro);
        }
        if (dangHoatDong != null) {
            sql.append("AND dang_hoat_dong = ? ");
            params.add(dangHoatDong);
        }
        sql.append("ORDER BY ma_nguoi_dung DESC");

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new AdminUserModel(
                        rs.getInt("ma_nguoi_dung"),
                        rs.getString("ho_ten"),
                        rs.getString("email"),
                        rs.getString("mat_khau_hash"),
                        rs.getString("so_dien_thoai"),
                        rs.getString("vai_tro"),
                        rs.getBoolean("dang_hoat_dong"),
                        rs.getTimestamp("ngay_tao")
                    ));
                }
            }
        }
        return list;
    }

    public boolean updateTrangThai(int maNguoiDung, boolean dangHoatDong) throws SQLException {
        String sql = "UPDATE dbo.NguoiDung SET dang_hoat_dong = ? WHERE ma_nguoi_dung = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, dangHoatDong);
            ps.setInt(2, maNguoiDung);
            return ps.executeUpdate() > 0;
        }
    }
}