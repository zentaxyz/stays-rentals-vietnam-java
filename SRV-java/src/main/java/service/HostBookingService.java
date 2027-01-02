package service;

import DAO.HostBookingDAO;
import java.sql.SQLException;
import java.util.List;
import model.HostBookingModel;

public class HostBookingService {

    private final HostBookingDAO dao = new HostBookingDAO();

    public List<HostBookingModel> getBookingsByHost(int maChuNha, String keyword, String statusLabel) throws SQLException {
        String db = switch (statusLabel == null ? "Tất cả" : statusLabel) {
            case "Chờ duyệt" ->
                "CHO_DUYET";
            case "Đã xác nhận", "Hoàn tất", "Đã thanh toán" ->
                "DA_THANH_TOAN";
            case "Đã hủy / Từ chối" ->
                "DA_HUY";
            default ->
                "Tất cả";
        };
        return dao.findByHost(maChuNha, keyword, db);
    }

    public int[] getKpiByHost(int maChuNha) throws SQLException {
        return dao.getKpiByHost(maChuNha);
    }

    public String duyetDon(HostBookingModel b, int maChuNha) {
        if (!"CHO_DUYET".equals(b.getTrangThaiDon())) {
            return "Chỉ duyệt được đơn Chờ duyệt.";
        }
        try {
            if (dao.hasOverlapConfirmed(b.getMaPhong(), b.getMaDatPhong(), b.getNgayNhanPhong(), b.getNgayTraPhong())) {
                return "Trùng lịch với một đơn đã xác nhận khác!";
            }
            return dao.updateTrangThai(b.getMaDatPhong(), maChuNha, "DA_THANH_TOAN") ? "OK" : "Không cập nhật được.";
        } catch (SQLException e) {
            return "Lỗi SQL: " + e.getMessage();
        }
    }

    public String tuChoiDon(HostBookingModel b, int maChuNha) {
        if (!"CHO_DUYET".equals(b.getTrangThaiDon())) {
            return "Chỉ từ chối được đơn Chờ duyệt.";
        }
        try {
            return dao.updateTrangThai(b.getMaDatPhong(), maChuNha, "DA_HUY") ? "OK" : "Không cập nhật được.";
        } catch (SQLException e) {
            return "Lỗi SQL: " + e.getMessage();
        }
    }

    public String hoanTatDon(HostBookingModel b, int maChuNha) {
        if ("DA_THANH_TOAN".equals(b.getTrangThaiDon())) {
            return "Đơn này đã được duyệt / thanh toán.";
        }
        if (!"CHO_DUYET".equals(b.getTrangThaiDon())) {
            return "Chỉ hoàn tất được đơn Chờ duyệt.";
        }
        try {
            return dao.updateTrangThai(b.getMaDatPhong(), maChuNha, "DA_THANH_TOAN") ? "OK" : "Không cập nhật được.";
        } catch (SQLException e) {
            return "Lỗi SQL: " + e.getMessage();
        }
    }

    public static String formatTrangThai(String s) {
        return switch (s == null ? "" : s) {
            case "CHO_DUYET" ->
                "Chờ duyệt";
            case "DA_THANH_TOAN" ->
                "Đã duyệt / Thanh toán";
            case "DA_HUY" ->
                "Đã hủy / Từ chối";
            default ->
                s == null ? "" : s;
        };
    }
}
