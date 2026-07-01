package com.example.studentfood.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.studentfood.data.local.entity.AttachmentEntity;

import java.util.List;

@Dao
public interface AttachmentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(AttachmentEntity attachment);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<AttachmentEntity> attachments);

    @Query("SELECT * FROM attachments WHERE attachmentId = :attachmentId LIMIT 1")
    AttachmentEntity getById(String attachmentId);

    // 1. Lấy danh sách attachment theo message (QUAN TRỌNG NHẤT - LOAD CHAT)
    @Query("SELECT * FROM attachments WHERE messageId = :messageId")
    List<AttachmentEntity> getByMessageId(String messageId);

    // 2. Lọc attachment theo type
    @Query("SELECT * FROM attachments WHERE type = :type")
    List<AttachmentEntity> getByType(String type);

    // 3. Query tối ưu theo message + type (chat UI / filter media)
    @Query("SELECT * FROM attachments WHERE messageId = :messageId AND type = :type")
    List<AttachmentEntity> getByMessageAndType(String messageId, String type);

    @Query("DELETE FROM attachments WHERE attachmentId = :attachmentId")
    void deleteById(String attachmentId);

    @Query("DELETE FROM attachments WHERE messageId = :messageId")
    void deleteByMessageId(String messageId);
}
