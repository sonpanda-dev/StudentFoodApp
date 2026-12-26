package com.example.studentfood.data.mapper;

import com.example.studentfood.data.dto.DtoMapUtils;
import com.example.studentfood.domain.model.user.OwnerProfile;
import com.example.studentfood.domain.model.user.StudentProfile;
import com.example.studentfood.domain.model.user.User;

import java.util.Map;

public class UserBackendMapper {

    public static User toDomain(Map<String, Object> map) {
        if (map == null) return null;

        User user = new User();
        user.userId = DtoMapUtils.str(map, "userId");
        user.username = DtoMapUtils.str(map, "username");
        user.email = DtoMapUtils.str(map, "email");
        user.fullName = DtoMapUtils.str(map, "fullName");
        user.avatarUrl = DtoMapUtils.str(map, "avatarUrl");
        user.role = User.Role.fromString(DtoMapUtils.str(map, "role"));

        String uId = DtoMapUtils.str(map, "universityId");
        String uniShortName = DtoMapUtils.str(map, "universityShortName");
        String uniName = DtoMapUtils.str(map, "universityName");
        if ((uId == null || uId.trim().isEmpty()) && uniShortName != null && !uniShortName.trim().isEmpty()) {
            uId = uniShortName.toLowerCase();
        }
        user.setUniversityId(uId);
        user.universityName = uniName;
        user.universityShortName = uniShortName;
        boolean hasUni = (uId != null && !uId.trim().isEmpty())
                || (uniShortName != null && !uniShortName.trim().isEmpty())
                || (uniName != null && !uniName.trim().isEmpty());
        user.setUniversitySelected(hasUni);
        user.gender = DtoMapUtils.str(map, "gender");
        user.bio = DtoMapUtils.str(map, "bio");

        String birthDateStr = DtoMapUtils.str(map, "birthDate");
        if (birthDateStr != null && !birthDateStr.trim().isEmpty()) {
            try {
                java.time.LocalDate ld = java.time.LocalDate.parse(birthDateStr.trim());
                long millis = ld.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
                user.birthDate = millis;
            } catch (Exception ignored) {
                try {
                    user.birthDate = Long.parseLong(birthDateStr.trim());
                } catch (Exception ignored2) {}
            }
        }

        user.status = User.Status.ACTIVE;

        Map<String, Object> profileMap = DtoMapUtils.subMap(map, "profile");
        if (user.role == User.Role.STUDENT) {
            StudentProfile sp = new StudentProfile();
            sp.userId = user.userId;
            if (uniName != null) {
                sp.university = uniName;
            }
            if (profileMap != null && profileMap.containsKey("university")) {
                sp.university = DtoMapUtils.str(profileMap, "university");
            }
            user.studentProfile = sp;
        } else if (user.role == User.Role.OWNER) {
            OwnerProfile op = new OwnerProfile();
            op.userId = user.userId;
            if (profileMap != null && profileMap.containsKey("businessLicense")) {
                op.businessLicense = DtoMapUtils.str(profileMap, "businessLicense");
            }
            user.ownerProfile = op;
        }

        return user;
    }
}
