package com.example.baicuoimodule.dto.response;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherCoursesOverviewResponse {

    private Integer teacherId;
    private String teacherName;

    private long totalCourses;
    private long publishedCourses;
    private long draftCourses;

    private long totalStudents;

    private List<CourseOverviewResponse> courses;
}
