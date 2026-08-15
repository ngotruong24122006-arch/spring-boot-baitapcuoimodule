package com.example.baicuoimodule.dto.response;

import com.example.baicuoimodule.entity.EnrollmentStatus;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseProgressResponse {

    private Integer courseId;
    private String courseName;

    private EnrollmentStatus status;

    private BigDecimal progressPercentage;

    private long completedLessons;
    private long totalLessons;
}
