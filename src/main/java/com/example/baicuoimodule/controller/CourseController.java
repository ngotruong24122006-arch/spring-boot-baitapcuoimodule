package com.example.baicuoimodule.controller;

import com.example.baicuoimodule.dto.request.CourseRequest;
import com.example.baicuoimodule.dto.request.ReviewRequest;
import com.example.baicuoimodule.dto.request.UpdateStatusCourse;
import com.example.baicuoimodule.dto.response.*;
import com.example.baicuoimodule.service.CourseService;
import com.example.baicuoimodule.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;
    private final ReviewService reviewService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<CourseResponse>>> getAll(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer teacherId,
            Pageable pageable
    ){
        return new ResponseEntity<>(
                ApiResponse.<PageResponse<CourseResponse>>builder()
                        .success(true)
                        .message("Lấy danh sách khóa học thành công")
                        .data(courseService.getCourses(status, keyword,teacherId, pageable))
                        .errors(null)
                        .timestamp(LocalDateTime.now())
                        .build(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CourseResponse>> getCourse(@PathVariable Integer id){
        return new ResponseEntity<>(
                ApiResponse.<CourseResponse>builder()
                        .success(true)
                        .message("Lấy khóa học thành công")
                        .data(courseService.getCourse(id))
                        .errors(null)
                        .timestamp(LocalDateTime.now())
                        .build(), HttpStatus.OK);
    }

    @GetMapping("/{id}/lesson")
    public ResponseEntity<ApiResponse<PageResponse<LessonResponse>>> getLessonsCourse(@PathVariable Integer id,Pageable pageable){
        return new ResponseEntity<>(
                ApiResponse.<PageResponse<LessonResponse>>builder()
                        .success(true)
                        .message("Lấy danh sách bài học của khóa học thành công")
                        .data(courseService.getLessons(id,pageable))
                        .errors(null)
                        .timestamp(LocalDateTime.now())
                        .build(), HttpStatus.OK);
    }

    @GetMapping("/{courseId}/reviews")
    public ResponseEntity<ApiResponse<PageResponse<ReviewResponse>>> getAllReview(
            @PathVariable Integer courseId,
            Pageable pageable
    ){
        return new ResponseEntity<>(
                ApiResponse.<PageResponse<ReviewResponse>>builder()
                        .success(true)
                        .message("Lấy danh sách review  khóa học thành công")
                        .data(reviewService.getAllReview(courseId,pageable))
                        .errors(null)
                        .timestamp(LocalDateTime.now())
                        .build(), HttpStatus.OK);
    }

    @PostMapping("/{courseId}/reviews")
    public ResponseEntity<ApiResponse<ReviewResponse>> addReview(
            @PathVariable Integer courseId, @Valid @RequestBody ReviewRequest request
            ){
        return new ResponseEntity<>(
                ApiResponse.<ReviewResponse>builder()
                        .success(true)
                        .message("Thêm review  khóa học thành công")
                        .data(reviewService.addReview(courseId,request))
                        .errors(null)
                        .timestamp(LocalDateTime.now())
                        .build(), HttpStatus.CREATED);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CourseResponse>> addCourse(@Valid @RequestBody CourseRequest request){
        return new ResponseEntity<>(
                ApiResponse.<CourseResponse>builder()
                        .success(true)
                        .message("Thêm khóa học thành công")
                        .data(courseService.addCourse(request))
                        .errors(null)
                        .timestamp(LocalDateTime.now())
                        .build(), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CourseResponse>> updateCourse(@PathVariable Integer id, @Valid @RequestBody CourseRequest request){
        return new ResponseEntity<>(
                ApiResponse.<CourseResponse>builder()
                        .success(true)
                        .message("Sửa khóa học thành công")
                        .data(courseService.updateCourse(request,id))
                        .errors(null)
                        .timestamp(LocalDateTime.now())
                        .build(), HttpStatus.OK);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<CourseResponse>> updateCourseStatus(@PathVariable Integer id, @Valid @RequestBody UpdateStatusCourse request){
        return new ResponseEntity<>(
                ApiResponse.<CourseResponse>builder()
                        .success(true)
                        .message("Sửa khóa học thành công")
                        .data(courseService.updateCourseStatus(request,id))
                        .errors(null)
                        .timestamp(LocalDateTime.now())
                        .build(), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCourse(@PathVariable Integer id){
        courseService.deleteCourses(id);

        return new ResponseEntity<>(
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("Xóa khóa học thành công")
                        .data(null)
                        .errors(null)
                        .timestamp(LocalDateTime.now())
                        .build(), HttpStatus.OK);
    }
}
