package com.example.baicuoimodule.controller;

import com.example.baicuoimodule.dto.request.RegistEnrollmentRequest;
import com.example.baicuoimodule.dto.response.ApiResponse;
import com.example.baicuoimodule.dto.response.EnrollmentResponse;
import com.example.baicuoimodule.dto.response.PageResponse;
import com.example.baicuoimodule.service.EnrollmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {
    private final EnrollmentService enrollmentService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<EnrollmentResponse>>> getAll(
            Pageable pageable
    ){
        return new ResponseEntity<>(
                ApiResponse.<PageResponse<EnrollmentResponse>>builder()
                        .success(true)
                        .message("Lấy danh sách đăng ký khóa học thành công")
                        .data(enrollmentService.getEnrollments(pageable))
                        .errors(null)
                        .timestamp(LocalDateTime.now())
                        .build(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EnrollmentResponse>> registEnrollment(
            @PathVariable Integer id
    ){
        return new ResponseEntity<>(
                ApiResponse.<EnrollmentResponse>builder()
                        .success(true)
                        .message("Lấy thông tin đăng ký khóa học thành công")
                        .data(enrollmentService.getEnrollments(id))
                        .errors(null)
                        .timestamp(LocalDateTime.now())
                        .build(), HttpStatus.CREATED);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<EnrollmentResponse>> registEnrollment(
            @Valid @RequestBody RegistEnrollmentRequest request
            ){
        return new ResponseEntity<>(
                ApiResponse.<EnrollmentResponse>builder()
                        .success(true)
                        .message("Đăng ký khóa học thành công")
                        .data(enrollmentService.registEnrollment(request))
                        .errors(null)
                        .timestamp(LocalDateTime.now())
                        .build(), HttpStatus.CREATED);
    }

    @PutMapping("/{enrollmentId}/complete_lesson/{lessonId}")
    public ResponseEntity<ApiResponse<EnrollmentResponse>> updateCompletedLesson(
            @PathVariable Integer enrollmentId,
            @PathVariable Integer lessonId
    ){
        return new ResponseEntity<>(
                ApiResponse.<EnrollmentResponse>builder()
                        .success(true)
                        .message("Cập nhât hoàn thành bài học thành công")
                        .data(enrollmentService.updateLessonComplete(enrollmentId, lessonId))
                        .errors(null)
                        .timestamp(LocalDateTime.now())
                        .build(), HttpStatus.CREATED);
    }
}
