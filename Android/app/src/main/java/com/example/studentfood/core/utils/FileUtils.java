package com.example.studentfood.core.utils;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Tiện ích xử lý tệp tin và Uri cho ứng dụng.
 * Giúp sao chép các Uri tạm (content://) từ PhotoPicker vào bộ nhớ trong vĩnh viễn của app,
 * tránh việc Android tự động thu hồi quyền truy cập (Permission Denial) sau khi tải lại/khởi động lại app.
 */
public class FileUtils {

    private static final String TAG = "FileUtils";

    /**
     * Sao chép dữ liệu từ một Uri tạm thời vào bộ nhớ trong của ứng dụng.
     *
     * @param context   Context của ứng dụng
     * @param sourceUri Uri nguồn (thường là content:// từ PhotoPicker)
     * @param subDir    Thư mục con trong getFilesDir() (ví dụ: "reviews")
     * @param fileName  Tên tệp đích
     * @return Uri dạng file:// chỉ đến tệp tin vĩnh viễn đã lưu, hoặc sourceUri nếu không sao chép được
     */
    public static Uri copyUriToInternalStorage(Context context, Uri sourceUri, String subDir, String fileName) {
        if (context == null || sourceUri == null) return sourceUri;

        String uriStr = sourceUri.toString();
        // Nếu đã là link web hoặc đã nằm trong bộ nhớ file của app thì giữ nguyên
        if (uriStr.startsWith("http://") || uriStr.startsWith("https://")) {
            return sourceUri;
        }

        try {
            File dir = new File(context.getFilesDir(), subDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            File destFile = new File(dir, fileName);
            try (InputStream in = context.getContentResolver().openInputStream(sourceUri);
                 OutputStream out = new FileOutputStream(destFile)) {
                if (in == null) return sourceUri;

                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
                out.flush();
            }
            return Uri.fromFile(destFile);
        } catch (Exception e) {
            Log.e(TAG, "Lỗi sao chép URI vào bộ nhớ trong: " + sourceUri, e);
            return sourceUri;
        }
    }
}
