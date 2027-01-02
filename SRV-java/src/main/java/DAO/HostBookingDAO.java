package DAO;

import config.DBConnect;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.HostBookingModel;

public class HostBookingDAO {

    public List<HostBookingModel> findByHost(int maChuNha, String keyword, String trangThai) throws SQLException {
        List<HostBookingModel> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT dp.ma_dat_phong, dp.ma_phong, p.tieu_de AS ten_phong, p.thanh_pho, p.ma_chu_nha,
                   dp.ma_khach, kh.ho_ten AS ten_khach, kh.so_dien_thoai AS sdt_khach,
                   dp.ngay_nhan_phong, dp.ngay_tra_phong,
                   DATEDIFF(DAY, dp.ngay_nhan_phong, dp.ngay_tra_phong) AS so_dem,
                   dp.so_khach, km.ma_code AS ma_giam_gia, dp.so_tien_giam, dp.tong_tien,
                   dp.trang_thai AS trang_thai_don, dp.ghi_chu, dp.ngay_tao
            FROM dbo.DatPhong dp
            JOIN dbo.Phong p ON p.ma_phong = dp.ma_phong
            JOIN dbo.NguoiDung kh ON kh.ma_nguoi_dung = dp.ma_khach
            LEFT JOIN dbo.KhuyenMai km ON km.ma_khuyen_mai = dp.ma_khuyen_mai
            WHERE p.ma_chu_nha = ?
            """);
        List<Object> params = new ArrayList<>();
        params.add(maChuNha);

        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (p.tieu_de LIKE ? OR kh.ho_ten LIKE ? OR kh.so_dien_thoai LIKE ? OR CAST(dp.ma_dat_phong AS NVARCHAR(20)) LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            params.add(like); params.add(like); params.add(like); params.add(like);
        }
        if (trangThai != null && !trangThai.isBlank() && !"Tất cả".equalsIgnoreCase(trangThai)) {
            sql.append(" AND dp.trang_thai = ?");
            params.add(trangThai);
        }
        sql.append(" ORDER BY CASE WHEN dp.trang_thai = 'CHO_DUYET' THEN 0 ELSE 1 END, dp.ngay_tao DESC");

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public int[] getKpiByHost(int maChuNha) throws SQLException {
        String sql = """
            SELECT COUNT(*) AS tong_don,
                   SUM(CASE WHEN dp.trang_thai = 'CHO_DUYET' THEN 1 ELSE 0 END) AS cho_duyet,
                   SUM(CASE WHEN dp.trang_thai = 'DA_THANH_TOAN' THEN 1 ELSE 0 END) AS da_xac_nhan,
                   SUM(CASE WHEN dp.trang_thai = 'DA_THANH_TOAN' AND dp.ngay_tra_phong <= CAST(GETDATE() AS DATE) THEN 1 ELSE 0 END) AS hoan_tat
            FROM dbo.DatPhong dp
            JOIN dbo.Phong p ON p.ma_phong = dp.ma_phong
            WHERE p.ma_chu_nha = ?
            """;
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maChuNha);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new int[] {
                        rs.getInt("tong_don"), rs.getInt("cho_duyet"),
                        rs.getInt("da_xac_nhan"), rs.getInt("hoan_tat")
                    };
                }
            }
        }
        return new int[] {0, 0, 0, 0};
    }

    public boolean hasOverlapConfirmed(int maPhong, int excludeId, LocalDate nhan, LocalDate tra) throws SQLException {
        String sql = """
            SELECT COUNT(1) FROM dbo.DatPhong
            WHERE ma_phong = ? AND ma_dat_phong <> ?
              AND trang_thai = 'DA_THANH_TOAN'
              AND ngay_nhan_phong < ? AND ngay_tra_phong > ?
            """;
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maPhong); ps.setInt(2, excludeId);
            ps.setDate(3, Date.valueOf(tra)); ps.setDate(4, Date.valueOf(nhan));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean updateTrangThai(int maDatPhong, int maChuNha, String trangThaiMoi) throws SQLException {
        String sql = """
            UPDATE dbo.DatPhong SET trang_thai = ?, ngay_cap_nhat = SYSDATETIME()
            WHERE ma_dat_phong = ?
              AND EXISTS (SELECT 1 FROM dbo.Phong p WHERE p.ma_phong = dbo.DatPhong.ma_phong AND p.ma_chu_nha = ?)
            """;
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trangThaiMoi);
            ps.setInt(2, maDatPhong);
            ps.setInt(3, maChuNha);
            return ps.executeUpdate() > 0;
        }
    }

    private HostBookingModel mapRow(ResultSet rs) throws SQLException {
        HostBookingModel m = new HostBookingModel();
        m.setMaDatPhong(rs.getInt("ma_dat_phong"));
        m.setMaPhong(rs.getInt("ma_phong"));
        m.setTenPhong(rs.getString("ten_phong"));
        m.setThanhPho(rs.getString("thanh_pho"));
        m.setMaChuNha(rs.getInt("ma_chu_nha"));
        m.setMaKhach(rs.getInt("ma_khach"));
        m.setTenKhach(rs.getString("ten_khach"));
        m.setSdtKhach(rs.getString("sdt_khach"));
        Date d1 = rs.getDate("ngay_nhan_phong"), d2 = rs.getDate("ngay_tra_phong");
        if (d1 != null) m.setNgayNhanPhong(d1.toLocalDate());
        if (d2 != null) m.setNgayTraPhong(d2.toLocalDate());
        m.setSoDem(rs.getInt("so_dem"));
        m.setSoKhach(rs.getInt("so_khach"));
        m.setMaGiamGia(rs.getString("ma_giam_gia"));
        m.setSoTienGiam(rs.getBigDecimal("so_tien_giam"));
        m.setTongTien(rs.getBigDecimal("tong_tien"));
        m.setTrangThaiDon(rs.getString("trang_thai_don"));
        m.setGhiChu(rs.getString("ghi_chu"));
        Timestamp ts = rs.getTimestamp("ngay_tao");
        if (ts != null) m.setNgayTao(ts.toLocalDateTime());
        return m;
    }
}