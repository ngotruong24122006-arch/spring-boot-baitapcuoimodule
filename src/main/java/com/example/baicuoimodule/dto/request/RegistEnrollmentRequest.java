package com.example.baicuoimodule.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegistEnrollmentRequest {

    @NotNull(message = "Course ID không được để trống")
    private Integer courseId;
}
