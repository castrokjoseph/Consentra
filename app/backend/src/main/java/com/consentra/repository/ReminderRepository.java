package com.consentra.repository;

import com.consentra.entity.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReminderRepository extends JpaRepository<Reminder, UUID> {

    @Query("SELECT r FROM Reminder r WHERE r.user.id = :userId AND r.deletedAt IS NULL ORDER BY r.scheduledTime ASC")
    List<Reminder> findByUserId(UUID userId);

    @Query("SELECT r FROM Reminder r WHERE r.user.id = :userId AND r.isActive = true AND r.deletedAt IS NULL ORDER BY r.scheduledTime ASC")
    List<Reminder> findActiveByUserId(UUID userId);

    @Query("SELECT r FROM Reminder r WHERE r.activity.id = :activityId AND r.deletedAt IS NULL")
    List<Reminder> findByActivityId(UUID activityId);

    @Query("SELECT r FROM Reminder r WHERE r.id = :id AND r.user.id = :userId AND r.deletedAt IS NULL")
    Optional<Reminder> findByIdAndUserId(UUID id, UUID userId);

    @Query("SELECT r FROM Reminder r WHERE r.isActive = true AND r.nextTriggerAt <= :time AND r.deletedAt IS NULL")
    List<Reminder> findDueReminders(Instant time);

    @Query("SELECT COUNT(r) FROM Reminder r WHERE r.user.id = :userId AND r.isActive = true AND r.deletedAt IS NULL")
    long countActiveByUserId(UUID userId);
}
