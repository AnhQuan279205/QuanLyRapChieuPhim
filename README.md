# 🎬 PHẦN MỀM QUẢN LÝ RẠP CHIẾU PHIM

\<p align="center">
&#x20; \<img src="images/banner.jpg" alt="Cinema Management Banner" width="100%">
\</p>

\<p align="center">
&#x20; \*\*Ứng dụng quản lý hoạt động rạp chiếu phim được phát triển bằng Java Swing và Microsoft SQL Server.\*\*
\</p>

\<p align="center">
&#x20; ![Java]\([https://img.shields.io/badge/Java-Swing-orange?logo=openjdk](https://img.shields.io/badge/Java-Swing-orange?logo=openjdk))
&#x20; ![Database]\([https://img.shields.io/badge/Database-SQL%20Server-red?logo=microsoftsqlserver](https://img.shields.io/badge/Database-SQL%20Server-red?logo=microsoftsqlserver))
&#x20; ![IDE]\([https://img.shields.io/badge/IDE-Eclipse-purple?logo=eclipseide](https://img.shields.io/badge/IDE-Eclipse-purple?logo=eclipseide))
&#x20; ![Status]\([https://img.shields.io/badge/Status-Developing-blue](https://img.shields.io/badge/Status-Developing-blue))
\</p>

---

## 📌 1. GIỚI THIỆU ĐỀ TÀI

**Phần mềm Quản lý Rạp Chiếu Phim (Cinema Management System)** là ứng dụng desktop được xây dựng nhằm hỗ trợ quản lý và vận hành các hoạt động cơ bản của một rạp chiếu phim.

Hệ thống được phát triển bằng ngôn ngữ Java, sử dụng thư viện Java Swing để xây dựng giao diện đồ họa và Microsoft SQL Server để lưu trữ, quản lý dữ liệu.

Phần mềm tập trung vào việc số hóa các nghiệp vụ quản lý phim, thể loại, phòng chiếu, ghế ngồi, suất chiếu, khách hàng, nhân viên, bán vé, hóa đơn, combo và thống kê doanh thu.

### 🎯 Mục tiêu đề tài

- Xây dựng phần mềm quản lý rạp chiếu phim với giao diện trực quan, dễ sử dụng.
- Hỗ trợ quản lý thông tin phim và lịch chiếu.
- Quản lý phòng chiếu, sơ đồ ghế và trạng thái ghế.
- Hỗ trợ quy trình bán vé, lựa chọn ghế và combo.
- Quản lý thông tin khách hàng, nhân viên và hóa đơn.
- Hỗ trợ tra cứu, thống kê và theo dõi doanh thu.
- Vận dụng kiến thức lập trình hướng đối tượng, Java Swing, JDBC và cơ sở dữ liệu quan hệ vào một sản phẩm thực tế.

---

## 👨‍🎓 2. THÔNG TIN SINH VIÊN

| Thông tin          | Nội dung                                 |
| ------------------ | ---------------------------------------- |
| Trường             | Đại học Nam Cần Thơ                      |
| Tên tiếng Anh      | Nam Can Tho University                   |
| Khoa               | Công nghệ thông tin                      |
| Lớp                | DH23TIN09                                |
| Họ và tên          | Nguyễn Viết Anh Quân                     |
| MSSV               | 237736                                   |
| Đề tài             | Xây dựng phần mềm quản lý rạp chiếu phim |
| Ngôn ngữ lập trình | Java                                     |
| Nền tảng           | Java Desktop Application                 |

---

## ⚙️ 3. CÔNG NGHỆ SỬ DỤNG

| Công nghệ             | Vai trò                           |
| --------------------- | --------------------------------- |
| Java                  | Ngôn ngữ lập trình chính          |
| Java Swing            | Xây dựng giao diện người dùng     |
| JDBC                  | Kết nối và thao tác cơ sở dữ liệu |
| Microsoft SQL Server  | Quản lý và lưu trữ dữ liệu        |
| Microsoft JDBC Driver | Kết nối Java với SQL Server       |
| Eclipse IDE           | Môi trường phát triển             |
| Git & GitHub          | Quản lý mã nguồn và phiên bản     |

### Kiến trúc hệ thống

