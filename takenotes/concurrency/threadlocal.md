### ThreadLocal

**Mô tả:** Phân tích sâu về ThreadLocal: 
giải thích chi tiết nguyên lý của biến cục bộ luồng (ThreadLocal), 
cơ chế cài đặt ThreadLocalMap, 
vấn đề tham chiếu yếu và rò rỉ bộ nhớ, 
các kịch bản sử dụng và best practice.

#### Một số câu hỏi dưới đây để các bạn có thể suy nghĩ:
* Key của ThreadLocal là **tham chiếu yếu (weak reference)**, vậy khi gọi `ThreadLocal.get()`, sau khi xảy ra **GC (Garbage Collection)**, key có bằng **null** không?
* **Cấu trúc dữ liệu** của `ThreadLocalMap` trong ThreadLocal là gì?
* **Thuật toán Hash** của `ThreadLocalMap`?
* **Xung đột Hash** trong `ThreadLocalMap` được giải quyết như thế nào?
* **Cơ chế mở rộng (Resize)** của `ThreadLocalMap`?
* **Cơ chế dọn dẹp key hết hạn** trong `ThreadLocalMap`? Quy trình **dọn dẹp thăm dò (Dọn dẹp dựa trên phát hiện)** và **dọn dẹp heuristic (dọn dẹp theo kinh nghiệm)** diễn ra như thế nào?
* Nguyên lý thực thi của phương thức `ThreadLocalMap.set()`?
* Nguyên lý thực thi của phương thức `ThreadLocalMap.get()`?
* Tình trạng sử dụng ThreadLocal trong dự án thực tế? Những cạm bẫy từng gặp phải?
* ...

#### ThreadLocal
Đối tượng ThreadLocal có thể cung cấp các biến cục bộ cho luồng, mỗi luồng (Thread) sở hữu một **bản sao biến** riêng của mình, nhiều luồng hoạt động mà không can thiệp lẫn nhau.

#### Cấu trúc dữ liệu của ThreadLocal

Lớp `Thread` có một biến instance tên là `threadLocals` thuộc kiểu `ThreadLocal.ThreadLocalMap`, nghĩa là mỗi luồng có một `ThreadLocalMap` riêng. 
* `ThreadLocalMap` có cài đặt độc lập riêng, 
* key của nó là `ThreadLocal`, 
* value là giá trị được đưa vào trong code (thực tế key là một **tham chiếu yếu** của nó).

Thread - ThreadLocalMap (key = ThreadLocal object, value = data)

Mỗi luồng khi đặt giá trị vào ThreadLocal đều sẽ lưu vào `ThreadLocalMap` của chính mình, việc đọc cũng lấy ThreadLocal làm tham chiếu để tìm key tương ứng trong map của mình, từ đó đạt được **sự cách ly luồng (Thread Isolation)**. Cấu trúc của `ThreadLocalMap` có chút giống với HashMap, chỉ là HashMap được cài đặt bằng **mảng + danh sách liên kết**, còn trong `ThreadLocalMap` không có cấu trúc **danh sách liên kết**.

Chúng ta cũng cần chú ý đến `Entry`, key của nó là `ThreadLocal<?> k`, kế thừa từ `WeakReference`, tức là loại tham chiếu yếu mà chúng ta thường nói đến.

