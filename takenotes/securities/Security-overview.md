### Giới thiệu
Spring Security là một framework mạnh mẽ trong hệ sinh thái Spring, dùng để xác thực và kiểm soát truy cập. Chúng ta có thể dễ dàng mở rộng nó để đáp ứng nhu cầu bảo mật của các hệ thống hiện tại.

Tuy nhiên, Spring Security khó học hơn một số công nghệ khác như JPA. Nhiều người mới bắt đầu thấy khó khăn khi tự viết một bản demo nhanh chóng bằng cách xem video hoặc đọc tài liệu, và có thể bỏ cuộc.

### Giới thiệu dự án
Hướng dẫn Spring Security JWT là một demo về xác thực và ủy quyền dựa trên Spring Boot và Spring Security, minh họa cách triển khai một hệ thống xác thực không trạng thái hiện đại sử dụng JWT (JSON Web Token). Dự án sử dụng Java 21 và Spring Boot 3.5.0, kết hợp với Redis để triển khai đầy đủ chức năng xác thực người dùng, ủy quyền và quản lý phiên.

### Tech Stacks

* Framework: Spring Boot 3.5.0
* Secure Framework: Spring Security 6.5.0
* ORM Framework: JPA
* DB: MySql
* Bộ nhớ đệm: Redis
* Triển khai JWT: JJWT

Bạn có thể học được gì từ dự án này?

* Triển khai chức năng đăng nhập/đăng xuất và xác thực quyền bằng Spring Security + JWT
* Triển khai chức năng kiểm toán bằng JPA, và cách triển khai các mối quan hệ ánh xạ nhiều-nhiều thông qua các bảng liên quan

Nhiệm vụ bổ sung

* Nâng cấp Spring Boot lên phiên bản 3.x và JDK lên phiên bản 21.
* Thêm hỗ trợ cho cơ sở dữ liệu trong bộ nhớ H2, không cần MySQL. Khởi động dự án chỉ với một cú nhấp chuột. Sau khi khởi động, truy cập http://localhost:9333/api/h2-console (tên người dùng: root, mật khẩu: 123456).
* Tái cấu trúc mã xử lý ngoại lệ, tối ưu hóa cấu trúc trả về.
* Tạo bảng `role` mới, sau đó tạo bảng `role_user` mới để liên kết người dùng với các vai trò.
* Tái cấu trúc cấu trúc tệp.
* Thêm chức năng kiểm toán JPA.
* Chức năng đăng xuất: Redis lưu trữ thông tin mã thông báo (khóa -> ID người dùng, giá trị -> mã thông báo). Thông tin mã thông báo sẽ bị xóa khỏi Redis sau khi đăng xuất.
* Đăng nhập lại sẽ vô hiệu hóa mã thông báo được tạo trong lần đăng nhập trước (giải quyết vấn đề mã thông báo chưa hết hạn vẫn có thể sử dụng được): Đăng nhập lại sẽ cập nhật thông tin mã thông báo được lưu trữ trong Redis.

### Cách chạy dự án:
* `git clone https://github.com/Snailclimb/spring-security-jwt-guide.git`
* Mở dự án và đợi Maven tải xuống các phụ thuộc cần thiết. Nên sử dụng IntelliJ IDEA và đảm bảo rằng IntelliJ IDEA của bạn đã cài đặt plugin Lombok.
* Tải xuống Redis và cấu hình nó trong application.yaml. 
* Chạy dự án (các bảng dữ liệu liên quan sẽ được tạo tự động; nếu bạn không quen với điều này, vui lòng tham khảo JPA).

## APIs
### Register 
POST http://localhost:9333/api/users/sign-up

RequestBody:
{"userName":"123456","fullName":"daomy","password":"123456"}

Người dùng mới đăng ký sẽ tự động được gán vai trò Người dùng(USER) và Quản trị viên(ADMIN)

### Login
POST http://localhost:9333/api/auth/login

RequestBody:
{"username": "123456", "password": "123456","rememberMe":true}

### Logout
POST http://localhost:9333/api/auth/logout

### Testcase
Truy cập tài nguyên yêu cầu xác thực bằng Token:
Chúng tôi sử dụng yêu cầu GET để truy cập `/api/users`, và quyền truy cập cho giao diện này là:
* `@PreAuthorize("hasAnyRole('ROLE_USER','ROLE_MANAGER','ROLE_ADMIN')")`

Truy cập không có Token hoặc Token không hợp lệ: Chúng tôi đang sử dụng yêu cầu GET để truy cập /api/users, nhưng không có Token hoặc Token không hợp lệ.

Chúng tôi đã sử dụng yêu cầu DELETE để truy cập /api/users?username=xxx, mang theo một token hợp lệ, nhưng token đó không có đủ quyền truy cập.
