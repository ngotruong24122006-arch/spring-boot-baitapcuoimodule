package com.example.baicuoimodule.repository;

import com.example.baicuoimodule.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReviewRepository extends JpaRepository<Review,Integer> {

    boolean existsByCourse_IdAndStudent_Id(Integer courseId, Integer studentId);

    Page<Review> findByCourse_Id(Integer courseId, Pageable pageable);
}
