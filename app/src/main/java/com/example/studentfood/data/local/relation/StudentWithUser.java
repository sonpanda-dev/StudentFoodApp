package com.example.studentfood.data.local.relation;

import androidx.room.Embedded;
import androidx.room.Relation;

import com.example.studentfood.data.local.entity.StudentEntity;
import com.example.studentfood.data.local.entity.UserEntity;

public class StudentWithUser {

    @Embedded
    private UserEntity user;

    @Relation(
            parentColumn = "userId",
            entityColumn = "userId"
    )
    private StudentEntity student;

    public UserEntity getUser() {
        return user;
    }

    public void setUser(UserEntity user) {
        this.user = user;
    }

    public StudentEntity getStudent() {
        return student;
    }

    public void setStudent(StudentEntity student) {
        this.student = student;
    }
}