/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

/**
 *
 * @author JackM
 */
import DAO.NhatKyHeThongDAO;
import DAO.ThanhToanDAO;
import java.math.BigDecimal;
import java.util.Set;
import model.DatPhong;
import model.NguoiDung;
import model.NhatKyHeThong;
import model.ThanhToan;

public class ThanhToanService {

    private static final Set<String> PHUONG_THUC_HOP_LE
            = Set.of("VISA", "MOMO", "QR", "NGAN_HANG_LIEN_KET");
    private final ThanhToanDAO thanhToanDAO = new ThanhToanDAO();
    private final NhatKyHeThongDAO nhatKyDAO = new NhatKyHeThongDAO();

    public static class KetQuaThanhToan {

        public final boolean thanhCong;
        public final String thongBao;
        public final String maGiaoDich;

        public KetQuaThanhToan(boolean thanhCong, String thongBao, String maGiaoDich) {
            this.thanhCong = thanhCong;
            this.thongBao = thongBao;
            this.maGiaoDich = maGiaoDich;
        }
    }

    public KetQuaThanhToan thanhToan(DatPhong don, NguoiDung khach, String phuongThuc) {
        if (don == null || khach == null || don.getMaDatPhong() <= 0) {
            return new KetQuaThanhToan(false, "Thông tin đơn đặt phòng không hợp lệ", null);
        }
        if (don.getMaKhach() != khach.getMaNguoiDung()) {
            return new KetQuaThanhToan(false, "Bạn không có quyền thanh toán đơn này", null);
        }
        if (!"CHO_DUYET".equalsIgnoreCase(don.getTrangThai())) {
            return new KetQuaThanhToan(false, "chỉ đơn đang chờ duyệt mới có thể thanh toán", null);
        }
        if (don.getTongTien() == null || don.getTongTien().compareTo(BigDecimal.ZERO) <= 0) {
            return new KetQuaThanhToan(false, "Số tiền thanh toán phải lớn hơn 0", null);
        }
        String pt = (phuongThuc == null) ? "" : phuongThuc.trim().toUpperCase();
        if (!PHUONG_THUC_HOP_LE.contains(pt)) {
            return new KetQuaThanhToan(false, "Phương thức thanh toán không hợp lệ", null);
        }
        if (thanhToanDAO.daThanhToanThanhCong(don.getMaDatPhong())) {
            return new KetQuaThanhToan(false, "Đơn này đã được thanh toán trước đó", null);
        }
        String maGD = "SRV-" + don.getMaDatPhong() + "-" + System.currentTimeMillis();
        ThanhToan tt = new ThanhToan();
        tt.setMaDatPhong(don.getMaDatPhong());
        tt.setSoTien(don.getTongTien());
        tt.setPhuongThuc(pt);
        tt.setMaGiaoDich(maGD);

        NhatKyHeThong log = new NhatKyHeThong(
                khach.getMaNguoiDung(),
                "THANH_TOAN_THANH_CONG",
                "DAT_PHONG",
                don.getMaDatPhong(),
                "Thanh toán đơn #" + don.getMaDatPhong() + " qua " + pt + ", mã GD: " + maGD
        );
        boolean ok = thanhToanDAO.thucHienThanhToan(tt, log);
        if (ok) {
            don.setTrangThai("DA_THANH_TOAN");
            return new KetQuaThanhToan(true, "Thanh toán thành công!", maGD);
        }

        NhatKyHeThong logThatBai = new NhatKyHeThong(
                khach.getMaNguoiDung(),
                "THANH_TOAN_THAT_BAI",
                "DAT_PHONG",
                don.getMaDatPhong(),
                "Thanh toán thất bại đơn #" + don.getMaDatPhong() + " qua " + pt
        );
        nhatKyDAO.insert(logThatBai);
        return new KetQuaThanhToan(false, "Thanh toán thất bại. Vui lòng thử lại.", null);
    }

    /**
     * Tạo đơn (CHO_DUYET) + lưu ThanhToan (DA_THANH_TOAN) và ghi log khi khách bấm Thanh toán ngay.
     */
    public KetQuaThanhToan datPhongVaThanhToan(DatPhong don, NguoiDung khach, String phuongThuc) {
        if (don == null || khach == null || don.getMaPhong() <= 0) {
            return new KetQuaThanhToan(false, "Thông tin đơn đặt phòng không hợp lệ.", null);
        }
        if (don.getMaKhach() != khach.getMaNguoiDung()) {
            return new KetQuaThanhToan(false, "Bạn không có quyền thanh toán đơn này.", null);
        }
        if (don.getNgayNhanPhong() == null || don.getNgayTraPhong() == null
                || !don.getNgayTraPhong().isAfter(don.getNgayNhanPhong())) {
            return new KetQuaThanhToan(false, "Ngày nhận/trả phòng không hợp lệ.", null);
        }
        if (don.getTongTien() == null || don.getTongTien().compareTo(BigDecimal.ZERO) <= 0) {
            return new KetQuaThanhToan(false, "Số tiền thanh toán phải lớn hơn 0.", null);
        }
        String pt = (phuongThuc == null) ? "" : phuongThuc.trim().toUpperCase();
        if (!PHUONG_THUC_HOP_LE.contains(pt)) {
            return new KetQuaThanhToan(false, "Phương thức thanh toán không hợp lệ.", null);
        }

        String maGD = "SRV-" + don.getMaPhong() + "-" + System.currentTimeMillis();

        ThanhToan tt = new ThanhToan();
        tt.setSoTien(don.getTongTien());
        tt.setPhuongThuc(pt);
        tt.setMaGiaoDich(maGD);

        NhatKyHeThong log = new NhatKyHeThong(
                khach.getMaNguoiDung(),
                "THANH_TOAN_THANH_CONG",
                "DAT_PHONG",
                null,
                "Đặt & thanh toán phòng #" + don.getMaPhong() + " qua " + pt + ", mã GD: " + maGD
        );

        boolean ok = thanhToanDAO.datPhongVaThanhToan(don, tt, log);
        if (ok) {
            don.setTrangThai("CHO_DUYET");
            return new KetQuaThanhToan(true, "Thanh toán thành công!", maGD);
        }

        NhatKyHeThong logThatBai = new NhatKyHeThong(
                khach.getMaNguoiDung(),
                "THANH_TOAN_THAT_BAI",
                "DAT_PHONG",
                null,
                "Thanh toán thất bại cho phòng #" + don.getMaPhong() + " qua " + pt
        );
        nhatKyDAO.insert(logThatBai);
        return new KetQuaThanhToan(false, "Thanh toán thất bại. Vui lòng thử lại.", null);
    }
}
