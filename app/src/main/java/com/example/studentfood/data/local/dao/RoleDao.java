package com.example.studentfood.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.studentfood.data.local.entity.RoleEntity;

import java.util.List;

@Dao
public interface RoleDao {

    // ================= CREATE =================
    //Nếu:
    //R001 - ADMIN đã tồn tại mà insert tiếp:
    //R001 - SUPER_ADMIN  ->  thì Room sẽ tự ghi đè.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(RoleEntity role);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<RoleEntity> roles);

    // ================= READ =================

    @Query("SELECT * FROM roles")
    List<RoleEntity> getAllRoles();

    @Query("SELECT * FROM roles WHERE roleId = :roleId LIMIT 1")
    RoleEntity getRoleById(String roleId);

    @Query("SELECT * FROM roles WHERE roleName = :roleName LIMIT 1")
    RoleEntity getRoleByName(String roleName);

    @Query("SELECT COUNT(*) FROM roles")
    int countRoles();

    @Query("SELECT EXISTS(SELECT 1 FROM roles WHERE roleName = :roleName)")
    boolean existsByRoleName(String roleName);

    @Query("SELECT * FROM roles ORDER BY roleName ASC")
    List<RoleEntity> getAllRolesOrderByName();

    // ================= UPDATE =================

    @Update
    void update(RoleEntity role);

    // ================= DELETE =================

    @Delete
    void delete(RoleEntity role);

    @Query("DELETE FROM roles WHERE roleId = :roleId")
    void deleteById(String roleId);

    @Query("DELETE FROM roles")
    void deleteAll();
}