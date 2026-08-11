package com.example.baicuoimodule.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdatePublishedLesson {
    @NotNull(message = "Không được để trống isPublished")
    private Boolean isPublished;
}
