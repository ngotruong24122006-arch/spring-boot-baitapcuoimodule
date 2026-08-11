package com.example.baicuoimodule.controller;

import com.example.baicuoimodule.dto.request.LoginRequest;
import com.example.baicuoimodule.dto.response.ApiResponse;
import com.example.baicuoimodule.dto.response.LoginResponse;
import com.example.baicuoimodule.dto.response.UserResponse;
import com.example.baicuoimodule.service.impl.UserServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserServiceImpl userService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request){
        return new ResponseEntity<>(ApiResponse.<LoginResponse>builder()
                .success(true)
                .message("Đăng nhập thành công")
                .data(userService.login(request))
                .errors(null)
                .timestamp(LocalDateTime.now())
                .build(), HttpStatus.OK);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(){
        return new ResponseEntity<>(ApiResponse.<Void>builder()
                .success(true)
                .message("Đăng xuất thành công")
                .data(null)
                .errors(null)
                .timestamp(LocalDateTime.now())
                .build(), HttpStatus.OK);
    }

    @PostMapping("/verify")
    public ResponseEntity<ApiResponse<String>> verify(@RequestHeader("Authorization") String authorization){
        return new ResponseEntity<>(ApiResponse.<String>builder()
                .success(true)
                .message("Xác thực token thành công")
                .data(userService.verifyToken(authorization))
                .errors(null)
                .timestamp(LocalDateTime.now())
                .build(), HttpStatus.OK);
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> me(){
        return new ResponseEntity<>(ApiResponse.<UserResponse>builder()
                .success(true)
                .message("Lấy thông tin thành công")
                .data(userService.getCurrentUser())
                .errors(null)
                .timestamp(LocalDateTime.now())
                .build(), HttpStatus.OK);
    }
}
