package com.example.baicuoimodule.repository;

import com.example.baicuoimodule.entity.Lesson;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LessonRepository extends JpaRepository<Lesson,Integer> {

    @Query("""
    SELECT l FROM Lesson l
    WHERE (l.isPublished IS NULL OR l.isPublished = :isPublished)
    AND (l.course.id = :courseId)
    """)
    Page<Lesson> findAllByCourseId(@Param("isPublished") Boolean isPublished,@Param("courseId") Integer courseId, Pageable pageable);

    boolean existsByCourse_IdAndOrderIndex(Integer courseId, Integer orderIndex);

    boolean existsByTitle(String title);

    boolean existsByTitleAndIdNot(String title, Integer id);

    boolean existsByCourse_IdAndOrderIndexAndIdNot(Integer courseId, Integer orderIndex, Integer id);

    Optional<Lesson> findByIdAndIsPublished(Integer id, Boolean isPublished);

    Optional<Lesson> findByIdAndCourse_IdAndIsPublished(Integer id, Integer courseId, Boolean isPublished);

    long countByCourse_IdAndIsPublished(Integer courseId, Boolean isPublished);
}
