package com.example.baicuoimodule.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentResponse {

    private Integer id;

    private Integer studentId;

    private Integer courseId;

    private String courseTitle;

    private LocalDateTime enrollmentDate;

    private String status;

    private BigDecimal progressPercentage;

    private LocalDateTime completionDate;

}
