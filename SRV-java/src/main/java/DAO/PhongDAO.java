package DAO;

import config.DBConnect;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Phong;

public class PhongDAO {

    public List<Phong> findApprovedRooms(String keyword, String city, Integer minGuests,
                                         BigDecimal minPrice, BigDecimal maxPrice) {
        StringBuilder sql = new StringBuilder(
            "SELECT ma_phong, ma_chu_nha, tieu_de, mo_ta, dia_chi, thanh_pho, "
            + "gia_moi_dem, so_khach_toi_da, duong_dan_anh, trang_thai "
            + "FROM Phong WHERE trang_thai = 'DA_DUYET'"
        );

        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (tieu_de LIKE ? OR dia_chi LIKE ? OR mo_ta LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }

        if (city != null && !city.isBlank() && !"Tất cả".equalsIgnoreCase(city.trim())) {
            sql.append(" AND thanh_pho = ?");
            params.add(city.trim());
        }

        if (minGuests != null && minGuests > 0) {
            sql.append(" AND so_khach_toi_da >= ?");
            params.add(minGuests);
        }

        if (minPrice != null) {
            sql.append(" AND gia_moi_dem >= ?");
            params.add(minPrice);
        }

        if (maxPrice != null) {
            sql.append(" AND gia_moi_dem <= ?");
            params.add(maxPrice);
        }

        sql.append(" ORDER BY ma_phong DESC");

        List<Phong> list = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Phong findById(int maPhong) {
        String sql = "SELECT ma_phong, ma_chu_nha, tieu_de, mo_ta, dia_chi, thanh_pho, "
                   + "gia_moi_dem, so_khach_toi_da, duong_dan_anh, trang_thai "
                   + "FROM Phong WHERE ma_phong = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maPhong);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<String> getTenTienNghiByPhong(int maPhong) {
        List<String> list = new ArrayList<>();
        String sql = "SELECT tn.ten_tien_nghi "
                   + "FROM dbo.PhongTienNghi ptn "
                   + "JOIN dbo.TienNghi tn ON ptn.ma_tien_nghi = tn.ma_tien_nghi "
                   + "WHERE ptn.ma_phong = ? "
                   + "ORDER BY tn.ten_tien_nghi";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maPhong);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getString("ten_tien_nghi"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private Phong mapRow(ResultSet rs) throws SQLException {
        Phong p = new Phong();
        p.setMaPhong(rs.getInt("ma_phong"));
        p.setMaChuNha(rs.getInt("ma_chu_nha"));
        p.setTieuDe(rs.getString("tieu_de"));
        p.setMoTa(rs.getString("mo_ta"));
        p.setDiaChi(rs.getString("dia_chi"));
        p.setThanhPho(rs.getString("thanh_pho"));
        p.setGiaMoiDem(rs.getBigDecimal("gia_moi_dem"));
        p.setSoKhachToiDa(rs.getInt("so_khach_toi_da"));
        p.setDuongDanAnh(rs.getString("duong_dan_anh"));
        p.setTrangThai(rs.getString("trang_thai"));
        return p;
    }
}
