package com.example.baicuoimodule.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {

    private Integer id;

    private String username;

    private String email;

    private String fullname;

    private String role;

    private Boolean enabled;
}
