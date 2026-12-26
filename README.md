# 🐼 SFood — Ứng Dụng Khám Phá & Đánh Giá Quán Ăn Sinh Viên

<p align="center">
  <a href="#-tiếng-việt">🇻🇳 Tiếng Việt</a> • <a href="#-english">🇬🇧 English</a>
</p>

<p align="center">
  <a href="https://kotlinlang.org/"><img src="https://img.shields.io/badge/Kotlin-2.1-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin" /></a>
  <a href="https://developer.android.com/jetpack/compose"><img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" /></a>
  <a href="https://dagger.dev/hilt/"><img src="https://img.shields.io/badge/DI-Dagger%20Hilt-2E7D32" alt="Hilt" /></a>
  <a href="https://kotlinlang.org/docs/coroutines-overview.html"><img src="https://img.shields.io/badge/Async-Coroutines%20%26%20Flow-7F52FF" alt="Coroutines & Flow" /></a>
  <a href="https://spring.io/projects/spring-boot"><img src="https://img.shields.io/badge/Backend-Spring%20Boot%203.3-6DB33F?logo=springboot&logoColor=white" alt="Spring Boot" /></a>
  <a href="https://www.mysql.com/"><img src="https://img.shields.io/badge/DB-MySQL%208%20(TiDB)%20%2B%20Redis-4479A1?logo=mysql&logoColor=white" alt="MySQL & Redis" /></a>
  <a href="https://sfood-backend.onrender.com/actuator/health"><img src="https://img.shields.io/badge/Live%20API-Render-46E3B7?logo=render&logoColor=black" alt="Render Live API" /></a>
</p>

---

## 📱 Ảnh chụp giao diện thực tế / App Screenshots

> *Toàn bộ ảnh dưới đây được chụp trực tiếp từ ứng dụng **SFood** chạy trên thiết bị Android thật.*

### ⭐ Giao diện nổi bật (Highlights)

| Trang chủ sinh viên | Bản đồ & Khám phá quanh đây | Xem nhanh & Chi tiết quán |
| :---: | :---: | :---: |
| <img src="docs/screenshots/student/home.png" width="240" alt="Trang chủ sinh viên" /> | <img src="docs/screenshots/student/nearby.png" width="240" alt="Bản đồ và quán xung quanh" /> | <img src="docs/screenshots/student/detail.png" width="240" alt="Xem nhanh và chi tiết quán" /> |

| Ghim quán vỉa hè / Xe đẩy | Điểm & Danh hiệu | Hồ sơ sinh viên |
| :---: | :---: | :---: |
| <img src="docs/screenshots/student/pin_street_food.png" width="240" alt="Ghim quán vỉa hè" /> | <img src="docs/screenshots/profile/points_titles.png" width="240" alt="Điểm và danh hiệu" /> | <img src="docs/screenshots/profile/profile.png" width="240" alt="Hồ sơ sinh viên" /> |

<details>
<summary><b>✨ Xem thêm các màn hình khác (Splash, Tìm kiếm, Trợ lý AI, Cộng đồng, Đã lưu — 5 màn hình)</b></summary>
<br />

| Màn hình khởi động (Splash) | Tìm kiếm & Từ khóa nổi bật | Trợ lý AI StudentFood |
| :---: | :---: | :---: |
| <img src="docs/screenshots/auth/splash.png" width="220" alt="Splash" /> | <img src="docs/screenshots/student/search.png" width="220" alt="Tìm kiếm" /> | <img src="docs/screenshots/student/chatbot.png" width="220" alt="Trợ lý AI Chatbot" /> |

| Cộng đồng sinh viên | Mục đã lưu & Ưu đãi |
| :---: | :---: |
| <img src="docs/screenshots/community/feed.png" width="220" alt="Cộng đồng sinh viên" /> | <img src="docs/screenshots/student/saved.png" width="220" alt="Mục đã lưu" /> |

</details>

---

## 🇻🇳 Tiếng Việt

