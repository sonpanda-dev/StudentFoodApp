package com.example.studentfood.domain.service;

import android.net.Uri;
import io.reactivex.rxjava3.core.Single;

/**
 * Interface trừu tượng hóa dịch vụ lưu trữ video trên đám mây.
 * Cho phép linh hoạt chuyển đổi giữa Firebase Storage, Cloudinary, AWS S3, Cloudflare Stream
 * mà không cần sửa đổi mã nguồn nghiệp vụ hoặc UI.
 */
public interface VideoStorageService {

    /**
     * Tải tệp video lên máy chủ lưu trữ đám mây.
     * @param storagePath Đường dẫn lưu trữ (vd: "community/posts/uid/post_id/0.mp4")
     * @param localUri Uri của tệp video trên thiết bị
     * @return Single phát ra URL công khai để phát video
     */
    Single<String> uploadVideo(String storagePath, Uri localUri);

    /**
     * Tên nhà cung cấp lưu trữ hiện tại.
     */
    String getProviderName();
}