Ứng dụng được tổ chức theo mô hình phân chia trách nhiệm giữa giao diện, xử lý nghiệp vụ và truy cập dữ liệu.

- **Frontend:** Hiển thị giao diện và tiếp nhận thao tác từ người dùng.
- **Backend:** Xử lý nghiệp vụ, kiểm tra dữ liệu và thực hiện các chức năng của hệ thống.
- **Database:** Lưu trữ dữ liệu và hỗ trợ truy vấn thông qua JDBC.

---

## ✨ 4. CÁC CHỨC NĂNG CHÍNH

### 4.1. Đăng nhập và quản lý tài khoản

- Đăng nhập vào hệ thống.
- Kiểm tra thông tin xác thực.
- Quản lý phiên đăng nhập người dùng.
- Hỗ trợ phân quyền theo tài khoản nếu được cấu hình trong hệ thống.

### 4.2. Quản lý phim

- Thêm, sửa, xóa thông tin phim.
- Cập nhật tên phim, thời lượng, mô tả và thông tin liên quan.
- Quản lý hình ảnh poster phim.
- Tìm kiếm và tra cứu phim.

### 4.3. Quản lý thể loại phim

- Thêm thể loại phim.
- Cập nhật thông tin thể loại.
- Xóa thể loại.
- Quản lý mối quan hệ giữa phim và thể loại.

### 4.4. Quản lý phòng chiếu

- Thêm, sửa và xóa phòng chiếu.
- Quản lý thông tin phòng.
- Theo dõi trạng thái phòng chiếu.

### 4.5. Quản lý ghế ngồi

- Quản lý danh sách ghế trong từng phòng.
- Hiển thị sơ đồ ghế.
- Theo dõi trạng thái ghế.
- Hỗ trợ lựa chọn ghế khi bán vé.

### 4.6. Quản lý suất chiếu

- Tạo và cập nhật suất chiếu.
- Liên kết phim với phòng chiếu.
- Quản lý thời gian bắt đầu và kết thúc suất chiếu.
- Theo dõi lịch chiếu.

### 4.7. Quản lý khách hàng

- Thêm khách hàng mới.
- Cập nhật thông tin khách hàng.
- Xóa thông tin khách hàng.
- Tìm kiếm theo mã, tên, số điện thoại và email.
- Theo dõi số lượng khách hàng.

### 4.8. Quản lý nhân viên

- Thêm, sửa và xóa nhân viên.
- Quản lý thông tin cá nhân.
- Tra cứu danh sách nhân viên.
- Hỗ trợ liên kết nhân viên với hoạt động bán vé.

### 4.9. Quản lý combo

- Thêm, sửa và xóa combo.
- Cập nhật tên, mô tả và giá bán.
- Quản lý số lượng tồn kho.
- Quản lý trạng thái kinh doanh.
- Hiển thị hình ảnh combo.

### 4.10. Bán vé

- Lựa chọn phim cần xem.
- Lựa chọn phòng chiếu và suất chiếu.
- Hiển thị sơ đồ ghế.
- Chọn nhiều ghế cho khách hàng.
- Lựa chọn combo đi kèm.
- Nhập thông tin khách hàng.
- Lựa chọn phương thức thanh toán.
- Tính tổng tiền hóa đơn.
- Lưu thông tin giao dịch bán vé.

### 4.11. Quản lý hóa đơn

- Theo dõi danh sách hóa đơn.
- Tra cứu thông tin giao dịch.
- Xem chi tiết hóa đơn.
- Quản lý thông tin vé và combo đi kèm.
- Hỗ trợ in hóa đơn.

### 4.12. Thống kê và báo cáo

- Theo dõi tình hình hoạt động kinh doanh.
- Thống kê doanh thu.
- Tổng hợp dữ liệu phục vụ quản lý.
- Hỗ trợ theo dõi và đánh giá hiệu quả hoạt động của rạp.

---

## 🗂️ 5. CẤU TRÚC DỰ ÁN

