/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

/**
 *
 * @author HP
 */
import config.DBConnect;
import model.AdminHistoryModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AdminHistoryDAO {

    public List<AdminHistoryModel> findAll() throws SQLException {
        List<AdminHistoryModel> list = new ArrayList<>();
        String sql = "SELECT nk.ma_nhat_ky, nk.ma_nguoi_dung, nd.ho_ten AS ten_nguoi_dung, "
                   + "nk.hanh_dong, nk.loai_doi_tuong, nk.ma_doi_tuong, nk.chi_tiet, nk.ngay_tao "
                   + "FROM dbo.NhatKyHeThong nk "
                   + "LEFT JOIN dbo.NguoiDung nd ON nk.ma_nguoi_dung = nd.ma_nguoi_dung "
                   + "ORDER BY nk.ngay_tao DESC, nk.ma_nhat_ky DESC";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Integer maNguoiDung = rs.getObject("ma_nguoi_dung") != null ? rs.getInt("ma_nguoi_dung") : null;
                Integer maDoiTuong = rs.getObject("ma_doi_tuong") != null ? rs.getInt("ma_doi_tuong") : null;

                list.add(new AdminHistoryModel(
                    rs.getInt("ma_nhat_ky"),
                    maNguoiDung,
                    rs.getString("ten_nguoi_dung"),
                    rs.getString("hanh_dong"),
                    rs.getString("loai_doi_tuong"),
                    maDoiTuong,
                    rs.getString("chi_tiet"),
                    rs.getTimestamp("ngay_tao")
                ));
            }
        }
        return list;
    }
}