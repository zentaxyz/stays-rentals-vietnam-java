package DAO;

import config.DBConnect;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.DatPhong;

public class DatPhongDAO {

    public List<DatPhong> findByKhach(int maKhach) {
        List<DatPhong> list = new ArrayList<>();
        String sql = """
            SELECT dp.ma_dat_phong, dp.ma_phong, dp.ma_khach,
                   dp.ngay_nhan_phong, dp.ngay_tra_phong, dp.so_khach,
                   dp.tong_tien, dp.so_tien_giam, dp.trang_thai, dp.ghi_chu, dp.ngay_tao,
                   p.tieu_de AS ten_phong, p.dia_chi
            FROM dbo.DatPhong dp
            LEFT JOIN dbo.Phong p ON p.ma_phong = dp.ma_phong
            WHERE dp.ma_khach = ?
            ORDER BY dp.ngay_tao DESC, dp.ma_dat_phong DESC
            """;

        try (Connection con = DBConnect.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, maKhach);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DatPhong dp = new DatPhong();
                    dp.setMaDatPhong(rs.getInt("ma_dat_phong"));
                    dp.setMaPhong(rs.getInt("ma_phong"));
                    dp.setTenPhong(rs.getString("ten_phong"));
                    dp.setDiaChi(rs.getString("dia_chi"));
                    dp.setMaKhach(rs.getInt("ma_khach"));

                    Date dNhan = rs.getDate("ngay_nhan_phong");
                    Date dTra = rs.getDate("ngay_tra_phong");
                    if (dNhan != null) {
                        dp.setNgayNhanPhong(dNhan.toLocalDate());
                    }
                    if (dTra != null) {
                        dp.setNgayTraPhong(dTra.toLocalDate());
                    }

                    dp.setSoKhach(rs.getInt("so_khach"));
                    dp.setTongTien(rs.getBigDecimal("tong_tien"));
                    dp.setSoTienGiam(rs.getBigDecimal("so_tien_giam"));
                    dp.setTrangThai(rs.getString("trang_thai"));
                    dp.setGhiChu(rs.getString("ghi_chu"));

                    Timestamp ts = rs.getTimestamp("ngay_tao");
                    if (ts != null) {
                        dp.setNgayTao(ts.toLocalDateTime());
                    }
                    list.add(dp);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean huyDon(int maDatPhong, int maKhach) {
        String sql = """
            UPDATE dbo.DatPhong
            SET trang_thai = 'DA_HUY',
                ngay_cap_nhat = SYSDATETIME()
            WHERE ma_dat_phong = ?
              AND ma_khach = ?
              AND trang_thai = 'CHO_DUYET'
            """;
        try (Connection con = DBConnect.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, maDatPhong);
            ps.setInt(2, maKhach);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean isTrungLich(int maPhong, LocalDate ngayNhan, LocalDate ngayTra) {
        String sql = """
            SELECT COUNT(1)
            FROM dbo.DatPhong
            WHERE ma_phong = ?
              AND trang_thai <> 'DA_HUY'
              AND ngay_nhan_phong < ?
              AND ngay_tra_phong > ?
            """;
        try (Connection con = DBConnect.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, maPhong);
            ps.setDate(2, Date.valueOf(ngayTra));
            ps.setDate(3, Date.valueOf(ngayNhan));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return true;
        }
    }

    public boolean insert(DatPhong dp) {
        String sql = """
        INSERT INTO dbo.DatPhong (
            ma_phong, ma_khach, ngay_nhan_phong, ngay_tra_phong,
            so_khach, tong_tien, so_tien_giam, ma_khuyen_mai, trang_thai, ghi_chu, ngay_tao
        )
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, SYSDATETIME())
        """;
        try (Connection con = DBConnect.getConnection(); PreparedStatement ps = con.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, dp.getMaPhong());
            ps.setInt(2, dp.getMaKhach());
            ps.setDate(3, dp.getNgayNhanPhong() != null ? Date.valueOf(dp.getNgayNhanPhong()) : null);
            ps.setDate(4, dp.getNgayTraPhong() != null ? Date.valueOf(dp.getNgayTraPhong()) : null);
            ps.setInt(5, dp.getSoKhach());
            ps.setBigDecimal(6, dp.getTongTien());
            ps.setBigDecimal(7, dp.getSoTienGiam() != null ? dp.getSoTienGiam() : java.math.BigDecimal.ZERO);
            if (dp.getMaKhuyenMai() != null) {
                ps.setInt(8, dp.getMaKhuyenMai());
            } else {
                ps.setNull(8, java.sql.Types.INTEGER);
            }
            ps.setString(9, dp.getTrangThai() != null ? dp.getTrangThai() : "CHO_DUYET");
            ps.setString(10, dp.getGhiChu());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        dp.setMaDatPhong(rs.getInt(1));
                    }
                }
            }
            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

}
