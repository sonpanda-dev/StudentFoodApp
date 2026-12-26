package com.example.studentfood.data.repository.common;

import com.example.studentfood.domain.model.common.Image;
import com.example.studentfood.domain.repository.common.ImageRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

@Singleton
public class ImageRepositoryImpl implements ImageRepository {

    private final ConcurrentHashMap<String, Image> imageStore = new ConcurrentHashMap<>();

    @Inject
    public ImageRepositoryImpl() {
    }

    // ================= HELPER =================

    @Override
    public Single<List<Image>> getImagesByRef(String refId, Image.RefType refType) {
        return Single.fromCallable(() -> {
            List<Image> result = new ArrayList<>();
            if (refId == null || refType == null) {
                return result;
            }
            for (Image img : imageStore.values()) {
                if (img != null && refId.equals(img.refId) && refType == img.refType) {
                    result.add(img);
                }
            }
            result.sort(Comparator.comparingInt(i -> i.sortOrder));
            return result;
        });
    }

    @Override
    public Single<Image> getPrimaryImage(String refId, Image.RefType refType) {
        return getImagesByRef(refId, refType).map(images -> {
            for (Image img : images) {
                if (img.isPrimary) {
                    return img;
                }
            }
            if (!images.isEmpty()) {
                return images.get(0);
            }
            throw new NoSuchElementException("No image found for refId=" + refId + ", refType=" + refType);
        });
    }

    // ================= INSERT =================

    @Override
    public Completable insert(Image image) {
        return Completable.fromAction(() -> {
            if (image == null) return;
            if (image.imageId == null || image.imageId.trim().isEmpty()) {
                image.imageId = UUID.randomUUID().toString();
            }
            imageStore.put(image.imageId, image);
        });
    }

    @Override
    public Completable insertAll(List<Image> images) {
        return Completable.fromAction(() -> {
            if (images == null || images.isEmpty()) return;
            for (Image img : images) {
                if (img == null) continue;
                if (img.imageId == null || img.imageId.trim().isEmpty()) {
                    img.imageId = UUID.randomUUID().toString();
                }
                imageStore.put(img.imageId, img);
            }
        });
    }

    // ================= UPDATE =================

    @Override
    public Completable update(Image image) {
        return insert(image);
    }

    @Override
    public Completable updatePrimary(String imageId, boolean isPrimary) {
        return Completable.fromAction(() -> {
            if (imageId == null) return;
            Image existing = imageStore.get(imageId);
            if (existing != null) {
                existing.isPrimary = isPrimary;
                existing.updatedAt = System.currentTimeMillis();
            }
        });
    }

    @Override
    public Completable updateSortOrder(String imageId, int sortOrder) {
        return Completable.fromAction(() -> {
            if (imageId == null) return;
            Image existing = imageStore.get(imageId);
            if (existing != null) {
                existing.sortOrder = sortOrder;
                existing.updatedAt = System.currentTimeMillis();
            }
        });
    }

    @Override
    public Completable updateStatus(String imageId, int isActive) {
        return Completable.fromAction(() -> {
            if (imageId == null) return;
            Image existing = imageStore.get(imageId);
            if (existing != null) {
                existing.isActive = isActive;
                existing.updatedAt = System.currentTimeMillis();
            }
        });
    }

    // ================= DELETE =================

    @Override
    public Completable delete(Image image) {
        return Completable.fromAction(() -> {
            if (image != null && image.imageId != null) {
                imageStore.remove(image.imageId);
            }
        });
    }

    @Override
    public Completable deleteById(String imageId) {
        return Completable.fromAction(() -> {
            if (imageId != null) {
                imageStore.remove(imageId);
            }
        });
    }

    @Override
    public Completable deleteByRef(String refId, Image.RefType refType) {
        return Completable.fromAction(() -> {
            if (refId == null || refType == null) return;
            for (Map.Entry<String, Image> entry : imageStore.entrySet()) {
                Image img = entry.getValue();
                if (img != null && refId.equals(img.refId) && refType == img.refType) {
                    imageStore.remove(entry.getKey());
                }
            }
        });
    }

    @Override
    public Completable deleteAll() {
        return Completable.fromAction(imageStore::clear);
    }

    // ================= BUSINESS LOGIC =================

    @Override
    public Single<Image> getAvatar(String userId) {
        return getPrimaryImage(userId, Image.RefType.USER);
    }

    @Override
    public Single<Image> getCover(String refId, Image.RefType type) {
        return getImagesByRef(refId, type).map(images -> {
            for (Image img : images) {
                if (img.isCover()) return img;
            }
            if (!images.isEmpty()) {
                return images.get(0);
            }
            throw new NoSuchElementException("No cover image found for refId=" + refId + ", refType=" + type);
        });
    }

    @Override
    public Single<List<Image>> attachImages(String refId, Image.RefType type) {
        return getImagesByRef(refId, type);
    }
}