**SFood** là ứng dụng Android full-stack dành riêng cho **sinh viên đại học** giúp khám phá quán ăn ngon giá rẻ quanh trường, ghim quán vỉa hè/xe đẩy kèm trạng thái bán hàng thời gian thực kiểu Waze, chia sẻ bài đánh giá, rủ bạn đi ăn cùng và tích điểm đổi danh hiệu.

Dự án được xây dựng với **100% giao diện Jetpack Compose**, kiến trúc **MVVM + Clean Architecture**, **Kotlin Coroutines & StateFlow**, **Dagger Hilt**, **Google Maps SDK**, kết nối Backend **Spring Boot 3.3 + MySQL (TiDB Cloud) + Upstash Redis** triển khai trực tuyến trên **Render**.

### ✨ Tính năng nổi bật

#### 🎓 Dành cho Sinh viên (Student)
- **Trang chủ thông minh**: Banner động theo trường đại học, lọc ngân sách (*Dưới 20K / 30K / 50K*), danh mục món ăn, ưu đãi sinh viên, món ăn nổi bật, bảng xếp hạng tuần và **gợi ý món ăn theo thời tiết**.
- **Bản đồ quán ăn sinh viên & Ghim quán vỉa hè**:
  - Tích hợp Google Maps SDK + OSM Overpass, hỗ trợ gom cụm marker (Clustering) và lọc quán phù hợp túi tiền sinh viên.
  - **Thêm quán vỉa hè / xe đẩy trong 15 giây**: Tự lấy địa chỉ qua GPS (reverse-geocoding), chọn khung giờ bán (*Sáng / Trưa / Chiều / Tối / Đêm*), mức giá sinh viên, mốc dễ nhận biết — gửi **Admin duyệt** trước khi hiển thị công khai.
  - **Trạng thái trực tiếp kiểu Waze**: Báo cáo 1 chạm (*Đang bán / Sắp hết hàng / Hôm nay nghỉ*) tự hết hạn theo TTL.
- **Trợ lý AI StudentFood**: Chatbot gợi ý quán ăn theo ngân sách, thời tiết, khung giờ mở cửa muộn và so sánh quán.
- **Cộng đồng, Video ngắn & Hội đi ăn cùng (Food Buddy)**:
  - Đăng bài viết & video ẩm thực ngắn (tải lên Cloudflare R2 / Cloudinary), bình luận nhiều cấp, thích, lưu bài.
  - **Đi ăn cùng**: Tạo kèo ăn uống, duyệt thành viên xin tham gia và mở **nhóm chat tạm thời**.
- **Tích điểm & Danh hiệu**: Tích điểm qua đánh giá, check-in, báo trạng thái quán và ghim quán được duyệt; mở khóa & trang bị 6 bậc danh hiệu.
- **Xác thực hiện đại & Đổi màu chủ đề**: Đăng nhập Email/Mật khẩu, xác thực OTP qua email, Google Sign-In, **Đăng nhập nhanh tài khoản đã lưu (`LoginSaved`) kèm Vân tay / Sinh trắc học** và 8 bảng màu chủ đề chuyển màu mượt (`animateColorAsState`) cho cả Light & Dark Mode.

#### 🏪 Dành cho Chủ quán (Owner)
- Gửi yêu cầu xác nhận chủ quán (kèm ảnh giấy phép), quản lý thông tin quán, giờ mở cửa, thực đơn, tạo khuyến mãi sinh viên và phản hồi đánh giá khách hàng.

#### 🛡️ Dành cho Quản trị viên (Admin)
- Kiểm duyệt tập trung: quán đề xuất, yêu cầu chỉnh sửa, hồ sơ chủ quán, báo cáo vi phạm, đóng góp thực đơn và ưu đãi.
- Quản lý dữ liệu hệ thống (Banner, Danh mục, Trường đại học, Nhãn) hỗ trợ **nhấn giữ kéo-thả sắp xếp vị trí**, quản trị cộng đồng và người dùng.

### 🏗️ Kiến trúc & Điểm nhấn kỹ thuật

