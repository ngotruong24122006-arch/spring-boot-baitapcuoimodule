package com.example.baicuoimodule.service.impl;

import com.example.baicuoimodule.dto.request.NotificationRequest;
import com.example.baicuoimodule.dto.response.NotificationResponse;
import com.example.baicuoimodule.dto.response.PageResponse;
import com.example.baicuoimodule.dto.response.PaginationResponse;
import com.example.baicuoimodule.entity.Notification;
import com.example.baicuoimodule.entity.User;
import com.example.baicuoimodule.exception.ResourceNotFoundException;
import com.example.baicuoimodule.repository.NotificationRepository;
import com.example.baicuoimodule.repository.UserRepository;
import com.example.baicuoimodule.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Override
    public PageResponse<NotificationResponse> getNotifications(Pageable pageable) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy user với username "+username));

        Page<Notification> page = notificationRepository.findAllByUser_Id(user.getId(),pageable);

        List<NotificationResponse> item = page.getContent()
                .stream()
                .map(n -> NotificationResponse.builder()
                        .id(n.getId())
                        .message(n.getMessage())
                        .type(n.getType())
                        .targetUrl(n.getTargetUrl())
                        .isRead(n.getIsRead())
                        .createdAt(n.getCreatedAt())
                        .build()).toList();

        PaginationResponse pagination = PaginationResponse.builder()
                .currentPage(page.getNumber()+1)
                .pageSize(pageable.getPageSize())
                .totalPages(page.getTotalPages())
                .totalItems(page.getTotalElements())
                .build();

        return PageResponse.<NotificationResponse>builder()
                .items(item)
                .pagination(pagination)
                .build();
    }

    @Override
    public NotificationResponse readNotification(Integer notificationId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy user với username "+username));

        Notification notification = notificationRepository.findByIdAndUser_Id(notificationId,user.getId()).orElseThrow(()-> new ResourceNotFoundException("Không tìm thấy thông báo"));

        if (!notification.getIsRead()){
            notification.setIsRead(true);
        }

        notification = notificationRepository.save(notification);

        return NotificationResponse.builder()
                .id(notification.getId())
                .message(notification.getMessage())
                .type(notification.getType())
                .targetUrl(notification.getTargetUrl())
                .isRead(notification.getIsRead())
                .createdAt(notification.getCreatedAt())
                .build();
    }

    @Override
    public NotificationResponse createNotification(NotificationRequest request) {
        User user = userRepository.findById(request.getUserId()).orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy user"));

        Notification notification = notificationRepository.save(Notification.builder()
                .user(user)
                .message(request.getMessage())
                .targetUrl(request.getTargetUrl())
                .type(request.getType())
                .build());

        return NotificationResponse.builder()
                .id(notification.getId())
                .message(notification.getMessage())
                .type(notification.getType())
                .targetUrl(notification.getTargetUrl())
                .isRead(notification.getIsRead())
                .createdAt(notification.getCreatedAt())
                .build();
    }

    @Override
    public void deleteNotification(Integer notificationId) {
        Notification notification = notificationRepository.findById(notificationId).orElseThrow(()-> new ResourceNotFoundException("Không tìm thấy thông báo"));

        notificationRepository.delete(notification);
    }
}