```text
QuanLyRapChieuPhim/
│
├── .settings/                  # Cấu hình Eclipse (không đưa lên Git)
├── bin/                        # File biên dịch (không đưa lên Git)
│
├── images/                     # Hình ảnh giao diện và poster
│   ├── avatar.jpg
│   ├── banner.jpg
│   ├── promo.jpg
│   ├── combo1.jpg
│   ├── combo2.jpg
│   └── ...
│
├── lib/                        # Thư viện bên ngoài
│   └── mssql-jdbc-13.6.0.jre11.jar
│
├── sql/                        # Script cơ sở dữ liệu
│   └── QLRapChieuPhim.sql
│
├── src/
│   │
│   ├── Backend/                # Xử lý nghiệp vụ và truy cập dữ liệu
│   │   ├── AuthDAO.java
│   │   ├── BanVeDAO.java
│   │   ├── BanVeService.java
│   │   ├── ComboDAO.java
│   │   ├── ComboService.java
│   │   ├── KhachHangDAO.java
│   │   ├── KhachHangService.java
│   │   ├── NhanVienDAO.java
│   │   ├── NhanVienService.java
│   │   └── ...
│   │
│   ├── Frontend/               # Giao diện Java Swing
│   │   ├── LoginFrame.java
│   │   ├── MainFrame.java
│   │   ├── DashboardPanel.java
│   │   ├── BanVePanel.java
│   │   ├── PhimPanel.java
│   │   ├── KhachHangPanel.java
│   │   ├── NhanVienPanel.java
│   │   └── ...
│   │
│   ├── Main/
│   │   └── Main.java           # Điểm khởi chạy ứng dụng
│   │
│   └── database/
│       ├── DatabaseConnection.java
│       └── TestConnection.java
│
├── .classpath
├── .project
├── .gitignore
└── README.md
```

---

## 🛠️ 6. HƯỚNG DẪN CÀI ĐẶT VÀ CHẠY DỰ ÁN

### 6.1. Yêu cầu hệ thống

Trước khi chạy ứng dụng, cần chuẩn bị:

- Java Development Kit (JDK) tương thích với cấu hình dự án.
- Eclipse IDE.
- Microsoft SQL Server.
- SQL Server Management Studio (SSMS).
- Microsoft JDBC Driver for SQL Server.

### 6.2. Clone dự án từ GitHub

Mở PowerShell hoặc Terminal và chạy:

```bash
git clone https://github.com/AnhQuan279205/QuanLyRapChieuPhim.git
```

Di chuyển vào thư mục dự án:

```bash
cd QuanLyRapChieuPhim
```

### 6.3. Tạo cơ sở dữ liệu

1. Mở SQL Server Management Studio.
2. Kết nối đến SQL Server.
3. Mở file `sql/QLRapChieuPhim.sql`.
4. Thực thi toàn bộ script để tạo cơ sở dữ liệu và các bảng cần thiết.
5. Kiểm tra cơ sở dữ liệu `QLRapChieuPhim` đã được tạo thành công.

### 6.4. Cấu hình kết nối SQL Server

Mở file:

```text
src/database/DatabaseConnection.java
```

Kiểm tra và cập nhật các thông số kết nối phù hợp với máy tính đang sử dụng:

```java
String url = "jdbc:sqlserver://localhost:1433;"
           + "databaseName=QLRapChieuPhim;"
           + "encrypt=true;"
           + "trustServerCertificate=true;";

String user = "YOUR_SQL_USERNAME";
String password = "YOUR_SQL_PASSWORD";
```

**Lưu ý:** Đây là ví dụ cấu hình. Hãy giữ nguyên cấu trúc kết nối thực tế của dự án và điều chỉnh máy chủ, cổng, phương thức xác thực cho phù hợp với SQL Server đang sử dụng.

### 6.5. Mở dự án bằng Eclipse

1. Khởi động Eclipse IDE.
2. Chọn `File` → `Import`.
3. Chọn `General` → `Existing Projects into Workspace`.
4. Chọn thư mục `QuanLyRapChieuPhim`.
5. Nhấn `Finish`.
6. Kiểm tra thư viện JDBC trong `Referenced Libraries`.
7. Chạy file `src/Main/Main.java`.

---

## 🗄️ 7. CƠ SỞ DỮ LIỆU

Hệ thống sử dụng Microsoft SQL Server để quản lý dữ liệu.

Các nhóm dữ liệu chính bao gồm:

