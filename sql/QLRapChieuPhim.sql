/*====================================================
    QUAN LY RAP CHIEU PHIM
    SQL SERVER - FULL SCRIPT
    12 BANG - DU LIEU MAU
    KHONG DANG NHAP - KHONG PHAN QUYEN
    TAT CA GHE DEU LA GHE THUONG, KHONG PHU THU
====================================================*/

USE master;
GO

IF DB_ID(N'QLRapChieuPhim') IS NULL
BEGIN
    CREATE DATABASE QLRapChieuPhim;
END
GO

USE QLRapChieuPhim;
GO

/*====================================================
    PHAN 1: XOA CAC BANG CU
====================================================*/

DROP TABLE IF EXISTS ChiTietHoaDon;
DROP TABLE IF EXISTS Ve;
DROP TABLE IF EXISTS HoaDon;
DROP TABLE IF EXISTS SuatChieu;
DROP TABLE IF EXISTS Ghe;
DROP TABLE IF EXISTS PhongChieu;
DROP TABLE IF EXISTS Combo;
DROP TABLE IF EXISTS KhachHang;
DROP TABLE IF EXISTS NhanVien;
DROP TABLE IF EXISTS Phim_TheLoai;
DROP TABLE IF EXISTS Phim;
DROP TABLE IF EXISTS TheLoai;
GO

/*====================================================
    PHAN 2: TAO 12 BANG
====================================================*/

CREATE TABLE TheLoai (
    MaTheLoai INT IDENTITY(1,1) PRIMARY KEY,
    TenTheLoai NVARCHAR(100) NOT NULL UNIQUE,
    MoTa NVARCHAR(255)
);
GO

CREATE TABLE Phim (
    MaPhim INT IDENTITY(1,1) PRIMARY KEY,
    TenPhim NVARCHAR(200) NOT NULL,
    DaoDien NVARCHAR(100),
    DienVien NVARCHAR(255),
    ThoiLuong INT NOT NULL CHECK (ThoiLuong > 0),
    NgayKhoiChieu DATE,
    NgayKetThuc DATE,
    NgonNgu NVARCHAR(50),
    DoTuoi NVARCHAR(30),
    MoTa NVARCHAR(500),
    HinhAnh NVARCHAR(255),
    TrangThai NVARCHAR(50) DEFAULT N'Đang chiếu',
    CHECK (
        NgayKetThuc IS NULL
        OR NgayKhoiChieu IS NULL
        OR NgayKetThuc >= NgayKhoiChieu
    )
);
GO

CREATE TABLE Phim_TheLoai (
    MaPhim INT NOT NULL,
    MaTheLoai INT NOT NULL,
    PRIMARY KEY (MaPhim, MaTheLoai),
    FOREIGN KEY (MaPhim) REFERENCES Phim(MaPhim),
    FOREIGN KEY (MaTheLoai) REFERENCES TheLoai(MaTheLoai)
);
GO

CREATE TABLE NhanVien (
    MaNhanVien INT IDENTITY(1,1) PRIMARY KEY,
    HoTen NVARCHAR(100) NOT NULL,
    GioiTinh NVARCHAR(10),
    NgaySinh DATE,
    SoDienThoai VARCHAR(15),
    Email VARCHAR(100),
    DiaChi NVARCHAR(255),
    ChucVu NVARCHAR(100),
    NgayVaoLam DATE,
    TrangThai NVARCHAR(50) DEFAULT N'Đang làm'
);
GO

CREATE TABLE KhachHang (
    MaKhachHang INT IDENTITY(1,1) PRIMARY KEY,
    HoTen NVARCHAR(100) NOT NULL,
    SoDienThoai VARCHAR(15) UNIQUE,
    Email VARCHAR(100),
    NgaySinh DATE,
    GioiTinh NVARCHAR(10),
    DiaChi NVARCHAR(255),
    NgayDangKy DATE DEFAULT GETDATE()
);
GO

CREATE TABLE PhongChieu (
    MaPhong INT IDENTITY(1,1) PRIMARY KEY,
    TenPhong NVARCHAR(100) NOT NULL UNIQUE,
    LoaiPhong NVARCHAR(50),
    SoLuongGhe INT NOT NULL CHECK (SoLuongGhe > 0),
    TrangThai NVARCHAR(50) DEFAULT N'Hoạt động'
);
GO

CREATE TABLE Ghe (
    MaGhe INT IDENTITY(1,1) PRIMARY KEY,
    MaGheCode NVARCHAR(30) NOT NULL UNIQUE,
    MaPhong INT NOT NULL,
    TenGhe NVARCHAR(20) NOT NULL,
    LoaiGhe NVARCHAR(50) DEFAULT N'Thường',
    GiaPhuThu DECIMAL(18,2) DEFAULT 0 CHECK (GiaPhuThu >= 0),
    TrangThai NVARCHAR(50) DEFAULT N'Hoạt động',
    FOREIGN KEY (MaPhong) REFERENCES PhongChieu(MaPhong),
    CONSTRAINT UQ_Ghe_Phong_Ten UNIQUE (MaPhong, TenGhe)
);
GO

CREATE TABLE SuatChieu (
    MaSuatChieu INT IDENTITY(1,1) PRIMARY KEY,
    MaPhim INT NOT NULL,
    MaPhong INT NOT NULL,
    NgayChieu DATE NOT NULL,
    GioBatDau TIME NOT NULL,
    GioKetThuc TIME NOT NULL,
    GiaVe DECIMAL(18,2) NOT NULL CHECK (GiaVe > 0),
    TrangThai NVARCHAR(50) DEFAULT N'Đang mở bán',
    FOREIGN KEY (MaPhim) REFERENCES Phim(MaPhim),
    FOREIGN KEY (MaPhong) REFERENCES PhongChieu(MaPhong),
    CHECK (GioKetThuc > GioBatDau)
);
GO

CREATE TABLE HoaDon (
    MaHoaDon INT IDENTITY(1,1) PRIMARY KEY,
    MaNhanVien INT NOT NULL,
    MaKhachHang INT NULL,
    NgayLap DATETIME DEFAULT GETDATE(),
    TongTien DECIMAL(18,2) DEFAULT 0 CHECK (TongTien >= 0),
    PhuongThucThanhToan NVARCHAR(50),
    TrangThai NVARCHAR(50) DEFAULT N'Đã thanh toán',
    FOREIGN KEY (MaNhanVien) REFERENCES NhanVien(MaNhanVien),
    FOREIGN KEY (MaKhachHang) REFERENCES KhachHang(MaKhachHang)
);
GO

