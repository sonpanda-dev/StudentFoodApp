package com.example.studentfood.data.repository;

import com.example.studentfood.data.local.dao.ImageDao;
import com.example.studentfood.data.local.dao.LocationDao;
import com.example.studentfood.data.local.dao.OwnerDao;
import com.example.studentfood.data.local.dao.StudentDao;
import com.example.studentfood.data.local.dao.UserDao;
import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.data.local.entity.ImageEntity;
import com.example.studentfood.data.local.entity.LocationEntity;
import com.example.studentfood.data.local.mapper.UserMapper;
import com.example.studentfood.data.local.entity.UserEntity;

import com.example.studentfood.data.local.mapper.LocationMapper;
import com.example.studentfood.data.local.relation.OwnerWithUser;
import com.example.studentfood.data.local.relation.StudentWithUser;
import com.example.studentfood.domain.model.Owner;
import com.example.studentfood.domain.model.User;
import com.example.studentfood.domain.model.Image;
import com.example.studentfood.domain.model.Location;

import android.app.Application;
import java.util.ArrayList;
import java.util.List;

public class UserRepository implements com.example.studentfood.domain.repository.UserRepository {

    private final UserDao userDao;
    private final LocationDao locationDao;
    private final ImageDao imageDao;
    private final StudentDao studentDao;
    private final OwnerDao ownerDao;

    private static volatile UserRepository INSTANCE;

    public static UserRepository getInstance(Application application) {
        if (INSTANCE == null) {
            synchronized (UserRepository.class) {
                if (INSTANCE == null) {
                    AppDatabase database = AppDatabase.getInstance(application);
                    INSTANCE = new UserRepository(database);
                }
            }
        }
        return INSTANCE;
    }

    public UserRepository(UserDao userDao) {
        this.userDao = userDao;
        this.locationDao = null;
        this.imageDao = null;
        this.studentDao = null;
        this.ownerDao = null;
    }

    public UserRepository(AppDatabase database) {
        this.userDao = database.userDao();
        this.locationDao = database.locationDao();
        this.imageDao = database.imageDao();
        this.studentDao = database.studentDao();
        this.ownerDao = database.ownerDao();
    }

    // ================= CREATE =================

    public void insert(User user) {
        userDao.insert(UserMapper.toEntity(user));
    }

    public void insertAll(List<User> users) {
        List<UserEntity> entities = new ArrayList<>();
        for (User user : users) {
            entities.add(UserMapper.toEntity(user));
        }
        userDao.insertAll(entities);
    }

    public User getUserByEmail(String email) {
        return getByEmail(email);
    }

    public User login(String username, String password) {
        UserEntity entity = userDao.getByUsername(username);
        if (entity != null && userDao.verifyPassword(entity.getUserId(), password)) {
            return UserMapper.toDomain(entity);
        }
        return null;
    }

    public boolean register(User user) {
        if (existsUsername(user.getUsername()) || existsEmail(user.getEmail())) {
            return false;
        }
        insert(user);
        return true;
    }

    public User getFullUserProfile(String userId) {
        User user = getById(userId);
        if (user == null) return null;

        if ("STUDENT".equals(user.getRoleId()) && studentDao != null) {
            StudentWithUser studentWithUser = studentDao.getStudentWithUser(userId);
            if (studentWithUser != null) {
                // Mapping logic should ideally be in UserMapper, but for now:
                // user.setStudentDetails(...);
            }
        } else if ("OWNER".equals(user.getRoleId()) && ownerDao != null) {
            OwnerWithUser ownerWithUser = ownerDao.getOwnerWithUser(userId);
            if (ownerWithUser != null) {
                // user.setOwnerDetails(...);
            }
        }
        return user;
    }

    public Owner getOwner(String userId) {
        if (ownerDao == null) return null;
        OwnerWithUser relation = ownerDao.getOwnerWithUser(userId);
        return UserMapper.toOwnerDomain(relation);
    }

    // ================= GET BASIC =================

    @Override
    public User getById(String userId) {
        UserEntity entity = userDao.getById(userId);
        return UserMapper.toDomain(entity);
    }

    public User getByUsername(String username) {
        return UserMapper.toDomain(userDao.getByUsername(username));
    }

    public User getByEmail(String email) {
        return UserMapper.toDomain(userDao.getByEmail(email));
    }

    // ================= LIST =================

    public List<User> getAll() {
        return mapList(userDao.getAll());
    }

