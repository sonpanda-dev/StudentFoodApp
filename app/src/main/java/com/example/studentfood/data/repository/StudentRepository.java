package com.example.studentfood.data.repository;

import android.app.Application;
import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.data.local.dao.StudentDao;
import com.example.studentfood.data.local.dao.UserDao;
import com.example.studentfood.data.local.entity.UserEntity;
import com.example.studentfood.data.local.mapper.StudentMapper;
import com.example.studentfood.data.local.mapper.UserMapper;
import com.example.studentfood.data.local.relation.StudentWithUser;
import com.example.studentfood.domain.model.Student;

import java.util.ArrayList;
import java.util.List;

public class StudentRepository {

    private final StudentDao studentDao;
    private final UserDao userDao;
    private static volatile StudentRepository instance;

    public StudentRepository(
            StudentDao studentDao,
            UserDao userDao
    ) {
        this.studentDao = studentDao;
        this.userDao = userDao;
    }

    public static StudentRepository getInstance(Application application) {
        if (instance == null) {
            synchronized (StudentRepository.class) {
                if (instance == null) {
                    AppDatabase db = AppDatabase.getInstance(application);
                    instance = new StudentRepository(db.studentDao(), db.userDao());
                }
            }
        }
        return instance;
    }

    public Student getStudentProfile(String userId) {
        return getById(userId);
    }

    public List<Student> getLeaderboard(int limit) {
        // Simple implementation for now, should probably be a DAO query
        return getAll();
    }

    public void shutdown() {
        // Cleanup if needed
    }

    // ================= CREATE =================

    public void insert(Student student) {

        UserEntity userEntity =
                UserMapper.toEntity(student);

        userDao.insert(userEntity);

        studentDao.insert(
                StudentMapper.toEntity(student)
        );
    }

    // ================= READ =================

    public Student getById(String userId) {

        StudentWithUser relation =
                studentDao.getStudentWithUser(userId);

        return StudentMapper.toDomain(relation);
    }

    public List<Student> getAll() {

        List<StudentWithUser> relations =
                studentDao.getAllStudentsWithUser();

        List<Student> result =
                new ArrayList<>();

        for (StudentWithUser relation : relations) {
            result.add(
                    StudentMapper.toDomain(relation)
            );
        }

        return result;
    }

    public List<Student> getByUniversity(
            String university
    ) {

        List<Student> result =
                new ArrayList<>();

        List<com.example.studentfood.data.local.entity.StudentEntity>
                entities =
                studentDao.getByUniversity(university);

        for (var entity : entities) {

            Student student =
                    getById(entity.getUserId());

            if (student != null) {
                result.add(student);
            }
        }

        return result;
    }

    // ================= POINTS =================

    public void addPoints(
            String userId,
            int points
    ) {
        studentDao.addPoints(
                userId,
                points
        );
    }

    public void subtractPoints(
            String userId,
            int points
    ) {
        studentDao.subtractPoints(
                userId,
                points
        );
    }

    public void updatePoints(
            String userId,
            int points
    ) {
        studentDao.updatePoints(
                userId,
                points
        );
    }

    // ================= UPDATE =================

    public void update(Student student) {

        userDao.update(
                UserMapper.toEntity(student)
        );

        studentDao.update(
                StudentMapper.toEntity(student)
        );
    }

    public void updateUniversity(
            String userId,
            String university
    ) {
        studentDao.updateUniversity(
                userId,
                university
        );
    }

    // ================= EXISTS =================

    public boolean exists(
            String userId
    ) {
        return studentDao.exists(userId);
    }

    public int countStudents() {
        return studentDao.countStudents();
    }

    // ================= DELETE =================

    public void deleteById(
            String userId
    ) {

        studentDao.deleteById(userId);

        userDao.deleteById(userId);
    }

    public void deleteAll() {
        studentDao.deleteAll();
    }
}