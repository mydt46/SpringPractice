
## FILTER: CORS và CSRF

| K/n  | Mục đích                                        |
|------| ----------------------------------------------- |
| CORS | Kiểm soát frontend domain nào được phép gọi API |
| CSRF | Chống giả mạo request từ website khác           |

### CORS = Cross-Origin Resource Sharing

Vì sao browser phải chặn?
Nếu không chặn:
* website độc hại có thể gọi API của hệ thống khác
* đọc response
* đánh cắp data người dùng

CORS chỉ là browser security (Curl, Postman, server-to-server:không bị CORS).
CORS ngăn browser frontend đọc response

### CSRF = Cross Site Request Forgery.
chống website khác giả mạo user gửi request.

Khi nào cần CSRF?

| Authentication kiểu gì         | Có cần CSRF    |
| ------------------------------ | -------------- |
| Session + Cookie               | ✅ cần          |
| JWT trong localStorage         | ❌ thường không |
| JWT trong Authorization header | ❌ thường không |
| OAuth2 login bằng session      | ✅ cần          |
| Traditional MVC Thymeleaf      | ✅ cần          |

Vì sao nhiều project lại disable? Vì hiện đại thường dùng:
* JWT
* REST API
* stateless authentication

Không dùng:
* session cookie

### Kiến trúc phổ biến hiện nay

Frontend:
React/Vue/Angular

Backend:
Spring Boot REST API

Auth:
JWT access token

=> thường:

* cors(enable)
* csrf(disable)
* session(stateless)