package com.example.baicuoimodule.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseRequest {

    @NotBlank(message = "Không được để trống tiêu đề")
    private String title;

    @NotBlank(message = "Không được để trống mô tả")
    private String description;

    @NotNull(message = "Không được để trống id giáo viên")
    private Integer teacher;

    @NotNull(message = "Không được để trống giá")
    @Min(value = 0,message = "Giá không hợp lệ")
    private BigDecimal price;

    @NotNull(message = "không được để trống thời lượng")
    @Min(value = 0,message = "Thời lượng không hợp lệ")
    private int duration;

    @Pattern(
            regexp = "^(DRAFT|PUBLISHED|ARCHIVED)$",
            message = "Status phải là DRAFT, PUBLISHED hoặc ARCHIVED"
    )
    private String status;

}
