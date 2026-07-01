package com.example.studentfood.data.repository;

import android.content.Context;

import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.data.local.entity.ImageEntity;
import com.example.studentfood.data.local.mapper.ImageMapper;
import com.example.studentfood.domain.model.Image;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ImageRepository {

    private static volatile ImageRepository INSTANCE;
    private final AppDatabase database;
    private final ExecutorService executorService;

    public ImageRepository(Context context) {
        this.database = AppDatabase.getInstance(context);
        this.executorService = Executors.newSingleThreadExecutor();
    }

    public static ImageRepository getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (ImageRepository.class) {
                if (INSTANCE == null) {
                    INSTANCE = new ImageRepository(context);
                }
            }
        }
        return INSTANCE;
    }

    // ================= HELPER =================

    public List<Image> getImagesByRef(String refId, Image.RefType refType) {
        List<ImageEntity> entities =
                database.imageDao().getByRefId(refId, refType.name());

        List<Image> result = new ArrayList<>();
        for (ImageEntity entity : entities) {
            result.add(ImageMapper.toDomain(entity));
        }
        return result;
    }

    public Image getPrimaryImage(String refId, Image.RefType refType) {
        ImageEntity entity =
                database.imageDao().getPrimaryImage(refId, refType.name());

        return ImageMapper.toDomain(entity);
    }

    // ================= INSERT =================

    public void insert(Image image) {
        executorService.execute(() -> {
            ImageEntity entity = ImageMapper.toEntity(image);
            database.imageDao().insert(entity);
        });
    }

    public void insertAll(List<Image> images) {
        executorService.execute(() -> {
            List<ImageEntity> entities = new ArrayList<>();
            for (Image img : images) {
                entities.add(ImageMapper.toEntity(img));
            }
            database.imageDao().insertAll(entities);
        });
    }

    // ================= UPDATE =================

    public void update(Image image) {
        executorService.execute(() -> {
            ImageEntity entity = ImageMapper.toEntity(image);
            database.imageDao().update(entity);
        });
    }

    public void updatePrimary(String imageId, boolean isPrimary) {
        executorService.execute(() -> {
            database.imageDao().updatePrimary(imageId, isPrimary);
        });
    }

    public void updateSortOrder(String imageId, int sortOrder) {
        executorService.execute(() -> {
            database.imageDao().updateSortOrder(imageId, sortOrder);
        });
    }

    public void updateStatus(String imageId, int isActive) {
        executorService.execute(() -> {
            database.imageDao().updateStatus(imageId, isActive);
        });
    }

    // ================= DELETE =================

    public void delete(Image image) {
        executorService.execute(() -> {
            ImageEntity entity = ImageMapper.toEntity(image);
            database.imageDao().delete(entity);
        });
    }

    public void deleteById(String imageId) {
        executorService.execute(() -> {
            database.imageDao().deleteById(imageId);
        });
    }

    public void deleteByRef(String refId, Image.RefType refType) {
        executorService.execute(() -> {
            database.imageDao().deleteByRef(refId, refType.name());
        });
    }

    public void deleteAll() {
        executorService.execute(() -> {
            database.imageDao().deleteAll();
        });
    }

    // ================= BUSINESS LOGIC =================

    /**
     * Lấy avatar (ảnh primary) nếu có
     */
    public Image getAvatar(String userId) {
        return getPrimaryImage(userId, Image.RefType.USER);
    }

    /**
     * Lấy cover image
     */
    public Image getCover(String refId, Image.RefType type) {
        List<Image> images = getImagesByRef(refId, type);

        for (Image img : images) {
            if (img.isCover()) return img;
        }

        return images.isEmpty() ? null : images.get(0);
    }

    /**
     * Attach image list vào entity (helper cho Repository khác)
     */
    public List<Image> attachImages(String refId, Image.RefType type) {
        return getImagesByRef(refId, type);
    }
}