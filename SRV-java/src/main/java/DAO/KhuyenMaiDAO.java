package DAO;

import config.DBConnect;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;

public class KhuyenMaiDAO {

    public static class KetQuaKhuyenMai {
    public final boolean hopLe;
    public final Integer maKhuyenMai;
    public final String maCode;
    public final BigDecimal soTienGiam;
    public final String thongBao;

    public KetQuaKhuyenMai(boolean hopLe, Integer maKhuyenMai, String maCode, BigDecimal soTienGiam, String thongBao) {
        this.hopLe = hopLe;
        this.maKhuyenMai = maKhuyenMai;
        this.maCode = maCode;
        this.soTienGiam = soTienGiam;
        this.thongBao = thongBao;
    }
}


    public KetQuaKhuyenMai kiemTraVaTinhGiam(String maCodeInput, BigDecimal tamTinh) {
        String code = maCodeInput == null ? "" : maCodeInput.trim().toUpperCase();
        if (code.isEmpty()) {
            return new KetQuaKhuyenMai(false, null, null, BigDecimal.ZERO, "Đã bỏ mã khuyến mãi.");
        }
        if (tamTinh == null || tamTinh.compareTo(BigDecimal.ZERO) <= 0) {
            return new KetQuaKhuyenMai(false, null, null, BigDecimal.ZERO, "Chưa có giá trị đơn để áp dụng mã.");
        }

        String sql = """
            SELECT TOP 1 ma_khuyen_mai, ma_code, phan_tram_giam, giam_toi_da, don_toi_thieu,
                 ngay_bat_dau, ngay_ket_thuc, so_luot_toi_da, so_luot_da_dung, dang_hoat_dong
            FROM dbo.KhuyenMai
            WHERE UPPER(ma_code) = ?
            """;


        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return new KetQuaKhuyenMai(false, null, null, BigDecimal.ZERO, "Mã khuyến mãi không tồn tại.");
                }

                if (!rs.getBoolean("dang_hoat_dong")) {
                    return new KetQuaKhuyenMai(false, null, null, BigDecimal.ZERO, "Mã khuyến mãi đang ngưng hoạt động.");
                }

                Timestamp now = new Timestamp(System.currentTimeMillis());
                Timestamp batDau = rs.getTimestamp("ngay_bat_dau");
                Timestamp ketThuc = rs.getTimestamp("ngay_ket_thuc");
                if (batDau != null && now.before(batDau)) {
                    return new KetQuaKhuyenMai(false, null, null, BigDecimal.ZERO, "Mã khuyến mãi chưa tới ngày áp dụng.");
                }
                if (ketThuc != null && now.after(ketThuc)) {
                    return new KetQuaKhuyenMai(false, null, null, BigDecimal.ZERO, "Mã khuyến mãi đã hết hạn.");
                }

                int daDung = rs.getInt("so_luot_da_dung");
                int toiDa = rs.getInt("so_luot_toi_da");
                boolean coGioiHanLuot = !rs.wasNull();
                if (coGioiHanLuot && daDung >= toiDa) {
                    return new KetQuaKhuyenMai(false, null, null, BigDecimal.ZERO, "Mã khuyến mãi đã hết lượt sử dụng.");
                }

                BigDecimal donToiThieu = rs.getBigDecimal("don_toi_thieu");
                if (donToiThieu != null && tamTinh.compareTo(donToiThieu) < 0) {
                    java.text.NumberFormat vnd = java.text.NumberFormat.getInstance(new java.util.Locale("vi", "VN"));
                    return new KetQuaKhuyenMai(false, null, null, BigDecimal.ZERO, "Đơn tối thiểu " + vnd.format(donToiThieu) + " đ.");
                }

                String maChuan = rs.getString("ma_code");
                int phanTram = rs.getInt("phan_tram_giam");
                BigDecimal giamToiDa = rs.getBigDecimal("giam_toi_da");

                BigDecimal giam = tamTinh
                        .multiply(BigDecimal.valueOf(phanTram))
                        .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);

                if (giamToiDa != null && giam.compareTo(giamToiDa) > 0) {
                    giam = giamToiDa;
                }
                if (giam.compareTo(tamTinh) > 0) {
                    giam = tamTinh;
                }

                java.text.NumberFormat vnd = java.text.NumberFormat.getInstance(new java.util.Locale("vi", "VN"));
                int maKm = rs.getInt("ma_khuyen_mai");
                return new KetQuaKhuyenMai(true, maKm, maChuan, giam, "Áp dụng " + maChuan + " (-" + vnd.format(giam) + " đ)");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            return new KetQuaKhuyenMai(false, null, null, BigDecimal.ZERO, "Lỗi kết nối khi kiểm tra mã khuyến mãi.");
        }
    }
    
        public boolean tangLuotSuDungById(int maKhuyenMai) {
    String sql = """
        UPDATE dbo.KhuyenMai
        SET so_luot_da_dung = COALESCE(so_luot_da_dung, 0) + 1
        WHERE ma_khuyen_mai = ?
        """;
    try (Connection conn = DBConnect.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setInt(1, maKhuyenMai);
        return ps.executeUpdate() > 0;
    } catch (Exception ex) {
        ex.printStackTrace();
        return false;
    }
}


}
