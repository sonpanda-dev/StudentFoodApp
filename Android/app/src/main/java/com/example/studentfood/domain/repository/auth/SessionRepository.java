package com.example.studentfood.domain.repository.auth;

import com.example.studentfood.domain.model.user.User;

/**
 * Repository quản lý phiên đăng nhập (Session) của người dùng.
 *
 * Đây là interface thuộc tầng Domain trong Clean Architecture.
 * Nó chỉ định nghĩa những chức năng cần có,
 * còn việc lưu bằng SharedPreferences, Room hay Firebase
 * sẽ được thực hiện ở tầng Data (RepositoryImpl).
 */
public interface SessionRepository {

    /**
     * Kiểm tra xem đây có phải lần đầu tiên người dùng mở ứng dụng hay không.
     *
     * @return
     * true  -> Người dùng chưa từng mở app (hiển thị OnBoarding, Welcome...)
     * false -> Người dùng đã từng mở app trước đó
     */
    boolean isFirstTime();

    /**
     * Kiểm tra trạng thái đăng nhập.
     *
     * @return
     * true  -> Người dùng đã đăng nhập.
     * false -> Chưa đăng nhập hoặc đã đăng xuất.
     */
    boolean isLoggedIn();

    /**
     * Lấy thông tin người dùng hiện tại đang lưu trong session.
     *
     * Thông tin này thường được lưu sau khi đăng nhập thành công
     * bằng SharedPreferences, DataStore hoặc Room.
     *
     * @return Đối tượng User nếu đã đăng nhập.
     *         Trả về null nếu chưa có người dùng.
     */
    User getCurrentUser();

    /**
     * Lưu thông tin đăng nhập sau khi Login thành công.
     *
     * Repository sẽ lưu:
     * - Trạng thái đã đăng nhập
     * - Thông tin User
     * - Token (nếu có)
     *
     * @param user Thông tin người dùng cần lưu.
     */
    void saveLogin(User user);

    /**
     * Đăng xuất khỏi ứng dụng.
     *
     * Repository sẽ:
     * - Xóa trạng thái đăng nhập
     * - Xóa thông tin User đang lưu
     * - Xóa Token hoặc Session (nếu có)
     *
     * Sau khi gọi hàm này,
     * ứng dụng sẽ quay về màn hình Login hoặc Welcome.
     */
    void logout();

    /**
     * Đánh dấu người dùng đã hoàn thành Onboarding.
     *
     * Sau khi người dùng xem hết các trang giới thiệu
     * hoặc nhấn Skip, hàm này sẽ được gọi để lưu trạng thái.
     *
     * Lần mở app tiếp theo sẽ không hiển thị Onboarding nữa.
     */
    void completeOnboarding();
}