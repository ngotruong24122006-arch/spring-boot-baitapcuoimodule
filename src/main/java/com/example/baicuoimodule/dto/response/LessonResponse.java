package com.example.baicuoimodule.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LessonResponse {

    private Integer id;

    private Integer courseId;

    private String title;

    private String contentUrl;

    private String textContent;

    private Integer orderIndex;

    private Boolean isPublished;

}
