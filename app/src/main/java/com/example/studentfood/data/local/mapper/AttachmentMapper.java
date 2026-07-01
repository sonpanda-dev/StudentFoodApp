package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.AttachmentEntity;
import com.example.studentfood.domain.model.Attachment;

public class AttachmentMapper {

    public static Attachment toDomain(AttachmentEntity e) {
        if (e == null) return null;

        Attachment a = new Attachment();
        a.setAttachmentId(e.getAttachmentId());
        a.setMessageId(e.getMessageId());
        a.setUrl(e.getUrl());
        
        // String -> Enum
        if (e.getType() != null) {
            try {
                a.setType(Attachment.AttachmentType.valueOf(e.getType()));
            } catch (IllegalArgumentException ex) {
                a.setType(Attachment.AttachmentType.IMAGE);
            }
        }

        return a;
    }

    public static AttachmentEntity toEntity(Attachment a) {
        if (a == null) return null;

        AttachmentEntity e = new AttachmentEntity();
        e.setAttachmentId(a.getAttachmentId());
        e.setMessageId(a.getMessageId());
        e.setUrl(a.getUrl());
        
        // Enum -> String
        if (a.getType() != null) {
            e.setType(a.getType().name());
        }

        return e;
    }
}
