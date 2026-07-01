package com.example.studentfood.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.example.studentfood.data.local.entity.AdminEntity;
import com.example.studentfood.data.local.relation.AdminWithUser;

import java.util.List;

@Dao
public interface AdminDao {

    // ================= CREATE =================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(AdminEntity admin);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<AdminEntity> admins);

    // ================= READ =================

    @Query("SELECT * FROM admins")
    List<AdminEntity> getAll();

    @Query("SELECT * FROM admins WHERE userId = :userId LIMIT 1")
    AdminEntity getById(String userId);

    @Query("SELECT * FROM admins WHERE adminLevel = :level")
    List<AdminEntity> getByLevel(int level);

    @Query("SELECT COUNT(*) FROM admins")
    int countAdmins();

    @Query("SELECT EXISTS(SELECT 1 FROM admins WHERE userId = :userId)")
    boolean exists(String userId);

    // ================= RELATION =================

    @Transaction
    @Query("SELECT * FROM users WHERE userId = :userId")
    AdminWithUser getAdminWithUser(String userId);

    @Transaction
    @Query(
            "SELECT * FROM users " +
                    "WHERE userId IN (SELECT userId FROM admins)"
    )
    List<AdminWithUser> getAllAdminsWithUser();

    // ================= UPDATE =================

    @Update
    void update(AdminEntity admin);

    @Query("UPDATE admins SET staffId = :staffId WHERE userId = :userId")
    void updateStaffId(String userId, String staffId);

    @Query("UPDATE admins SET adminLevel = :level WHERE userId = :userId")
    void updateLevel(String userId, int level);

    // ================= DELETE =================

    @Delete
    void delete(AdminEntity admin);

    @Query("DELETE FROM admins WHERE userId = :userId")
    void deleteById(String userId);

    @Query("DELETE FROM admins")
    void deleteAll();
}