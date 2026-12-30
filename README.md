🎬 PHẦN MỀM QUẢN LÝ RẠP CHIẾU PHIM

Nhóm 4 - DH23TIN09 - Nam Cần Thơ University

Nguyễn Viết Anh Quân - 237736

Dương Hoà Phát - 237576



1. Giới thiệu dự án
Phần mềm quản lý rạp chiếu phim được xây dựng nhằm hỗ trợ quản lý các hoạt động của một rạp chiếu phim, giúp việc quản lý thông tin phim, lịch chiếu, phòng chiếu, vé xem phim và khách hàng trở nên thuận tiện, nhanh chóng và chính xác.
Dự án được phát triển bằng ngôn ngữ Java trên Eclipse IDE.

2. Công nghệ sử dụng
Ngôn ngữ lập trình: Java.
IDE: Eclipse IDE.
Cơ sở dữ liệu: MySQL (nếu dự án sử dụng).
Kết nối cơ sở dữ liệu: JDBC.
Giao diện: Java Swing (nếu dự án sử dụng).
Quản lý mã nguồn: Git (nếu có).

3. Chức năng chính
3.1. Quản lý phim
Thêm phim mới.
Cập nhật thông tin phim.
Xóa phim.
Tìm kiếm phim.
Xem danh sách phim.
3.2. Quản lý phòng chiếu
Thêm phòng chiếu.
Cập nhật thông tin phòng.
Xóa phòng chiếu.
Quản lý số lượng ghế trong phòng.
3.3. Quản lý lịch chiếu
Thêm lịch chiếu.
Cập nhật lịch chiếu.
Xóa lịch chiếu.
Theo dõi thời gian chiếu của từng bộ phim.
3.4. Quản lý vé
Đặt vé xem phim.
Thanh toán vé.
Kiểm tra thông tin vé.
Quản lý tình trạng ghế.
3.5. Quản lý khách hàng
Thêm khách hàng.
Cập nhật thông tin khách hàng.
Tìm kiếm khách hàng.
Xem lịch sử đặt vé.
3.6. Quản lý nhân viên
Thêm, sửa, xóa thông tin nhân viên.
Quản lý tài khoản đăng nhập.
Phân quyền người dùng.
3.7. Thống kê và báo cáo
Thống kê doanh thu.
Thống kê số lượng vé bán ra.
Thống kê phim được xem nhiều.
Báo cáo hoạt động kinh doanh.

4. Yêu cầu hệ thống
Hệ điều hành: Windows 10/11 hoặc hệ điều hành hỗ trợ Java.
Cài đặt JDK 17 trở lên (tùy phiên bản Java của dự án).
Eclipse IDE.
MySQL Server (nếu sử dụng MySQL).
Máy tính có đủ bộ nhớ để chạy Eclipse và cơ sở dữ liệu.

5. Hướng dẫn cài đặt và chạy chương trình trên Eclipse
Bước 1: Cài đặt môi trường
Cài đặt JDK.
Cài đặt Eclipse IDE.
Cài đặt MySQL Server nếu dự án sử dụng cơ sở dữ liệu MySQL.
Bước 2: Import project vào Eclipse
Mở Eclipse IDE.
Chọn File → Import.
Chọn General → Existing Projects into Workspace.
Nhấn Next.
Chọn thư mục chứa source code dự án.
Chọn project cần import.
Nhấn Finish.
Bước 3: Cấu hình cơ sở dữ liệu
Nếu dự án sử dụng MySQL:
Khởi động MySQL Server.
Tạo cơ sở dữ liệu theo tên được cấu hình trong source code.
Import file SQL đi kèm dự án (nếu có).
Kiểm tra thông tin kết nối database:
Host: localhost
Port: 1433
Username: root (hoặc tài khoản đã cấu hình).
Password: mật khẩu MySQL của bạn.
Kiểm tra thư viện JDBC đã được thêm vào project.
Bước 4: Chạy chương trình
Mở project trong Eclipse.
Tìm file chứa hàm main().
Nhấn chuột phải vào file.
Chọn Run As → Java Application.
Chương trình sẽ khởi chạy giao diện quản lý rạp chiếu phim.

6. Hướng dẫn sử dụng
Quản lý phim
Truy cập chức năng Quản lý phim.
Nhập thông tin phim.
Sử dụng các nút Thêm, Sửa, Xóa và Tìm kiếm.
Quản lý lịch chiếu
Chọn phim cần tạo lịch chiếu.
Chọn phòng chiếu.
Nhập ngày giờ chiếu.
Lưu thông tin lịch chiếu.
Bán vé
Chọn phim và suất chiếu.
Chọn ghế ngồi.
Nhập thông tin khách hàng.
Xác nhận đặt vé và thanh toán.
Thống kê doanh thu
Truy cập chức năng Thống kê.
Chọn khoảng thời gian cần thống kê.
Xem kết quả doanh thu và số lượng vé bán ra.