#### Sau khi GC, key có trở thành null không?
Để trả lời câu hỏi mở đầu: Key của ThreadLocal là tham chiếu yếu, vậy khi thực hiện `ThreadLocal.get()`, sau khi xảy ra GC, key có bằng null không?
Để làm rõ vấn đề này, chúng ta cần hiểu **bốn loại tham chiếu** trong Java:
*   **Tham chiếu mạnh (Strong Reference):** Các đối tượng chúng ta khởi tạo bằng lệnh `new` thường là tham chiếu mạnh. Chừng nào tham chiếu mạnh còn tồn tại, bộ thu gom rác sẽ không bao giờ thu hồi đối tượng được tham chiếu, ngay cả khi thiếu bộ nhớ.
*   **Tham chiếu mềm (Soft Reference):** Đối tượng được bọc bởi `SoftReference` được gọi là tham chiếu mềm. Nó sẽ bị thu hồi khi bộ nhớ sắp cạn kiệt (overflow).
*   **Tham chiếu yếu (Weak Reference):** Đối tượng được bọc bởi `WeakReference` được gọi là tham chiếu yếu. Bất cứ khi nào diễn ra quá trình gom rác (GC), nếu đối tượng này chỉ được trỏ tới bởi một tham chiếu yếu, nó sẽ bị thu hồi.
*   **Tham chiếu ảo (Phantom Reference):** Đây là loại tham chiếu yếu nhất, được định nghĩa bằng `PhantomReference`. Tác dụng duy nhất của nó là nhận thông báo qua hàng đợi khi đối tượng sắp bị tiêu hủy.

Nếu một đối tượng ThreadLocal được tạo ra mà không có bất kỳ tham chiếu nào trỏ tới nó, sau khi xảy ra GC, key sẽ bị thu hồi và `referent` sẽ bằng `null`.
Tuy nhiên, nếu câu hỏi là đang thao tác `ThreadLocal.get()`, điều này chứng tỏ **tham chiếu mạnh** vẫn đang tồn tại, vì vậy key **không bằng null**. Nếu tham chiếu mạnh của chúng ta không tồn tại, thì key sẽ bị thu hồi, dẫn đến việc value không bị thu hồi nhưng key đã mất, làm cho value tồn tại vĩnh viễn và gây ra **rò rỉ bộ nhớ (memory leak)**.

* key = weak reference
* value = strong reference

#### Chi tiết mã nguồn phương thức ThreadLocal.set()
Nguyên lý của phương thức set trong ThreadLocal rất đơn giản, chủ yếu là kiểm tra `ThreadLocalMap` có tồn tại hay không, sau đó sử dụng phương thức set của chính `ThreadLocalMap` để xử lý dữ liệu. Lõi logic chính vẫn nằm bên trong `ThreadLocalMap`.

#### Thuật toán Hash của ThreadLocalMap
Vì là cấu trúc Map, `ThreadLocalMap` dĩ nhiên cũng phải triển khai thuật toán hash của riêng mình để giải quyết vấn đề xung đột mảng băm.
Thuật toán hash trong `ThreadLocalMap` rất đơn giản: `i` chính là vị trí chỉ mục (index) của key hiện tại trong mảng băm.
Điểm then chốt nhất ở đây là việc tính toán giá trị `threadLocalHashCode`. Trong ThreadLocal có một thuộc tính là `HASH_INCREMENT = 0x61c88647`.
Mỗi khi tạo một đối tượng ThreadLocal, giá trị `ThreadLocal.nextHashCode` này sẽ tăng thêm `0x61c88647`.
Giá trị này rất đặc biệt, nó là **số Fibonacci** hay còn gọi là **tỷ lệ vàng**. Lợi ích mang lại từ việc dùng số này làm gia số hash là sự phân bố hash sẽ **cực kỳ đồng đều**.