CREATE TABLE Ve (
    MaVe INT IDENTITY(1,1) PRIMARY KEY,
    MaSuatChieu INT NOT NULL,
    MaGhe INT NOT NULL,
    MaHoaDon INT NULL,
    GiaVe DECIMAL(18,2) NOT NULL CHECK (GiaVe > 0),
    NgayDat DATETIME DEFAULT GETDATE(),
    TrangThai NVARCHAR(50) DEFAULT N'Đã bán',
    FOREIGN KEY (MaSuatChieu) REFERENCES SuatChieu(MaSuatChieu),
    FOREIGN KEY (MaGhe) REFERENCES Ghe(MaGhe),
    FOREIGN KEY (MaHoaDon) REFERENCES HoaDon(MaHoaDon),
    CONSTRAINT UQ_Ve_SuatChieu_Ghe UNIQUE (MaSuatChieu, MaGhe)
);
GO

CREATE TABLE Combo (
    MaCombo INT IDENTITY(1,1) PRIMARY KEY,
    TenCombo NVARCHAR(100) NOT NULL,
    MoTa NVARCHAR(255),
    Gia DECIMAL(18,2) NOT NULL CHECK (Gia >= 0),
    SoLuong INT DEFAULT 0 CHECK (SoLuong >= 0),
    TrangThai NVARCHAR(50) DEFAULT N'Đang bán'
);
GO

CREATE TABLE ChiTietHoaDon (
    MaChiTiet INT IDENTITY(1,1) PRIMARY KEY,
    MaHoaDon INT NOT NULL,
    MaVe INT NULL,
    MaCombo INT NULL,
    SoLuong INT NOT NULL DEFAULT 1 CHECK (SoLuong > 0),
    DonGia DECIMAL(18,2) NOT NULL CHECK (DonGia >= 0),
    ThanhTien DECIMAL(18,2) NOT NULL CHECK (ThanhTien >= 0),
    FOREIGN KEY (MaHoaDon) REFERENCES HoaDon(MaHoaDon),
    FOREIGN KEY (MaVe) REFERENCES Ve(MaVe),
    FOREIGN KEY (MaCombo) REFERENCES Combo(MaCombo),
    CONSTRAINT CK_ChiTietHoaDon_LoaiHang
    CHECK (
        (MaVe IS NOT NULL AND MaCombo IS NULL AND SoLuong = 1)
        OR
        (MaVe IS NULL AND MaCombo IS NOT NULL)
    )
);
GO

/*====================================================
    PHAN 3: THEM DU LIEU MAU
====================================================*/

/* 1. THE LOAI */
INSERT INTO TheLoai (TenTheLoai, MoTa) VALUES
(N'Hành động', N'Phim hành động'),
(N'Tình cảm', N'Phim tình cảm'),
(N'Hài', N'Phim hài'),
(N'Kinh dị', N'Phim kinh dị'),
(N'Hoạt hình', N'Phim hoạt hình'),
(N'Khoa học viễn tưởng', N'Phim khoa học viễn tưởng'),
(N'Phiêu lưu', N'Phim phiêu lưu'),
(N'Tâm lý', N'Phim tâm lý'),
(N'Gia đình', N'Phim gia đình'),
(N'Tài liệu', N'Phim tài liệu');
GO

/* 2. PHIM */
INSERT INTO Phim
(TenPhim, DaoDien, DienVien, ThoiLuong, NgayKhoiChieu, NgayKetThuc,
 NgonNgu, DoTuoi, MoTa, HinhAnh, TrangThai)
VALUES
(N'Mắt Biếc', N'Victor Vũ', N'Trần Nghĩa, Trúc Anh', 117, '2026-10-01', '2026-12-31', N'Tiếng Việt', N'P', N'Phim tình cảm Việt Nam', N'images/matbiec.jpg', N'Đang chiếu'),
(N'Bố Già', N'Trấn Thành', N'Trấn Thành, Tuấn Trần', 128, '2026-10-10', '2026-12-31', N'Tiếng Việt', N'P', N'Phim gia đình và tình cảm', N'images/bogia.jpg', N'Đang chiếu'),
(N'Avengers: Endgame', N'Anthony Russo', N'Robert Downey Jr., Chris Evans', 181, '2026-09-01', '2026-12-31', N'Tiếng Anh', N'T13', N'Cuộc chiến của các siêu anh hùng', N'images/avengers.jpg', N'Đang chiếu'),
(N'Frozen', N'Chris Buck', N'Kristen Bell, Idina Menzel', 102, '2026-09-15', '2026-12-31', N'Tiếng Anh', N'P', N'Phim hoạt hình về hai chị em', N'images/frozen.jpg', N'Đang chiếu'),
(N'Đêm Kinh Hoàng', N'Nguyễn Văn A', N'Diễn viên A, Diễn viên B', 110, '2026-10-20', '2026-12-31', N'Tiếng Việt', N'T16', N'Phim kinh dị', N'images/demkinhhoang.jpg', N'Đang chiếu'),
(N'Vũ Trụ Bí Ẩn', N'Trần Văn B', N'Diễn viên C, Diễn viên D', 125, '2026-10-25', '2026-12-31', N'Tiếng Việt', N'T13', N'Phim khoa học viễn tưởng', N'images/vutrubian.jpg', N'Đang chiếu'),
(N'Nhà Bà Nữ', N'Trấn Thành', N'Lê Giang, Uyển Ân', 102, '2026-11-01', '2027-01-31', N'Tiếng Việt', N'T16', N'Phim gia đình Việt Nam', N'images/nhabanu.jpg', N'Đang chiếu'),
(N'Lật Mặt', N'Lý Hải', N'Lý Hải, Đinh Y Nhung', 135, '2026-11-02', '2027-01-31', N'Tiếng Việt', N'T16', N'Phim hành động và tâm lý', N'images/latmat.jpg', N'Đang chiếu'),
(N'Doraemon', N'Takumi Doyama', N'Mizuta Wasabi', 105, '2026-11-03', '2027-01-31', N'Tiếng Nhật', N'P', N'Phim hoạt hình phiêu lưu', N'images/doraemon.jpg', N'Đang chiếu'),
(N'Kung Fu Panda', N'Mark Osborne', N'Jack Black', 92, '2026-11-04', '2027-01-31', N'Tiếng Anh', N'P', N'Phim hoạt hình hài hước', N'images/kungfupanda.jpg', N'Đang chiếu'),
(N'Đất Rừng Phương Nam', N'Nguyễn Quang Dũng', N'Tuấn Trần, Hạo Khang', 110, '2026-11-05', '2027-01-31', N'Tiếng Việt', N'P', N'Phim phiêu lưu Việt Nam', N'images/datrung.jpg', N'Đang chiếu'),
(N'Interstellar', N'Christopher Nolan', N'Matthew McConaughey', 169, '2026-11-06', '2027-01-31', N'Tiếng Anh', N'T13', N'Phim khoa học viễn tưởng', N'images/interstellar.jpg', N'Đang chiếu');

/* 2. PHIM */
INSERT INTO Phim
(TenPhim, DaoDien, DienVien, ThoiLuong, NgayKhoiChieu, NgayKetThuc,
 NgonNgu, DoTuoi, MoTa, HinhAnh, TrangThai)
