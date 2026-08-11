package com.example.baicuoimodule.repository;

import com.example.baicuoimodule.entity.Course;
import com.example.baicuoimodule.entity.CourseStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course,Integer>, JpaSpecificationExecutor<Course> {

    @Query("""
            SELECT c FROM Course c
            WHERE (:status IS NULL OR c.status = :status)
            """)
    Page<Course> findAll(@Param("status") String status, Pageable pageable);

    boolean existsByTitle(String title);

    Optional<Course> findByIdAndStatus(Integer id, CourseStatus status);

    @Query("""
    SELECT c 
    FROM Course c
    JOIN c.enrollments e
    WHERE c.status = com.example.baicuoimodule.entity.CourseStatus.PUBLISHED
    GROUP BY c 
    ORDER BY count(e) DESC 
    """)
    Page<Course> getTopCourses(Pageable pageable);

    long countByTeacher_IdAndStatus(Integer teacherId, CourseStatus status);

    long countByTeacher_Id(Integer teacherId);

    List<Course> findByTeacher_Id(Integer teacherId);
}
