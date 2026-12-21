USE [SRV-DB];
GO

-- ============================================================================
-- 1. vw_DanhSachPhong
--    Dung cho: Guest tim kiem / card phong, Admin duyet phong
-- ============================================================================
CREATE OR ALTER VIEW dbo.vw_DanhSachPhong
AS
SELECT
    p.ma_phong,
    p.ma_chu_nha,
    cn.ho_ten AS ten_chu_nha,
    p.tieu_de,
    p.mo_ta,
    p.dia_chi,
    p.thanh_pho,
    p.gia_moi_dem,
    p.so_khach_toi_da,
    p.duong_dan_anh,
    p.trang_thai,
    p.ngay_tao,
    ISNULL(dg.so_luot_danh_gia, 0) AS so_luot_danh_gia,
    ISNULL(dg.diem_trung_binh, 0)  AS diem_trung_binh,
    tn.danh_sach_tien_nghi
FROM dbo.Phong p
JOIN dbo.NguoiDung cn
    ON cn.ma_nguoi_dung = p.ma_chu_nha
OUTER APPLY (
    SELECT
        COUNT(*) AS so_luot_danh_gia,
        ROUND(AVG(CAST(d.so_sao AS DECIMAL(3,2))), 1) AS diem_trung_binh
    FROM dbo.DanhGia d
    WHERE d.ma_phong = p.ma_phong
) dg
OUTER APPLY (
    SELECT STRING_AGG(t.ten_tien_nghi, N', ') AS danh_sach_tien_nghi
    FROM dbo.PhongTienNghi pt
    JOIN dbo.TienNghi t ON t.ma_tien_nghi = pt.ma_tien_nghi
    WHERE pt.ma_phong = p.ma_phong
) tn;
GO

-- ============================================================================
-- 2. vw_ChiTietDatPhong
--    Dung cho: Lich su dat phong cua Guest, quan ly don cua Host, xem hoa don
--    (Da bo cot coc / con lai; hien thang trang thai & phuong thuc thanh toan)
-- ============================================================================
CREATE OR ALTER VIEW dbo.vw_ChiTietDatPhong
AS
SELECT
    dp.ma_dat_phong,
    dp.ma_phong,
    p.tieu_de AS ten_phong,
    p.thanh_pho,
    p.ma_chu_nha,
    cn.ho_ten AS ten_chu_nha,
    dp.ma_khach,
    kh.ho_ten AS ten_khach,
    kh.so_dien_thoai AS sdt_khach,
    dp.ngay_nhan_phong,
    dp.ngay_tra_phong,
    DATEDIFF(DAY, dp.ngay_nhan_phong, dp.ngay_tra_phong) AS so_dem,
    dp.so_khach,
    dp.ma_khuyen_mai,
    km.ma_code AS ma_giam_gia,
    dp.so_tien_giam,
    dp.tong_tien,
    dp.trang_thai AS trang_thai_don,
    tt.ma_thanh_toan,
    tt.phuong_thuc,
    tt.trang_thai AS trang_thai_thanh_toan,
    tt.ma_giao_dich,
    tt.ngay_thanh_toan,
    dp.ghi_chu,
    dp.ngay_tao
FROM dbo.DatPhong dp
JOIN dbo.Phong p
    ON p.ma_phong = dp.ma_phong
JOIN dbo.NguoiDung cn
    ON cn.ma_nguoi_dung = p.ma_chu_nha
JOIN dbo.NguoiDung kh
    ON kh.ma_nguoi_dung = dp.ma_khach
LEFT JOIN dbo.KhuyenMai km
    ON km.ma_khuyen_mai = dp.ma_khuyen_mai
LEFT JOIN dbo.ThanhToan tt
    ON tt.ma_dat_phong = dp.ma_dat_phong
   AND tt.trang_thai = 'DA_THANH_TOAN';
GO

