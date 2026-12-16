/* ============================================================
   DO AN: PHAN MEM QUAN LY THU VIEN SACH
   Co so du lieu: SQL Server - QuanLyThuVien
   Quy uoc dat ten: bang = tblXxx, cot = fldXxx (giong bao cao mau)
   ============================================================ */
USE master;
GO
IF DB_ID('QuanLyThuVien') IS NOT NULL
BEGIN
    ALTER DATABASE QuanLyThuVien SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE QuanLyThuVien;
END
GO
CREATE DATABASE QuanLyThuVien;
GO
USE QuanLyThuVien;
GO

/* ---------- 1. Bang nguoi dung (dang nhap) ---------- */
CREATE TABLE tblUser (
    fldUser     NVARCHAR(50)  NOT NULL PRIMARY KEY,   -- Ten dang nhap
    fldPassword NVARCHAR(50)  NOT NULL,               -- Mat khau
    fldName     NVARCHAR(50)  NOT NULL,               -- Ten nguoi dung
    fldQuyen    NVARCHAR(20)  NOT NULL DEFAULT N'Nhân viên'  -- Admin / Nhân viên
);

/* ---------- 2. Bang the loai ---------- */
CREATE TABLE tblTheLoai (
    fldMa_tl  NVARCHAR(50)  NOT NULL PRIMARY KEY,     -- Ma the loai
    fldTen_tl NVARCHAR(100) NOT NULL                  -- Ten the loai
);

/* ---------- 3. Bang sach ---------- */
CREATE TABLE tblSach (
    fldMa_sach  NVARCHAR(50)  NOT NULL PRIMARY KEY,   -- Ma sach
    fldTen_sach NVARCHAR(200) NOT NULL,               -- Ten sach
    fldTac_gia  NVARCHAR(100) NULL,                   -- Tac gia
    fldMa_tl    NVARCHAR(50)  NOT NULL,               -- Ma the loai (khoa ngoai)
    fldNha_xb   NVARCHAR(100) NULL,                   -- Nha xuat ban
    fldNam_xb   INT           NULL,                   -- Nam xuat ban
    fldSo_luong INT           NOT NULL DEFAULT 0,     -- So luong con trong kho
    fldGia_tien FLOAT         NOT NULL DEFAULT 0,     -- Gia tien
    CONSTRAINT FK_Sach_TheLoai FOREIGN KEY (fldMa_tl) REFERENCES tblTheLoai(fldMa_tl)
);

/* ---------- 4. Bang doc gia ---------- */
CREATE TABLE tblDocGia (
    fldMa_dg      NVARCHAR(50)  NOT NULL PRIMARY KEY, -- Ma doc gia
    fldHo_va_ten  NVARCHAR(100) NOT NULL,             -- Ho va ten
    fldNgay_sinh  VARCHAR(20)   NULL,                 -- Ngay sinh (dd/MM/yyyy)
    fldGioi_tinh  BIT           NOT NULL DEFAULT 1,   -- 1 = Nam, 0 = Nu
    fldDia_chi    NVARCHAR(250) NULL,                 -- Dia chi
    fldSDT        NVARCHAR(15)  NULL,                 -- So dien thoai
    fldEmail      NVARCHAR(250) NULL                  -- Email
);

/* ---------- 5. Bang phieu muon (muon - tra sach) ---------- */
CREATE TABLE tblPhieuMuon (
    fldMa_pm        NVARCHAR(50) NOT NULL PRIMARY KEY, -- Ma phieu muon
    fldMa_dg        NVARCHAR(50) NOT NULL,             -- Ma doc gia (khoa ngoai)
    fldMa_sach      NVARCHAR(50) NOT NULL,             -- Ma sach (khoa ngoai)
    fldNgay_muon    VARCHAR(20)  NOT NULL,             -- Ngay muon (dd/MM/yyyy)
    fldNgay_hen_tra VARCHAR(20)  NOT NULL,             -- Ngay hen tra
    fldNgay_tra     VARCHAR(20)  NULL,                 -- Ngay tra thuc te (NULL = chua tra)
    fldSo_luong     INT          NOT NULL DEFAULT 1,   -- So luong muon
    fldTrang_thai   NVARCHAR(20) NOT NULL DEFAULT N'Đang mượn',  -- Đang mượn / Đã trả
    CONSTRAINT FK_PM_DocGia FOREIGN KEY (fldMa_dg)   REFERENCES tblDocGia(fldMa_dg),
    CONSTRAINT FK_PM_Sach   FOREIGN KEY (fldMa_sach) REFERENCES tblSach(fldMa_sach)
);
GO

/* ============================================================
   DU LIEU MAU
   ============================================================ */

/* ---- tblUser ---- */
INSERT INTO tblUser (fldUser, fldPassword, fldName, fldQuyen) VALUES
(N'admin',   N'123456', N'Nguyễn Văn Quản', N'Admin'),
(N'thuthu1', N'123456', N'Trần Thị Hoa',    N'Nhân viên'),
(N'thuthu2', N'123456', N'Lê Minh Tuấn',    N'Nhân viên'),
(N'thuthu3', N'123456', N'Phạm Thu Hà',     N'Nhân viên'),
(N'guest',   N'123456', N'Hoàng Đức Anh',   N'Nhân viên');

