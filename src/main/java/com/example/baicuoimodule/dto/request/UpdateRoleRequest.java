package com.example.baicuoimodule.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateRoleRequest {

    @NotBlank
    @Pattern(
            regexp = "^(ADMIN|TEACHER|STUDENT)$",
            message = "Role chỉ được là ADMIN, TEACHER hoặc STUDENT"
    )
    private String role;
}