#### Xung đột Hash trong ThreadLocalMap
Mặc dù `ThreadLocalMap` sử dụng **tỷ lệ vàng** làm nhân tố tính toán hash để giảm thiểu đáng kể xác suất xung đột Hash, nhưng xung đột vẫn có thể xảy ra. 
* Cách giải quyết xung đột trong HashMap là cấu trúc một **danh sách liên kết (linked list)** trên mảng, dữ liệu xung đột sẽ được treo trên đó; nếu độ dài vượt qua một ngưỡng nhất định, nó sẽ chuyển thành **cây đỏ đen (red-black tree)**.
* Tuy nhiên, trong `ThreadLocalMap` không có cấu trúc danh sách liên kết, nên không thể dùng cách của HashMap.
Nếu chúng ta chèn một giá trị, qua tính toán hash đáng lẽ nó rơi vào rãnh (slot) số 4, nhưng rãnh số 4 đã có dữ liệu Entry. Lúc này hệ thống sẽ tìm kiếm tuyến tính về phía sau, tiếp tục tìm cho đến khi gặp một rãnh có giá trị Entry bằng `null` mới dừng lại, và đặt phần tử vào rãnh đó. Trong quá trình lặp cũng có các tình huống khác, ví dụ như gặp Entry không null nhưng giá trị key bằng nhau, hoặc gặp Entry có giá trị key bằng null.
Do key là loại **tham chiếu yếu**, nên sẽ tồn tại những dữ liệu có key bằng null (đã bị GC thu hồi). Trong quá trình `set`, nếu gặp Entry có key hết hạn, hệ thống thực tế sẽ tiến hành một vòng thao tác **dọn dẹp thăm dò**.

#### Chi tiết ThreadLocalMap.set()
Việc set dữ liệu vào `ThreadLocalMap` (chèn **mới** hoặc **cập nhật**) được chia thành nhiều trường hợp:
*   **Trường hợp 1:** Dữ liệu Entry tương ứng với rãnh sau khi tính hash là rỗng (null). Ở đây chỉ cần đặt trực tiếp dữ liệu vào rãnh đó là xong.
*   **Trường hợp 2:** Dữ liệu trong rãnh không rỗng và giá trị key trùng khớp với giá trị key thu được từ hash của ThreadLocal hiện tại. Ở đây cập nhật trực tiếp dữ liệu của rãnh đó.
*   **Trường hợp 3:** Dữ liệu trong rãnh không rỗng, trong quá trình duyệt về phía sau, trước khi tìm thấy rãnh có Entry bằng `null`, không gặp Entry nào có key bị hết hạn. Hệ thống sẽ bỏ dữ liệu vào rãnh `null` tìm được đó, hoặc nếu gặp dữ liệu có **key bằng nhau**, nó sẽ cập nhật trực tiếp.
*   **Trường hợp 4:** Trong quá trình duyệt về phía sau, gặp rãnh có Entry với key bị hết hạn (`key=null`). Điều này cho thấy key của dữ liệu này đã bị bộ thu gom rác dọn đi, lúc này sẽ thực thi phương thức `replaceStaleEntry()`.

Phương thức `replaceStaleEntry()` có ý nghĩa là **logic thay thế dữ liệu hết hạn**, nó bắt đầu từ vị trí slot hết hạn (staleSlot) để thực hiện công việc dọn dẹp dữ liệu thăm dò. Hệ thống sẽ lặp lại quá trình tìm kiếm ngược về trước (backward) để tìm các dữ liệu hết hạn khác và cập nhật chỉ số bắt đầu quét (`slotToExpunge`), cho đến khi gặp Entry bằng `null` thì dừng.
Sau đó, nó sẽ lặp về phía sau (forward) từ vị trí `staleSlot`. Nếu tìm thấy Entry có key trùng khớp, nó sẽ cập nhật giá trị, hoán đổi vị trí với `staleSlot`, rồi bắt đầu gọi dọn dẹp. Nếu không tìm thấy key trùng khớp cho đến khi gặp rãnh rỗng, nó sẽ tạo Entry mới thay thế vào vị trí `staleSlot`. Quá trình dọn dẹp chủ yếu bao gồm hai phương thức là `expungeStaleEntry()` và `cleanSomeSlots()`.

Logic vòng lặp `for` trong mã nguồn `set()` như sau:
1.  Nếu Entry tại rãnh trống, không có xung đột, thoát vòng lặp `for`, set trực tiếp dữ liệu vào rãnh.
2.  Nếu Entry tại rãnh không trống:
    *   Nếu `k == key`, đây là thao tác thay thế, thực hiện cập nhật rồi trả về.
    *   Nếu `k == null`, đây là dữ liệu hết hạn, gọi phương thức `replaceStaleEntry()` (phương thức cốt lõi) rồi trả về.
