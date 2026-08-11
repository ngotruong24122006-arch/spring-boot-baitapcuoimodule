package com.example.baicuoimodule.service;

import com.example.baicuoimodule.dto.request.CourseRequest;
import com.example.baicuoimodule.dto.request.UpdateStatusCourse;
import com.example.baicuoimodule.dto.response.*;
import org.springframework.data.domain.Pageable;

public interface CourseService {
    PageResponse<CourseResponse> getCourses(String status, String keyword, Integer teacherId, Pageable pageable);
    CourseResponse getCourse(Integer courseId);
    CourseResponse addCourse(CourseRequest request);
    CourseResponse updateCourse(CourseRequest request, Integer id);
    CourseResponse updateCourseStatus(UpdateStatusCourse request, Integer id);
    void deleteCourses(Integer id);
    PageResponse<LessonResponse> getLessons(Integer courseId,Pageable pageable);
    PageResponse<CourseResponse> getTopCourses(Pageable pageable);
    StudentProgressResponse getStudentProgress(Integer studentId);
    TeacherCoursesOverviewResponse getTeacherCoursesOverview(Integer teacherId);
}
