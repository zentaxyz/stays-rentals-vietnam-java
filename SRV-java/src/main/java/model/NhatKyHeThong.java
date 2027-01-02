/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.time.LocalDateTime;

/**
 *
 * @author JackM
 */
public class NhatKyHeThong {

    private int maNhatKy;
    private Integer maNguoiDung;    // Dùng Integer (wrapper) vì có thể null nếu hệ thống tự ghi
    private String hanhDong;        // VD: "THANH_TOAN_THANH_CONG", "THANH_TOAN_THAT_BAI"
    private String loaiDoiTuong;    // VD: "DAT_PHONG", "THANH_TOAN"
    private Integer maDoiTuong;     // VD: maDatPhong hoặc maThanhToan
    private String chiTiet;
    private LocalDateTime ngayTao;

    public NhatKyHeThong() {
    }

    public NhatKyHeThong(Integer maNguoiDung, String hanhDong, String loaiDoiTuong, Integer maDoiTuong, String chiTiet) {
        this.maNguoiDung = maNguoiDung;
        this.hanhDong = hanhDong;
        this.loaiDoiTuong = loaiDoiTuong;
        this.maDoiTuong = maDoiTuong;
        this.chiTiet = chiTiet;
    }

    public int getMaNhatKy() {
        return maNhatKy;
    }

    public void setMaNhatKy(int maNhatKy) {
        this.maNhatKy = maNhatKy;
    }

    public Integer getMaNguoiDung() {
        return maNguoiDung;
    }

    public void setMaNguoiDung(Integer maNguoiDung) {
        this.maNguoiDung = maNguoiDung;
    }

    public String getHanhDong() {
        return hanhDong;
    }

    public void setHanhDong(String hanhDong) {
        this.hanhDong = hanhDong;
    }

    public String getLoaiDoiTuong() {
        return loaiDoiTuong;
    }

    public void setLoaiDoiTuong(String loaiDoiTuong) {
        this.loaiDoiTuong = loaiDoiTuong;
    }

    public Integer getMaDoiTuong() {
        return maDoiTuong;
    }

    public void setMaDoiTuong(Integer maDoiTuong) {
        this.maDoiTuong = maDoiTuong;
    }

    public String getChiTiet() {
        return chiTiet;
    }

    public void setChiTiet(String chiTiet) {
        this.chiTiet = chiTiet;
    }

    public LocalDateTime getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(LocalDateTime ngayTao) {
        this.ngayTao = ngayTao;
    }

}