3.  Nếu vòng lặp `for` kết thúc (tức là gặp `Entry = null` trong quá trình duyệt về sau): tạo một Entry mới vào rãnh đó và thực hiện `++size`.
4.  Gọi `cleanSomeSlots()` thực hiện dọn dẹp heuristic. Nếu không dọn được dữ liệu nào và size vượt qua ngưỡng (2/3 chiều dài mảng), tiến hành thao tác `rehash()`.
    *   Trong `rehash()`, trước tiên thực hiện một đợt dọn dẹp thăm dò. Nếu dọn xong mà **size >= threshold - threshold / 4** thì mới thực sự thực thi logic mở rộng (resize).

#### Quy trình dọn dẹp key hết hạn bằng phương pháp Thăm dò (expungeStaleEntry)
Phương pháp này sẽ duyệt mảng băm, bắt đầu từ vị trí hiện tại thăm dò về phía sau để dọn dữ liệu hết hạn, bằng cách gán Entry của dữ liệu hết hạn thành `null`. Dọc đường, nếu gặp dữ liệu chưa hết hạn, nó sẽ tiến hành `rehash` dữ liệu đó và định vị lại trên mảng. Nếu vị trí mới đã có dữ liệu, nó sẽ đặt dữ liệu chưa hết hạn này vào rãnh `Entry=null` gần nhất với vị trí định vị đó, giúp cho vị trí của Entry sau khi rehash gần với vị trí đúng của nó hơn.

Sự tối ưu hóa này sẽ cải thiện hiệu suất truy vấn của toàn bộ bảng băm. Cụ thể, khi gặp `k==null` (dữ liệu hết hạn), xóa rãnh đó và giảm `size--`. Nếu key chưa hết hạn, tính toán lại vị trí. Nếu vị trí mới khác với vị trí hiện tại (do xung đột hash trước đây), thì hệ thống sẽ tìm vị trí trống gần nhất từ vị trí đúng để cất giữ Entry đó. Việc này giúp những dữ liệu từng bị đẩy đi xa do xung đột hash được di chuyển lại gần đúng vị trí chuẩn hơn, từ đó tăng tốc độ tra cứu.

#### Cơ chế mở rộng của ThreadLocalMap
Ở phần cuối của `ThreadLocalMap.set()`, nếu công việc dọn dẹp heuristic không thu hồi được phần tử nào và số lượng Entry đạt đến ngưỡng mở rộng (`len * 2/3`), hệ thống bắt đầu thực thi logic `rehash()`.
Trong `rehash()`, bước đầu tiên là chạy dọn dẹp thăm dò toàn bộ mảng. Sau khi dọn dẹp xong, có thể một số Entry bị loại bỏ. Vì vậy, hệ thống sẽ kiểm tra điều kiện `size >= threshold - threshold / 4` (tức là `size >= threshold * 3/4`) để quyết định có mở rộng hay không.

Trong phương thức `resize()`, kích thước mảng mới sẽ là `oldLen * 2`. Hệ thống duyệt qua bảng băm cũ, tính toán lại vị trí hash và đặt vào mảng mới. Nếu xảy ra xung đột hash, nó lại tiếp tục tìm về sau để lấy rãnh `null` gần nhất. Cuối cùng, tính toán lại **ngưỡng (threshold)** cho lần mở rộng tiếp theo.

#### Chi tiết ThreadLocalMap.get()
*   **Trường hợp 1:** Thông qua key tính ra vị trí slot, nếu `Entry.key` tại rãnh đó khớp với key cần tìm, trả về trực tiếp kết quả.
*   **Trường hợp 2:** Không khớp với key cần tìm. Hệ thống sẽ duyệt tiếp về phía sau. Nếu duyệt đến một dữ liệu có `Entry.key=null`, nó sẽ kích hoạt thao tác thu hồi dữ liệu thăm dò một lần (thực thi `expungeStaleEntry()`). Sau khi thực thi xong, các phần tử có key bị null sẽ bị thu hồi và phần tử chưa hết hạn sẽ di chuyển dồn lên trước. Quá trình tìm kiếm tiếp tục duyệt từ vị trí hiện tại cho đến khi tìm thấy Entry có key bằng nhau.

