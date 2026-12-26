package com.example.studentfood.data.mapper;

import com.example.studentfood.data.dto.DtoMapUtils;
import com.example.studentfood.domain.model.user.University;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class UniversityBackendMapper {

    public static University toDomain(Map<String, Object> map) {
        if (map == null) return null;

        University u = new University();
        String id = DtoMapUtils.str(map, "id");
        if (id == null) {
            id = DtoMapUtils.str(map, "universityId");
        }
        u.id = id;
        u.name = DtoMapUtils.str(map, "name");
        u.shortName = DtoMapUtils.str(map, "shortName");
        u.province = DtoMapUtils.str(map, "province");
        u.latitude = DtoMapUtils.dblObj(map, "latitude");
        u.longitude = DtoMapUtils.dblObj(map, "longitude");
        u.logoUrl = DtoMapUtils.str(map, "logoUrl");
        u.setActive(DtoMapUtils.boolVal(map, "isActive", true));
        return u;
    }

    public static List<University> toDomainList(List<Map<String, Object>> maps) {
        List<University> list = new ArrayList<>();
        if (maps == null) return list;
        for (Map<String, Object> map : maps) {
            University u = toDomain(map);
            if (u != null) list.add(u);
        }
        return list;
    }
}
