package service;

import DAO.HostRoomDAO;
import java.io.*;
import java.math.BigDecimal;
import java.nio.file.*;
import java.sql.SQLException;
import java.util.List;
import model.Phong;
import model.TienNghi;

public class HostRoomService {
    private final HostRoomDAO dao = new HostRoomDAO();

    public List<Phong> getRoomsByHost(int maChuNha, String keyword, String statusLabel) throws SQLException {
        String statusDb = switch (statusLabel == null ? "Tất cả" : statusLabel) {
            case "Chờ duyệt" -> "CHO_DUYET";
            case "Đã duyệt" -> "DA_DUYET";
            case "Đã ẩn" -> "DA_AN";
            case "Từ chối" -> "TU_CHOI";
            default -> "Tất cả";
        };
        return dao.findByHost(maChuNha, keyword, statusDb);
    }

    public List<TienNghi> getAllTienNghi() throws SQLException { return dao.getAllTienNghi(); }
    public List<Integer> getTienNghiIdsByPhong(int maPhong) throws SQLException { return dao.getTienNghiIdsByPhong(maPhong); }

    public String addRoom(Phong p, List<Integer> tienNghiIds) {
        String err = validate(p);
        if (err != null) return err;
        p.setTrangThai("CHO_DUYET");
        try {
            int id = dao.insertRoom(p);
            if (id <= 0) return "Không thể thêm phòng.";
            if (tienNghiIds != null && !tienNghiIds.isEmpty()) dao.replaceTienNghiForPhong(id, p.getMaChuNha(), tienNghiIds);
            return "OK";
        } catch (SQLException e) { return "Lỗi SQL: " + e.getMessage(); }
    }

    public String updateRoom(Phong p, List<Integer> tienNghiIds) {
        String err = validate(p);
        if (err != null) return err;
        try {
            if (!dao.updateRoom(p)) return "Không tìm thấy phòng hoặc không có quyền sửa.";
            if (tienNghiIds != null) dao.replaceTienNghiForPhong(p.getMaPhong(), p.getMaChuNha(), tienNghiIds);
            return "OK";
        } catch (SQLException e) { return "Lỗi SQL: " + e.getMessage(); }
    }

    public String toggleHideRoom(Phong p) {
        String target = "DA_AN".equals(p.getTrangThai()) ? "CHO_DUYET" : "DA_AN";
        try {
            return dao.updateTrangThai(p.getMaPhong(), p.getMaChuNha(), target) ? "OK" : "Không đổi được trạng thái.";
        } catch (SQLException e) { return "Lỗi SQL: " + e.getMessage(); }
    }

    public String deleteRoom(int maPhong, int maChuNha) {
        try {
            int count = dao.countBookingsByRoom(maPhong);
            if (count > 0) return "Phòng đã có " + count + " đơn đặt, hãy dùng nút Ẩn phòng.";
            return dao.deleteRoom(maPhong, maChuNha) ? "OK" : "Không xóa được phòng.";
        } catch (SQLException e) { return "Lỗi SQL: " + e.getMessage(); }
    }

    public String copyImageToResources(File src) throws IOException {
        Path dir = Paths.get("src", "main", "resources", "images", "phong");
        Files.createDirectories(dir);
        String name = System.currentTimeMillis() + "_" + src.getName().replaceAll("[^a-zA-Z0-9._-]", "_");
        Files.copy(src.toPath(), dir.resolve(name), StandardCopyOption.REPLACE_EXISTING);
        return "images/phong/" + name;
    }

    private String validate(Phong p) {
        if (p.getTieuDe() == null || p.getTieuDe().isBlank()) return "Chưa nhập tiêu đề.";
        if (p.getDiaChi() == null || p.getDiaChi().isBlank()) return "Chưa nhập địa chỉ.";
        if (p.getThanhPho() == null || p.getThanhPho().isBlank()) return "Chưa nhập thành phố.";
        if (p.getGiaMoiDem() == null || p.getGiaMoiDem().compareTo(BigDecimal.ZERO) <= 0) return "Giá phải > 0.";
        if (p.getSoKhachToiDa() <= 0) return "Số khách phải > 0.";
        return null;
    }

    public static String formatTrangThai(String s) {
        return switch (s == null ? "" : s) {
            case "CHO_DUYET" -> "Chờ duyệt";
            case "DA_DUYET" -> "Đã duyệt";
            case "DA_AN" -> "Đã ẩn";
            case "TU_CHOI" -> "Từ chối";
            default -> s == null ? "" : s;
        };
    }
}