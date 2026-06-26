# Lab 2 — Debug Vòng Đời của Bean: Chúng ta học được gì?

Tài liệu này giải thích các khái niệm Spring mà Lab 2 minh hoạ, đối chiếu trực
tiếp với code trong project và **log thực tế** khi chạy `mvn exec:java`.

---

## 1. Mục tiêu của Lab

| # | Mục tiêu | File minh hoạ |
|---|----------|---------------|
| 1 | Quan sát thứ tự khởi tạo Bean theo *dependency graph* | `singleton/ServiceA.java`, `singleton/ServiceB.java` |
| 2 | Dùng `@PostConstruct` / `@PreDestroy` để hook vào vòng đời | `managed/ManagedBean.java` |
| 3 | So sánh hành vi **Singleton** và **Prototype** qua log | `prototype/RequestProcessor.java` |

---

## 2. Bài học 1 — Thứ tự khởi tạo theo Dependency Graph

`ServiceA` cần `ServiceB` (constructor injection):

```java
public ServiceA(ServiceB serviceB) { ... }   // ServiceA phụ thuộc ServiceB
```

Spring **không** tạo bean theo thứ tự bạn viết code, mà theo *đồ thị phụ thuộc*:
ai bị phụ thuộc thì được tạo trước. Vì vậy log luôn in:

```
[INIT] ServiceB created                 <- tạo TRƯỚC
[INIT] ServiceA created (ServiceB injected)
```

👉 **Rút ra:** Bạn khai báo "tôi cần gì", Spring tự lo "tạo theo thứ tự nào".
Đây chính là tinh thần của *Inversion of Control* (IoC).

---

## 3. Bài học 2 — `@PostConstruct` & `@PreDestroy`

`ManagedBean` đặt 3 điểm in log ở 3 mốc khác nhau của vòng đời:

```
[1] Constructor      → object vừa được tạo (DI có thể chưa xong)
[2] @PostConstruct   → SAU constructor + DI hoàn tất → bean sẵn sàng
[3] @PreDestroy      → TRƯỚC khi huỷ, lúc ctx.close()
```

### Vòng đời đầy đủ của một bean

```
[1] Spring gọi Constructor
        │
[2] Spring inject Dependency (DI)
        │
[3] @PostConstruct      ← bean sẵn sàng sử dụng
        │
   [Bean hoạt động]
        │
[4] context.close()
        │
[5] @PreDestroy         ← giải phóng resource
        │
   Bean bị huỷ
```

### Vì sao không gộp logic init vào constructor?

| Constructor | `@PostConstruct` |
|-------------|------------------|
| Chạy khi object vừa tạo | Chạy sau khi **DI đã xong** |
| Dependency có thể chưa được tiêm (nếu dùng field injection) | Chắc chắn dependency đã sẵn sàng |
| Khó dùng dependency để init | Dùng được mọi dependency: mở DB, nạp cache, validate config |

👉 **Rút ra:** `@PostConstruct` là nơi an toàn để khởi tạo, `@PreDestroy` là nơi
dọn dẹp tài nguyên (đóng connection, flush buffer).

### Lưu ý quan trọng về `jakarta` vs `javax`
Từ Spring 6, các annotation này nằm trong gói `jakarta.annotation.*` (không còn
`javax.annotation.*`). Đó là lý do `pom.xml` cần dependency `jakarta.annotation-api`.
Nếu thêm nhầm thư viện `javax` cũ → `@PostConstruct`/`@PreDestroy` **sẽ không chạy**.

---

## 4. Bài học 3 — Singleton vs Prototype

| | Singleton (mặc định) | Prototype (`@Scope(SCOPE_PROTOTYPE)`) |
|---|---|---|
| Số instance | 1 cho toàn app | Mới mỗi lần `getBean()` |
| Ví dụ | `ServiceA`, `ServiceB` | `RequestProcessor` |
| Kết quả so sánh | `a1 == a2` → **true** | `p1 == p2` → **false** |

Log thực tế chứng minh: prototype được tạo lại 3 lần (`#1`, `#2`, `#3`), còn
singleton chỉ có một instance dùng chung.

👉 **Rút ra:** Chọn scope quyết định bean có **chia sẻ trạng thái** hay không.
Singleton tiết kiệm bộ nhớ nhưng phải cẩn thận khi có field mutable trong môi
trường đa luồng.

---

## 5. Quan sát "nâng cao" từ log thực tế

Khi chạy, log của `ManagedBean` xuất hiện **ngay khi tạo context** — trước cả
dòng `--- After context ---`:

```
--- Before context ---
  [1] Constructor: object duoc tao        ← ManagedBean được tạo NGAY luc nay
  [2] @PostConstruct: bean san sang
[INIT] ServiceB created
[INIT] ServiceA created (ServiceB injected)
--- After context ---
```

