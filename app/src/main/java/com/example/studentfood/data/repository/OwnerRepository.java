package com.example.studentfood.data.repository;

import com.example.studentfood.data.local.dao.OwnerDao;
import com.example.studentfood.data.local.mapper.OwnerMapper;
import com.example.studentfood.domain.model.Owner;

import java.util.ArrayList;
import java.util.List;

public class OwnerRepository {

    private final OwnerDao ownerDao;

    public OwnerRepository(OwnerDao ownerDao) {
        this.ownerDao = ownerDao;
    }

    // CREATE

    public void insert(Owner owner) {
        ownerDao.insert(
                OwnerMapper.toEntity(owner)
        );
    }

    // READ

    public Owner getById(String userId) {
        return OwnerMapper.toDomain(
                ownerDao.getOwnerWithUser(userId)
        );
    }

    public List<Owner> getAll() {

        List<Owner> result = new ArrayList<>();

        ownerDao.getAllOwnersWithUser()
                .forEach(ownerWithUser ->
                        result.add(
                                OwnerMapper.toDomain(ownerWithUser)
                        ));

        return result;
    }

    public List<Owner> getVerifiedOwners() {

        List<Owner> result = new ArrayList<>();

        ownerDao.getVerifiedOwners()
                .forEach(ownerEntity ->
                        result.add(
                                OwnerMapper.toDomain(ownerEntity)
                        ));

        return result;
    }

    public boolean exists(String userId) {
        return ownerDao.exists(userId);
    }

    public int countOwners() {
        return ownerDao.countOwners();
    }

    // UPDATE

    public void update(Owner owner) {
        ownerDao.update(
                OwnerMapper.toEntity(owner)
        );
    }

    public void updateVerified(
            String userId,
            boolean verified
    ) {
        ownerDao.updateVerified(
                userId,
                verified
        );
    }

    // DELETE

    public void deleteById(String userId) {
        ownerDao.deleteById(userId);
    }

    public void deleteAll() {
        ownerDao.deleteAll();
    }
}