package com.example.baicuoimodule.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateStatusCourse {
    @Pattern(
            regexp = "^(DRAFT|PUBLISHED|ARCHIVED)$",
            message = "Status phải là DRAFT, PUBLISHED hoặc ARCHIVED"
    )
    @NotBlank(message = "Không được để trống")
    private String status;
}
