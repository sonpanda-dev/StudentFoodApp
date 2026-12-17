package com.pandafood.repository;

import com.pandafood.entity.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, String> {
    Page<Notification> findByUserUserIdOrderByCreatedAtDesc(String userId, Pageable pageable);
    List<Notification> findByUserUserIdAndReadFalse(String userId);
    long countByUserUserIdAndReadFalse(String userId);
}
