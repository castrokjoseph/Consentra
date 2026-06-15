package com.consentra.repository;

import com.consentra.entity.ActivityLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ActivityLogRepository extends JpaRepository<ActivityLog, UUID> {

    @Query("SELECT l FROM ActivityLog l WHERE l.user.id = :userId AND l.loggedDate = :date")
    List<ActivityLog> findByUserIdAndDate(UUID userId, LocalDate date);

    @Query("SELECT l FROM ActivityLog l WHERE l.user.id = :userId AND l.loggedDate BETWEEN :startDate AND :endDate")
    List<ActivityLog> findByUserIdAndDateRange(UUID userId, LocalDate startDate, LocalDate endDate);

    @Query("SELECT l FROM ActivityLog l WHERE l.activity.id = :activityId AND l.loggedDate = :date")
    Optional<ActivityLog> findByActivityIdAndDate(UUID activityId, LocalDate date);

    @Query("SELECT l FROM ActivityLog l WHERE l.activity.id = :activityId AND l.loggedDate BETWEEN :startDate AND :endDate")
    List<ActivityLog> findByActivityIdAndDateRange(UUID activityId, LocalDate startDate, LocalDate endDate);

    @Query("SELECT l FROM ActivityLog l WHERE l.user.id = :userId ORDER BY l.loggedDate DESC, l.loggedAt DESC")
    Page<ActivityLog> findByUserId(UUID userId, Pageable pageable);

    @Query("SELECT l FROM ActivityLog l WHERE l.activity.id = :activityId ORDER BY l.loggedDate DESC")
    Page<ActivityLog> findByActivityId(UUID activityId, Pageable pageable);

    @Query("SELECT COUNT(l) FROM ActivityLog l WHERE l.user.id = :userId AND l.completed = true AND l.loggedDate BETWEEN :startDate AND :endDate")
    long countCompletedByUserIdAndDateRange(UUID userId, LocalDate startDate, LocalDate endDate);

    @Query("SELECT COUNT(l) FROM ActivityLog l WHERE l.activity.id = :activityId AND l.completed = true AND l.loggedDate BETWEEN :startDate AND :endDate")
    long countCompletedByActivityIdAndDateRange(UUID activityId, LocalDate startDate, LocalDate endDate);

    @Query("SELECT SUM(l.durationMinutes) FROM ActivityLog l WHERE l.user.id = :userId AND l.loggedDate BETWEEN :startDate AND :endDate")
    Long sumDurationByUserIdAndDateRange(UUID userId, LocalDate startDate, LocalDate endDate);

    @Query("SELECT l.loggedDate FROM ActivityLog l WHERE l.activity.id = :activityId AND l.completed = true ORDER BY l.loggedDate DESC")
    List<LocalDate> findCompletedDatesByActivityId(UUID activityId, Pageable pageable);

    boolean existsByActivityIdAndLoggedDate(UUID activityId, LocalDate loggedDate);
}