VALUES
(N'Avatar', N'James Cameron', N'Sam Worthington, Zoe Saldana', 162, '2026-11-10', '2027-01-31', N'Tiếng Anh', N'T13', N'Cuộc hành trình khám phá hành tinh Pandora', N'images/avatar.jpg', N'Đang chiếu'),
(N'Blade Runner 2049', N'Denis Villeneuve', N'Ryan Gosling, Harrison Ford', 164, '2026-11-10', '2027-01-31', N'Tiếng Anh', N'T16', N'Thế giới tương lai nơi con người và người nhân tạo tồn tại', N'images/blade_runner.jpg', N'Đang chiếu'),
(N'Captain America: Civil War', N'Anthony Russo', N'Chris Evans, Robert Downey Jr.', 147, '2026-11-10', '2027-01-31', N'Tiếng Anh', N'T13', N'Cuộc xung đột giữa các siêu anh hùng Avengers', N'images/captain_america_civil_war.jpg', N'Đang chiếu'),
(N'Breaking Bad', N'Vince Gilligan', N'Bryan Cranston, Aaron Paul', 60, '2026-11-10', '2027-01-31', N'Tiếng Anh', N'T18', N'Câu chuyện về giáo viên hóa học bước vào thế giới tội phạm', N'images/breaking_bad.jpg', N'Đang chiếu'),
(N'Dune', N'Denis Villeneuve', N'Timothée Chalamet, Zendaya', 155, '2026-11-10', '2027-01-31', N'Tiếng Anh', N'T13', N'Cuộc chiến quyền lực trên hành tinh sa mạc Arrakis', N'images/dune.jpg', N'Đang chiếu'),
(N'Finding Nemo', N'Andrew Stanton', N'Albert Brooks, Ellen DeGeneres', 100, '2026-11-10', '2027-01-31', N'Tiếng Anh', N'P', N'Cuộc hành trình tìm kiếm chú cá Nemo giữa đại dương', N'images/finding_nemo.jpg', N'Đang chiếu'),
(N'Gladiator', N'Ridley Scott', N'Russell Crowe, Joaquin Phoenix', 155, '2026-11-10', '2027-01-31', N'Tiếng Anh', N'T16', N'Vị tướng La Mã chiến đấu để trả thù và giành lại danh dự', N'images/gladiator.jpg', N'Đang chiếu'),
(N'Inception', N'Christopher Nolan', N'Leonardo DiCaprio, Joseph Gordon-Levitt', 148, '2026-11-10', '2027-01-31', N'Tiếng Anh', N'T13', N'Những nhiệm vụ xâm nhập và thao túng giấc mơ', N'images/inception.jpg', N'Đang chiếu'),
(N'Inside Out', N'Pete Docter', N'Amy Poehler, Phyllis Smith', 95, '2026-11-10', '2027-01-31', N'Tiếng Anh', N'P', N'Cuộc phiêu lưu của những cảm xúc bên trong tâm trí cô bé Riley', N'images/inside_out.jpg', N'Đang chiếu'),
(N'Iron Man', N'Jon Favreau', N'Robert Downey Jr., Gwyneth Paltrow', 126, '2026-11-10', '2027-01-31', N'Tiếng Anh', N'T13', N'Tỷ phú Tony Stark chế tạo bộ giáp Iron Man và trở thành siêu anh hùng', N'images/iron_man.jpg', N'Đang chiếu'),
(N'Jurassic World', N'Colin Trevorrow', N'Chris Pratt, Bryce Dallas Howard', 124, '2026-11-10', '2027-01-31', N'Tiếng Anh', N'T13', N'Những con khủng long nguy hiểm thoát khỏi khu công viên', N'images/jurassic_world.jpg', N'Đang chiếu'),
(N'Kill Bill', N'Quentin Tarantino', N'Uma Thurman, David Carradine', 111, '2026-11-10', '2027-01-31', N'Tiếng Anh', N'T18', N'Câu chuyện báo thù của một nữ sát thủ', N'images/kill_bill.jpg', N'Đang chiếu'),
(N'Mai', N'Trấn Thành', N'Phương Anh Đào, Tuấn Trần', 131, '2026-11-10', '2027-01-31', N'Tiếng Việt', N'T18', N'Câu chuyện tình yêu, tổn thương và những lựa chọn trong cuộc sống', N'images/mai.jpg', N'Đang chiếu'),
(N'Mưa Đỏ', N'Đặng Thái Huyền', N'Phim Việt Nam', 120, '2026-11-10', '2027-01-31', N'Tiếng Việt', N'T16', N'Bộ phim về chiến tranh và những người lính', N'images/muado.jpg', N'Đang chiếu'),
(N'My Neighbor Totoro', N'Hayao Miyazaki', N'Noriko Hidaka, Chika Sakamoto', 86, '2026-11-10', '2027-01-31', N'Tiếng Nhật', N'P', N'Cuộc gặp gỡ kỳ diệu của hai chị em với Totoro', N'images/my_neighbor_totoro.jpg', N'Đang chiếu'),
(N'Parasite', N'Bong Joon-ho', N'Song Kang-ho, Choi Woo-shik', 132, '2026-11-10', '2027-01-31', N'Tiếng Hàn', N'T16', N'Câu chuyện về hai gia đình thuộc những tầng lớp xã hội khác nhau', N'images/parasite.jpg', N'Đang chiếu'),
(N'Pulp Fiction', N'Quentin Tarantino', N'John Travolta, Samuel L. Jackson', 154, '2026-11-10', '2027-01-31', N'Tiếng Anh', N'T18', N'Những câu chuyện tội phạm đan xen trong thế giới ngầm', N'images/pulp_fiction.jpg', N'Đang chiếu'),
(N'Spirited Away', N'Hayao Miyazaki', N'Rumi Hiiragi, Miyu Irino', 125, '2026-11-10', '2027-01-31', N'Tiếng Nhật', N'P', N'Cuộc phiêu lưu kỳ ảo của cô bé Chihiro tại thế giới linh hồn', N'images/spirited_away.jpg', N'Đang chiếu'),
(N'Titanic', N'James Cameron', N'Leonardo DiCaprio, Kate Winslet', 195, '2026-11-10', '2027-01-31', N'Tiếng Anh', N'T13', N'Chuyện tình trên con tàu Titanic trong chuyến hành trình định mệnh', N'images/titanic.jpg', N'Đang chiếu'),
(N'The Dark Knight', N'Christopher Nolan', N'Christian Bale, Heath Ledger', 152, '2026-11-10', '2027-01-31', N'Tiếng Anh', N'T16', N'Batman đối đầu với Joker trong cuộc chiến bảo vệ Gotham', N'images/the_dark_knight.jpg', N'Đang chiếu'),
(N'The Hobbit', N'Peter Jackson', N'Martin Freeman, Ian McKellen', 169, '2026-11-10', '2027-01-31', N'Tiếng Anh', N'T13', N'Bilbo Baggins tham gia chuyến hành trình đến vùng đất của rồng Smaug', N'images/the_hobbit.jpg', N'Đang chiếu'),
(N'The Lord of the Rings', N'Peter Jackson', N'Elijah Wood, Ian McKellen', 178, '2026-11-10', '2027-01-31', N'Tiếng Anh', N'T13', N'Cuộc hành trình tiêu diệt chiếc nhẫn quyền lực và cứu Trung Địa', N'images/the_lord_of_the_rings.jpg', N'Đang chiếu'),
(N'The Prestige', N'Christopher Nolan', N'Hugh Jackman, Christian Bale', 130, '2026-11-10', '2027-01-31', N'Tiếng Anh', N'T13', N'Cuộc cạnh tranh giữa hai nhà ảo thuật với những bí mật đầy bất ngờ', N'images/the_prestige.jpg', N'Đang chiếu'),
(N'Up', N'Pete Docter', N'Edward Asner, Jordan Nagai', 96, '2026-11-10', '2027-01-31', N'Tiếng Anh', N'P', N'Ông lão Carl thực hiện chuyến phiêu lưu bằng ngôi nhà bay', N'images/up.jpg', N'Đang chiếu'),
(N'Whiplash', N'Damien Chazelle', N'Miles Teller, J. K. Simmons', 107, '2026-11-10', '2027-01-31', N'Tiếng Anh', N'T16', N'Cuộc theo đuổi sự hoàn hảo trong âm nhạc của một tay trống trẻ', N'images/whiplash.jpg', N'Đang chiếu');

