package com.example.studentfood.data.remote.datasource;

import android.net.Uri;

import io.reactivex.rxjava3.core.Single;

/**
 * Interface trừu tượng hóa dịch vụ upload file (ảnh/video) lên storage đám mây.
 * Hiện tại triển khai bằng Cloudflare R2 thông qua presigned URL từ Worker.
 */
public interface StorageDataSource {

    /**
     * Upload một file lên storage.
     * @param path Đường dẫn object trên storage (vd: "community/posts/uid/post_id/0.mp4")
     * @param fileUri Uri của file cục bộ trên thiết bị
     * @return Single phát ra public URL của file sau khi upload thành công
     */
    Single<String> uploadImage(String path, Uri fileUri);
}
