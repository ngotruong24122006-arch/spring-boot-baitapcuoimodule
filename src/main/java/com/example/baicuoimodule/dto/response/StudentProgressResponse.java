package com.example.baicuoimodule.dto.response;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentProgressResponse {

    private Integer studentId;
    private String studentName;

    private long totalCourses;
    private long completedCourses;
    private long inProgressCourses;

    private List<CourseProgressResponse> courses;
}
