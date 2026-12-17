package com.pandafood.repository;

import com.pandafood.entity.WeeklyLeaderboard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WeeklyLeaderboardRepository extends JpaRepository<WeeklyLeaderboard, Long> {

    List<WeeklyLeaderboard> findByWeekKeyAndBoardTypeOrderByRankPositionAsc(String weekKey, String boardType);

    void deleteByWeekKey(String weekKey);
}