```mermaid
flowchart LR
    UI["Jetpack Compose UI\nMaterial 3 • Dynamic Theme • Shimmer"] --> VM["ViewModels\nCoroutines + StateFlow"]
    VM --> UC["Domain Layer\nCore UseCases • Repositories"]
    UC --> DATA["Data Layer\nRetrofit + OkHttp (JWT Auto-Refresh)\nSharedPreferences Session & SavedAccount"]
    DATA --> BE["Spring Boot 3.3 Backend (Render)\nMySQL 8 (TiDB Cloud) • Upstash Redis • Brevo API"]
```

- **100% Kotlin + Jetpack Compose** cho toàn bộ tầng UI với Single-Activity Navigation và bộ Design System riêng (`StudentTheme`).
- **Coroutines & StateFlow** ở tầng Presentation, tối ưu hiệu năng cuộn bằng `@Immutable` UI models và **Coil** image caching.
- **Tự động làm mới JWT Token**: OkHttp `Authenticator` & `Interceptor` tự refresh access token khi hết hạn mà không gián đoạn trải nghiệm người dùng.
- **Triển khai Production hoàn chỉnh**: Dockerized Spring Boot 3.3 trên **Render**, cơ sở dữ liệu **TiDB Cloud (MySQL 8)**, **Upstash Redis (TLS)** và **Brevo HTTPS Email API** gửi OTP.

### 🛠️ Công nghệ sử dụng

| Tầng | Công nghệ |
| :--- | :--- |
| **Android UI** | Kotlin, Jetpack Compose, Material 3, Navigation Compose, Coil, Custom Animated Shimmer |
| **Kiến trúc & DI** | MVVM, Clean Architecture, Dagger Hilt (KSP), StateFlow, Kotlin Coroutines, RxJava3 |
| **Mạng & Xác thực** | Retrofit 2, OkHttp 4, Gson, JWT Auto-Refresh, Firebase Auth & FCM, AndroidX Biometric |
| **Bản đồ & Media** | Google Maps SDK, Play Services Location, Maps Utils (Clustering), Media3/ExoPlayer, Cloudinary, Cloudflare R2 |
| **Backend (`SFoodBackend`)** | Java 21, Spring Boot 3.3.4, Spring Security (JWT), Spring Data JPA, MySQL 8 (TiDB Cloud), Redis (Upstash), Docker, Render |

### 📂 Cấu trúc dự án

```text
StudentFoodApp/
├── Android/                        # Ứng dụng Android (Kotlin + Jetpack Compose)
│   ├── app/src/main/java/com/example/studentfood/
│   │   ├── core/                   # Design System (StudentTheme, AppThemePreset), Network, Location, Utils
│   │   ├── data/                   # Retrofit API Services, RemoteDataSources, Repositories, Mappers
│   │   ├── di/                     # Hilt Dependency Injection Modules
│   │   ├── domain/                 # Domain Models, Repository Interfaces, Core UseCases
│   │   ├── feature/                # Jetpack Compose Screens & ViewModels
│   │   │   ├── auth/               # Splash, Onboarding, Login, LoginSaved + Biometric, OTP, University Setup
│   │   │   ├── home/               # Home Feed, Weather AI, Search (Featured Dishes), Leaderboard, Chatbot
│   │   │   ├── student/            # Nearby Map, Quick-Pin Street Food, Saved Deals & Places
│   │   │   ├── community/          # Feed, Short Videos, University Group, Food Buddy Squads, Chat
│   │   │   ├── place/              # Place Detail, Menu, Reviews, Check-in, Reports
│   │   │   ├── profile/            # Profile, Edit Profile, Points & Titles, Settings, Theme Picker
│   │   │   ├── owner/              # Owner Portal (Manage Place, Menu, Vouchers, Reviews)
│   │   │   └── admin/              # Admin Dashboard, Approvals, Drag-to-Reorder Master Data
│   │   └── navigation/             # Single-Activity Root Navigation Graph
│   └── worker/                     # Cloudflare Worker upload media lên R2
├── Web/                            # Trang Web Quản Trị Admin (React + TypeScript + Vite + Tailwind CSS)
├── SFoodBackend/                   # Spring Boot 3.3 REST API + Dockerfile + docker-compose.yml
├── render.yaml                     # Render Blueprint cấu hình deploy Backend & Web Admin
└── docs/screenshots/               # Ảnh chụp giao diện thật từ thiết bị Android
```

