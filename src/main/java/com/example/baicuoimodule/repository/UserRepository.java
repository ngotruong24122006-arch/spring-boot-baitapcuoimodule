package com.example.baicuoimodule.repository;

import com.example.baicuoimodule.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,Integer> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);

    @Query("""
            SELECT u 
            FROM User u
            WHERE (:role IS NULL OR u.role = :role)
            AND (:isActive IS NULL OR u.isActive = :isActive)
            """)
    Page<User> findAll(@Param("role") String role, @Param("isActive") Boolean isActive, Pageable pageable);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);
}
