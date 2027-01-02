package DAO;

import config.DBConnect;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.KhuyenMai;

public class HostKhuyenMaiDAO {

    public List<KhuyenMai> findAll() throws SQLException {
        List<KhuyenMai> list = new ArrayList<>();
        String sql = "SELECT ma_khuyen_mai, ma_code, phan_tram_giam, giam_toi_da, don_toi_thieu, ngay_bat_dau, ngay_ket_thuc, so_luot_toi_da, so_luot_da_dung, dang_hoat_dong FROM dbo.KhuyenMai ORDER BY ma_khuyen_mai DESC";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                KhuyenMai km = new KhuyenMai();
                km.setMaKhuyenMai(rs.getInt("ma_khuyen_mai"));
                km.setMaCode(rs.getString("ma_code"));
                km.setPhanTramGiam(rs.getInt("phan_tram_giam"));
                km.setGiamToiDa(rs.getBigDecimal("giam_toi_da"));
                km.setDonToiThieu(rs.getBigDecimal("don_toi_thieu"));
                Timestamp bd = rs.getTimestamp("ngay_bat_dau"), kt = rs.getTimestamp("ngay_ket_thuc");
                if (bd != null) km.setNgayBatDau(bd.toLocalDateTime());
                if (kt != null) km.setNgayKetThuc(kt.toLocalDateTime());
                int max = rs.getInt("so_luot_toi_da");
                km.setSoLuotToiDa(rs.wasNull() ? null : max);
                km.setSoLuotDaDung(rs.getInt("so_luot_da_dung"));
                km.setDangHoatDong(rs.getBoolean("dang_hoat_dong"));
                list.add(km);
            }
        }
        return list;
    }

    public boolean existsByCode(String code) throws SQLException {
        String sql = "SELECT COUNT(1) FROM dbo.KhuyenMai WHERE UPPER(ma_code) = UPPER(?)";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean insert(KhuyenMai km) throws SQLException {
        String sql = """
            INSERT INTO dbo.KhuyenMai (ma_code, ten_chuong_trinh, phan_tram_giam, giam_toi_da, don_toi_thieu,
                ngay_bat_dau, ngay_ket_thuc, so_luot_toi_da, so_luot_da_dung, dang_hoat_dong, ngay_tao)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, 0, ?, SYSDATETIME())
            """;
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String code = km.getMaCode().trim().toUpperCase();
            ps.setString(1, code);
            ps.setString(2, "Khuyến mãi " + code);
            ps.setInt(3, km.getPhanTramGiam());
            if (km.getGiamToiDa() != null) ps.setBigDecimal(4, km.getGiamToiDa()); else ps.setNull(4, Types.DECIMAL);
            ps.setBigDecimal(5, km.getDonToiThieu() != null ? km.getDonToiThieu() : java.math.BigDecimal.ZERO);
            if (km.getNgayBatDau() != null) ps.setTimestamp(6, Timestamp.valueOf(km.getNgayBatDau())); else ps.setTimestamp(6, Timestamp.valueOf(java.time.LocalDateTime.now()));
            if (km.getNgayKetThuc() != null) ps.setTimestamp(7, Timestamp.valueOf(km.getNgayKetThuc())); else ps.setTimestamp(7, Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(30)));
            if (km.getSoLuotToiDa() != null) ps.setInt(8, km.getSoLuotToiDa()); else ps.setNull(8, Types.INTEGER);
            ps.setBoolean(9, km.isDangHoatDong());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean toggleActive(int maKhuyenMai, boolean active) throws SQLException {
        String sql = "UPDATE dbo.KhuyenMai SET dang_hoat_dong = ? WHERE ma_khuyen_mai = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, maKhuyenMai);
            return ps.executeUpdate() > 0;
        }
    }
}