### 🚀 Hướng dẫn chạy nhanh
1. **Chạy App Android (`Android/`)** *(đã trỏ sẵn API Production trên Render)*:
   ```bash
   cd Android
   cp local.properties.example local.properties
   cp app/google-services.json.example app/google-services.json
   ```
   - Mở thư mục `Android/` bằng **Android Studio**, điền `GOOGLE_MAPS_API_KEY` vào `local.properties`, đồng bộ Gradle và chạy.
2. **Chạy Web Quản Trị Admin (`Web/`)** *(dùng chung Backend trên Render)*:
   ```bash
   cd Web
   npm install
   npm run dev
   ```
3. **Chạy Backend cục bộ (`SFoodBackend/`)** *(tùy chọn nếu muốn dev local)*:
   ```bash
   cd SFoodBackend
   cp .env.example .env
   docker compose up -d mysql redis
   ./gradlew bootRun
   ```

### 👤 Tác giả
**Nguyễn Viết Sơn** — Ứng viên vị trí Android Developer Intern  
- GitHub: [@sonpanda-dev](https://github.com/sonpanda-dev)

---

## 🇬🇧 English

**SFood** is a full-stack Android application built specifically for university students to discover budget-friendly eateries, pin street-food stalls & mobile carts with real-time Waze-style availability status, share food reviews, organize campus food meetups, and earn contribution points & titles.

Built with **100% Jetpack Compose UI**, **Clean Architecture + MVVM**, **Kotlin Coroutines & StateFlow**, **Dagger Hilt**, **Google Maps SDK**, and powered by a live **Spring Boot 3.3 + MySQL (TiDB Cloud) + Upstash Redis** REST API deployed on **Render**.

### ✨ Key Features

#### 🎓 Student Experience
- **Smart Home & Discovery**: Personalized campus feed with dynamic banners, budget filters (*Under 20K / 30K / 50K*), food categories, student deals, featured dishes, weekly leaderboards, and **weather-based food suggestions**.
- **Student Map & Street-Food Pinning**:
  - Google Maps SDK + OSM Overpass integration with marker clustering.
  - **15-second Street-Food / Cart Pinning** with GPS reverse-geocoding, operating time slots, student price range, landmark hints, and **Admin moderation**.
  - **Waze-style Live Status**: 1-tap community status reporting (*Selling Now / Sold Out / Closed Today*) with TTL expiration.
- **AI Food Assistant**: Budget, weather, and late-night eatery recommendations inside the app.
- **Community, Short Videos & Food Buddy Squads**: Posts, short food videos (Cloudflare R2 / Cloudinary), nested comments, likes, bookmarks, and temporary group chats for dining meetups.
- **Gamification & Customization**: Points & 6 unlockable titles, **Saved Account Quick Login + Biometric Auth**, and 8 dynamic Messenger-style color themes across Light & Dark Mode.

#### 🏪 Restaurant Owner Portal & 🛡️ Admin Dashboard
- **Owner Portal**: Ownership claim with business license proof, store profile & operating hours, menu management, student vouchers, and direct review replies.
- **Admin Dashboard**: Centralized approval queue (suggested places, edit requests, owner claims, reports, menu contributions, promotions) and **drag-to-reorder** master data management.

### 🚀 Getting Started
1. **Run Android App (`Android/`)**: Copy `local.properties.example` → `local.properties` (add `GOOGLE_MAPS_API_KEY`) and `app/google-services.json.example` → `app/google-services.json`, open `Android/` in Android Studio, and run.
2. **Run Admin Web (`Web/`)**: Run `cd Web && npm install && npm run dev` (connects to the live Render backend).
3. **Run Local Backend (`SFoodBackend/`)** *(optional)*: Copy `.env.example` → `.env`, run `docker compose up -d mysql redis`, then `./gradlew bootRun`.

### 👤 Author
**Nguyen Viet Son** — Android Developer Intern Candidate  
- GitHub: [@sonpanda-dev](https://github.com/sonpanda-dev)
