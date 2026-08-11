package com.example.baicuoimodule.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NotificationRequest {

    @NotNull(message = "UserId không được để trống")
    private Integer userId;

    @NotBlank(message = "Nội dung thông báo không được để trống")
    private String message;

    private String type;

    private String targetUrl;
}
