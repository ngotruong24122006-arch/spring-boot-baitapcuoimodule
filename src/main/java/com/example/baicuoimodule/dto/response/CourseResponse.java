package com.example.baicuoimodule.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseResponse {
    private Integer id;

    private String title;

    private String description;

    private Integer teacher;

    private BigDecimal price;

    private int duration;

    private String status;
}
