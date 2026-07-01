package com.example.studentfood.domain.model;

import java.io.Serializable;

/**
 * Model Attachment: File đính kèm trong tin nhắn.
 */
public class Attachment implements Serializable {

    public enum AttachmentType {
        IMAGE, VIDEO, FILE, AUDIO
    }

    private String attachmentId;
    private String messageId;
    private String url;
    private AttachmentType type; // IMAGE, VIDEO, FILE, AUDIO

    public Attachment() {
        this.type = AttachmentType.IMAGE;
    }

    public String getAttachmentId() { return attachmentId; }
    public void setAttachmentId(String attachmentId) { this.attachmentId = attachmentId; }

    public String getMessageId() { return messageId; }
    public void setMessageId(String messageId) { this.messageId = messageId; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public AttachmentType getType() { return type; }
    public void setType(AttachmentType type) { this.type = type; }
}
