package DAO;

import config.DBConnect;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Phong;
import model.TienNghi;

public class HostRoomDAO {

    public List<Phong> findByHost(int maChuNha, String keyword, String trangThai) throws SQLException {
        List<Phong> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT ma_phong, ma_chu_nha, tieu_de, mo_ta, dia_chi, thanh_pho,
                   gia_moi_dem, so_khach_toi_da, duong_dan_anh, trang_thai
            FROM dbo.Phong
            WHERE ma_chu_nha = ?
            """);
        List<Object> params = new ArrayList<>();
        params.add(maChuNha);

        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (tieu_de LIKE ? OR dia_chi LIKE ? OR thanh_pho LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            params.add(like); params.add(like); params.add(like);
        }
        if (trangThai != null && !trangThai.isBlank() && !"Tất cả".equalsIgnoreCase(trangThai)) {
            sql.append(" AND trang_thai = ?");
            params.add(trangThai);
        }
        sql.append(" ORDER BY ma_phong DESC");

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRoom(rs));
            }
        }
        return list;
    }

    public int insertRoom(Phong p) throws SQLException {
        String sql = """
            INSERT INTO dbo.Phong (
                ma_chu_nha, tieu_de, mo_ta, dia_chi, thanh_pho,
                gia_moi_dem, so_khach_toi_da, duong_dan_anh, trang_thai, ngay_tao, ngay_cap_nhat
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, SYSDATETIME(), SYSDATETIME())
            """;
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getMaChuNha());
            ps.setString(2, p.getTieuDe());
            ps.setString(3, p.getMoTa());
            ps.setString(4, p.getDiaChi());
            ps.setString(5, p.getThanhPho());
            ps.setBigDecimal(6, p.getGiaMoiDem());
            ps.setInt(7, p.getSoKhachToiDa());
            ps.setString(8, p.getDuongDanAnh());
            ps.setString(9, p.getTrangThai() != null ? p.getTrangThai() : "CHO_DUYET");
            if (ps.executeUpdate() > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public boolean updateRoom(Phong p) throws SQLException {
        String sql = """
            UPDATE dbo.Phong
            SET tieu_de = ?, mo_ta = ?, dia_chi = ?, thanh_pho = ?,
                gia_moi_dem = ?, so_khach_toi_da = ?, duong_dan_anh = ?,
                ngay_cap_nhat = SYSDATETIME()
            WHERE ma_phong = ? AND ma_chu_nha = ?
            """;
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getTieuDe());
            ps.setString(2, p.getMoTa());
            ps.setString(3, p.getDiaChi());
            ps.setString(4, p.getThanhPho());
            ps.setBigDecimal(5, p.getGiaMoiDem());
            ps.setInt(6, p.getSoKhachToiDa());
            ps.setString(7, p.getDuongDanAnh());
            ps.setInt(8, p.getMaPhong());
            ps.setInt(9, p.getMaChuNha());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateTrangThai(int maPhong, int maChuNha, String trangThaiMoi) throws SQLException {
        String sql = "UPDATE dbo.Phong SET trang_thai = ?, ngay_cap_nhat = SYSDATETIME() WHERE ma_phong = ? AND ma_chu_nha = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trangThaiMoi);
            ps.setInt(2, maPhong);
            ps.setInt(3, maChuNha);
            return ps.executeUpdate() > 0;
        }
    }

    public int countBookingsByRoom(int maPhong) throws SQLException {
        String sql = "SELECT COUNT(1) FROM dbo.DatPhong WHERE ma_phong = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maPhong);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public boolean deleteRoom(int maPhong, int maChuNha) throws SQLException {
        String delAmen = "DELETE FROM dbo.PhongTienNghi WHERE ma_phong = ? AND EXISTS (SELECT 1 FROM dbo.Phong WHERE ma_phong = ? AND ma_chu_nha = ?)";
        String delRoom = "DELETE FROM dbo.Phong WHERE ma_phong = ? AND ma_chu_nha = ?";
        try (Connection conn = DBConnect.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(delAmen);
                 PreparedStatement ps2 = conn.prepareStatement(delRoom)) {
                ps1.setInt(1, maPhong); ps1.setInt(2, maPhong); ps1.setInt(3, maChuNha);
                ps1.executeUpdate();
                ps2.setInt(1, maPhong); ps2.setInt(2, maChuNha);
                int rows = ps2.executeUpdate();
                conn.commit();
                return rows > 0;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<TienNghi> getAllTienNghi() throws SQLException {
        List<TienNghi> list = new ArrayList<>();
        String sql = "SELECT ma_tien_nghi, ten_tien_nghi FROM dbo.TienNghi ORDER BY ten_tien_nghi";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(new TienNghi(rs.getInt("ma_tien_nghi"), rs.getString("ten_tien_nghi")));
        }
        return list;
    }

    public List<Integer> getTienNghiIdsByPhong(int maPhong) throws SQLException {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT ma_tien_nghi FROM dbo.PhongTienNghi WHERE ma_phong = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maPhong);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ids.add(rs.getInt("ma_tien_nghi"));
            }
        }
        return ids;
    }

    public void replaceTienNghiForPhong(int maPhong, int maChuNha, List<Integer> ids) throws SQLException {
        String check = "SELECT COUNT(1) FROM dbo.Phong WHERE ma_phong = ? AND ma_chu_nha = ?";
        String del = "DELETE FROM dbo.PhongTienNghi WHERE ma_phong = ?";
        String ins = "INSERT INTO dbo.PhongTienNghi (ma_phong, ma_tien_nghi) VALUES (?, ?)";
        try (Connection conn = DBConnect.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(check)) {
                    ps.setInt(1, maPhong); ps.setInt(2, maChuNha);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next() || rs.getInt(1) == 0) throw new SQLException("Không có quyền sửa phòng này.");
                    }
                }
                try (PreparedStatement psDel = conn.prepareStatement(del)) {
                    psDel.setInt(1, maPhong); psDel.executeUpdate();
                }
                if (ids != null && !ids.isEmpty()) {
                    try (PreparedStatement psIns = conn.prepareStatement(ins)) {
                        for (Integer id : ids) {
                            psIns.setInt(1, maPhong); psIns.setInt(2, id); psIns.addBatch();
                        }
                        psIns.executeBatch();
                    }
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private Phong mapRoom(ResultSet rs) throws SQLException {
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