package com.example.baicuoimodule.repository;

import com.example.baicuoimodule.entity.LessonProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LessonProgressRepository extends JpaRepository<LessonProgress,Integer> {
    Optional<LessonProgress> findByEnrollment_IdAndLesson_Id(Integer enrollmentId, Integer lessonId);

    long countByEnrollment_IdAndIsCompleted(Integer enrollmentId, Boolean isCompleted);
}
