package com.example.studentfood.data.mapper;

import com.example.studentfood.data.dto.DtoMapUtils;
import com.example.studentfood.domain.model.common.Image;
import com.example.studentfood.domain.model.place.Review;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ReviewBackendMapper {

    public static Review toDomain(Map<String, Object> dto) {
        if (dto == null) return null;

        Review review = new Review();
        String reviewId = DtoMapUtils.str(dto, "reviewId");
        review.reviewId = reviewId;
        review.targetId = DtoMapUtils.str(dto, "placeId");
        review.targetType = Review.TargetType.PLACE;

        Map<String, Object> author = DtoMapUtils.subMap(dto, "author");
        String userId = author != null ? DtoMapUtils.str(author, "userId") : null;
        if (userId == null) userId = DtoMapUtils.str(dto, "userId");
        review.userId = userId;

        String userFullName = author != null ? DtoMapUtils.str(author, "fullName") : null;
        if (userFullName == null) userFullName = DtoMapUtils.str(dto, "userFullName");
        review.authorName = userFullName != null ? userFullName : DtoMapUtils.str(dto, "username");

        String userAvatar = author != null ? DtoMapUtils.str(author, "avatarUrl") : null;
        if (userAvatar == null) userAvatar = DtoMapUtils.str(dto, "userAvatar");
        review.authorAvatar = userAvatar;

        review.rating = DtoMapUtils.floatVal(dto, "rating", 5.0f);
        review.title = DtoMapUtils.str(dto, "title");
        review.reviewText = DtoMapUtils.str(dto, "content");
        review.tag = DtoMapUtils.str(dto, "tags");
        review.likeCount = DtoMapUtils.intVal(dto, "likeCount", 0);
        review.commentCount = DtoMapUtils.intVal(dto, "commentCount", 0);
        review.setLiked(DtoMapUtils.boolVal(dto, "isLiked", false));
        review.ownerReply = DtoMapUtils.str(dto, "ownerReply");
        review.placeName = DtoMapUtils.str(dto, "placeName");
        review.placeAddress = DtoMapUtils.str(dto, "placeAddress");

        String createdAt = DtoMapUtils.str(dto, "createdAt");
        if (createdAt != null) {
            try {
                long ts = Instant.parse(createdAt).toEpochMilli();
                review.setTimestamp(ts);
                review.timestamp = ts;
            } catch (Exception ignored) {
                review.setTimestamp(System.currentTimeMillis());
            }
        }
        String updatedAt = DtoMapUtils.str(dto, "updatedAt");
        if (updatedAt != null) {
            try {
                long ts = Instant.parse(updatedAt).toEpochMilli();
                review.updatedAt = ts;
            } catch (Exception ignored) {}
        }
        String replyCreatedAt = DtoMapUtils.str(dto, "ownerReplyAt");
        if (replyCreatedAt == null) replyCreatedAt = DtoMapUtils.str(dto, "replyCreatedAt");
        if (replyCreatedAt == null) replyCreatedAt = DtoMapUtils.str(dto, "replyTimestamp");
        if (replyCreatedAt != null) {
            try {
                long ts = Instant.parse(replyCreatedAt).toEpochMilli();
                review.setReplyTimestamp(ts);
            } catch (Exception ignored) {}
        }

        List<String> imgUrls = DtoMapUtils.strList(dto, "mediaUrls");
        if (imgUrls.isEmpty()) {
            imgUrls = DtoMapUtils.strList(dto, "images");
        }
        if (!imgUrls.isEmpty()) {
            List<Image> images = new ArrayList<>();
            for (int i = 0; i < imgUrls.size(); i++) {
                String imgUrl = imgUrls.get(i);
                if (imgUrl != null && !imgUrl.isEmpty()) {
                    Image image = new Image();
                    image.imageId = "IMG_" + reviewId + "_" + i;
                    image.setImageValue(imgUrl);
                    image.source = Image.ImageSource.URL;
                    image.refId = reviewId;
                    image.sortOrder = i;
                    image.isPrimary = i == 0;
                    images.add(image);
                }
            }
            review.setImages(images);
        }

        return review;
    }

    public static List<Review> toDomainList(List<Map<String, Object>> dtos) {
        List<Review> list = new ArrayList<>();
        if (dtos == null) return list;
        for (Map<String, Object> dto : dtos) {
            Review r = toDomain(dto);
            if (r != null) list.add(r);
        }
        return list;
    }
}
