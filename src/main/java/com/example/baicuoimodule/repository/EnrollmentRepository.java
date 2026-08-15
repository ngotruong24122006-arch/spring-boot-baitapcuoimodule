package com.example.baicuoimodule.repository;

import com.example.baicuoimodule.dto.response.CourseProgressResponse;
import com.example.baicuoimodule.entity.Course;
import com.example.baicuoimodule.entity.Enrollment;
import com.example.baicuoimodule.entity.EnrollmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment,Integer> {
    Page<Enrollment> findAllByStudent_Id(Integer studentId, Pageable pageable);

    boolean existsByStudent_IdAndCourse_Id(Integer studentId, Integer courseId);

    Optional<Enrollment> findByIdAndStudent_Id(Integer id, Integer studentId);

    long countByStudent_Id(Integer studentId);

    List<Enrollment> findByStudent_Id(Integer studentId);

    long countByStudent_IdAndStatus(Integer studentId, EnrollmentStatus status);

    @Query("""
SELECT COUNT(DISTINCT e.student.id) FROM Enrollment e
WHERE e.course.teacher.id = :teacherId
""")
    long getTotalStudent(@Param("teacherId") Integer teacherId);

    long countByCourse_Id(Integer courseId);

    boolean existsByStudent_IdAndCourse_IdAndStatus(Integer studentId, Integer courseId, EnrollmentStatus status);

    boolean existsByCourse_Id(Integer courseId);

}
