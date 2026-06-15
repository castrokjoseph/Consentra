package com.consentra.repository;

import com.consentra.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    Optional<User> findByUsername(String username);

    Optional<User> findByClerkUserId(String clerkUserId);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByClerkUserId(String clerkUserId);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.settings WHERE u.clerkUserId = :clerkUserId AND u.deletedAt IS NULL")
    Optional<User> findByClerkUserIdWithSettings(String clerkUserId);

    @Query("SELECT u FROM User u WHERE u.id = :id AND u.deletedAt IS NULL")
    Optional<User> findActiveById(UUID id);
}
