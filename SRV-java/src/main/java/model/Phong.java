package model;

import java.math.BigDecimal;

public class Phong {
    private int maPhong;
    private int maChuNha;
    private String tieuDe;
    private String moTa;
    private String diaChi;
    private String thanhPho;
    private BigDecimal giaMoiDem;
    private int soKhachToiDa;
    private String duongDanAnh;
    private String trangThai;

    public Phong() {}

    public int getMaPhong() { return maPhong; }
    public void setMaPhong(int maPhong) { this.maPhong = maPhong; }

    public int getMaChuNha() { return maChuNha; }
    public void setMaChuNha(int maChuNha) { this.maChuNha = maChuNha; }

    public String getTieuDe() { return tieuDe; }
    public void setTieuDe(String tieuDe) { this.tieuDe = tieuDe; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }

    public String getThanhPho() { return thanhPho; }
    public void setThanhPho(String thanhPho) { this.thanhPho = thanhPho; }

    public BigDecimal getGiaMoiDem() { return giaMoiDem; }
    public void setGiaMoiDem(BigDecimal giaMoiDem) { this.giaMoiDem = giaMoiDem; }

    public int getSoKhachToiDa() { return soKhachToiDa; }
    public void setSoKhachToiDa(int soKhachToiDa) { this.soKhachToiDa = soKhachToiDa; }

    public String getDuongDanAnh() { return duongDanAnh; }
    public void setDuongDanAnh(String duongDanAnh) { this.duongDanAnh = duongDanAnh; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
}