GO

/* 3. PHIM - THE LOAI */
INSERT INTO Phim_TheLoai (MaPhim, MaTheLoai) VALUES
(1,2),(1,8),(2,2),(2,3),(2,9),(3,1),(3,6),(3,7),
(4,5),(4,7),(5,4),(6,6),(6,7),(7,3),(7,8),(7,9),
(8,1),(8,8),(9,5),(9,7),(10,3),(10,5),(11,7),(11,9),
(12,6),(12,7);
GO

/* 4. BỔ SUNG THỂ LOẠI CHO CÁC PHIM CÒN THIẾU */
INSERT INTO Phim_TheLoai (MaPhim, MaTheLoai) VALUES
-- 13. Mai: Tình cảm, Tâm lý
(13,2),(13,8),
-- 14. Mưa Đỏ: Hành động, Tâm lý
(14,1),(14,8),
-- 15. My Neighbor Totoro: Hoạt hình, Gia đình
(15,5),(15,9),
-- 16. Parasite: Tâm lý, Hài
(16,3),(16,8),
-- 17. Pulp Fiction: Hành động, Tâm lý
(17,1),(17,8),
-- 18. Spirited Away: Hoạt hình, Phiêu lưu
(18,5),(18,7),
-- 19. Titanic: Tình cảm, Tâm lý
(19,2),(19,8),
-- 20. The Dark Knight: Hành động, Tâm lý
(20,1),(20,8),
-- 21. The Hobbit: Phiêu lưu, Hành động
(21,1),(21,7),
-- 22. The Lord of the Rings: Phiêu lưu, Hành động
(22,1),(22,7),
-- 23. The Prestige: Tâm lý, Khoa học viễn tưởng
(23,6),(23,8),
-- 24. Up: Hoạt hình, Phiêu lưu, Gia đình
(24,5),(24,7),(24,9),
-- 25. Whiplash: Tâm lý, Tình cảm
(25,2),(25,8);

GO

/* 4. NHAN VIEN */
INSERT INTO NhanVien
(HoTen, GioiTinh, NgaySinh, SoDienThoai, Email, DiaChi, ChucVu, NgayVaoLam, TrangThai)
VALUES
(N'Nguyễn Văn An',N'Nam','2000-05-10','0901000001','an@gmail.com',N'Cần Thơ',N'Quản lý','2024-01-01',N'Đang làm'),
(N'Trần Thị Bình',N'Nữ','2002-08-15','0901000002','binh@gmail.com',N'Cà Mau',N'Nhân viên bán vé','2024-03-01',N'Đang làm'),
(N'Lê Văn Cường',N'Nam','2001-11-20','0901000003','cuong@gmail.com',N'Cần Thơ',N'Nhân viên bán vé','2025-01-10',N'Đang làm'),
(N'Phạm Thị Dung',N'Nữ','2003-02-12','0901000004','dung@gmail.com',N'Hậu Giang',N'Nhân viên dịch vụ','2025-05-01',N'Đang làm'),
(N'Hoàng Văn Minh',N'Nam','1999-07-25','0901000005','minh@gmail.com',N'Cần Thơ',N'Nhân viên kỹ thuật','2024-06-01',N'Đang làm'),
(N'Võ Thị Ngọc',N'Nữ','2001-03-14','0901000006','ngoc@gmail.com',N'Cà Mau',N'Nhân viên bán vé','2025-02-01',N'Đang làm'),
(N'Đặng Quốc Huy',N'Nam','2000-09-22','0901000007','huy@gmail.com',N'Vĩnh Long',N'Nhân viên bán vé','2025-03-01',N'Đang làm'),
(N'Bùi Thị Mai',N'Nữ','2002-12-11','0901000008','mai@gmail.com',N'Sóc Trăng',N'Nhân viên dịch vụ','2025-04-01',N'Đang làm'),
(N'Phan Minh Khang',N'Nam','1998-06-18','0901000009','khang@gmail.com',N'Cần Thơ',N'Quản lý','2023-08-01',N'Đang làm'),
(N'Ngô Thị Lan',N'Nữ','2001-01-09','0901000010','lan@gmail.com',N'Cà Mau',N'Nhân viên bán vé','2025-06-01',N'Đang làm');
GO

