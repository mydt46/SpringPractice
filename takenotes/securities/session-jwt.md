
## Security Notes

### câu chuyện về jwt

1. Cần thêm kỹ thuật nếu muốn thu hồi:

- jwt là stateless, nghĩa là phía server sẽ không lưu lại gì --> nói cách khác là "không thu hồi miễn phí": access token ngắn hạn, refresh token, token version hay introspection đều là các mô hình revoke được và đang dùng rất phổ biến

- 1 trường hợp đơn giản đó là logout, bạn không thể “delete” cái jwt đó đi vì server không lưu thông tin gì của token hay client cả, nếu ở thiết bị khác có jwt, thì nó vẫn hoạt động như bình thường.
- --> Khi bị “hack” acc, bạn cũng không thể thu hồi ngay tức khắc mà phải chờ token hết hạn. Việc logout chỉ đơn giản là xóa jwt ở phía client.
- Giải pháp cồng kềnh là phải lưu trữ lại “blacklist” của jwt (vào redis chẳng hạn), NHƯNG: lúc này hệ thống không còn stateless nữa, nó hoạt động không khác gì session, nhưng phức tạp và tốn kém hơn rất nhiều!

2. Gánh nặng về băng thông:
- Session chỉ là 1 chuỗi ký tự ngẫu nhiên ngắn 20 - 30 bytes, trong khi đó jwt có thể lên tới 2kb. 1 triệu request sẽ gây dư thừa khoảng 2gb băng thông. 
- Trên mạng di động chập chờn, nó cũng có thể gây nên độ trễ.
3. Lỗ hổng bảo mật:
- Hầu hết dev sẽ có thói quen lưu trữ token vào localStorage để tiện lấy ra dùng, và rất dễ bị tấn công qua xss, một script độc có thể giúp hacker lấy được token.
Cơ chế bảo vệ của localstorage và các storage khác nhìn chung là kém hơn rất nhiều so với cookie.
- Giải pháp đưa ra là phải lưu trong http only cookie. NHƯNG: nếu đã lưu trong cookie thì sao không dùng luôn session id truyền thống cho nó nhẹ?
4. Overhead về cpu:
- Với session, server chỉ cần so sánh chuỗi đơn giản để xác thực, còn với jwt, server phải dùng thuật toán mật mã để giải mã cho mọi request!
- Jwt là giải pháp rất tốt cho việc trao đổi giữa các microservice hay SSO, hay các hệ thống có cả ứng dụng mobile, 
nhưng nếu chỉ là quản lý phiên đăng nhập web bình thường, Session truyền thống (kết hợp Redis) vẫn là giải pháp an toàn hơn, nhanh hơn và tiết kiệm tài nguyên hơn.

### JWT+Redis hiện tại đang làm gì

- Store: (userId+token)
- Lưu khi login và delete khi logout
- Dựa vào token trong redis để verify(1.không còn token trong redis; 2.requestToken không còn giống với redisToken)

Thứ nhất, Redis trở thành kho bearer token.
Nếu Redis bị lộ, attacker có thể lấy token và gọi API như user thật cho đến khi token hết hạn. JWT access token là bearer credential: ai cầm được thì dùng được, trừ khi bạn có sender-constrained token như mTLS/DPoP

Thứ hai, key userId + token không cần thiết và dễ phình bộ nhớ.
Bạn không cần lưu toàn bộ token để biết token nào là active. Token thường dài, nhiều request/login sẽ tạo nhiều key nếu cleanup không tốt.

Thứ ba, nếu mọi request đều check Redis, Redis thành dependency nóng.
JWT verify offline vốn giúp giảm dependency vào auth/session store. Nếu mọi API call đều cần Redis, hệ thống của bạn quay lại mô hình stateful session về mặt runtime. Điều này vẫn scale được, nhưng phải thiết kế Redis HA, timeout, circuit breaker, fallback behavior, observability.

Thứ tư, single-device không đồng nghĩa secure tuyệt đối.
Nếu attacker lấy được token của thiết bị hiện tại, Redis vẫn coi token đó là token active. Single-session chỉ ngăn nhiều phiên đồng thời, không ngăn session hijacking.

Rất nhiều hệ thống production vẫn dùng hybrid model:

* JWT để mang identity/claims.
* Redis/session store để quản lý trạng thái phiên, revoke, logout, single-session, device/session control.