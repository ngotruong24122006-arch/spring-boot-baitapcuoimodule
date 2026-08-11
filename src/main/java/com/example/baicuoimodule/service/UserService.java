package com.example.baicuoimodule.service;

import com.example.baicuoimodule.dto.request.*;
import com.example.baicuoimodule.dto.response.LoginResponse;
import com.example.baicuoimodule.dto.response.PageResponse;
import com.example.baicuoimodule.dto.response.UserResponse;
import org.springframework.data.domain.Pageable;

import java.nio.file.AccessDeniedException;

public interface UserService {
    UserResponse register(RegisterRequest request);
    LoginResponse login(LoginRequest request);
    String verifyToken(String token);
    UserResponse getCurrentUser();
    PageResponse<UserResponse> getAll(String role, Boolean isActive, Pageable pageable);
    UserResponse getUserById(Integer userId);
    UserResponse updateRole(UpdateRoleRequest role, Integer userId) throws AccessDeniedException;
    UserResponse updateStatus(Integer id);
    void delete(Integer id);
    UserResponse updateInfo(Integer userId, UpdateUser request);
    UserResponse resetPassword(Integer userId, ResetPassword request);
}
