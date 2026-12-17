# 🐼 PandaFood Backend

> **Hệ thống Nền tảng Ẩm thực Sinh viên PandaFood**  
> Thiết kế chuẩn hóa theo nghiệp vụ của ứng dụng Android **StudentFoodApp** và Cơ sở dữ liệu **MySQL `sfood_db`**, xây dựng trên nền tảng **Spring Boot 3** và **Java 21**.

---

## 📑 Mục lục
1. [Giới thiệu hệ thống & Tác nhân](#-giới-thiệu-hệ-thống--tác-nhân)
2. [Cấu trúc thư mục chuẩn (Feature-based Modular)](#-cấu-trúc-thư-mục-chuẩn)
3. [Bảng ánh xạ 18 Module nghiệp vụ](#-bảng-ánh-xạ-18-module-nghiệp-vụ)
4. [Tích hợp hệ thống bên ngoài (External Actors)](#-tích-hợp-hệ-thống-bên-ngoài)
5. [Cơ sở dữ liệu & Entity Mapping](#-cơ-sở-dữ-liệu--entity-mapping)
6. [Hướng dẫn cài đặt & khởi chạy](#-hướng-dẫn-cài-đặt--khởi-chạy)

---

## 👥 Giới thiệu hệ thống & Tác nhân

PandaFood là nền tảng ẩm thực sinh viên và cộng đồng ăn uống kết nối sinh viên quanh các trường đại học tại Việt Nam với các quán ăn lân cận.

### 4 Nhóm tác nhân người dùng:
- **`ACT-GUEST` (Khách vãng lai)**: Người dùng chưa đăng nhập, xem chỉ đọc danh sách trường, bản đồ quán ăn, menu và review.
- **`ACT-STUDENT` (Sinh viên / Khách hàng)**: Đăng ký theo trường đại học, tích điểm thưởng (`rewardPoints`), tìm bạn đi ăn (`Food Buddy`), tham gia nhóm (`Foodie Squad`), tạo kèo ăn chung (`Foodie Meetup`), đăng bài review kèm ảnh/video ngắn, hỏi đáp Panda AI.
- **`ACT-OWNER` (Chủ quán ăn)**: Nộp đơn xác nhận quyền sở hữu quán (`Place Claim`), quản lý menu món ăn, phát hành voucher khuyến mãi, phản hồi đánh giá.
- **`ACT-ADMIN` (Ban quản trị)**: 
  - *Moderator (Level 1)*: Duyệt ảnh đóng góp quán, duyệt đề xuất quán mới, xử lý báo cáo vi phạm.
  - *Super Admin (Level 2)*: Duyệt đơn Claim quán, quản trị danh mục/trường đại học, phân quyền, Dashboard KPI.

---

## 📂 Cấu trúc thư mục chuẩn

```text
pandafood-backend/
├── .github/workflows/ci.yml         # CI workflow build & kiểm thử
├── .env.example                     # Biến môi trường mẫu (MySQL, Redis, JWT, Gemini, Weather...)
├── .gitignore
├── build.gradle                     # Spring Boot 3.3.4, Java 21, JPA, Security, Redis, Flyway...
├── settings.gradle
├── Dockerfile                       # Multi-stage Docker build
├── docker-compose.yml               # MySQL 8.0, Redis 7, phpMyAdmin & Backend
├── README.md
│
├── src/
│   ├── main/
│   │   ├── java/com/pandafood/
│   │   │   ├── PandaFoodApplication.java
│   │   │   │
│   │   │   ├── config/              # Cấu hình OpenAPI (Swagger 3), CORS, Redis, WebSocket STOMP
│   │   │   │   ├── OpenApiConfig.java
│   │   │   │   ├── CorsConfig.java
│   │   │   │   ├── RedisConfig.java
│   │   │   │   └── WebSocketConfig.java
│   │   │   │
│   │   │   ├── common/              # Thành phần dùng chung toàn hệ thống
│   │   │   │   ├── api/             # ApiResponse chuẩn, PageResponse
│   │   │   │   ├── exception/       # AppException, ErrorCode, GlobalExceptionHandler
│   │   │   │   ├── constant/        # AppConstants
│   │   │   │   ├── enums/           # Role (STUDENT, OWNER, ADMIN), UserStatus
│   │   │   │   ├── model/           # BaseEntity (createdAt, updatedAt)
│   │   │   │   └── utils/           # SecurityUtils
│   │   │   │
│   │   │   ├── security/            # Xác thực & phân quyền
│   │   │   │   ├── SecurityConfig.java
│   │   │   │   ├── jwt/             # JwtTokenProvider, JwtAuthenticationFilter, EntryPoint...
│   │   │   │   └── userdetails/     # CustomUserDetails, CustomUserDetailsService
│   │   │   │
│   │   │   ├── infrastructure/      # Tích hợp dịch vụ bên ngoài (External System Actors)
│   │   │   │   ├── osm/             # SYS-OSM: OpenStreetMap & Overpass API Client
│   │   │   │   ├── weather/         # SYS-WEATHER: OpenWeatherMap API Client
│   │   │   │   ├── gemini/          # SYS-GEMINI: Google Gemini AI Engine
│   │   │   │   ├── fcm/             # SYS-FCM: Firebase Cloud Messaging
│   │   │   │   ├── storage/         # SYS-STORAGE: Cloudinary / S3 / R2 (ảnh & video ngắn)
│   │   │   │   └── mail/            # Dịch vụ gửi Email OTP & thông báo
│   │   │   │
│   │   │   └── modules/             # 18 Module nghiệp vụ PandaFood
│   │   │       ├── auth/            # Xác thực, đăng nhập Google OAuth 2.0, cấp phát JWT
│   │   │       ├── user/            # Quản lý User, StudentProfile, OwnerProfile, AdminProfile
│   │   │       ├── university/      # Quản lý trường đại học, cơ sở, toạ độ trường
│   │   │       ├── place/           # Quán ăn sinh viên quanh trường, tiện ích, toạ độ
│   │   │       ├── claim/           # Nộp hồ sơ & thẩm định chủ quyền quán ăn (Place Claim)
│   │   │       ├── contribution/    # Đóng góp ảnh & đề xuất quán ăn mới từ sinh viên
│   │   │       ├── menu/            # Danh mục thực đơn & món ăn (MenuCategory, MenuItem)
│   │   │       ├── promotion/       # Voucher ưu đãi sinh viên, banner sự kiện trang chủ
│   │   │       ├── review/          # Đánh giá quán ăn, chấm điểm 1-5 sao, ảnh review
│   │   │       ├── community/       # Bảng tin ẩm thực (Post), bình luận 3 cấp (Comment), Like/Save
│   │   │       ├── foodbuddy/       # Kèo đi ăn chung: Food Buddy, Foodie Squad, Foodie Meetup
│   │   │       ├── chat/            # Chat trực tiếp 1-1 và chat nhóm theo kèo ăn qua WebSocket
│   │   │       ├── notification/    # Hộp thư thông báo & Push FCM
│   │   │       ├── location/        # Geolocation: tìm quán gần trường, bán kính km
│   │   │       ├── ai/              # Trợ lý ảo Panda AI (Gemini): tư vấn quán ăn theo ngân sách
│   │   │       ├── leaderboard/     # Bảng xếp hạng: Reviewer tuần, Quán hot, Top trường ĐH
│   │   │       ├── report/          # Báo cáo vi phạm (Place, Post, Review, User, Comment)
│   │   │       └── admin/           # Dashboard KPI, duyệt claim, duyệt đóng góp, khoá tài khoản
│   │   │
│   │   └── resources/
│   │       ├── application.yml      # Cấu hình chung & hệ thống bên ngoài
│   │       ├── application-dev.yml  # Môi trường dev (MySQL + Redis)
│   │       ├── application-prod.yml # Môi trường production
│   │       ├── logback-spring.xml   # Logback ghi log xoay vòng
│   │       └── db/migration/
│   │           └── V1__init_schema.sql # 22 bảng chuẩn xác theo sfood_db.sql
│   │
│   └── test/
│       ├── java/com/pandafood/PandaFoodApplicationTests.java
│       └── resources/application-test.yml
```

---

## 🧩 Bảng ánh xạ 18 Module nghiệp vụ

| Module | Tương ứng trong Android App & DB | Trách nhiệm chính |
|---|---|---|
| **`auth`** | `ui.auth`, `AuthFirebaseDataSource` | Đăng ký, đăng nhập email/mật khẩu, xác thực Google ID Token, cấp JWT. |
| **`user`** | `domain.model.User`, `StudentProfile`, `OwnerProfile`, `AdminProfile` | Hồ sơ sinh viên (điểm thưởng, trường đang học), hồ sơ chủ quán, hồ sơ admin. |
| **`university`** | `domain.model.University`, bảng `universities` | Danh mục các trường ĐH tại VN, tọa độ campus, tên viết tắt, tìm kiếm theo trường. |
| **`place`** | `domain.model.Place`, bảng `places` | Danh sách quán ăn quanh trường, khoảng giá sinh viên, giờ mở cửa, tiện ích. |
| **`claim`** | `domain.model.PlaceClaim`, bảng `place_claims` | Chủ quán nộp giấy phép KD, mặt bằng để nhận quán. Admin duyệt và nâng cấp role. |
| **`contribution`** | `domain.model.PlaceContribution`, `PlaceSuggestion` | Sinh viên tải ảnh thực tế quán ăn, đề xuất quán ăn mới quanh trường chưa có trên app. |
| **`menu`** | `domain.model.MenuCategory`, `MenuItem`, bảng `menu_items` | Danh mục menu của quán (Đồ ăn, Thức uống) và từng món ăn kèm giá và ảnh. |
| **`promotion`** | `domain.model.Promotion`, `BannerItem`, bảng `promotions` | Voucher giảm giá sinh viên tại quán, banner quảng cáo khuyến mãi trang chủ. |
| **`review`** | `domain.model.Review`, bảng `reviews` | Bài đánh giá quán ăn, chấm điểm 1-5 sao, hình ảnh thực tế, phản hồi từ chủ quán. |
| **`community`** | `domain.model.Post`, `Comment`, `Interaction`, bảng `posts`, `comments` | Mạng xã hội sinh viên: bài viết review ẩm thực, bình luận 3 cấp, thả tim, lưu bài. |
| **`foodbuddy`** | `FoodBuddyRequest`, `FoodieSquad`, `FoodieMeetup` | Tìm bạn đi ăn cùng bữa trưa/tối, lập hội nhóm sành ăn, tạo kèo hẹn giờ đi ăn chung. |
| **`chat`** | `domain.model.ChatMessage`, `Conversation` | Nhắn tin thời gian thực giữa bạn bè và nhóm ăn uống qua WebSocket STOMP. |
| **`notification`**| `domain.model.Notification`, bảng `notifications` | Hộp thư thông báo trong app và gửi thông báo đẩy qua Firebase Cloud Messaging. |
| **`location`** | `domain.model.Location`, `Weather` | Định vị GPS, tính khoảng cách quán ăn đến trường, gợi ý món ăn theo thời tiết. |
| **`ai`** | `domain.model.AiResponse`, Chatbot Panda AI | Trợ lý ảo tư vấn quán ăn theo ngân sách sinh viên (<35k, <50k) qua Google Gemini. |
| **`leaderboard`** | `LeaderboardItem`, `UniversityLeaderboard` | Bảng xếp hạng sinh viên review nhiều nhất, quán ăn hot nhất, trường sôi nổi nhất. |
| **`report`** | `domain.model.Report`, `PlaceReport`, bảng `reports` | Tiếp nhận và xử lý tố cáo vi phạm đối với quán ăn, bài viết, review, tài khoản. |
| **`admin`** | `ui.admin`, `domain.model.DashboardOverviewStats` | Dashboard thống kê chỉ số tăng trưởng, duyệt Claim quán, duyệt ảnh đóng góp. |

---

## 🌐 Tích hợp hệ thống bên ngoài

- **`SYS-OSM` (OpenStreetMap & Overpass API)**: Đồng bộ dữ liệu quán ăn quanh trường đại học theo tọa độ địa lý.
- **`SYS-WEATHER` (OpenWeatherMap)**: Lấy nhiệt độ, tình trạng mưa/nắng để thuật toán tự động gợi ý món ăn phù hợp (trời lạnh ăn nướng/lẩu, trời nóng uống trà sữa).
- **`SYS-GEMINI` (Google Gemini AI)**: Xử lý ngôn ngữ tự nhiên cho Chatbot Panda AI tư vấn món ăn và giải đáp thắc mắc.
- **`SYS-FCM` (Firebase Cloud Messaging)**: Bắn thông báo đẩy tức thời đến app Android khi có tin nhắn mới, có người tham gia kèo ăn hay duyệt đơn chủ quán.
- **`SYS-STORAGE` (Cloudinary / R2)**: Lưu trữ ảnh đại diện, ảnh bài viết, ảnh món ăn và video review ngắn.
- **`SYS-OAUTH` (Google OAuth 2.0)**: Hỗ trợ sinh viên đăng nhập nhanh bằng tài khoản Google.

---

## 🚀 Hướng dẫn khởi chạy

### 1. Chuẩn bị môi trường
- JDK 21+
- Docker & Docker Compose

### 2. Thiết lập cấu hình
```bash
cp .env.example .env
```

### 3. Khởi chạy toàn bộ hệ thống với Docker Compose
```bash
docker compose up -d
```
- **Backend API**: `http://localhost:8080`
- **Tài liệu Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **phpMyAdmin (Quản lý CSDL MySQL)**: [http://localhost:8081](http://localhost:8081)