/* 5. KHACH HANG */
INSERT INTO KhachHang
(HoTen, SoDienThoai, Email, NgaySinh, GioiTinh, DiaChi)
VALUES
(N'Nguyễn Minh Tuấn','0912000001','tuan@gmail.com','2002-01-15',N'Nam',N'Cần Thơ'),
(N'Trần Ngọc Lan','0912000002','lan2@gmail.com','2003-04-20',N'Nữ',N'Cà Mau'),
(N'Lê Hoàng Nam','0912000003','nam@gmail.com','2001-09-10',N'Nam',N'Vĩnh Long'),
(N'Phạm Thị Hoa','0912000004','hoa@gmail.com','2004-06-12',N'Nữ',N'Cần Thơ'),
(N'Võ Thanh Tùng','0912000005','tung@gmail.com','2000-12-05',N'Nam',N'Sóc Trăng'),
(N'Đặng Thị Mai','0912000006','mai2@gmail.com','2002-03-18',N'Nữ',N'Cà Mau'),
(N'Nguyễn Hoàng Phúc','0912000007','phuc@gmail.com','2001-07-21',N'Nam',N'Cần Thơ'),
(N'Lý Thị Hồng','0912000008','hong@gmail.com','2003-02-17',N'Nữ',N'Bạc Liêu'),
(N'Trần Quốc Bảo','0912000009','bao@gmail.com','1999-11-08',N'Nam',N'Vĩnh Long'),
(N'Phạm Ngọc Anh','0912000010','anh@gmail.com','2002-05-25',N'Nữ',N'Cà Mau'),
(N'Vũ Minh Đức','0912000011','duc@gmail.com','2000-10-30',N'Nam',N'Cần Thơ'),
(N'Đỗ Thị Thảo','0912000012','thao@gmail.com','2001-08-14',N'Nữ',N'Sóc Trăng'),
(N'Hoàng Gia Huy','0912000013','huy@gmail.com','2004-01-19',N'Nam',N'Hậu Giang'),
(N'Nguyễn Thị Trúc','0912000014','truc@gmail.com','2003-06-23',N'Nữ',N'Cà Mau'),
(N'Bùi Thanh Sơn','0912000015','son@gmail.com','1998-04-12',N'Nam',N'Cần Thơ'),
(N'Đặng Ngọc Yến','0912000016','yen@gmail.com','2002-09-16',N'Nữ',N'Vĩnh Long'),
(N'Phan Anh Tú','0912000017','tu@gmail.com','2001-12-02',N'Nam',N'Bạc Liêu'),
(N'Lê Thị Kim','0912000018','kim@gmail.com','2003-07-07',N'Nữ',N'Cà Mau'),
(N'Võ Quốc Thịnh','0912000019','thinh@gmail.com','2000-02-28',N'Nam',N'Sóc Trăng'),
(N'Trương Mỹ Linh','0912000020','linh@gmail.com','2004-10-10',N'Nữ',N'Cần Thơ');
GO

/* 6. PHONG CHIEU */
INSERT INTO PhongChieu (TenPhong, LoaiPhong, SoLuongGhe, TrangThai) VALUES
(N'Phòng 01',N'2D',30,N'Hoạt động'),
(N'Phòng 02',N'3D',30,N'Hoạt động'),
(N'Phòng 03',N'IMAX',30,N'Hoạt động'),
(N'Phòng 04',N'2D',30,N'Hoạt động'),
(N'Phòng 05',N'3D',30,N'Hoạt động'),
(N'Phòng 06',N'2D',30,N'Hoạt động');
GO

/* 7. GHE - TAT CA DEU LA GHE THUONG, GIA PHU THU = 0 */

/* GHE PHONG 01 */
INSERT INTO Ghe (MaGheCode, MaPhong, TenGhe, LoaiGhe, GiaPhuThu, TrangThai) VALUES
    ('P01-A1',1,N'A1',N'Thường',0,N'Hoạt động'),
    ('P01-A2',1,N'A2',N'Thường',0,N'Hoạt động'),
    ('P01-A3',1,N'A3',N'Thường',0,N'Hoạt động'),
    ('P01-A4',1,N'A4',N'Thường',0,N'Hoạt động'),
    ('P01-A5',1,N'A5',N'Thường',0,N'Hoạt động'),
    ('P01-B1',1,N'B1',N'Thường',0,N'Hoạt động'),
    ('P01-B2',1,N'B2',N'Thường',0,N'Hoạt động'),
    ('P01-B3',1,N'B3',N'Thường',0,N'Hoạt động'),
    ('P01-B4',1,N'B4',N'Thường',0,N'Hoạt động'),
    ('P01-B5',1,N'B5',N'Thường',0,N'Hoạt động'),
    ('P01-C1',1,N'C1',N'Thường',0,N'Hoạt động'),
    ('P01-C2',1,N'C2',N'Thường',0,N'Hoạt động'),
    ('P01-C3',1,N'C3',N'Thường',0,N'Hoạt động'),
    ('P01-C4',1,N'C4',N'Thường',0,N'Hoạt động'),
    ('P01-C5',1,N'C5',N'Thường',0,N'Hoạt động'),
    ('P01-D1',1,N'D1',N'Thường',0,N'Hoạt động'),
    ('P01-D2',1,N'D2',N'Thường',0,N'Hoạt động'),
    ('P01-D3',1,N'D3',N'Thường',0,N'Hoạt động'),
    ('P01-D4',1,N'D4',N'Thường',0,N'Hoạt động'),
    ('P01-D5',1,N'D5',N'Thường',0,N'Hoạt động'),
    ('P01-E1',1,N'E1',N'Thường',0,N'Hoạt động'),
    ('P01-E2',1,N'E2',N'Thường',0,N'Hoạt động'),
    ('P01-E3',1,N'E3',N'Thường',0,N'Hoạt động'),
    ('P01-E4',1,N'E4',N'Thường',0,N'Hoạt động'),
    ('P01-E5',1,N'E5',N'Thường',0,N'Hoạt động'),
    ('P01-F1',1,N'F1',N'Thường',0,N'Hoạt động'),
    ('P01-F2',1,N'F2',N'Thường',0,N'Hoạt động'),
    ('P01-F3',1,N'F3',N'Thường',0,N'Hoạt động'),
    ('P01-F4',1,N'F4',N'Thường',0,N'Hoạt động'),
    ('P01-F5',1,N'F5',N'Thường',0,N'Hoạt động');
GO

/* GHE PHONG 02 */
INSERT INTO Ghe (MaGheCode, MaPhong, TenGhe, LoaiGhe, GiaPhuThu, TrangThai) VALUES
    ('P02-A1',2,N'A1',N'Thường',0,N'Hoạt động'),
    ('P02-A2',2,N'A2',N'Thường',0,N'Hoạt động'),
    ('P02-A3',2,N'A3',N'Thường',0,N'Hoạt động'),
    ('P02-A4',2,N'A4',N'Thường',0,N'Hoạt động'),
    ('P02-A5',2,N'A5',N'Thường',0,N'Hoạt động'),
    ('P02-B1',2,N'B1',N'Thường',0,N'Hoạt động'),
    ('P02-B2',2,N'B2',N'Thường',0,N'Hoạt động'),
    ('P02-B3',2,N'B3',N'Thường',0,N'Hoạt động'),
    ('P02-B4',2,N'B4',N'Thường',0,N'Hoạt động'),
    ('P02-B5',2,N'B5',N'Thường',0,N'Hoạt động'),
    ('P02-C1',2,N'C1',N'Thường',0,N'Hoạt động'),
    ('P02-C2',2,N'C2',N'Thường',0,N'Hoạt động'),
    ('P02-C3',2,N'C3',N'Thường',0,N'Hoạt động'),
    ('P02-C4',2,N'C4',N'Thường',0,N'Hoạt động'),
    ('P02-C5',2,N'C5',N'Thường',0,N'Hoạt động'),
    ('P02-D1',2,N'D1',N'Thường',0,N'Hoạt động'),
    ('P02-D2',2,N'D2',N'Thường',0,N'Hoạt động'),
    ('P02-D3',2,N'D3',N'Thường',0,N'Hoạt động'),
    ('P02-D4',2,N'D4',N'Thường',0,N'Hoạt động'),
    ('P02-D5',2,N'D5',N'Thường',0,N'Hoạt động'),
    ('P02-E1',2,N'E1',N'Thường',0,N'Hoạt động'),
    ('P02-E2',2,N'E2',N'Thường',0,N'Hoạt động'),
    ('P02-E3',2,N'E3',N'Thường',0,N'Hoạt động'),
    ('P02-E4',2,N'E4',N'Thường',0,N'Hoạt động'),
    ('P02-E5',2,N'E5',N'Thường',0,N'Hoạt động'),
    ('P02-F1',2,N'F1',N'Thường',0,N'Hoạt động'),
    ('P02-F2',2,N'F2',N'Thường',0,N'Hoạt động'),
    ('P02-F3',2,N'F3',N'Thường',0,N'Hoạt động'),
    ('P02-F4',2,N'F4',N'Thường',0,N'Hoạt động'),
    ('P02-F5',2,N'F5',N'Thường',0,N'Hoạt động');
