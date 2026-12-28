package com.pandafood.common;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    // 400 Bad Request
    NEW_PASSWORD_SAME_AS_OLD(HttpStatus.BAD_REQUEST, "Mật khẩu mới trùng với mật khẩu hiện tại."),
    OLD_PASSWORD_INCORRECT(HttpStatus.BAD_REQUEST, "Mật khẩu hiện tại không chính xác."),
    OTP_EXPIRED(HttpStatus.BAD_REQUEST, "Mã OTP đã hết hạn hoặc chưa từng được gửi."),
    OTP_INVALID(HttpStatus.BAD_REQUEST, "Mã OTP không chính xác."),
    PASSWORD_NOT_SET(HttpStatus.BAD_REQUEST, "Tài khoản chưa có mật khẩu (đăng ký bằng Google)."),
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "Dữ liệu đầu vào không hợp lệ."),
    VERIFICATION_TOKEN_INVALID(HttpStatus.BAD_REQUEST, "Phiên xác minh email không hợp lệ hoặc đã hết hạn."),
    INVALID_COORDINATES(HttpStatus.BAD_REQUEST, "Tọa độ GPS không hợp lệ."),
    RADIUS_EXCEEDED(HttpStatus.BAD_REQUEST, "Bán kính tìm kiếm vượt quá giới hạn tối đa (15 km)."),
    NOT_FAVORITED(HttpStatus.BAD_REQUEST, "Quán ăn chưa nằm trong danh sách yêu thích."),
    INVALID_PRICE(HttpStatus.BAD_REQUEST, "Giá bán của món ăn không hợp lệ hoặc lớn hơn giá gốc."),
    INVALID_DISCOUNT_VALUE(HttpStatus.BAD_REQUEST, "Giá trị giảm giá không hợp lệ."),
    INVALID_DATE_RANGE(HttpStatus.BAD_REQUEST, "Thời điểm kết thúc khuyến mãi phải sau thời điểm bắt đầu."),
    PROMOTION_INACTIVE(HttpStatus.BAD_REQUEST, "Chương trình khuyến mãi đang bị tạm ngưng hoặc chưa được kích hoạt."),
    PROMOTION_NOT_STARTED(HttpStatus.BAD_REQUEST, "Chương trình khuyến mãi chưa đến thời điểm bắt đầu có hiệu lực."),
    PROMOTION_EXPIRED(HttpStatus.BAD_REQUEST, "Mã khuyến mãi đã hết hạn sử dụng."),
    PROMOTION_OUT_OF_STOCK(HttpStatus.BAD_REQUEST, "Mã voucher đã hết lượt sử dụng."),
    MIN_ORDER_NOT_MET(HttpStatus.BAD_REQUEST, "Giá trị đơn hàng chưa đạt mức tối thiểu theo quy định của mã voucher."),
    INVALID_RATING(HttpStatus.BAD_REQUEST, "Điểm đánh giá không hợp lệ (vượt ngoài phạm vi từ 1.0 đến 5.0 sao)."),
    INVALID_STATUS(HttpStatus.BAD_REQUEST, "Trạng thái phê duyệt không hợp lệ (phải là APPROVED hoặc REJECTED)."),
    INVALID_MEDIA_URL(HttpStatus.BAD_REQUEST, "Đường dẫn hình ảnh hoặc video không hợp lệ."),
    CHECKIN_TOO_FREQUENT(HttpStatus.BAD_REQUEST, "Bạn vừa mới check-in tại quán này gần đây. Vui lòng quay lại sau ít nhất 2 tiếng nhé."),
    CHECKIN_TOO_FAR(HttpStatus.BAD_REQUEST, "Bạn đang ở quá xa quán ăn (trên 1 km). Hãy tới gần quán hơn để check-in tích điểm cho trường nhé!"),
    COMMENT_CONTENT_EMPTY(HttpStatus.BAD_REQUEST, "Nội dung bình luận không được để trống."),
    COMMENT_DEPTH_EXCEEDED(HttpStatus.BAD_REQUEST, "Bình luận đã vượt quá độ sâu phân tầng tối đa (tối đa 3 cấp)."),
    NOT_SAVED(HttpStatus.BAD_REQUEST, "Bài viết chưa nằm trong danh sách bài đã lưu."),
    SQUAD_FULL(HttpStatus.BAD_REQUEST, "Hội nhóm đã đạt số lượng thành viên tối đa (50 người)."),
    MEETUP_FULL(HttpStatus.BAD_REQUEST, "Kèo đi ăn này đã đủ số lượng người đăng ký tham gia."),
    CANNOT_INTEREST_OWN_REQUEST(HttpStatus.BAD_REQUEST, "Bạn không thể tự bấm quan tâm tin tìm bạn của chính mình."),
    LEADER_CANNOT_LEAVE_SQUAD(HttpStatus.BAD_REQUEST, "Trưởng nhóm không thể rời nhóm khi chưa chuyển quyền quản lý."),
    CANNOT_CANCEL_IF_CREATOR(HttpStatus.BAD_REQUEST, "Người tạo kèo đi ăn không thể hủy giữ chỗ (vui lòng hủy toàn bộ kèo nếu không đi)."),
    CANNOT_CHAT_WITH_SELF(HttpStatus.BAD_REQUEST, "Bạn không thể tự tạo cuộc trò chuyện với chính mình."),
    MESSAGE_CONTENT_EMPTY(HttpStatus.BAD_REQUEST, "Nội dung tin nhắn không được để trống."),
    MESSAGE_TOO_LONG(HttpStatus.BAD_REQUEST, "Nội dung tin nhắn vượt quá giới hạn tối đa 2000 ký tự."),
    CLAIM_CANNOT_BE_CANCELLED(HttpStatus.BAD_REQUEST, "Đơn nhận quyền quán ăn đã được xử lý hoặc đã từ chối, không thể hủy."),
    CLAIM_NOT_REJECTED(HttpStatus.BAD_REQUEST, "Đơn nhận quyền chưa bị từ chối nên không thể nộp lại minh chứng."),
    CANNOT_CLAIM_AS_OWNER(HttpStatus.BAD_REQUEST, "Tài khoản hiện đã là chủ sở hữu của một cơ sở, không thể nộp thêm yêu cầu."),
    PLACE_DELETE_REQUEST_PENDING(HttpStatus.BAD_REQUEST, "Quán ăn này hiện đã có một yêu cầu xóa đang chờ Admin phê duyệt."),
    INVALID_CLAIM_STATUS(HttpStatus.BAD_REQUEST, "Trạng thái của hồ sơ nhận quyền không hợp lệ."),
    BUSINESS_LICENSE_INVALID(HttpStatus.BAD_REQUEST, "Mã giấy phép kinh doanh không đúng định dạng hoặc thiếu ảnh chứng từ."),
    CANNOT_BAN_ADMIN(HttpStatus.BAD_REQUEST, "Không được phép khóa tài khoản của Quản trị viên."),
    USER_ALREADY_BANNED(HttpStatus.BAD_REQUEST, "Tài khoản người dùng này hiện tại đã ở trạng thái bị khóa."),
    USER_NOT_BANNED(HttpStatus.BAD_REQUEST, "Tài khoản người dùng chưa bị khóa nên không thể mở khóa."),
    INVALID_ACTION(HttpStatus.BAD_REQUEST, "Hành động xử lý khiếu nại không hợp lệ."),
    CANNOT_REPORT_SELF(HttpStatus.BAD_REQUEST, "Người dùng không thể tự gửi báo cáo vi phạm cho chính mình."),
    CANNOT_REVIEW_OWN_PLACE(HttpStatus.FORBIDDEN, "Chủ quán không được tự viết đánh giá cho quán ăn của chính mình."),
    DUPLICATE_REVIEW_CONTENT(HttpStatus.BAD_REQUEST, "Nội dung đánh giá bị trùng lặp với bài đánh giá gần đây của bạn. Vui lòng chia sẻ trải nghiệm thực tế riêng cho quán này."),
    REVIEW_RATE_LIMITED(HttpStatus.TOO_MANY_REQUESTS, "Bạn đang gửi đánh giá quá nhanh hoặc vượt giới hạn đánh giá trong ngày. Vui lòng thử lại sau nhé."),

    // 401 Unauthorized
    GOOGLE_EMAIL_NOT_VERIFIED(HttpStatus.UNAUTHORIZED, "Email của tài khoản Google chưa được Google xác minh."),
    GOOGLE_TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "Google ID Token không hợp lệ hoặc đã hết hạn."),
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "Email hoặc mật khẩu không chính xác."),
    REFRESH_TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "Refresh Token sai định dạng, hết hạn hoặc không tồn tại."),
    REFRESH_TOKEN_REUSED(HttpStatus.UNAUTHORIZED, "Phiên đăng nhập không còn hợp lệ. Vui lòng đăng nhập lại."),
    TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "Access Token đã hết hạn."),
    TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "Access Token không hợp lệ hoặc bị thiếu."),
    TOKEN_REVOKED(HttpStatus.UNAUTHORIZED, "Access Token đã bị thu hồi."),

    // 403 Forbidden
    ACCOUNT_BANNED(HttpStatus.FORBIDDEN, "Tài khoản của bạn đã bị khóa. Vui lòng liên hệ quản trị viên."),
    ACCOUNT_NOT_ACTIVATED(HttpStatus.FORBIDDEN, "Tài khoản chưa được kích hoạt."),
    FORBIDDEN(HttpStatus.FORBIDDEN, "Bạn không có quyền thao tác trên tài nguyên này."),
    NOT_PLACE_OWNER(HttpStatus.FORBIDDEN, "Bạn không phải chủ sở hữu hợp pháp của quán ăn này."),
    FORBIDDEN_NOT_OWNER(HttpStatus.FORBIDDEN, "Bạn không phải chủ sở hữu hợp pháp của quán ăn này."),
    FORBIDDEN_NOT_AUTHOR(HttpStatus.FORBIDDEN, "Bạn không phải tác giả của bài viết hoặc bình luận này."),
    FORBIDDEN_NOT_CONVERSATION_MEMBER(HttpStatus.FORBIDDEN, "Bạn không phải thành viên tham gia cuộc trò chuyện này."),
    NOT_IN_SQUAD(HttpStatus.FORBIDDEN, "Bạn phải tham gia hội nhóm trước khi tạo kèo đi ăn."),
    FORBIDDEN_NOT_ADMIN(HttpStatus.FORBIDDEN, "Yêu cầu quyền Quản trị viên (ADMIN) để thực hiện thao tác này."),
    ADMIN_ACTION_RESTRICTED(HttpStatus.FORBIDDEN, "Cấp bậc quản trị viên hiện tại không đủ thẩm quyền duyệt tác vụ này."),

    // 404 Not Found
    UNIVERSITY_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy trường đại học."),
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy người dùng tương ứng."),
    RECIPIENT_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy người nhận tin nhắn."),
    CONVERSATION_NOT_FOUND(HttpStatus.NOT_FOUND, "Cuộc trò chuyện không tồn tại trong hệ thống."),
    RESTAURANT_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy quán ăn."),
    PLACE_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy quán ăn."),
    MENU_ITEM_NOT_FOUND(HttpStatus.NOT_FOUND, "Món ăn không tồn tại hoặc đã bị xóa."),
    CATEGORY_NOT_FOUND(HttpStatus.NOT_FOUND, "Nhóm danh mục thực đơn không tồn tại hoặc không thuộc quán ăn."),
    PROMOTION_NOT_FOUND(HttpStatus.NOT_FOUND, "Mã khuyến mãi không tồn tại tại quán ăn này."),
    REVIEW_NOT_FOUND(HttpStatus.NOT_FOUND, "Bài đánh giá không tồn tại hoặc đã bị ẩn."),
    POST_NOT_FOUND(HttpStatus.NOT_FOUND, "Bài viết không tồn tại trong hệ thống hoặc đã bị gỡ bỏ."),
    FOOD_BUDDY_NOT_FOUND(HttpStatus.NOT_FOUND, "Tin tìm bạn đi ăn không tồn tại hoặc đã hết hạn."),
    SQUAD_NOT_FOUND(HttpStatus.NOT_FOUND, "Hội nhóm sành ăn không tồn tại hoặc đã giải tán."),
    MEETUP_NOT_FOUND(HttpStatus.NOT_FOUND, "Kèo đi ăn chung không tồn tại hoặc đã bị hủy."),
    COMMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "Bình luận không tồn tại trong hệ thống hoặc đã bị xóa."),
    CONTRIBUTION_NOT_FOUND(HttpStatus.NOT_FOUND, "Lượt đóng góp ảnh không tồn tại."),
    CLAIM_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy hồ sơ yêu cầu nhận quyền sở hữu quán ăn."),
    OWNER_PROFILE_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy hồ sơ chủ quán tương ứng."),
    NO_PLACE_LINKED(HttpStatus.NOT_FOUND, "Tài khoản chủ quán chưa được liên kết với bất kỳ quán ăn nào."),
    REPORT_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy hồ sơ báo cáo vi phạm."),
    TARGET_NOT_FOUND(HttpStatus.NOT_FOUND, "Đối tượng bị báo cáo không tồn tại trong hệ thống."),
    ADMIN_PROFILE_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy hồ sơ quản trị viên trong hệ thống."),
    NOTIFICATION_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy thông báo tương ứng."),
    SUGGESTION_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy đề xuất địa điểm tương ứng."),

    // 409 Conflict
    EMAIL_ALREADY_EXISTS(HttpStatus.CONFLICT, "Email đã được đăng ký trong hệ thống."),
    USERNAME_ALREADY_EXISTS(HttpStatus.CONFLICT, "Tên người dùng đã được sử dụng."),
    ALREADY_FAVORITED(HttpStatus.CONFLICT, "Quán ăn này đã nằm trong danh sách yêu thích."),
    ALREADY_SAVED(HttpStatus.CONFLICT, "Bài viết đã nằm trong danh sách bài đã lưu của bạn."),
    SQUAD_NAME_DUPLICATE(HttpStatus.CONFLICT, "Tên hội nhóm ẩm thực này đã được sử dụng."),
    DUPLICATE_REPORT(HttpStatus.CONFLICT, "Bạn đã gửi báo cáo cho quán ăn này trước đó."),
    DUPLICATE_CATEGORY_NAME(HttpStatus.CONFLICT, "Tên nhóm danh mục thực đơn đã tồn tại trong quán ăn này."),
    DUPLICATE_PROMO_CODE(HttpStatus.CONFLICT, "Mã voucher khuyến mãi này đã được đăng ký và đang hoạt động tại quán."),
    REVIEW_ALREADY_EXISTS(HttpStatus.CONFLICT, "Sinh viên đã viết bài đánh giá cho quán ăn này trước đó."),
    CLAIM_ALREADY_EXISTS(HttpStatus.CONFLICT, "Bạn đã có một hồ sơ nhận quyền quán ăn đang chờ Ban Quản trị xét duyệt."),
    PLACE_ALREADY_CLAIMED(HttpStatus.CONFLICT, "Quán ăn này đã có chủ sở hữu hợp pháp hoặc đang có đơn yêu cầu chờ duyệt."),
    REPORT_ALREADY_RESOLVED(HttpStatus.CONFLICT, "Báo cáo vi phạm này đã được xử lý trước đó, không thể thay đổi."),

    // 429 Too Many Requests
    OTP_ATTEMPTS_EXCEEDED(HttpStatus.TOO_MANY_REQUESTS, "Bạn đã nhập sai quá 5 lần. Mã OTP đã bị vô hiệu hóa."),
    OTP_RESEND_TOO_SOON(HttpStatus.TOO_MANY_REQUESTS, "Vui lòng đợi trước khi yêu cầu gửi lại mã OTP."),
    TOO_MANY_LOGIN_ATTEMPTS(HttpStatus.TOO_MANY_REQUESTS, "Đăng nhập sai quá 5 lần. Tài khoản tạm khóa 15 phút."),
    TOO_MANY_REQUESTS(HttpStatus.TOO_MANY_REQUESTS, "Vượt quá giới hạn tần suất yêu cầu."),
    AI_RATE_LIMIT_EXCEEDED(HttpStatus.TOO_MANY_REQUESTS, "Bạn đã gửi câu hỏi quá dồn dập. Vui lòng đợi trong giây lát."),

    // 500 / 503 Server Error
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Lỗi hệ thống nội bộ. Vui lòng thử lại sau."),
    EMAIL_SERVICE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "Dịch vụ gửi email hiện không khả dụng."),
    WEATHER_SERVICE_ERROR(HttpStatus.SERVICE_UNAVAILABLE, "Không kết nối được dịch vụ thời tiết."),
    AI_SERVICE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "Dịch vụ Trợ lý AI đang bận hoặc gián đoạn kết nối. Vui lòng thử lại sau."),
    GOOGLE_SERVICE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "Không kết nối được dịch vụ xác thực của Google.");

    private final HttpStatus httpStatus;
    private final String message;

    ErrorCode(HttpStatus httpStatus, String message) {
        this.httpStatus = httpStatus;
        this.message = message;
    }
}