| Bảng          | Chức năng                        |
| ------------- | -------------------------------- |
| TheLoai       | Lưu thông tin thể loại phim      |
| Phim          | Lưu thông tin phim               |
| Phim_TheLoai  | Liên kết phim với thể loại       |
| NhanVien      | Quản lý nhân viên                |
| KhachHang     | Quản lý khách hàng               |
| PhongChieu    | Quản lý phòng chiếu              |
| Ghe           | Quản lý ghế ngồi                 |
| SuatChieu     | Quản lý lịch chiếu               |
| HoaDon        | Lưu thông tin hóa đơn            |
| Ve            | Quản lý vé xem phim              |
| Combo         | Quản lý combo đồ ăn và thức uống |
| ChiTietHoaDon | Lưu chi tiết hóa đơn             |

> Chi tiết cấu trúc bảng, khóa chính, khóa ngoại và dữ liệu mẫu được trình bày trong file `sql/QLRapChieuPhim.sql`.

---

## 🔐 8. BẢO MẬT VÀ LƯU Ý

- Không công khai mật khẩu SQL Server hoặc thông tin đăng nhập cá nhân.
- Không đưa API Key hoặc thông tin bí mật vào mã nguồn công khai.
- Nên sử dụng biến môi trường hoặc file cấu hình riêng để quản lý thông tin nhạy cảm.
- Cần cấu hình SQL Server phù hợp trước khi chạy ứng dụng.
- Đảm bảo JDBC Driver tương thích với phiên bản Java đang sử dụng.

---

## 🚀 9. ĐỊNH HƯỚNG PHÁT TRIỂN

Một số chức năng có thể được nghiên cứu và tích hợp trong các phiên bản tiếp theo:

- Tích hợp ChatBot AI Cinema Assistant để tư vấn phim và hỗ trợ khách hàng.
- Tự động đề xuất phim dựa trên thể loại và sở thích.
- Nâng cấp chức năng phân quyền tài khoản.
- Cải thiện giao diện người dùng và trải nghiệm thao tác.
- Bổ sung báo cáo doanh thu trực quan.
- Hỗ trợ xuất hóa đơn PDF.
- Nghiên cứu phát triển phiên bản quản lý rạp chiếu phim trên nền tảng Web.

---

## 📷 10. HÌNH ẢNH MINH HỌA

Các hình ảnh poster, banner và combo được lưu trong thư mục `images/`.

Bạn có thể bổ sung ảnh chụp màn hình thực tế của ứng dụng tại đây để giới thiệu giao diện và các chức năng đã triển khai.

Ví dụ:

```markdown
### Giao diện đăng nhập
![Login](images/screenshots/login.png)

### Giao diện Dashboard
![Dashboard](images/screenshots/dashboard.png)

### Giao diện bán vé
![Ticket](images/screenshots/banve.png)
```

---

## 👨‍💻 11. TÁC GIẢ

\<p align="center">   \*\*NGUYỄN VIẾT ANH QUÂN\*\*   \<br>   MSSV: 237736   \<br>   Lớp: DH23TIN09   \<br>   Khoa Công nghệ thông tin   \<br>   \*\*NAM CAN THO UNIVERSITY\*\*   \<br>   Đại học Nam Cần Thơ \</p>

\<p align="center">   \<a href="[https://github.com/AnhQuan279205](https://github.com/AnhQuan279205)">     \<img src="[https://img.shields.io/badge/GitHub-AnhQuan279205-181717?logo=github](https://img.shields.io/badge/GitHub-AnhQuan279205-181717?logo=github)" alt="GitHub">   \</a>   \<a href="[https://github.com/AnhQuan279205/QuanLyRapChieuPhim](https://github.com/AnhQuan279205/QuanLyRapChieuPhim)">     \<img src="[https://img.shields.io/badge/Project-QuanLyRapChieuPhim-blue?logo=github](https://img.shields.io/badge/Project-QuanLyRapChieuPhim-blue?logo=github)" alt="Repository">   \</a> \</p>

---

\<p align="center">
&#x20; \*\*© 2026 Nguyễn Viết Anh Quân - DH23TIN09\*\*
&#x20; \<br>
&#x20; Nam Can Tho University
&#x20; \<br>
&#x20; \*Cinema Management System\*
\</p>