-- ============================================================================
-- 3. vw_ThongKePhong
--    Dung cho: Dem so don da thanh toan & doanh thu theo tung phong
-- ============================================================================
CREATE OR ALTER VIEW dbo.vw_ThongKePhong
AS
SELECT
    p.ma_phong,
    p.ma_chu_nha,
    p.tieu_de,
    p.thanh_pho,
    p.trang_thai,
    COUNT(DISTINCT CASE WHEN tt.trang_thai = 'DA_THANH_TOAN' THEN dp.ma_dat_phong END) AS so_don_da_thanh_toan,
    ISNULL(SUM(CASE WHEN tt.trang_thai = 'DA_THANH_TOAN' THEN tt.so_tien ELSE 0 END), 0) AS tong_doanh_thu
FROM dbo.Phong p
LEFT JOIN dbo.DatPhong dp
    ON dp.ma_phong = p.ma_phong
LEFT JOIN dbo.ThanhToan tt
    ON tt.ma_dat_phong = dp.ma_dat_phong
GROUP BY p.ma_phong, p.ma_chu_nha, p.tieu_de, p.thanh_pho, p.trang_thai;
GO

-- ============================================================================
-- 4. vw_ViVaDoanhThuChuNha
--    Dung cho: HostDashboardPanel & man hinh Vi chu nha / Rut tien
-- ============================================================================
CREATE OR ALTER VIEW dbo.vw_ViVaDoanhThuChuNha
AS
SELECT
    nd.ma_nguoi_dung AS ma_chu_nha,
    nd.ho_ten AS ten_chu_nha,
    v.ma_vi,
    ISNULL(v.so_du, 0)        AS so_du,
    ISNULL(v.tong_da_nhan, 0) AS tong_da_nhan,
    ISNULL(v.tong_da_rut, 0)  AS tong_da_rut,
    v.ten_ngan_hang,
    v.so_tai_khoan,
    v.ten_chu_tk,
    (SELECT COUNT(*) FROM dbo.Phong p WHERE p.ma_chu_nha = nd.ma_nguoi_dung) AS tong_so_phong,
    ISNULL((
        SELECT ROUND(AVG(CAST(d.so_sao AS DECIMAL(3,2))), 1)
        FROM dbo.DanhGia d
        JOIN dbo.Phong p2 ON p2.ma_phong = d.ma_phong
        WHERE p2.ma_chu_nha = nd.ma_nguoi_dung
    ), 0) AS diem_sao_trung_binh
FROM dbo.NguoiDung nd
LEFT JOIN dbo.ViChuNha v
    ON v.ma_chu_nha = nd.ma_nguoi_dung
WHERE nd.vai_tro = 'CHU_NHA';
GO

-- ============================================================================
-- 5. vw_DoanhThuTheoThang
--    Dung cho: AdminDashboardPanel (thong ke theo thang/nam)
-- ============================================================================
CREATE OR ALTER VIEW dbo.vw_DoanhThuTheoThang
AS
SELECT
    YEAR(ngay_thanh_toan)  AS nam,
    MONTH(ngay_thanh_toan) AS thang,
    COUNT(*)               AS so_giao_dich,
    SUM(so_tien)           AS tong_doanh_thu
FROM dbo.ThanhToan
WHERE trang_thai = 'DA_THANH_TOAN'
  AND ngay_thanh_toan IS NOT NULL
GROUP BY YEAR(ngay_thanh_toan), MONTH(ngay_thanh_toan);
GO

-- ============================================================================
-- 6. vw_ThongKePhuongThucThanhToan
--    Dung cho: Admin thong ke ty le dung VISA / MOMO / QR / NGAN_HANG_LIEN_KET
-- ============================================================================
CREATE OR ALTER VIEW dbo.vw_ThongKePhuongThucThanhToan
AS
SELECT
    phuong_thuc,
    COUNT(*)     AS so_giao_dich,
    SUM(so_tien) AS tong_tien
FROM dbo.ThanhToan
WHERE trang_thai = 'DA_THANH_TOAN'
GROUP BY phuong_thuc;
GO