GO

/* GHE PHONG 03 */
INSERT INTO Ghe (MaGheCode, MaPhong, TenGhe, LoaiGhe, GiaPhuThu, TrangThai) VALUES
    ('P03-A1',3,N'A1',N'Thường',0,N'Hoạt động'),
    ('P03-A2',3,N'A2',N'Thường',0,N'Hoạt động'),
    ('P03-A3',3,N'A3',N'Thường',0,N'Hoạt động'),
    ('P03-A4',3,N'A4',N'Thường',0,N'Hoạt động'),
    ('P03-A5',3,N'A5',N'Thường',0,N'Hoạt động'),
    ('P03-B1',3,N'B1',N'Thường',0,N'Hoạt động'),
    ('P03-B2',3,N'B2',N'Thường',0,N'Hoạt động'),
    ('P03-B3',3,N'B3',N'Thường',0,N'Hoạt động'),
    ('P03-B4',3,N'B4',N'Thường',0,N'Hoạt động'),
    ('P03-B5',3,N'B5',N'Thường',0,N'Hoạt động'),
    ('P03-C1',3,N'C1',N'Thường',0,N'Hoạt động'),
    ('P03-C2',3,N'C2',N'Thường',0,N'Hoạt động'),
    ('P03-C3',3,N'C3',N'Thường',0,N'Hoạt động'),
    ('P03-C4',3,N'C4',N'Thường',0,N'Hoạt động'),
    ('P03-C5',3,N'C5',N'Thường',0,N'Hoạt động'),
    ('P03-D1',3,N'D1',N'Thường',0,N'Hoạt động'),
    ('P03-D2',3,N'D2',N'Thường',0,N'Hoạt động'),
    ('P03-D3',3,N'D3',N'Thường',0,N'Hoạt động'),
    ('P03-D4',3,N'D4',N'Thường',0,N'Hoạt động'),
    ('P03-D5',3,N'D5',N'Thường',0,N'Hoạt động'),
    ('P03-E1',3,N'E1',N'Thường',0,N'Hoạt động'),
    ('P03-E2',3,N'E2',N'Thường',0,N'Hoạt động'),
    ('P03-E3',3,N'E3',N'Thường',0,N'Hoạt động'),
    ('P03-E4',3,N'E4',N'Thường',0,N'Hoạt động'),
    ('P03-E5',3,N'E5',N'Thường',0,N'Hoạt động'),
    ('P03-F1',3,N'F1',N'Thường',0,N'Hoạt động'),
    ('P03-F2',3,N'F2',N'Thường',0,N'Hoạt động'),
    ('P03-F3',3,N'F3',N'Thường',0,N'Hoạt động'),
    ('P03-F4',3,N'F4',N'Thường',0,N'Hoạt động'),
    ('P03-F5',3,N'F5',N'Thường',0,N'Hoạt động');
GO

/* GHE PHONG 04 */
INSERT INTO Ghe (MaGheCode, MaPhong, TenGhe, LoaiGhe, GiaPhuThu, TrangThai) VALUES
    ('P04-A1',4,N'A1',N'Thường',0,N'Hoạt động'),
    ('P04-A2',4,N'A2',N'Thường',0,N'Hoạt động'),
    ('P04-A3',4,N'A3',N'Thường',0,N'Hoạt động'),
    ('P04-A4',4,N'A4',N'Thường',0,N'Hoạt động'),
    ('P04-A5',4,N'A5',N'Thường',0,N'Hoạt động'),
    ('P04-B1',4,N'B1',N'Thường',0,N'Hoạt động'),
    ('P04-B2',4,N'B2',N'Thường',0,N'Hoạt động'),
    ('P04-B3',4,N'B3',N'Thường',0,N'Hoạt động'),
    ('P04-B4',4,N'B4',N'Thường',0,N'Hoạt động'),
    ('P04-B5',4,N'B5',N'Thường',0,N'Hoạt động'),
    ('P04-C1',4,N'C1',N'Thường',0,N'Hoạt động'),
    ('P04-C2',4,N'C2',N'Thường',0,N'Hoạt động'),
    ('P04-C3',4,N'C3',N'Thường',0,N'Hoạt động'),
    ('P04-C4',4,N'C4',N'Thường',0,N'Hoạt động'),
    ('P04-C5',4,N'C5',N'Thường',0,N'Hoạt động'),
    ('P04-D1',4,N'D1',N'Thường',0,N'Hoạt động'),
    ('P04-D2',4,N'D2',N'Thường',0,N'Hoạt động'),
    ('P04-D3',4,N'D3',N'Thường',0,N'Hoạt động'),
    ('P04-D4',4,N'D4',N'Thường',0,N'Hoạt động'),
    ('P04-D5',4,N'D5',N'Thường',0,N'Hoạt động'),
    ('P04-E1',4,N'E1',N'Thường',0,N'Hoạt động'),
    ('P04-E2',4,N'E2',N'Thường',0,N'Hoạt động'),
    ('P04-E3',4,N'E3',N'Thường',0,N'Hoạt động'),
    ('P04-E4',4,N'E4',N'Thường',0,N'Hoạt động'),
    ('P04-E5',4,N'E5',N'Thường',0,N'Hoạt động'),
    ('P04-F1',4,N'F1',N'Thường',0,N'Hoạt động'),
    ('P04-F2',4,N'F2',N'Thường',0,N'Hoạt động'),
    ('P04-F3',4,N'F3',N'Thường',0,N'Hoạt động'),
    ('P04-F4',4,N'F4',N'Thường',0,N'Hoạt động'),
    ('P04-F5',4,N'F5',N'Thường',0,N'Hoạt động');
GO

