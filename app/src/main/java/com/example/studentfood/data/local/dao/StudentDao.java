package com.example.studentfood.data.local.dao;
import androidx.room.Transaction;

import com.example.studentfood.data.local.relation.StudentWithUser;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.studentfood.data.local.entity.StudentEntity;

import java.util.List;

@Dao
public interface StudentDao {

    // ================= CREATE =================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(StudentEntity student);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<StudentEntity> students);

    // ================= READ =================

    @Query("SELECT * FROM students")
    List<StudentEntity> getAll();

    @Query("SELECT * FROM students WHERE userId = :userId LIMIT 1")
    StudentEntity getById(String userId);

    @Query("SELECT * FROM students WHERE university = :university")
    List<StudentEntity> getByUniversity(String university);

    @Query("SELECT * FROM students ORDER BY rewardPoints DESC")
    List<StudentEntity> getOrderByPoints();

    @Query("SELECT * FROM students WHERE rewardPoints >= :minPoints")
    List<StudentEntity> getStudentsWithMinPoints(int minPoints);

    @Query("SELECT COUNT(*) FROM students")
    int countStudents();

    @Query("SELECT EXISTS(SELECT 1 FROM students WHERE userId = :userId)")
    boolean exists(String userId);

    // ================= UPDATE =================

    @Update
    void update(StudentEntity student);

    @Query("UPDATE students SET rewardPoints = :points WHERE userId = :userId")
    void updatePoints(String userId, int points);

    @Query("UPDATE students SET university = :university WHERE userId = :userId")
    void updateUniversity(String userId, String university);

    @Query("UPDATE students SET rewardPoints = rewardPoints + :points WHERE userId = :userId")
    void addPoints(String userId, int points);

    @Query("UPDATE students SET rewardPoints = rewardPoints - :points WHERE userId = :userId")
    void subtractPoints(String userId, int points);

    // ================= DELETE =================

    @Delete
    void delete(StudentEntity student);

    @Query("DELETE FROM students WHERE userId = :userId")
    void deleteById(String userId);

    @Query("DELETE FROM students")
    void deleteAll();
    // ================= RELATION =================

    @Transaction
    @Query("SELECT * FROM users WHERE userId = :userId")
    StudentWithUser getStudentWithUser(String userId);

    @Transaction
    @Query(
            "SELECT * FROM users " +
                    "WHERE userId IN (" +
                    "SELECT userId FROM students" +
                    ")"
    )
    List<StudentWithUser> getAllStudentsWithUser();
}