package com.example.baicuoimodule.repository;

import com.example.baicuoimodule.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NotificationRepository extends JpaRepository<Notification,Integer> {
    Page<Notification> findAllByUser_Id(Integer userId, Pageable pageable);
    Optional<Notification> findByIdAndUser_Id(Integer id, Integer userId);
}
