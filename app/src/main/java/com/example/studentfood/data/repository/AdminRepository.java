package com.example.studentfood.data.repository;

import com.example.studentfood.data.local.dao.AdminDao;
import com.example.studentfood.data.local.entity.AdminEntity;
import com.example.studentfood.data.local.mapper.AdminMapper;
import com.example.studentfood.domain.model.Admin;

import java.util.ArrayList;
import java.util.List;

public class AdminRepository {

    private final AdminDao adminDao;

    public AdminRepository(AdminDao adminDao) {
        this.adminDao = adminDao;
    }

    // ================= CREATE =================

    public void insert(Admin admin) {
        adminDao.insert(
                AdminMapper.toEntity(admin)
        );
    }

    // ================= READ =================

    public Admin getById(String userId) {
        return AdminMapper.toDomain(
                adminDao.getAdminWithUser(userId)
        );
    }

    public List<Admin> getAll() {

        List<Admin> result = new ArrayList<>();

        for (var relation :
                adminDao.getAllAdminsWithUser()) {

            result.add(
                    AdminMapper.toDomain(relation)
            );
        }

        return result;
    }

    public List<Admin> getByLevel(int level) {

        List<Admin> result = new ArrayList<>();

        for (AdminEntity entity :
                adminDao.getByLevel(level)) {

            result.add(
                    AdminMapper.toDomain(entity)
            );
        }

        return result;
    }

    public boolean exists(String userId) {
        return adminDao.exists(userId);
    }

    public int countAdmins() {
        return adminDao.countAdmins();
    }

    // ================= UPDATE =================

    public void update(Admin admin) {
        adminDao.update(
                AdminMapper.toEntity(admin)
        );
    }

    public void updateLevel(
            String userId,
            int level
    ) {
        adminDao.updateLevel(
                userId,
                level
        );
    }

    public void updateStaffId(
            String userId,
            String staffId
    ) {
        adminDao.updateStaffId(
                userId,
                staffId
        );
    }

    // ================= DELETE =================

    public void deleteById(String userId) {
        adminDao.deleteById(userId);
    }

    public void deleteAll() {
        adminDao.deleteAll();
    }
}