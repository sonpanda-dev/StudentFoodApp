package com.example.studentfood.domain.repository.common;

import com.example.studentfood.domain.model.common.Image;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import java.util.List;

public interface ImageRepository {
    Single<List<Image>> getImagesByRef(String refId, Image.RefType refType);
    Single<Image> getPrimaryImage(String refId, Image.RefType refType);
    Completable insert(Image image);
    Completable insertAll(List<Image> images);
    Completable update(Image image);
    Completable updatePrimary(String imageId, boolean isPrimary);
    Completable updateSortOrder(String imageId, int sortOrder);
    Completable updateStatus(String imageId, int isActive);
    Completable delete(Image image);
    Completable deleteById(String imageId);
    Completable deleteByRef(String refId, Image.RefType refType);
    Completable deleteAll();
    Single<Image> getAvatar(String userId);
    Single<Image> getCover(String refId, Image.RefType type);
    Single<List<Image>> attachImages(String refId, Image.RefType type);
}
