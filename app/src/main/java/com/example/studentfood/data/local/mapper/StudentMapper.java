package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.StudentEntity;
import com.example.studentfood.data.local.entity.UserEntity;
import com.example.studentfood.data.local.relation.StudentWithUser;
import com.example.studentfood.domain.model.Student;
import com.example.studentfood.domain.model.User;

public class StudentMapper {

    // ================= ENTITY -> DOMAIN =================

    public static Student toDomain(StudentEntity entity) {
        if (entity == null) return null;

        Student student = new Student();

        student.setUserId(entity.getUserId());
        student.setUniversity(entity.getUniversity());
        student.setRewardPoints(entity.getRewardPoints());

        return student;
    }

    // ================= RELATION -> DOMAIN =================

    public static Student toDomain(StudentWithUser relation) {
        if (relation == null) return null;

        UserEntity userEntity = relation.getUser();
        StudentEntity studentEntity = relation.getStudent();

        Student student = new Student();

        if (userEntity != null) {
            student.setUserId(userEntity.getUserId());
            student.setUsername(userEntity.getUsername());
            student.setPassword(userEntity.getPassword());
            student.setEmail(userEntity.getEmail());
            student.setFullName(userEntity.getFullName());
            student.setPhoneNumber(userEntity.getPhoneNumber());
            student.setRoleId(userEntity.getRoleId());
            student.setLocationId(userEntity.getLocationId());
            student.setStatus(User.Status.fromInt(userEntity.getStatus()));
            student.setCreatedAt(userEntity.getCreatedAt());
            student.setUpdatedAt(userEntity.getUpdatedAt());
        }

        if (studentEntity != null) {
            student.setUniversity(studentEntity.getUniversity());
            student.setRewardPoints(studentEntity.getRewardPoints());
        }

        return student;
    }

    // ================= DOMAIN -> ENTITY =================

    public static StudentEntity toEntity(Student student) {
        if (student == null) return null;

        StudentEntity entity = new StudentEntity();

        entity.setUserId(student.getUserId());
        entity.setUniversity(student.getUniversity());
        entity.setRewardPoints(student.getRewardPoints());

        return entity;
    }
}