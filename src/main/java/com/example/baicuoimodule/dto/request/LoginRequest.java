package com.example.baicuoimodule.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginRequest {

    @NotBlank(message = "Không được để trống tên tài khoản")
    private String username;

    @NotBlank(message = "Không được để trống tên tài khoản")
    private String password;

}
