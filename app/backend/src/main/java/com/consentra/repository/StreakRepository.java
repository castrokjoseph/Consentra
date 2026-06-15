package com.consentra.repository;

import com.consentra.entity.Streak;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StreakRepository extends JpaRepository<Streak, UUID> {

    Optional<Streak> findByActivityId(UUID activityId);

    @Query("SELECT s FROM Streak s WHERE s.user.id = :userId ORDER BY s.currentStreak DESC")
    List<Streak> findByUserId(UUID userId);

    @Query("SELECT s FROM Streak s WHERE s.user.id = :userId AND s.currentStreak > 0 ORDER BY s.currentStreak DESC")
    List<Streak> findActiveStreaksByUserId(UUID userId);

    @Query("SELECT s FROM Streak s WHERE s.user.id = :userId ORDER BY s.longestStreak DESC")
    List<Streak> findByUserIdOrderByLongestStreak(UUID userId);

    @Query("SELECT SUM(s.currentStreak) FROM Streak s WHERE s.user.id = :userId")
    Long sumCurrentStreaksByUserId(UUID userId);

    @Query("SELECT MAX(s.currentStreak) FROM Streak s WHERE s.user.id = :userId")
    Integer findMaxCurrentStreakByUserId(UUID userId);

    @Query("SELECT MAX(s.longestStreak) FROM Streak s WHERE s.user.id = :userId")
    Integer findMaxLongestStreakByUserId(UUID userId);
}