/* GHE PHONG 05 */
INSERT INTO Ghe (MaGheCode, MaPhong, TenGhe, LoaiGhe, GiaPhuThu, TrangThai) VALUES
    ('P05-A1',5,N'A1',N'Thường',0,N'Hoạt động'),
    ('P05-A2',5,N'A2',N'Thường',0,N'Hoạt động'),
    ('P05-A3',5,N'A3',N'Thường',0,N'Hoạt động'),
    ('P05-A4',5,N'A4',N'Thường',0,N'Hoạt động'),
    ('P05-A5',5,N'A5',N'Thường',0,N'Hoạt động'),
    ('P05-B1',5,N'B1',N'Thường',0,N'Hoạt động'),
    ('P05-B2',5,N'B2',N'Thường',0,N'Hoạt động'),
    ('P05-B3',5,N'B3',N'Thường',0,N'Hoạt động'),
    ('P05-B4',5,N'B4',N'Thường',0,N'Hoạt động'),
    ('P05-B5',5,N'B5',N'Thường',0,N'Hoạt động'),
    ('P05-C1',5,N'C1',N'Thường',0,N'Hoạt động'),
    ('P05-C2',5,N'C2',N'Thường',0,N'Hoạt động'),
    ('P05-C3',5,N'C3',N'Thường',0,N'Hoạt động'),
    ('P05-C4',5,N'C4',N'Thường',0,N'Hoạt động'),
    ('P05-C5',5,N'C5',N'Thường',0,N'Hoạt động'),
    ('P05-D1',5,N'D1',N'Thường',0,N'Hoạt động'),
    ('P05-D2',5,N'D2',N'Thường',0,N'Hoạt động'),
    ('P05-D3',5,N'D3',N'Thường',0,N'Hoạt động'),
    ('P05-D4',5,N'D4',N'Thường',0,N'Hoạt động'),
    ('P05-D5',5,N'D5',N'Thường',0,N'Hoạt động'),
    ('P05-E1',5,N'E1',N'Thường',0,N'Hoạt động'),
    ('P05-E2',5,N'E2',N'Thường',0,N'Hoạt động'),
    ('P05-E3',5,N'E3',N'Thường',0,N'Hoạt động'),
    ('P05-E4',5,N'E4',N'Thường',0,N'Hoạt động'),
    ('P05-E5',5,N'E5',N'Thường',0,N'Hoạt động'),
    ('P05-F1',5,N'F1',N'Thường',0,N'Hoạt động'),
    ('P05-F2',5,N'F2',N'Thường',0,N'Hoạt động'),
    ('P05-F3',5,N'F3',N'Thường',0,N'Hoạt động'),
    ('P05-F4',5,N'F4',N'Thường',0,N'Hoạt động'),
    ('P05-F5',5,N'F5',N'Thường',0,N'Hoạt động');
GO

/* GHE PHONG 06 */
INSERT INTO Ghe (MaGheCode, MaPhong, TenGhe, LoaiGhe, GiaPhuThu, TrangThai) VALUES
    ('P06-A1',6,N'A1',N'Thường',0,N'Hoạt động'),
    ('P06-A2',6,N'A2',N'Thường',0,N'Hoạt động'),
    ('P06-A3',6,N'A3',N'Thường',0,N'Hoạt động'),
    ('P06-A4',6,N'A4',N'Thường',0,N'Hoạt động'),
    ('P06-A5',6,N'A5',N'Thường',0,N'Hoạt động'),
    ('P06-B1',6,N'B1',N'Thường',0,N'Hoạt động'),
    ('P06-B2',6,N'B2',N'Thường',0,N'Hoạt động'),
    ('P06-B3',6,N'B3',N'Thường',0,N'Hoạt động'),
    ('P06-B4',6,N'B4',N'Thường',0,N'Hoạt động'),
    ('P06-B5',6,N'B5',N'Thường',0,N'Hoạt động'),
    ('P06-C1',6,N'C1',N'Thường',0,N'Hoạt động'),
    ('P06-C2',6,N'C2',N'Thường',0,N'Hoạt động'),
    ('P06-C3',6,N'C3',N'Thường',0,N'Hoạt động'),
    ('P06-C4',6,N'C4',N'Thường',0,N'Hoạt động'),
    ('P06-C5',6,N'C5',N'Thường',0,N'Hoạt động'),
    ('P06-D1',6,N'D1',N'Thường',0,N'Hoạt động'),
    ('P06-D2',6,N'D2',N'Thường',0,N'Hoạt động'),
    ('P06-D3',6,N'D3',N'Thường',0,N'Hoạt động'),
    ('P06-D4',6,N'D4',N'Thường',0,N'Hoạt động'),
    ('P06-D5',6,N'D5',N'Thường',0,N'Hoạt động'),
    ('P06-E1',6,N'E1',N'Thường',0,N'Hoạt động'),
    ('P06-E2',6,N'E2',N'Thường',0,N'Hoạt động'),
    ('P06-E3',6,N'E3',N'Thường',0,N'Hoạt động'),
    ('P06-E4',6,N'E4',N'Thường',0,N'Hoạt động'),
    ('P06-E5',6,N'E5',N'Thường',0,N'Hoạt động'),
    ('P06-F1',6,N'F1',N'Thường',0,N'Hoạt động'),
    ('P06-F2',6,N'F2',N'Thường',0,N'Hoạt động'),
    ('P06-F3',6,N'F3',N'Thường',0,N'Hoạt động'),
    ('P06-F4',6,N'F4',N'Thường',0,N'Hoạt động'),
    ('P06-F5',6,N'F5',N'Thường',0,N'Hoạt động');
GO

/* 8. SUAT CHIEU */
INSERT INTO SuatChieu
(MaPhim, MaPhong, NgayChieu, GioBatDau, GioKetThuc, GiaVe, TrangThai)
VALUES
(1,1,'2026-11-16','08:00','10:00',70000,N'Đang mở bán'),
(2,1,'2026-11-16','10:30','12:40',75000,N'Đang mở bán'),
(3,2,'2026-11-16','08:00','11:10',90000,N'Đang mở bán'),
(4,2,'2026-11-16','11:30','13:20',70000,N'Đang mở bán'),
(5,3,'2026-11-16','08:00','10:00',80000,N'Đang mở bán'),
(6,3,'2026-11-16','10:30','12:40',85000,N'Đang mở bán'),
(7,4,'2026-11-16','08:00','09:50',80000,N'Đang mở bán'),
(8,4,'2026-11-16','10:15','12:30',85000,N'Đang mở bán'),
(9,5,'2026-11-16','08:00','09:45',70000,N'Đang mở bán'),
(10,5,'2026-11-16','10:15','11:50',70000,N'Đang mở bán'),
(11,6,'2026-11-16','08:00','10:00',75000,N'Đang mở bán'),
(12,6,'2026-11-16','10:30','13:20',90000,N'Đang mở bán'),

