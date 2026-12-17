package com.example.studentfood.data.remote.datasource;


import android.content.Context;
import android.net.Uri;
import android.util.Log;

import com.example.studentfood.data.dto.DtoMapUtils;
import com.example.studentfood.data.remote.api.MediaApiService;
import com.example.studentfood.data.remote.datasource.StorageDataSource;
import com.example.studentfood.domain.service.VideoStorageService;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

/**
 * Backend implementation of StorageDataSource and VideoStorageService.
 * Uploads media files (photos/videos) through Spring Boot Backend /api/v1/media/upload
 * eliminating direct client dependencies on Cloudinary, R2, or Firebase Storage.
 */
@Singleton
public class BackendStorageDataSource implements StorageDataSource, VideoStorageService {

    private static final String TAG = "BackendStorageDS";

    private final Context context;
    private final MediaApiService mediaApiService;

    @Inject
    public BackendStorageDataSource(
            @ApplicationContext Context context,
            MediaApiService mediaApiService
    ) {
        this.context = context;
        this.mediaApiService = mediaApiService;
    }

    @Override
    public Single<String> uploadImage(String path, Uri fileUri) {
        return uploadFileToBackend(fileUri, "images")
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<String> uploadVideo(String storagePath, Uri localUri) {
        return uploadFileToBackend(localUri, "videos")
                .subscribeOn(Schedulers.io());
    }

    @Override
    public String getProviderName() {
        return "StudentFood Backend Storage";
    }

    private Single<String> uploadFileToBackend(Uri fileUri, String defaultFolder) {
        return Single.fromCallable(() -> {
            if (fileUri == null) {
                throw new IllegalArgumentException("File URI không hợp lệ");
            }

            String mimeType = context.getContentResolver().getType(fileUri);
            if (mimeType == null || mimeType.isEmpty()) {
                mimeType = "application/octet-stream";
            }

            byte[] bytes;
            try (InputStream is = context.getContentResolver().openInputStream(fileUri);
                 ByteArrayOutputStream os = new ByteArrayOutputStream()) {
                if (is == null) {
                    throw new IllegalArgumentException("Không thể mở tệp từ URI: " + fileUri);
                }
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = is.read(buffer)) != -1) {
                    os.write(buffer, 0, bytesRead);
                }
                bytes = os.toByteArray();
            }

            String filename = "upload_" + System.currentTimeMillis();
            if (mimeType.contains("video")) {
                filename += ".mp4";
            } else if (mimeType.contains("png")) {
                filename += ".png";
            } else {
                filename += ".jpg";
            }

            RequestBody requestFile = RequestBody.create(MediaType.parse(mimeType), bytes);
            MultipartBody.Part filePart = MultipartBody.Part.createFormData("file", filename, requestFile);
            RequestBody folderPart = RequestBody.create(MediaType.parse("text/plain"), defaultFolder);

            return new FileUploadPayload(filePart, folderPart);
        }).flatMap(payload -> mediaApiService.uploadMedia(payload.filePart, payload.folderPart)
                .map(apiResponse -> {
                    if (apiResponse != null && apiResponse.isSuccess() && apiResponse.getData() != null) {
                        String url = DtoMapUtils.str(apiResponse.getData(), "url");
                        if (url != null && !url.isEmpty()) {
                            return url;
                        }
                    }
                    throw new RuntimeException("Tải lên thất bại: server không trả về URL");
                })
        );
    }

    private static class FileUploadPayload {
        final MultipartBody.Part filePart;
        final RequestBody folderPart;

        FileUploadPayload(MultipartBody.Part filePart, RequestBody folderPart) {
            this.filePart = filePart;
            this.folderPart = folderPart;
        }
    }
}
