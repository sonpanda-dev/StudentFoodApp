package com.example.studentfood.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.example.studentfood.data.local.entity.OwnerEntity;
import com.example.studentfood.data.local.relation.OwnerWithUser;

import java.util.List;

@Dao
public interface OwnerDao {

    // ================= CREATE =================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(OwnerEntity owner);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<OwnerEntity> owners);

    // ================= READ =================

    @Query("SELECT * FROM owners")
    List<OwnerEntity> getAll();

    @Query("SELECT * FROM owners WHERE userId = :userId LIMIT 1")
    OwnerEntity getById(String userId);

    @Query("SELECT * FROM owners WHERE isVerified = 1")
    List<OwnerEntity> getVerifiedOwners();

    @Query("SELECT COUNT(*) FROM owners")
    int countOwners();

    @Query("SELECT EXISTS(SELECT 1 FROM owners WHERE userId = :userId)")
    boolean exists(String userId);

    // ================= RELATION =================

    @Transaction
    @Query("SELECT * FROM users WHERE userId = :userId")
    OwnerWithUser getOwnerWithUser(String userId);

    @Transaction
    @Query(
            "SELECT * FROM users " +
                    "WHERE userId IN (SELECT userId FROM owners)"
    )
    List<OwnerWithUser> getAllOwnersWithUser();

    // ================= UPDATE =================

    @Update
    void update(OwnerEntity owner);

    @Query("UPDATE owners SET isVerified = :verified WHERE userId = :userId")
    void updateVerified(String userId, boolean verified);

    @Query("UPDATE owners SET businessLicense = :license WHERE userId = :userId")
    void updateLicense(String userId, String license);

    // ================= DELETE =================

    @Delete
    void delete(OwnerEntity owner);

    @Query("DELETE FROM owners WHERE userId = :userId")
    void deleteById(String userId);

    @Query("DELETE FROM owners")
    void deleteAll();
}