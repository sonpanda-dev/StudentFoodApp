package com.pandafood.repository;

import com.pandafood.entity.UserDevice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserDeviceRepository extends JpaRepository<UserDevice, String> {

    Optional<UserDevice> findByFcmToken(String fcmToken);

    List<UserDevice> findByUserUserIdAndActiveTrue(String userId);

    List<UserDevice> findByUserUserId(String userId);
}
