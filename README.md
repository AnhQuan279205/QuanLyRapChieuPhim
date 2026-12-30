# 🎬 PHẦN MỀM QUẢN LÝ RẠP CHIẾU PHIM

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

## 🗂️ 4. CẤU TRÚC DỰ ÁN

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

## 🛠️ 5. HƯỚNG DẪN CÀI ĐẶT VÀ CHẠY DỰ ÁN

### 5.1. Yêu cầu hệ thống

Trước khi chạy ứng dụng, cần chuẩn bị:

- Java Development Kit (JDK) tương thích với cấu hình dự án.
- Eclipse IDE.
- Microsoft SQL Server.
- SQL Server Management Studio (SSMS).
- Microsoft JDBC Driver for SQL Server.

### 5.2. Clone dự án từ GitHub

Mở PowerShell hoặc Terminal và chạy:

```bash
git clone https://github.com/AnhQuan279205/QuanLyRapChieuPhim.git
```

Di chuyển vào thư mục dự án:

```bash
cd QuanLyRapChieuPhim
```

### 5.3. Tạo cơ sở dữ liệu

1. Mở SQL Server Management Studio.
2. Kết nối đến SQL Server.
3. Mở file `sql/QLRapChieuPhim.sql`.
4. Thực thi toàn bộ script để tạo cơ sở dữ liệu và các bảng cần thiết.
5. Kiểm tra cơ sở dữ liệu `QLRapChieuPhim` đã được tạo thành công.

### 5.4. Cấu hình kết nối SQL Server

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

### 5.5. Mở dự án bằng Eclipse

1. Khởi động Eclipse IDE.
2. Chọn `File` → `Import`.
3. Chọn `General` → `Existing Projects into Workspace`.
4. Chọn thư mục `QuanLyRapChieuPhim`.
5. Nhấn `Finish`.
6. Kiểm tra thư viện JDBC trong `Referenced Libraries`.
7. Chạy file `src/Main/Main.java`.

---

## 🔐 6. BẢO MẬT VÀ LƯU Ý

- Không công khai mật khẩu SQL Server hoặc thông tin đăng nhập cá nhân.
- Không đưa API Key hoặc thông tin bí mật vào mã nguồn công khai.
- Nên sử dụng biến môi trường hoặc file cấu hình riêng để quản lý thông tin nhạy cảm.
- Cần cấu hình SQL Server phù hợp trước khi chạy ứng dụng.
- Đảm bảo JDBC Driver tương thích với phiên bản Java đang sử dụng.

---

## 🚀 7. ĐỊNH HƯỚNG PHÁT TRIỂN

Một số chức năng có thể được nghiên cứu và tích hợp trong các phiên bản tiếp theo:

- Tích hợp ChatBot AI Cinema Assistant để tư vấn phim và hỗ trợ khách hàng.
- Tự động đề xuất phim dựa trên thể loại và sở thích.
- Nâng cấp chức năng phân quyền tài khoản.
- Cải thiện giao diện người dùng và trải nghiệm thao tác.
- Bổ sung báo cáo doanh thu trực quan.
- Hỗ trợ xuất hóa đơn PDF.
- Nghiên cứu phát triển phiên bản quản lý rạp chiếu phim trên nền tảng Web.

---

## 👨‍💻 8. TÁC GIẢ

\<p align="center">
&#x20; \*\*© 2026 Nguyễn Viết Anh Quân - DH23TIN09\*\*
&#x20; \<br>
&#x20; Nam Can Tho University
&#x20; \<br>
&#x20; \*Cinema Management System\*
\</p>
