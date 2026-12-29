/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author HP
 */
import java.sql.Timestamp;

public class AdminHistoryModel {
    private int maNhatKy;
    private Integer maNguoiDung;
    private String tenNguoiDung;
    private String hanhDong;
    private String loaiDoiTuong;
    private Integer maDoiTuong;
    private String chiTiet;
    private Timestamp ngayTao;

    public AdminHistoryModel() {
    }

    public AdminHistoryModel(int maNhatKy, Integer maNguoiDung, String tenNguoiDung,
                             String hanhDong, String loaiDoiTuong, Integer maDoiTuong,
                             String chiTiet, Timestamp ngayTao) {
        this.maNhatKy = maNhatKy;
        this.maNguoiDung = maNguoiDung;
        this.tenNguoiDung = tenNguoiDung;
        this.hanhDong = hanhDong;
        this.loaiDoiTuong = loaiDoiTuong;
        this.maDoiTuong = maDoiTuong;
        this.chiTiet = chiTiet;
        this.ngayTao = ngayTao;
    }

    public int getMaNhatKy() { return maNhatKy; }
    public Integer getMaNguoiDung() { return maNguoiDung; }
    public String getTenNguoiDung() { return tenNguoiDung; }
    public String getHanhDong() { return hanhDong; }
    public String getLoaiDoiTuong() { return loaiDoiTuong; }
    public Integer getMaDoiTuong() { return maDoiTuong; }
    public String getChiTiet() { return chiTiet; }
    public Timestamp getNgayTao() { return ngayTao; }
}