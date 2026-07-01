package com.example.studentfood.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.studentfood.data.local.entity.UserEntity;

import java.util.List;

@Dao
public interface UserDao {

    // ================= CREATE =================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(UserEntity user);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<UserEntity> users);

    // ================= READ =================

    @Query("SELECT * FROM users")
    List<UserEntity> getAll();

    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    UserEntity getById(String userId);

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    UserEntity getByUsername(String username);

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    UserEntity getByEmail(String email);

    // ================= FILTER BY ROLE =================

    @Query("SELECT * FROM users WHERE roleId = :roleId ORDER BY createdAt DESC")
    List<UserEntity> getByRole(String roleId);

    // ================= FILTER BY STATUS =================

    @Query("SELECT * FROM users WHERE status = :status ORDER BY createdAt DESC")
    List<UserEntity> getByStatus(int status);

    @Query("SELECT * FROM users WHERE status = 1 ORDER BY createdAt DESC")
    List<UserEntity> getActiveUsers();

    @Query("SELECT * FROM users WHERE status = 0 ORDER BY createdAt DESC")
    List<UserEntity> getBannedUsers();

    @Query("SELECT * FROM users WHERE status = 2 ORDER BY createdAt DESC")
    List<UserEntity> getPendingUsers();

    // ================= SEARCH =================

    @Query("SELECT * FROM users WHERE username LIKE '%' || :keyword || '%' OR fullName LIKE '%' || :keyword || '%'")
    List<UserEntity> searchUsers(String keyword);

    // ================= LOCATION FILTER =================

    @Query("SELECT * FROM users WHERE locationId = :locationId ORDER BY createdAt DESC")
    List<UserEntity> getByLocation(String locationId);

    // ================= ANALYTICS =================

    @Query("SELECT COUNT(*) FROM users")
    int countAllUsers();

    @Query("SELECT COUNT(*) FROM users WHERE status = 1")
    int countActiveUsers();

    @Query("SELECT COUNT(*) FROM users WHERE roleId = :roleId")
    int countByRole(String roleId);

    // ================= EXISTS =================

    @Query("SELECT EXISTS(SELECT 1 FROM users WHERE username = :username)")
    boolean existsByUsername(String username);

    @Query("SELECT EXISTS(SELECT 1 FROM users WHERE email = :email)")
    boolean existsByEmail(String email);

    @Query("SELECT EXISTS(SELECT 1 FROM users WHERE userId = :userId AND password = :password)")
    boolean verifyPassword(String userId, String password);

    // ================= UPDATE =================

    @Update
    void update(UserEntity user);

    @Query("UPDATE users SET status = :status WHERE userId = :userId")
    void updateStatus(String userId, int status);

    @Query("UPDATE users SET updatedAt = :updatedAt WHERE userId = :userId")
    void updateTimestamp(String userId, long updatedAt);

    @Query("UPDATE users SET roleId = :roleId WHERE userId = :userId")
    void updateRole(String userId, String roleId);

    @Query("UPDATE users SET locationId = :locationId WHERE userId = :userId")
    void updateLocation(String userId, String locationId);

    @Query("UPDATE users SET password = :newPassword, updatedAt = :updatedAt WHERE userId = :userId")
    int updatePassword(String userId, String newPassword, long updatedAt);

    // ================= DELETE =================

    @Delete
    void delete(UserEntity user);

    @Query("DELETE FROM users WHERE userId = :userId")
    void deleteById(String userId);

    @Query("DELETE FROM users")
    void deleteAll();
}