/* ---- tblTheLoai ---- */
INSERT INTO tblTheLoai (fldMa_tl, fldTen_tl) VALUES
(N'TL01', N'Văn học Việt Nam'),
(N'TL02', N'Văn học nước ngoài'),
(N'TL03', N'Công nghệ thông tin'),
(N'TL04', N'Kinh tế - Quản lý'),
(N'TL05', N'Khoa học - Đời sống'),
(N'TL06', N'Thiếu nhi'),
(N'TL07', N'Lịch sử - Địa lý');

/* ---- tblSach ---- */
INSERT INTO tblSach (fldMa_sach, fldTen_sach, fldTac_gia, fldMa_tl, fldNha_xb, fldNam_xb, fldSo_luong, fldGia_tien) VALUES
(N'S001', N'Dế Mèn phiêu lưu ký',     N'Tô Hoài',          N'TL06', N'NXB Kim Đồng',        2019, 15,  45000),
(N'S002', N'Tắt đèn',                  N'Ngô Tất Tố',       N'TL01', N'NXB Văn học',         2018, 10,  52000),
(N'S003', N'Số đỏ',                    N'Vũ Trọng Phụng',   N'TL01', N'NXB Văn học',         2020,  8,  68000),
(N'S004', N'Nhà giả kim',              N'Paulo Coelho',     N'TL02', N'NXB Hội Nhà văn',     2017, 12,  79000),
(N'S005', N'Lập trình Java cơ bản',    N'Nguyễn Văn Hiệp',  N'TL03', N'NXB Giáo dục',        2021, 20, 120000),
(N'S006', N'Cơ sở dữ liệu SQL Server', N'Trần Thanh Bình',  N'TL03', N'NXB Thống kê',        2020, 18, 135000),
(N'S007', N'Đắc nhân tâm',             N'Dale Carnegie',    N'TL04', N'NXB Tổng hợp TP.HCM', 2016, 25,  86000),
(N'S008', N'Quản trị học căn bản',     N'Phạm Quang Huy',   N'TL04', N'NXB Kinh tế',         2019,  9,  98000),
(N'S009', N'Lược sử thời gian',        N'Stephen Hawking',  N'TL05', N'NXB Trẻ',             2018,  7, 110000),
(N'S010', N'Việt Nam sử lược',         N'Trần Trọng Kim',   N'TL07', N'NXB Văn hóa',         2015,  6,  95000);

/* ---- tblDocGia (fldGioi_tinh: 1 = Nam, 0 = Nu) ---- */
INSERT INTO tblDocGia (fldMa_dg, fldHo_va_ten, fldNgay_sinh, fldGioi_tinh, fldDia_chi, fldSDT, fldEmail) VALUES
(N'DG001', N'Nguyễn Thị Lan',  '15/03/2003', 0, N'Ninh Bình', N'0901234567', N'lan.nt@gmail.com'),
(N'DG002', N'Trần Văn Nam',    '21/07/2002', 1, N'Hà Nội',    N'0912345678', N'nam.tv@gmail.com'),
(N'DG003', N'Lê Thị Mai',      '02/11/2004', 0, N'Thanh Hóa', N'0923456789', N'mai.lt@gmail.com'),
(N'DG004', N'Phạm Quốc Bảo',   '30/01/2001', 1, N'Nam Định',  N'0934567890', N'bao.pq@gmail.com'),
(N'DG005', N'Hoàng Thu Trang', '09/09/2003', 0, N'Hải Phòng', N'0945678901', N'trang.ht@gmail.com'),
(N'DG006', N'Đặng Minh Khoa',  '18/05/2002', 1, N'Đà Nẵng',   N'0956789012', N'khoa.dm@gmail.com'),
(N'DG007', N'Vũ Ngọc Ánh',     '25/12/2004', 0, N'Hà Nam',    N'0967890123', N'anh.vn@gmail.com');

/* ---- tblPhieuMuon ---- */
INSERT INTO tblPhieuMuon (fldMa_pm, fldMa_dg, fldMa_sach, fldNgay_muon, fldNgay_hen_tra, fldNgay_tra, fldSo_luong, fldTrang_thai) VALUES
(N'PM001', N'DG001', N'S001', '01/11/2026', '15/11/2026', '10/11/2026', 1, N'Đã trả'),
(N'PM002', N'DG002', N'S005', '05/11/2026', '19/11/2026', '18/11/2026', 1, N'Đã trả'),
(N'PM003', N'DG003', N'S004', '20/11/2026', '04/12/2026', NULL,         1, N'Đang mượn'),
(N'PM004', N'DG004', N'S006', '25/11/2026', '09/12/2026', NULL,         2, N'Đang mượn'),
(N'PM005', N'DG005', N'S007', '01/12/2026', '15/12/2026', NULL,         1, N'Đang mượn'),
(N'PM006', N'DG006', N'S002', '03/12/2026', '17/12/2026', NULL,         1, N'Đang mượn'),
(N'PM007', N'DG007', N'S009', '05/12/2026', '19/12/2026', '12/12/2026', 1, N'Đã trả');
GO

/* ---- Kiem tra nhanh ---- */
SELECT s.fldMa_sach, s.fldTen_sach, t.fldTen_tl, s.fldSo_luong
FROM tblSach s INNER JOIN tblTheLoai t ON s.fldMa_tl = t.fldMa_tl;
