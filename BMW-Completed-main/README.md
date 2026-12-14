# BMW-GYM — Body, Mind, Willpower (Gym & Fitness Store)

Dự án Website Thương Mại Điện Tử Chuyên Đồ Tập Gym & Thể Thao được xây dựng bằng **Vanilla JavaScript (HTML5 / CSS3 / JavaScript thuần)**.

---

## 1. GIỚI THIỆU DỰ ÁN

- **Tên dự án:** `BMW-GYM`
- **Slogan:** *Thể Hình, Tinh Thần, Ý Chí (Body, Mind, Willpower)*
- **Công nghệ cốt lõi:**
  - **HTML5 & CSS3:** Semantic HTML, Flexbox, CSS Grid, Responsive Design, CSS Variables (Theme Light/Dark).
  - **Vanilla JavaScript:** 100% JS thuần, không dùng framework (React/Vue/Angular), không phụ thuộc Node.js hay Backend server.
  - **Lưu trữ dữ liệu:** Client-side Storage (`localStorage`, `sessionStorage`).
  - **Thanh toán:** Tích hợp sinh mã QR thanh toán ngân hàng tự động kèm kiểm thử logic.

---

## 2. HƯỚNG DẪN MỞ VÀ TRẢI NGHIỆM WEBSITE BẰNG CỐC CỐC / CHROME

Bạn có thể mở và sử dụng website trực tiếp qua giao thức `file://` mà **không cần cài đặt Node.js hay khởi chạy server**:

1. **Mở trang chủ:**
   - Mở trình duyệt **Cốc Cốc** (hoặc Google Chrome, Microsoft Edge).
   - Nhấp đúp chuột vào file **`index.html`** ở thư mục gốc của dự án.
   - Hoặc kéo thả file `index.html` vào thanh địa chỉ của Cốc Cốc.
2. **Mở các trang khác:**
   - Điều hướng trực tiếp qua Header Navigation: Cửa hàng (`shop.html`), Giỏ hàng (`cart.html`), Danh sách yêu thích (`wishlist.html`), Đăng nhập (`login.html`), v.v.
   - Hoặc nhấp đúp trực tiếp vào bất kỳ file HTML nào trong thư mục gốc.
3. **Chạy kiểm thử tự động (Automation Test Suite):**
   - Mở file **`test_suite_w01_w38.html`** bằng Cốc Cốc để kiểm tra toàn bộ 38 bài test W01–W38 (100% PASS).
   - Mở file **`test_qr_banking.html`** bằng Cốc Cốc để kiểm tra thanh toán QR Banking (10/10 PASS).

---

## 3. TÀI KHOẢN TRẢI NGHIỆM (DEMO ACCOUNTS)

Hệ thống đã tích hợp sẵn cơ chế đăng nhập nhanh một cú nhấp (Quick Demo Login) tại menu Tài khoản hoặc trang `login.html`:

| Vai trò (Role) | Tài khoản / Email | Mật khẩu | Quyền hạn / Chức năng chính |
| :--- | :--- | :--- | :--- |
| **Quản trị viên (Admin)** | `admin@bmw.com` | `admin123` | Toàn quyền Dashboard, Quản lý sản phẩm, Quản lý đơn hàng, Quản lý tài khoản, Quản lý khuyến mãi, Cài đặt hệ thống, Báo cáo |
| **Nhân viên (Staff)** | `staff@bmw.com` | `staff123` | Bảng điều khiển Staff, Xử lý đơn hàng, Cập nhật trạng thái sản phẩm, Quản lý thông tin khách hàng |
| **Khách hàng (Customer)** | `customer@bmw.com` | `cust123` | Mua sắm, Tìm kiếm/Lọc sản phẩm, Giỏ hàng, Danh sách yêu thích, Thanh toán QR, Lịch sử đơn hàng, Hồ sơ cá nhân |

---

## 4. CẤU TRÚC THƯ MỤC DỰ ÁN (PROJECT STRUCTURE)

