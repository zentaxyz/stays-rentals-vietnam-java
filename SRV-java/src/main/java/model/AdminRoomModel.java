/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;
import java.math.BigDecimal;
import java.sql.Timestamp;
/**
 *
 * @author HP
 */
public class AdminRoomModel {
    private int maPhong;
    private int maChuNha;
    private String tenChuNha;
    private String tieuDe;
    private String moTa;
    private String diaChi;
    private String thanhPho;
    private BigDecimal giaMoiDem;
    private int soKhachToiDa;
    private String duongDanAnh;
    private String trangThai;
    private Timestamp ngayTao;
    private Timestamp ngayCapNhat;

    public AdminRoomModel() {
    }

    public AdminRoomModel(int maPhong, int maChuNha, String tenChuNha, String tieuDe, String moTa,
                          String diaChi, String thanhPho, BigDecimal giaMoiDem, int soKhachToiDa,
                          String duongDanAnh, String trangThai, Timestamp ngayTao, Timestamp ngayCapNhat) {
        this.maPhong = maPhong;
        this.maChuNha = maChuNha;
        this.tenChuNha = tenChuNha;
        this.tieuDe = tieuDe;
        this.moTa = moTa;
        this.diaChi = diaChi;
        this.thanhPho = thanhPho;
        this.giaMoiDem = giaMoiDem;
        this.soKhachToiDa = soKhachToiDa;
        this.duongDanAnh = duongDanAnh;
        this.trangThai = trangThai;
        this.ngayTao = ngayTao;
        this.ngayCapNhat = ngayCapNhat;
    }

    public int getMaPhong() { return maPhong; }
    public int getMaChuNha() { return maChuNha; }
    public String getTenChuNha() { return tenChuNha; }
    public String getTieuDe() { return tieuDe; }
    public String getMoTa() { return moTa; }
    public String getDiaChi() { return diaChi; }
    public String getThanhPho() { return thanhPho; }
    public BigDecimal getGiaMoiDem() { return giaMoiDem; }
    public int getSoKhachToiDa() { return soKhachToiDa; }
    public String getDuongDanAnh() { return duongDanAnh; }
    public String getTrangThai() { return trangThai; }
    public Timestamp getNgayTao() { return ngayTao; }
    public Timestamp getNgayCapNhat() { return ngayCapNhat; }
}