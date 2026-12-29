/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

/**
 *
 * @author HP
 */
import DAO.AdminRoomDAO;
import model.AdminRoomModel;
import java.sql.SQLException;
import java.util.List;

public class AdminRoomService {
    private final AdminRoomDAO dao = new AdminRoomDAO();

    public List<AdminRoomModel> getDanhSach(String keyword, String trangThaiLabel) throws SQLException {
        String statusDB = "Tất cả";
        if ("Chờ duyệt".equals(trangThaiLabel)) {
            statusDB = "CHO_DUYET";
        } else if ("Đã duyệt".equals(trangThaiLabel)) {
            statusDB = "DA_DUYET";
        } else if ("Từ chối".equals(trangThaiLabel)) {
            statusDB = "TU_CHOI";
        } else if ("Đã ẩn".equals(trangThaiLabel)) {
            statusDB = "DA_AN";
        }

        return dao.findAll(keyword, statusDB);
    }

    public String capNhatTrangThai(int maPhong, String trangThaiMoi) {
        try {
            return dao.updateTrangThai(maPhong, trangThaiMoi) ? "OK" : "Không tìm thấy phòng.";
        } catch (SQLException e) {
            return "Lỗi SQL: " + e.getMessage();
        }
    }
}