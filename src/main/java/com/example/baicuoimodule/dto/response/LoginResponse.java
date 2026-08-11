package com.example.baicuoimodule.dto.response;

import lombok.*;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponse {

    private String username;

    private Boolean enabled;

    private Collection<? extends GrantedAuthority> authorities;

    private String token;

    private String refreshToken;

    private String type = "Bearer";

}
