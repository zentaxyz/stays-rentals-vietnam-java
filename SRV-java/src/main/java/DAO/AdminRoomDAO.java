/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;
import config.DBConnect;
import model.AdminRoomModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author HP
 */
public class AdminRoomDAO {
    public List<AdminRoomModel> findAll(String keyword, String trangThai) throws SQLException {
        List<AdminRoomModel> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT p.ma_phong, p.ma_chu_nha, nd.ho_ten AS ten_chu_nha, p.tieu_de, p.mo_ta, " +
            "p.dia_chi, p.thanh_pho, p.gia_moi_dem, p.so_khach_toi_da, p.duong_dan_anh, " +
            "p.trang_thai, p.ngay_tao, p.ngay_cap_nhat " +
            "FROM dbo.Phong p " +
            "LEFT JOIN dbo.NguoiDung nd ON p.ma_chu_nha = nd.ma_nguoi_dung " +
            "WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (p.tieu_de LIKE ? OR p.dia_chi LIKE ? OR p.thanh_pho LIKE ? OR nd.ho_ten LIKE ?) ");
            String kw = "%" + keyword.trim() + "%";
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }

        if (trangThai != null && !trangThai.equals("Tất cả")) {
            sql.append("AND p.trang_thai = ? ");
            params.add(trangThai);
        }

        sql.append("ORDER BY p.ma_phong DESC");

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new AdminRoomModel(
                        rs.getInt("ma_phong"),
                        rs.getInt("ma_chu_nha"),
                        rs.getString("ten_chu_nha"),
                        rs.getString("tieu_de"),
                        rs.getString("mo_ta"),
                        rs.getString("dia_chi"),
                        rs.getString("thanh_pho"),
                        rs.getBigDecimal("gia_moi_dem"),
                        rs.getInt("so_khach_toi_da"),
                        rs.getString("duong_dan_anh"),
                        rs.getString("trang_thai"),
                        rs.getTimestamp("ngay_tao"),
                        rs.getTimestamp("ngay_cap_nhat")
                    ));
                }
            }
        }
        return list;
    }

    public boolean updateTrangThai(int maPhong, String trangThaiMoi) throws SQLException {
        String sql = "UPDATE dbo.Phong SET trang_thai = ?, ngay_cap_nhat = GETDATE() WHERE ma_phong = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trangThaiMoi);
            ps.setInt(2, maPhong);
            return ps.executeUpdate() > 0;
        }
    }
}