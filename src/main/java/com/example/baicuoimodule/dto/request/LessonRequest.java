package com.example.baicuoimodule.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LessonRequest {

    @NotBlank(message = "Tiêu đề bài học không được để trống")
    @Size(max = 255)
    private String title;

    @Size(max = 500)
    private String contentUrl;

    private String textContent;

    @NotNull(message = "Thứ tự bài học không được để trống")
    @Min(value = 1, message = "Thứ tự bài học phải lớn hơn 0")
    private Integer orderIndex;

    @Builder.Default
    private Boolean isPublished = false;

}