(1,1,'2026-11-17','08:00','10:00',70000,N'Đang mở bán'),
(3,2,'2026-11-17','08:00','11:10',90000,N'Đang mở bán'),
(4,3,'2026-11-17','08:00','09:50',70000,N'Đang mở bán'),
(7,4,'2026-11-17','08:00','09:50',80000,N'Đang mở bán'),
(9,5,'2026-11-17','08:00','09:45',70000,N'Đang mở bán'),
(12,6,'2026-11-17','08:00','10:50',90000,N'Đang mở bán'),

(2,1,'2026-11-18','08:00','10:10',75000,N'Đang mở bán'),
(5,2,'2026-11-18','08:00','10:00',80000,N'Đang mở bán'),
(6,3,'2026-11-18','08:00','10:10',85000,N'Đang mở bán'),
(8,4,'2026-11-18','08:00','10:15',85000,N'Đang mở bán'),
(10,5,'2026-11-18','08:00','09:35',70000,N'Đang mở bán'),
(11,6,'2026-11-18','08:00','09:50',75000,N'Đang mở bán'),

(1,1,'2026-11-19','14:00','16:00',70000,N'Đang mở bán'),
(3,2,'2026-11-19','14:00','17:10',90000,N'Đang mở bán'),
(7,3,'2026-11-19','14:00','15:50',80000,N'Đang mở bán'),
(9,4,'2026-11-19','14:00','15:45',70000,N'Đang mở bán'),
(10,5,'2026-11-19','14:00','15:35',70000,N'Đang mở bán'),
(12,6,'2026-11-19','14:00','16:50',90000,N'Đang mở bán');
GO

/* 9. COMBO */
INSERT INTO Combo (TenCombo, MoTa, Gia, SoLuong, TrangThai) VALUES
(N'Combo 1',N'1 bắp rang + 1 nước',45000,100,N'Đang bán'),
(N'Combo 2',N'1 bắp rang lớn + 2 nước',75000,100,N'Đang bán'),
(N'Combo 3',N'2 bắp rang + 2 nước',95000,80,N'Đang bán'),
(N'Combo 4',N'1 bắp rang caramel + 1 nước',55000,50,N'Đang bán'),
(N'Nước ngọt',N'1 ly nước ngọt',20000,200,N'Đang bán'),
(N'Bắp rang',N'1 hộp bắp rang',30000,150,N'Đang bán'),
(N'Combo gia đình',N'2 bắp rang + 3 nước',110000,60,N'Đang bán'),
(N'Combo đôi',N'1 bắp rang + 2 nước',65000,70,N'Đang bán'),
(N'Nước suối',N'1 chai nước suối',15000,100,N'Đang bán'),
(N'Bắp caramel',N'1 hộp bắp caramel',35000,80,N'Đang bán');
GO

/* 10. HOA DON MAU */
INSERT INTO HoaDon
(MaNhanVien, MaKhachHang, NgayLap, TongTien, PhuongThucThanhToan, TrangThai)
VALUES
(2,1,'2026-11-16 08:15:00',115000,N'Tiền mặt',N'Đã thanh toán'),
(3,2,'2026-11-16 08:20:00',135000,N'Chuyển khoản',N'Đã thanh toán'),
(2,3,'2026-11-16 08:30:00',165000,N'Tiền mặt',N'Đã thanh toán'),
(3,4,'2026-11-16 09:00:00',95000,N'Chuyển khoản',N'Đã thanh toán'),
(2,5,'2026-11-16 09:15:00',145000,N'Tiền mặt',N'Đã thanh toán');
GO

/* 11. VE MAU - CAC GHE DA BAN */
INSERT INTO Ve (MaSuatChieu, MaGhe, MaHoaDon, GiaVe, TrangThai) VALUES
(1,1,1,70000,N'Đã bán'),
(1,2,2,70000,N'Đã bán'),
(1,3,3,70000,N'Đã bán'),
(1,4,4,70000,N'Đã bán'),
(1,5,5,70000,N'Đã bán'),
(3,31,1,90000,N'Đã bán'),
(3,32,2,90000,N'Đã bán'),
(7,91,3,80000,N'Đã bán'),
(9,121,4,70000,N'Đã bán'),
(11,151,5,75000,N'Đã bán');
GO

/* 12. CHI TIET HOA DON */
INSERT INTO ChiTietHoaDon
(MaHoaDon, MaVe, MaCombo, SoLuong, DonGia, ThanhTien)
VALUES
(1,1,NULL,1,70000,70000),
(1,NULL,1,1,45000,45000),
(2,2,NULL,1,70000,70000),
(2,NULL,2,1,75000,75000),
(3,3,NULL,1,70000,70000),
(3,NULL,3,1,95000,95000),
(4,4,NULL,1,70000,70000),
(4,NULL,5,1,20000,20000),
(4,NULL,6,1,30000,30000),
(5,5,NULL,1,70000,70000),
(5,NULL,2,1,75000,75000);
GO

ALTER TABLE HoaDon
ADD TenKhachHangLe NVARCHAR(100) NULL;

USE QLRapChieuPhim;
GO

-- 1. Tạo bảng TaiKhoan
CREATE TABLE TaiKhoan (
    MaTaiKhoan INT IDENTITY(1,1) PRIMARY KEY,
    TenDangNhap VARCHAR(50) NOT NULL UNIQUE,
    MatKhau VARCHAR(50) NOT NULL,
    VaiTro NVARCHAR(30) NOT NULL,
    MaNhanVien INT NOT NULL UNIQUE,

    NgayTao DATETIME DEFAULT GETDATE(),
    TrangThai NVARCHAR(20) DEFAULT N'Hoạt động',

    FOREIGN KEY (MaNhanVien)
        REFERENCES NhanVien(MaNhanVien),

    CHECK (VaiTro IN (N'Quản lý', N'Nhân viên bán vé')),
    CHECK (TrangThai IN (N'Hoạt động', N'Đã khóa'))
);
GO

-- 2. Thêm tài khoản Quản lý
INSERT INTO TaiKhoan
    (TenDangNhap, MatKhau, VaiTro, MaNhanVien)
VALUES
    ('nv001', '123456', N'Quản lý', 1),
    ('nv009', '123456', N'Quản lý', 9);

-- 3. Thêm tài khoản Nhân viên bán vé
INSERT INTO TaiKhoan
    (TenDangNhap, MatKhau, VaiTro, MaNhanVien)
VALUES
    ('nv002', '123456', N'Nhân viên bán vé', 2),
    ('nv003', '123456', N'Nhân viên bán vé', 3),
    ('nv007', '123456', N'Nhân viên bán vé', 7),
    ('nv008', '123456', N'Nhân viên bán vé', 8),
    ('nv010', '123456', N'Nhân viên bán vé', 10);
GO

-- 4. Kiểm tra tài khoản
SELECT * FROM TaiKhoan;
GO

USE QLRapChieuPhim;
GO

ALTER TABLE TaiKhoan ALTER COLUMN MatKhau VARCHAR(200) NOT NULL;
GO

SELECT COL_LENGTH('TaiKhoan', 'MatKhau') AS DoDaiMatKhau;