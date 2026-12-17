package com.pandafood.service;

import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import com.pandafood.dto.restaurant.UniversityResponse;
import com.pandafood.entity.University;
import com.pandafood.repository.UniversityRepository;
import com.pandafood.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UniversityService {

    private final UniversityRepository universityRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<UniversityResponse> getUniversities(String province, String keyword) {
        List<University> list;
        if (StringUtils.hasText(province)) {
            list = universityRepository.findByProvinceIgnoreCaseAndActiveTrue(province.trim());
        } else {
            list = universityRepository.findByActiveTrue();
        }

        if (StringUtils.hasText(keyword)) {
            String kw = keyword.trim().toLowerCase();
            list = list.stream()
                    .filter(u -> (u.getName() != null && u.getName().toLowerCase().contains(kw)) ||
                                 (u.getShortName() != null && u.getShortName().toLowerCase().contains(kw)))
                    .collect(Collectors.toList());
        }

        Map<String, Long> memberCountMap = new HashMap<>();
        for (Object[] row : userRepository.countUsersGroupedByUniversity()) {
            if (row != null && row.length >= 2 && row[0] != null && row[1] instanceof Number number) {
                memberCountMap.put(row[0].toString(), number.longValue());
            }
        }

        return list.stream()
                .sorted(Comparator.comparing((University u) -> u.getSortOrder() != null ? u.getSortOrder() : Integer.MAX_VALUE)
                        .thenComparing(University::getName, Comparator.nullsLast(String::compareToIgnoreCase)))
                .map(u -> toResponse(u, memberCountMap.getOrDefault(u.getId(), 0L)))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UniversityResponse getUniversityById(String id) {
        String key = id != null ? id.trim() : "";
        University university = universityRepository.findById(key)
                .or(() -> universityRepository.findByShortNameIgnoreCase(key))
                .orElseThrow(() -> new AppException(ErrorCode.UNIVERSITY_NOT_FOUND));
        long count = userRepository.countByUniversityId(university.getId());
        return toResponse(university, count);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getUniversityMemberCount(String id) {
        String key = id != null ? id.trim() : "";
        String resolvedId = universityRepository.findById(key)
                .or(() -> universityRepository.findByShortNameIgnoreCase(key))
                .map(University::getId)
                .orElse(key);
        long count = StringUtils.hasText(resolvedId)
                ? userRepository.countByUniversityId(resolvedId)
                : 0L;

        Map<String, Object> result = new HashMap<>();
        result.put("universityId", resolvedId);
        result.put("memberCount", count);
        return result;
    }

    private UniversityResponse toResponse(University u, long memberCount) {
        return UniversityResponse.builder()
                .id(u.getId())
                .name(u.getName())
                .shortName(u.getShortName())
                .province(u.getProvince())
                .logoUrl(u.getLogoUrl())
                .latitude(u.getLatitude())
                .longitude(u.getLongitude())
                .address(u.getAddress())
                .memberCount(memberCount)
                .active(u.isActive())
                .build();
    }
}
