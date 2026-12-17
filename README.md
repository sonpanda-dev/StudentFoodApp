# 🐼 SFood — Student Food Discovery & Review Platform

<p align="center">
  <a href="#-english">🇬🇧 English</a> • <a href="#-tiếng-việt">🇻🇳 Tiếng Việt</a>
</p>

## 🇬🇧 English

[![Kotlin](https://img.shields.io/badge/Kotlin-2.1-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Hilt](https://img.shields.io/badge/DI-Dagger%20Hilt-2E7D32)](https://dagger.dev/hilt/)
[![Coroutines & Flow](https://img.shields.io/badge/Async-Coroutines%20%26%20Flow-7F52FF)](https://kotlinlang.org/docs/coroutines-overview.html)
[![Spring Boot](https://img.shields.io/badge/Backend-Spring%20Boot%203.3-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/DB-MySQL%208%20%2B%20Redis-4479A1?logo=mysql&logoColor=white)](https://www.mysql.com/)

**SFood** is a full-stack Android application designed specifically for university students to discover budget-friendly eateries, pin street-food stalls & mobile carts with real-time Waze-style availability status, share food reviews, organize campus food meetups, and earn contribution points & titles.

Built with **100% Jetpack Compose UI**, **Clean Architecture + MVVM**, **Kotlin Coroutines & StateFlow**, **Dagger Hilt**, **Google Maps SDK**, and backed by a **Spring Boot + MySQL + Redis** REST API.

---

## 📱 Screenshots

> *Drop your app screenshots into `docs/screenshots/` to display them here.*

| Home & Weather AI | Student Map & Street Food | Place Detail & Reviews | Community & Squads | Dynamic Theme Picker |
| :---: | :---: | :---: | :---: | :---: |
| ![Home](docs/screenshots/home.png) | ![Nearby](docs/screenshots/nearby.png) | ![Detail](docs/screenshots/detail.png) | ![Community](docs/screenshots/community.png) | ![Themes](docs/screenshots/themes.png) |

---

## ✨ Key Features

### 🎓 Student Experience
- **Smart Home & Discovery**: Personalized campus feed with dynamic banners, categories, student deals, trending dishes, leaderboards, and **weather-based food suggestions**.
- **Student-Only Map & Street-Food Pinning**:
  - Filters out non-student / luxury venues via Google Maps + OSM Overpass integration with marker clustering.
  - **Quick-pin street-food stalls & mobile carts** with GPS reverse-geocoding, operating time slots, student price range, landmark hints, and **Admin-approved moderation**.
  - **Waze-style Live Status**: 1-tap community status reporting (*Selling Now / Sold Out / Closed Today*) with automatic TTL expiration.
- **Community, Short Videos & Food Buddy Squads**:
  - Create posts & short food videos (compressed & uploaded to Cloudflare R2 / Cloudinary), nested comments, likes, bookmarks.
  - **Food Buddy ("Đi ăn cùng")**: Create dining invites, approve join requests, and chat in temporary group conversations.
- **Gamification — Points & Titles**: Earn points from reviews, check-ins, live status reports, and approved street-food spots; unlock & equip tiered point titles.
- **Dynamic Messenger-Style App Theming**: 8 curated color presets with smooth `animateColorAsState` transitions across Light & Dark Mode (persisted via `SharedPreferences` + reactive `StateFlow`), plus Biometric quick login.

### 🏪 Restaurant Owner Portal
- Claim restaurant ownership with business license proof, manage store profile, operating hours, menu items, student vouchers/promotions, and reply directly to student reviews.

### 🛡️ Admin Dashboard
- Full moderation workflow for **place suggestions, edit requests, owner claims, reports, menu contributions, and promotions**.
- Master data management with **drag-and-drop reordering** for Banners, Categories, Universities, and Tags, plus Community & User moderation.

---

## 🏗️ Architecture & Technical Highlights

The Android client (`SFoodFrontend`) follows **MVVM + Clean Architecture** (aligned with Google's Official Android Architecture Guide):

```mermaid
flowchart LR
    UI["Jetpack Compose UI (269 .kt files)\nMaterial 3 • Dynamic Theme • Shimmer"] --> VM["ViewModels (64 VMs)\n100% Coroutines + StateFlow"]
    VM --> UC["Domain Layer\n13 Core UseCases • 38 Repositories"]
    UC --> DATA["Data Layer\nRetrofit + OkHttp (JWT Auto-Refresh)\nMap<String, Object> + DtoMapUtils"]
    DATA --> BE["Spring Boot 3.3 Backend\n38 REST Controllers • MySQL 8 • Redis"]
```

### Engineering Highlights
- **100% Kotlin + Jetpack Compose UI**: Migrated completely off legacy XML layouts, ViewBinding, and unused View libraries; flat `0.dp` card design system with custom `StudentTheme` tokens.
- **100% Coroutines & StateFlow in Presentation Layer**: Migrated all 64 ViewModels from RxJava `CompositeDisposable` to structured concurrency (`viewModelScope`, `async/await`, `StateFlow`, `Flow`).
- **Thin-Client Backend-First Architecture**: Removed ~94 redundant Room DB files (DAOs/Entities/Mappers) in favor of real-time REST APIs with lightweight in-memory / `SharedPreferences` caching for session, location, and search history.
- **Automatic JWT Token Refresh**: OkHttp `Authenticator` & `Interceptor` transparently refresh expired access tokens without interrupting user flows.
- **Consistent Domain Layer**: Pruned pass-through wrapper UseCases, retaining focused UseCases only for multi-repository orchestration and complex business logic (e.g., `GetLeaderboardUseCase`, `FilterAndSortNearbyPlacesUseCase`, `GetWeatherFoodSuggestionsUseCase`).

---

## 🛠️ Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Android UI** | Kotlin, Jetpack Compose, Material 3, Navigation Compose, Coil, Custom Animated Shimmer |
| **Architecture & DI** | MVVM, Clean Architecture, Dagger Hilt (KSP), StateFlow, Kotlin Coroutines |
| **Networking & Auth** | Retrofit 2, OkHttp 4, Gson, JWT + Auto-Refresh, Firebase Auth & FCM, AndroidX Biometric |
| **Maps & Media** | Google Maps SDK, Play Services Location, Maps Utils (Clustering), Cloudinary, Cloudflare R2 Worker |
| **Backend (`SFoodBackend`)** | Java 21, Spring Boot 3.3.4, Spring Security (JWT), Spring Data JPA, MySQL 8, Redis, WebSocket, Docker Compose |

---

## 📂 Project Structure

```text
StudentFoodApp/
├── SFoodFrontend/                  # Android Application (Kotlin + Jetpack Compose)
│   ├── app/src/main/java/com/example/studentfood/
│   │   ├── core/                   # Design System (StudentTheme, AppThemePreset), Network, Location, Utils
│   │   ├── data/                   # Retrofit API Services, RemoteDataSources, Repositories, Mappers
│   │   ├── di/                     # Hilt Dependency Injection Modules
│   │   ├── domain/                 # Domain Models, Repository Interfaces, Core UseCases
│   │   ├── feature/                # 100% Kotlin Compose Screens & Coroutines ViewModels
│   │   │   ├── auth/               # Splash, Onboarding, Login, Biometric, University Setup
│   │   │   ├── home/               # Home Feed, Weather AI, Search, Leaderboard, Notifications, Chatbot
│   │   │   ├── student/            # Nearby Map, Quick-Pin Street Food, Saved Deals & Places
│   │   │   ├── community/          # Feed, Short Videos, Food Buddy Squads, Chat, Comments
│   │   │   ├── place/              # Place Detail, Menu, Reviews, Check-in, Reports
│   │   │   ├── profile/            # Profile, Points & Titles, Settings, Theme Color Picker
│   │   │   ├── owner/              # Owner Portal (Manage Place, Menu, Vouchers, Reviews)
│   │   │   └── admin/              # Admin Dashboard, Approvals, Drag-to-Reorder Master Data
│   │   └── navigation/             # Root Navigation Graph
│   └── worker/                     # Cloudflare Worker for R2 Video Uploads
├── SFoodBackend/                   # Spring Boot 3.3 REST API + Docker Compose (MySQL + Redis)
└── docs/screenshots/               # App screenshots for documentation
```

---

## 🚀 Getting Started

### Prerequisites
- **Android Studio** (Ladybug or newer) & **JDK 17+**
- **Docker Desktop** (for MySQL 8 + Redis) or local MySQL 8 & Redis
- **JDK 21** (for running `SFoodBackend` locally)

### 1. Run Backend (`SFoodBackend`)
```bash
cd SFoodBackend
cp .env.example .env
# Edit .env with your DB, Mail, Cloudinary, and API keys

# Start MySQL (port 3307) + Redis (port 6379)
docker compose up -d mysql redis

# Run Spring Boot server (default port 8888 / 8080)
./gradlew bootRun
```

### 2. Configure & Run Android App (`SFoodFrontend`)
1. Copy configuration templates and fill in your keys:
   ```bash
   cd SFoodFrontend
   cp local.properties.example local.properties
   cp app/google-services.json.example app/google-services.json
   ```
2. Open `SFoodFrontend/` in **Android Studio** and sync Gradle.
3. If testing on a physical device via ADB with local backend on port `8888`:
   ```bash
   adb reverse tcp:8888 tcp:8888
   ```
4. Build and run the `app` configuration.

---

## 👤 Author

**Nguyen Viet Son** — Android Developer Intern Candidate  
- GitHub: [@sonpanda-dev](https://github.com/sonpanda-dev)

---

## 🇻🇳 Tiếng Việt

**SFood** là ứng dụng Android full-stack dành riêng cho **sinh viên đại học** giúp khám phá quán ăn ngon giá rẻ quanh trường, ghim quán vỉa hè/xe đẩy kèm trạng thái bán hàng thời gian thực kiểu Waze, chia sẻ bài đánh giá, rủ bạn đi ăn cùng và tích điểm đổi danh hiệu.

Dự án được xây dựng với **100% giao diện Jetpack Compose**, kiến trúc **MVVM + Clean Architecture**, **Kotlin Coroutines & StateFlow**, **Dagger Hilt**, **Google Maps SDK**, kết nối Backend **Spring Boot + MySQL + Redis**.

### ✨ Tính năng nổi bật

#### 🎓 Dành cho Sinh viên (Student)
- **Trang chủ thông minh**: Banner động, danh mục món ăn, ưu đãi sinh viên, món đang hot quanh trường, bảng xếp hạng và **gợi ý món ăn theo thời tiết**.
- **Bản đồ quán ăn sinh viên & Ghim quán vỉa hè**:
  - Lọc bỏ các địa điểm không phù hợp (siêu thị, khách sạn/quán sang trọng) trên Google Maps + OSM Overpass, hỗ trợ gom cụm marker (Clustering).
  - **Thêm quán vỉa hè / xe đẩy**: Lấy địa chỉ nhanh qua GPS (reverse-geocoding), nhập khung giờ bán, tầm giá sinh viên, mốc nhận diện — gửi **Admin duyệt** trước khi hiển thị công khai.
  - **Trạng thái trực tiếp kiểu Waze**: Báo cáo 1 chạm (*Đang bán / Hết hàng / Nghỉ hôm nay*) có tự động hết hạn theo TTL.
- **Cộng đồng, Video ngắn & Hội đi ăn cùng (Food Buddy)**:
  - Đăng bài viết & video ẩm thực ngắn (nén và tải lên Cloudflare R2 / Cloudinary), bình luận nhiều cấp, thích, lưu bài.
  - **Đi ăn cùng**: Tạo kèo ăn uống, duyệt thành viên xin tham gia và mở **nhóm chat tạm thời** để hẹn nhau.
- **Tích điểm & Danh hiệu**: Tích điểm qua đánh giá, check-in, báo trạng thái quán và ghim quán được duyệt; mở khóa và trang bị danh hiệu theo mốc điểm.
- **Đổi màu chủ đề toàn app kiểu Messenger**: 8 bảng màu chủ đạo chuyển màu mượt mà (`animateColorAsState`) cho cả Light & Dark Mode, kết hợp đăng nhập nhanh bằng **Vân tay / Sinh trắc học**.

#### 🏪 Dành cho Chủ quán (Owner)
- Gửi yêu cầu xác nhận chủ quán (kèm ảnh giấy phép), quản lý thông tin quán, giờ mở cửa, thực đơn, tạo khuyến mãi sinh viên và phản hồi đánh giá khách hàng.

#### 🛡️ Dành cho Quản trị viên (Admin)
- Kiểm duyệt tập trung: quán đề xuất, yêu cầu chỉnh sửa, hồ sơ chủ quán, báo cáo vi phạm, đóng góp thực đơn và ưu đãi.
- Quản lý dữ liệu hệ thống (Banner, Danh mục, Trường đại học, Nhãn) hỗ trợ **nhấn giữ kéo-thả sắp xếp vị trí**, quản trị cộng đồng và người dùng.

### 🏗️ Điểm nhấn kỹ thuật (Android)
- **100% Kotlin + Jetpack Compose** cho toàn bộ tầng UI (`269` file `.kt`), loại bỏ hoàn toàn XML layout và ViewBinding cũ; thiết kế phẳng (`0.dp` card elevation) với bộ Design System riêng (`StudentTheme`).
- **100% Coroutines & StateFlow** ở toàn bộ `64` ViewModel (chuyển đổi hoàn toàn từ RxJava `CompositeDisposable` sang `viewModelScope`, `async/await`, `Flow`).
- **Kiến trúc Thin-Client theo Backend**: Gỡ bỏ ~94 file Room DB dư thừa, đồng bộ 100% dữ liệu thời gian thực qua REST API kết hợp cache nhẹ bằng RAM / `SharedPreferences`.
- **Tự động làm mới JWT Token**: Dùng OkHttp `Authenticator` & `Interceptor` tự refresh access token khi hết hạn mà không gián đoạn trải nghiệm người dùng.
- **Tầng Domain tinh gọn**: Chuẩn hóa theo Google Android Architecture Guide — giữ 13 UseCase cốt lõi cho nghiệp vụ phức tạp/dùng chung, ViewModel gọi trực tiếp Repository với thao tác đơn giản.

### 🚀 Hướng dẫn chạy nhanh
1. **Chạy Backend (`SFoodBackend`)**:
   - Sao chép `.env.example` thành `.env` và điền thông tin DB, Mail, Cloudinary.
   - Khởi động MySQL (cổng `3307`) và Redis (`6379`): `docker compose up -d mysql redis`.
   - Chạy server Spring Boot: `./gradlew bootRun`.
2. **Chạy App Android (`SFoodFrontend`)**:
   - Sao chép `local.properties.example` → `local.properties` và `app/google-services.json.example` → `app/google-services.json` rồi điền khóa API của bạn.
   - Mở thư mục `SFoodFrontend/` bằng **Android Studio**, đồng bộ Gradle và chạy.
   - Nếu chạy trên máy thật qua ADB với Backend ở cổng `8888`, chạy thêm: `adb reverse tcp:8888 tcp:8888`.

### 👤 Tác giả
**Nguyễn Viết Sơn** — Ứng viên vị trí Android Developer Intern  
- GitHub: [@sonpanda-dev](https://github.com/sonpanda-dev)