#### Quy trình dọn dẹp key hết hạn Heuristic (cleanSomeSlots)
*   Dọn dẹp thăm dò (`expungeStaleEntry`) duyệt từ Entry hiện tại về phía sau, gặp giá trị null thì kết thúc, thuộc loại **dọn dẹp dò tìm tuyến tính**.
*   Dọn dẹp heuristic được tác giả định nghĩa là: **Quét theo phương pháp heuristic ở một số ô (cells) để tìm kiếm các entry hết hạn**.

#### InheritableThreadLocal
Khi sử dụng ThreadLocal trong bối cảnh xử lý bất đồng bộ (asynchronous), chúng ta không thể chia sẻ dữ liệu bản sao từ luồng cha (parent thread) sang luồng con (child thread).
Để giải quyết vấn đề này, JDK cung cấp lớp `InheritableThreadLocal`. Nguyên lý của nó là khi gọi phương thức `new Thread()` ở luồng cha để tạo luồng con, dữ liệu của luồng cha sẽ được sao chép sang luồng con trong phương thức `Thread#init`.
Tuy nhiên, `InheritableThreadLocal` vẫn có nhược điểm. Thường khi xử lý bất đồng bộ, chúng ta sử dụng **Thread Pool (Hồ chứa luồng)**, nơi các luồng được tái sử dụng (reuse). Việc gán dữ liệu bằng `init()` trong `new Thread` sẽ gặp vấn đề đối với Thread Pool. Để xử lý triệt để, thư viện nguồn mở `TransmittableThreadLocal` của Alibaba là một giải pháp giải quyết vấn đề này.

#### Thực chiến sử dụng ThreadLocal trong dự án
**Kịch bản sử dụng:**
Trong dự án sử dụng `ELK+Logstash` để ghi nhật ký tập trung và truy vấn bằng Kibana. Đối với kiến trúc microservices phân tán gọi nhau, quan hệ (gọi) được liên kết qua `traceId`. Vậy làm sao truyền `traceId` giữa các dịch vụ?
Chúng ta sử dụng `org.slf4j.MDC` để thực hiện, cấu trúc nội bộ của nó chính là xây dựng dựa trên `ThreadLocal`.
*   Khi Frontend gửi request đến **Dịch vụ A**, Dịch vụ A tạo ra một chuỗi `traceId` (giống UUID) và đưa vào `ThreadLocal` của luồng hiện tại.
*   Khi gọi tiếp **Dịch vụ B**, nó sẽ ghi `traceId` vào Header của request.
*   **Dịch vụ B** khi nhận request sẽ đọc Header, nếu có `traceId` thì lại lưu tiếp vào `ThreadLocal` của luồng bên nó.

**Giải pháp gọi từ xa (Feign):**
*   **Gửi request:** Xây dựng một RequestInterceptor chặn các request gửi đi và nhúng `traceId` vào Header của request từ dữ liệu trong ThreadLocal.
*   **Nhận request:** Tạo Filter để chặn request tới, lấy `traceId` từ Header và gán lại vào MDC / ThreadLocal.

**Giải pháp gọi bất đồng bộ bằng Thread Pool:**
Vì MDC dựa trên ThreadLocal nên luồng con sẽ không lấy được. Cần tuỳ chỉnh (customize) lại ThreadPoolExecutor, ghi đè phương thức `run()` để truyền dữ liệu thủ công.

**Sử dụng MQ gửi thông báo:**
Trong thân thông điệp (Message body) gửi qua MQ, chúng ta tự định nghĩa thêm thuộc tính `requestId`. Hệ thống bên nhận khi tiêu thụ message sẽ tự động parse (phân tích) `requestId` này ra để sử dụng tiếp.