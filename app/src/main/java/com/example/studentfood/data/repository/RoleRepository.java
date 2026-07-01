package com.example.studentfood.data.repository;

import android.content.Context;

import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.data.local.entity.RoleEntity;
import com.example.studentfood.data.local.mapper.RoleMapper;
import com.example.studentfood.domain.model.Role;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RoleRepository {

    private final AppDatabase database;
    private final ExecutorService executorService;

    public RoleRepository(Context context) {
        this.database = AppDatabase.getInstance(context);
        this.executorService = Executors.newSingleThreadExecutor();
    }

    // ===================== INSERT =====================
    public void insert(Role role) {
        executorService.execute(() -> {
            database.roleDao().insert(RoleMapper.toEntity(role));
        });
    }

    public void insertAll(List<Role> roles) {
        executorService.execute(() -> {
            List<RoleEntity> entities = new ArrayList<>();
            for (Role role : roles) {
                entities.add(RoleMapper.toEntity(role));
            }
            database.roleDao().insertAll(entities);
        });
    }

    // ===================== READ =====================
    public List<Role> getAllRoles() {
        List<RoleEntity> entities = database.roleDao().getAllRoles();

        List<Role> roles = new ArrayList<>();
        for (RoleEntity entity : entities) {
            roles.add(RoleMapper.toDomain(entity));
        }

        return roles;
    }

    public Role getRoleById(String roleId) {
        RoleEntity entity = database.roleDao().getRoleById(roleId);
        return RoleMapper.toDomain(entity);
    }

    public Role getRoleByName(String roleName) {
        RoleEntity entity = database.roleDao().getRoleByName(roleName);
        return RoleMapper.toDomain(entity);
    }

    public int countRoles() {
        return database.roleDao().countRoles();
    }

    // ===================== UPDATE =====================
    public void update(Role role) {
        executorService.execute(() -> {
            database.roleDao().update(RoleMapper.toEntity(role));
        });
    }

    // ===================== DELETE =====================
    public void delete(Role role) {
        executorService.execute(() -> {
            database.roleDao().delete(RoleMapper.toEntity(role));
        });
    }

    public void deleteById(String roleId) {
        executorService.execute(() -> {
            database.roleDao().deleteById(roleId);
        });
    }

    public void deleteAll() {
        executorService.execute(() -> {
            database.roleDao().deleteAll();
        });
    }
}