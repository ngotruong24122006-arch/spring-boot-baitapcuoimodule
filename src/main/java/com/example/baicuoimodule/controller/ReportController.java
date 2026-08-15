package com.example.baicuoimodule.controller;

import com.example.baicuoimodule.dto.response.*;
import com.example.baicuoimodule.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final CourseService courseService;

    @GetMapping("/top_courses")
    public ResponseEntity<ApiResponse<PageResponse<CourseResponse>>> getTopCourse(
            Pageable pageable
    ){
        return new ResponseEntity<>(
                ApiResponse.<PageResponse<CourseResponse>>builder()
                        .success(true)
                        .message("Lấy danh sách top khóa học thành công")
                        .data(courseService.getTopCourses(pageable))
                        .errors(null)
                        .timestamp(LocalDateTime.now())
                        .build(), HttpStatus.OK);
    }

    @GetMapping("/student_progress/{studentId}")
    public ResponseEntity<ApiResponse<StudentProgressResponse>> getStudentProgress(
            @PathVariable Integer studentId
    ){
        return new ResponseEntity<>(
                ApiResponse.<StudentProgressResponse>builder()
                        .success(true)
                        .message("Lấy thống kê tiến độ thành công")
                        .data(courseService.getStudentProgress(studentId))
                        .errors(null)
                        .timestamp(LocalDateTime.now())
                        .build(), HttpStatus.OK);
    }

    @GetMapping("teacher_courses_overview/{teacherId}")
    public ResponseEntity<ApiResponse<TeacherCoursesOverviewResponse>> getTeacherOverview(
            @PathVariable Integer teacherId
    ){
        return new ResponseEntity<>(
                ApiResponse.<TeacherCoursesOverviewResponse>builder()
                        .success(true)
                        .message("Lấy tổng quan của giáo viên thành công")
                        .data(courseService.getTeacherCoursesOverview(teacherId))
                        .errors(null)
                        .timestamp(LocalDateTime.now())
                        .build(), HttpStatus.OK);
    }
}
