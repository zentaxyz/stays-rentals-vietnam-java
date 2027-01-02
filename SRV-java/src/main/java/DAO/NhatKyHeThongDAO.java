/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

import config.DBConnect;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import model.NhatKyHeThong;

/**
 *
 * @author JackM
 */
public class NhatKyHeThongDAO {

    private static final String SQL_INSERT = """
        INSERT INTO dbo.NhatKyHeThong (
            ma_nguoi_dung, hanh_dong, loai_doi_tuong, ma_doi_tuong, chi_tiet, ngay_tao
        )
        VALUES (?, ?, ?, ?, ?, SYSDATETIME())
        """;

    // Hàm 1: Dùng chung Connection trong Transaction (KHÔNG đóng conn ở đây!)
    public boolean insert(Connection conn, NhatKyHeThong log) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            if (log.getMaNguoiDung() != null) {
                ps.setInt(1, log.getMaNguoiDung());
            } else {
                ps.setNull(1, Types.INTEGER);
            }

            // TODO 2: Gán ? số 2 -> log.getHanhDong()    (ps.setString)
            ps.setString(2, log.getHanhDong());
            // TODO 3: Gán ? số 3 -> log.getLoaiDoiTuong()(ps.setString)
            ps.setString(3, log.getLoaiDoiTuong());
            // TODO 4: Gán ? số 4 -> log.getMaDoiTuong()  (kiểm tra null bằng setNull)
            if (log.getMaDoiTuong() != null) {
                ps.setInt(4, log.getMaDoiTuong());
            } else {
                ps.setNull(4, Types.INTEGER);
            }
            // TODO 5: Gán ? số 5 -> log.getChiTiet()     (ps.setString)
            ps.setString(5, log.getChiTiet());
            return ps.executeUpdate() > 0;
        }
    }

    // Hàm 2: Ghi log độc lập (tự mở và tự đóng Connection)
    public boolean insert(NhatKyHeThong log) {
        try (Connection conn = DBConnect.getConnection()) {
            return insert(conn, log);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