    public List<User> getByRole(String roleId) {
        return mapList(userDao.getByRole(roleId));
    }

    public List<User> getActiveUsers() {
        return mapList(userDao.getActiveUsers());
    }

    public List<User> getBannedUsers() {
        return mapList(userDao.getBannedUsers());
    }

    public List<User> getPendingUsers() {
        return mapList(userDao.getPendingUsers());
    }

    public List<User> search(String keyword) {
        return mapList(userDao.searchUsers(keyword));
    }

    public List<User> getByLocation(String locationId) {
        return mapList(userDao.getByLocation(locationId));
    }

    // ================= COUNT =================

    public int countAll() {
        return userDao.countAllUsers();
    }

    public int countActive() {
        return userDao.countActiveUsers();
    }

    public int countByRole(String roleId) {
        return userDao.countByRole(roleId);
    }

    // ================= EXISTS =================

    public boolean existsUsername(String username) {
        return userDao.existsByUsername(username);
    }

    public boolean existsEmail(String email) {
        return userDao.existsByEmail(email);
    }

    // ================= UPDATE =================

    public void update(User user) {
        userDao.update(UserMapper.toEntity(user));
    }

    @Override
    public boolean updateProfile(User user, Location location, String avatarUri) {
        if (user == null || user.getUserId() == null) return false;

        long now = System.currentTimeMillis();
        user.setUpdatedAt(now);

        if (location != null && locationDao != null) {
            if (location.getLocationId() == null || location.getLocationId().trim().isEmpty()) {
                location.setLocationId("loc_" + user.getUserId());
            }
            location.setUpdatedAt(now);
            LocationEntity locationEntity = LocationMapper.toEntity(location);
            locationDao.insert(locationEntity);
            user.setLocationId(location.getLocationId());
            user.setLocation(location);
        }

        userDao.update(UserMapper.toEntity(user));

        if (avatarUri != null && !avatarUri.trim().isEmpty() && imageDao != null) {
            imageDao.deleteByRef(user.getUserId(), Image.RefType.USER.name());
            ImageEntity avatar = new ImageEntity();
            avatar.setImageId("avatar_" + user.getUserId() + "_" + now);
            avatar.setRefId(user.getUserId());
            avatar.setRefType(Image.RefType.USER.name());
            avatar.setImageValue(avatarUri);
            avatar.setType(Image.ImageType.AVATAR.name());
            avatar.setSource(Image.ImageSource.URL.name());
            avatar.setSortOrder(0);
            avatar.setPrimary(true);
            avatar.setIsActive(1);
            avatar.setCreatedAt(now);
            avatar.setUpdatedAt(now);
            imageDao.insert(avatar);

            Image image = new Image();
            image.setImageId(avatar.getImageId());
            image.setRefId(user.getUserId());
            image.setRefType(Image.RefType.USER);
            image.setImageValue(avatarUri);
            image.setType(Image.ImageType.AVATAR);
            image.setSource(Image.ImageSource.URL);
            image.setPrimary(true);
            image.setIsActive(1);
            image.setCreatedAt(now);
            image.setUpdatedAt(now);
            user.setAvatar(image);
        }

        return true;
    }

    public void updateStatus(String userId, User.Status status) {
        userDao.updateStatus(userId, status.getValue());
    }

    public void updateRole(String userId, String roleId) {
        userDao.updateRole(userId, roleId);
    }

    public void updateLocation(String userId, String locationId) {
        userDao.updateLocation(userId, locationId);
    }

    @Override
    public boolean verifyPassword(String userId, String password) {
        return userDao.verifyPassword(userId, password);
    }

    @Override
    public boolean updatePassword(String userId, String newPassword) {
        int affectedRows = userDao.updatePassword(userId, newPassword, System.currentTimeMillis());
        return affectedRows > 0;
    }

    public void updateTimestamp(String userId) {
        userDao.updateTimestamp(userId, System.currentTimeMillis());
    }

    // ================= DELETE =================

    public void deleteById(String userId) {
        userDao.deleteById(userId);
    }

    public void delete(User user) {
        userDao.delete(UserMapper.toEntity(user));
    }

    public void deleteAll() {
        userDao.deleteAll();
    }

    // ================= INTERNAL MAPPER =================

    private List<User> mapList(List<UserEntity> entities) {
        List<User> result = new ArrayList<>();
        if (entities == null) return result;

        for (UserEntity entity : entities) {
            result.add(UserMapper.toDomain(entity));
        }
        return result;
    }
}
