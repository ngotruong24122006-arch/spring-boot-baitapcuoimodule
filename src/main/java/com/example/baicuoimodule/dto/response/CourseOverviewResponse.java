package com.example.baicuoimodule.dto.response;

import com.example.baicuoimodule.entity.CourseStatus;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseOverviewResponse {

    private Integer courseId;
    private String courseName;

    private CourseStatus status;

    private long totalStudents;

    private long totalLessons;
}
