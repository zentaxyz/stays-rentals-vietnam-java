package service;

import DAO.HostKhuyenMaiDAO;
import java.sql.SQLException;
import java.util.List;
import model.KhuyenMai;

public class HostKhuyenMaiService {
    private final HostKhuyenMaiDAO dao = new HostKhuyenMaiDAO();

    public List<KhuyenMai> getAll() throws SQLException { return dao.findAll(); }

    public String create(KhuyenMai km) {
        if (km.getMaCode() == null || !km.getMaCode().trim().toUpperCase().matches("[A-Z0-9_-]{3,30}"))
            return "Mã code gồm chữ hoa/số/_/- (3–30 ký tự).";
        if (km.getPhanTramGiam() < 1 || km.getPhanTramGiam() > 100)
            return "% giảm phải từ 1 đến 100.";
        if (km.getNgayBatDau() != null && km.getNgayKetThuc() != null && km.getNgayKetThuc().isBefore(km.getNgayBatDau()))
            return "Ngày kết thúc phải sau ngày bắt đầu.";
        try {
            if (dao.existsByCode(km.getMaCode())) return "Mã khuyến mãi đã tồn tại.";
            return dao.insert(km) ? "OK" : "Không tạo được mã.";
        } catch (SQLException e) { return "Lỗi SQL: " + e.getMessage(); }
    }

    public String toggleActive(int id, boolean active) {
        try {
            return dao.toggleActive(id, active) ? "OK" : "Không tìm thấy mã.";
        } catch (SQLException e) { return "Lỗi SQL: " + e.getMessage(); }
    }
}