Đây là **Eager Instantiation**: mặc định Spring tạo **toàn bộ** singleton bean
ngay khi context khởi động, *không* đợi tới lúc `getBean()` mới tạo. (Prototype thì
ngược lại — chỉ tạo khi được yêu cầu, nên `[NEW] RequestProcessor` chỉ xuất hiện
ở phần Prototype.) Muốn hoãn việc tạo singleton tốn tài nguyên, thêm `@Lazy`.

---

## 6. Bẫy thường gặp: inject Prototype vào Singleton

```java
@Service
public class SomeService {
    @Autowired
    private RequestProcessor processor;   // ❌ chỉ inject MỘT lần duy nhất!
}
```

`SomeService` là singleton → Spring chỉ tiêm `RequestProcessor` **một lần** lúc
tạo singleton. Dù `RequestProcessor` khai báo là prototype, bạn vẫn luôn nhận
được **cùng một instance** → mất ý nghĩa prototype.

**Cách sửa:** inject `ApplicationContext` và gọi `getBean()` *bên trong* method mỗi
khi cần một instance mới (hoặc dùng `ObjectProvider` / `@Lookup`).

---

## 7. Cách chạy

```bash
# từ thư mục lab2-bean-lifecycle/
mvn compile
mvn exec:java
```

Đọc kỹ **thứ tự** các dòng log — đó chính là "bằng chứng" cho mọi khái niệm ở trên.

---

## 8. Câu hỏi ôn tập (tự trả lời)

1. Tại sao `ServiceB` được khởi tạo trước `ServiceA`?
2. `@PostConstruct` khác gì so với việc viết code khởi tạo trong constructor?
3. Singleton bean có attribute mutable gây ra vấn đề gì trong môi trường multi-thread?
4. Tại sao inject Prototype vào Singleton bằng `@Autowired` thông thường lại sai?

> Gợi ý: các câu 1–4 đều có thể trả lời chỉ bằng cách đọc lại log và mục 2–6 ở trên.

---

## 📌 CHÚ Ý — Các lệnh Git cơ bản để nộp bài

Dưới đây là các lệnh Git hay dùng nhất, theo đúng thứ tự khi nộp bài thực hành.

### A. Chuẩn bị (chỉ làm 1 lần trên máy)

```bash
git config --global user.name "Tên của bạn"
git config --global user.email "email@cua-ban.com"
```

### B. Tạo file bỏ qua (đừng đẩy file build lên Git)

Tạo file tên `.gitignore` trong thư mục project với nội dung:

```
target/
.idea/
*.class
```

> `target/` là thư mục Maven tự sinh khi compile → không cần đưa lên Git.

### C. Quy trình nộp bài lần đầu

```bash
git init                      # khởi tạo Git trong thư mục project (chạy 1 lần)
git status                    # xem file nào đang thay đổi / chưa được theo dõi
git add .                     # đưa TẤT CẢ file vào "khu vực chờ commit" (staging)
git commit -m "Hoan thanh Lab 2 - Bean Lifecycle"   # lưu lại 1 mốc (snapshot)
```

Sau đó liên kết với kho trên GitHub và đẩy lên:

```bash
git remote add origin https://github.com/<tên-bạn>/<tên-repo>.git
git branch -M main            # đặt tên nhánh chính là "main"
git push -u origin main       # đẩy code lên GitHub (lần đầu cần -u)
```

### D. Những lần nộp/sửa tiếp theo

Sau lần đầu, mỗi khi sửa code chỉ cần lặp lại 3 bước:

```bash
git add .
git commit -m "Mo ta ngan gon thay doi vua lam"
git push
```

### E. Bảng tra cứu lệnh hay dùng

| Lệnh | Ý nghĩa |
|------|---------|
| `git status` | Xem trạng thái: file nào đã sửa, đã add, chưa add |
| `git add <file>` | Đưa 1 file vào staging (`git add .` = tất cả) |
| `git commit -m "..."` | Lưu một mốc thay đổi kèm lời mô tả |
| `git log --oneline` | Xem lịch sử các commit (mỗi commit 1 dòng) |
| `git push` | Đẩy commit lên GitHub |
| `git pull` | Kéo thay đổi mới nhất từ GitHub về máy |
| `git clone <url>` | Tải toàn bộ repo từ GitHub về máy |
| `git diff` | Xem chi tiết những dòng vừa sửa (chưa add) |
| `git branch` | Liệt kê các nhánh hiện có |
| `git checkout -b <tên>` | Tạo và chuyển sang nhánh mới |

### F. Mẹo & lỗi thường gặp

- **Thứ tự vàng cần nhớ:** `add` → `commit` → `push`.
  (sửa file → cho vào giỏ → dán nhãn lưu lại → gửi lên mây).
- `commit` chỉ lưu **trên máy bạn**; phải `push` thì giảng viên mới thấy trên GitHub.
- Lỡ `add` nhầm file? Gỡ ra khỏi staging bằng: `git restore --staged <file>`.
- Quên chưa tạo `.gitignore` mà đã lỡ add thư mục `target/`?
  Chạy: `git rm -r --cached target/` rồi commit lại.
- Luôn `git pull` trước khi làm việc nếu có người khác cùng sửa repo, tránh xung đột.
