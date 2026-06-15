package com.consentra.repository;

import com.consentra.entity.SubActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SubActivityRepository extends JpaRepository<SubActivity, UUID> {

    @Query("SELECT s FROM SubActivity s WHERE s.activity.id = :activityId AND s.deletedAt IS NULL ORDER BY s.displayOrder ASC")
    List<SubActivity> findByActivityId(UUID activityId);

    @Query("SELECT s FROM SubActivity s WHERE s.activity.id = :activityId AND s.isArchived = false AND s.deletedAt IS NULL ORDER BY s.displayOrder ASC")
    List<SubActivity> findActiveByActivityId(UUID activityId);

    @Query("SELECT s FROM SubActivity s WHERE s.id = :id AND s.activity.id = :activityId AND s.deletedAt IS NULL")
    Optional<SubActivity> findByIdAndActivityId(UUID id, UUID activityId);

    @Query("SELECT COUNT(s) FROM SubActivity s WHERE s.activity.id = :activityId AND s.deletedAt IS NULL")
    long countByActivityId(UUID activityId);
}