```text
BMW-GYM/
│
├── index.html                   # Trang chủ chính thức của website
├── shop.html                    # Danh mục sản phẩm & bộ lọc phân loại
├── product-detail.html          # Chi tiết sản phẩm & thêm vào giỏ
├── cart.html                    # Giỏ hàng & áp dụng mã giảm giá
├── checkout.html                # Điền thông tin giao hàng & thanh toán
├── payment-qr.html              # Quét mã QR thanh toán ngân hàng
├── order-success.html           # Xác nhận đặt hàng thành công
├── orders.html                  # Lịch sử và tra cứu đơn hàng cá nhân
├── wishlist.html                # Danh sách sản phẩm yêu thích
├── search.html                  # Kết quả tìm kiếm sản phẩm
├── login.html                   # Đăng nhập (hỗ trợ 1-click Demo)
├── register.html                # Đăng ký tài khoản mới
├── profile.html                 # Quản lý hồ sơ người dùng
│
├── admin.html                   # Điều hướng nhanh tới Admin Dashboard
├── admin-dashboard.html         # Bảng điều khiển Quản trị viên
├── admin-products.html          # Quản lý kho hàng & danh mục Admin
├── admin-orders.html            # Quản lý & duyệt đơn hàng Admin
├── admin-users.html             # Quản lý phân quyền & tài khoản Admin
├── admin-promotions.html        # Quản lý voucher & mã giảm giá Admin
│
├── staff.html                   # Điều hướng nhanh tới Staff Dashboard
├── staff-dashboard.html         # Bảng điều khiển Nhân viên
├── staff-products.html          # Quản lý sản phẩm cho Nhân viên
├── staff-orders.html            # Xử lý đơn hàng cho Nhân viên
├── staff-customers.html         # Tra cứu thông tin khách hàng
│
├── test_suite_w01_w38.html      # Bộ kiểm thử tự động toàn diện W01–W38
├── test_qr_banking.html         # Bộ kiểm thử mã QR thanh toán ngân hàng
├── test_*.html                  # Các bộ kiểm thử giao diện & module phụ
│
├── css/                         # Thư mục mã nguồn Stylesheet
│   ├── style.css                # CSS bố cục tổng thể & typography
│   ├── header.css               # Header navigation & search form
│   ├── footer.css               # Footer liên hệ & liên kết
│   ├── theme.css                # Dark / Light Theme & variables
│   ├── responsive.css           # Responsive mobile / tablet / desktop
│   ├── quickview.css            # Modal xem nhanh sản phẩm
│   ├── dashboard.css            # Giao diện Admin & Staff Dashboard
│   ├── checkout.css             # Giao diện thanh toán & form địa chỉ
│   ├── orders.css               # Giao diện theo dõi đơn hàng
│   └── payment.css              # Giao diện QR Banking thanh toán
│
├── js/                          # Thư mục mã nguồn JavaScript thuần
│   ├── main.js                  # Khởi tạo tương tác chung & menu mobile
│   ├── products.js              # Danh mục sản phẩm mẫu & API LocalStorage
│   ├── theme.js                 # Xử lý chuyển đổi Light/Dark theme
│   ├── cart.js                  # Xử lý giỏ hàng & tính toán tổng tiền
│   ├── checkout.js              # Xử lý thanh toán & tạo mã đơn hàng
│   ├── orders.js                # Quản lý lịch sử đơn hàng khách
│   ├── order-storage.js         # API lưu trữ đơn hàng tập trung
│   ├── auth-guard.js            # Phân quyền truy cập & bảo vệ tuyến đường
│   ├── login.js                 # Xử lý đăng nhập & demo credentials
│   ├── register.js              # Xử lý đăng ký & kiểm tra hợp lệ form
│   ├── profile.js               # Xem và cập nhật thông tin tài khoản
│   ├── wishlist.js              # Quản lý danh sách yêu thích
│   ├── quickview.js             # Xử lý popup modal xem nhanh
│   ├── search.js                # Tìm kiếm sản phẩm theo từ khóa
│   ├── slider.js                # Hero banner carousel & auto-play
│   ├── countdown.js             # Đếm ngược thời gian ưu đãi Flash Sale
│   ├── filter-sort.js           # Lọc theo danh mục, giá, sắp xếp
│   ├── payment-config.js        # Cấu hình tài khoản ngân hàng & QR
│   ├── admin-*.js               # Các module nghiệp vụ phía Admin
│   └── staff-*.js               # Các module nghiệp vụ phía Staff
│
├── images/                      # Thư mục hình ảnh & đồ họa
│   ├── products/                # Hình ảnh sản phẩm (13 hình ảnh thực)
│   ├── hero/                    # Banner trình chiếu trang chủ (3 hero images)
│   └── banking/                 # Mã QR ngân hàng thanh toán (`qr-banking.jpg`)
│
├── data/                        # Dữ liệu mẫu cấu hình hệ thống
│   ├── site.json
│   └── dev.json
│
├── Plan/                        # Tài liệu kế hoạch & đề bài đồ án
│   ├── ASM.pdf
│   ├── Assignment - Lap trinh cơ sở với Javascript.pdf
│   ├── KeHoach.docx
│   ├── Kế hoạch thiết kế website JS.docx
│   ├── Promt_thi_t_k__giao_di_n_JS.docx
│   ├── test_output.txt
│   ├── docx_extracted/          # Các tệp XML phân rã tài liệu
│   └── backup_before_restructure/ # Bản sao lưu an toàn trước khi khôi phục
│
└── README.md                    # Tài liệu hướng dẫn sử dụng dự án
```

---

## 5. HƯỚNG DẪN ĐỔI TÊN THƯ MỤC NGOÀI WINDOWS THÀNH `BMW-GYM`

Cấu trúc bên trong đã được hoàn thiện 100% theo tiêu chuẩn và sử dụng đường dẫn tương đối hoàn hảo. Để thống nhất tên thư mục gốc ngoài Windows thành `BMW-GYM`:

1. Đóng Visual Studio Code / Antigravity / Cốc Cốc đang mở thư mục hiện tại.
2. Mở **File Explorer** trong Windows và đi đến thư mục:
   `C:\Users\DELL\Downloads`
3. Nhấp chuột phải vào thư mục **`BMW-Completed-main`**, chọn **Rename** (hoặc nhấn phím `F2`).
4. Nhập tên mới: **`BMW-GYM`** và nhấn **Enter**.
5. Mở lại thư mục `BMW-GYM` vừa đổi tên, nhấp đúp vào `index.html` bằng Cốc Cốc để tận hưởng website hoạt động 100% trơn tru!
