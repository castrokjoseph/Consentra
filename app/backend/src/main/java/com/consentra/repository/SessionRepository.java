package com.consentra.repository;

import com.consentra.entity.Session;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SessionRepository extends JpaRepository<Session, UUID> {

    @Query("SELECT s FROM Session s WHERE s.user.id = :userId AND s.status = 'active'")
    Optional<Session> findActiveByUserId(UUID userId);

    @Query("SELECT s FROM Session s WHERE s.user.id = :userId ORDER BY s.startedAt DESC")
    Page<Session> findByUserId(UUID userId, Pageable pageable);

    @Query("SELECT s FROM Session s WHERE s.user.id = :userId AND s.startedAt BETWEEN :start AND :end ORDER BY s.startedAt DESC")
    List<Session> findByUserIdAndDateRange(UUID userId, Instant start, Instant end);

    @Query("SELECT s FROM Session s WHERE s.activity.id = :activityId ORDER BY s.startedAt DESC")
    List<Session> findByActivityId(UUID activityId);

    @Query("SELECT SUM(s.actualDurationMinutes) FROM Session s WHERE s.user.id = :userId AND s.status = 'completed' AND s.startedAt BETWEEN :start AND :end")
    Long sumDurationByUserIdAndDateRange(UUID userId, Instant start, Instant end);

    @Query("SELECT COUNT(s) FROM Session s WHERE s.user.id = :userId AND s.status = 'completed' AND s.startedAt BETWEEN :start AND :end")
    long countCompletedByUserIdAndDateRange(UUID userId, Instant start, Instant end);

    @Query("SELECT s FROM Session s WHERE s.id = :id AND s.user.id = :userId")
    Optional<Session> findByIdAndUserId(UUID id, UUID userId);
}
