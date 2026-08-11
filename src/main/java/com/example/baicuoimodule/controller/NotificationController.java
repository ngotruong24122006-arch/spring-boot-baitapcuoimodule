package com.example.baicuoimodule.controller;

import com.example.baicuoimodule.dto.request.NotificationRequest;
import com.example.baicuoimodule.dto.response.ApiResponse;
import com.example.baicuoimodule.dto.response.NotificationResponse;
import com.example.baicuoimodule.dto.response.PageResponse;
import com.example.baicuoimodule.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<NotificationResponse>>> getNotifications(Pageable pageable){
        return new ResponseEntity<>(ApiResponse.<PageResponse<NotificationResponse>>builder()
                .success(true)
                .message("Lấy danh sách thông báo thành công")
                .data(notificationService.getNotifications(pageable))
                .errors(null)
                .timestamp(LocalDateTime.now())
                .build(), HttpStatus.OK);
    }

    @PutMapping("/{notificationId}/read")
    public ResponseEntity<ApiResponse<NotificationResponse>> readed(@PathVariable Integer notificationId){
        return new ResponseEntity<>(ApiResponse.<NotificationResponse>builder()
                .success(true)
                .message("Đọc thông báo thành công")
                .data(notificationService.readNotification(notificationId))
                .errors(null)
                .timestamp(LocalDateTime.now())
                .build(), HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<NotificationResponse>> createNotification(@Valid @RequestBody NotificationRequest request){
        return new ResponseEntity<>(ApiResponse.<NotificationResponse>builder()
                .success(true)
                .message("Tạo thông báo thành công")
                .data(notificationService.createNotification(request))
                .errors(null)
                .timestamp(LocalDateTime.now())
                .build(), HttpStatus.CREATED);
    }

    @DeleteMapping("/{notificationId}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Integer notificationId){
        notificationService.deleteNotification(notificationId);
        return new ResponseEntity<>(ApiResponse.<Void>builder()
                .success(true)
                .message("Xóa thông báo thành công")
                .data(null)
                .errors(null)
                .timestamp(LocalDateTime.now())
                .build(), HttpStatus.OK);
    }

}
