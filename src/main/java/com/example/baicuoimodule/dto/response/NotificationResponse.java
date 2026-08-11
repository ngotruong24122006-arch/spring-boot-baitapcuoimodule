package com.example.baicuoimodule.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationResponse {

    private Integer id;

    private String message;

    private String type;

    private String targetUrl;

    private Boolean isRead;

    private LocalDateTime createdAt;
}
