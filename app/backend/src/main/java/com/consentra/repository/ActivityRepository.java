package com.consentra.repository;

import com.consentra.entity.Activity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, UUID> {

    @Query("SELECT a FROM Activity a WHERE a.user.id = :userId AND a.deletedAt IS NULL AND a.isArchived = false ORDER BY a.displayOrder ASC")
    List<Activity> findActiveByUserId(UUID userId);

    @Query("SELECT a FROM Activity a WHERE a.user.id = :userId AND a.deletedAt IS NULL ORDER BY a.displayOrder ASC")
    List<Activity> findAllByUserId(UUID userId);

    @Query("SELECT a FROM Activity a WHERE a.user.id = :userId AND a.deletedAt IS NULL")
    Page<Activity> findByUserId(UUID userId, Pageable pageable);

    @Query("SELECT a FROM Activity a WHERE a.user.id = :userId AND a.category = :category AND a.deletedAt IS NULL")
    List<Activity> findByUserIdAndCategory(UUID userId, String category);

    @Query("SELECT a FROM Activity a WHERE a.id = :id AND a.user.id = :userId AND a.deletedAt IS NULL")
    Optional<Activity> findByIdAndUserId(UUID id, UUID userId);

    @Query("SELECT a FROM Activity a LEFT JOIN FETCH a.subActivities WHERE a.id = :id AND a.user.id = :userId AND a.deletedAt IS NULL")
    Optional<Activity> findByIdAndUserIdWithSubActivities(UUID id, UUID userId);

    @Query("SELECT COUNT(a) FROM Activity a WHERE a.user.id = :userId AND a.deletedAt IS NULL AND a.isArchived = false")
    long countActiveByUserId(UUID userId);

    @Query("SELECT DISTINCT a.category FROM Activity a WHERE a.user.id = :userId AND a.category IS NOT NULL AND a.deletedAt IS NULL")
    List<String> findDistinctCategoriesByUserId(UUID userId);
}
