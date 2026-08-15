package com.example.baicuoimodule.service;

import com.example.baicuoimodule.dto.request.NotificationRequest;
import com.example.baicuoimodule.dto.response.NotificationResponse;
import com.example.baicuoimodule.dto.response.PageResponse;
import org.springframework.data.domain.Pageable;

public interface NotificationService {
    PageResponse<NotificationResponse> getNotifications(Pageable pageable);
    NotificationResponse readNotification(Integer notificationId);
    NotificationResponse createNotification(NotificationRequest request);
    void deleteNotification(Integer notificationId);
}
