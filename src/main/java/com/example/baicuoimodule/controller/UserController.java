package com.example.baicuoimodule.controller;

import com.example.baicuoimodule.dto.request.RegisterRequest;
import com.example.baicuoimodule.dto.request.ResetPassword;
import com.example.baicuoimodule.dto.request.UpdateRoleRequest;
import com.example.baicuoimodule.dto.request.UpdateUser;
import com.example.baicuoimodule.dto.response.ApiResponse;
import com.example.baicuoimodule.dto.response.PageResponse;
import com.example.baicuoimodule.dto.response.UserResponse;
import com.example.baicuoimodule.service.impl.UserServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserServiceImpl userService;

    @PostMapping
    public ResponseEntity<ApiResponse<UserResponse>> addUser(@Valid @RequestBody RegisterRequest request){
        return new ResponseEntity<>(ApiResponse.<UserResponse>builder()
                .success(true)
                .message("Tạo user thành công")
                .data(userService.register(request))
                .errors(null)
                .timestamp(LocalDateTime.now())
                .build(), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> getAllUser(
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Boolean isActive,
            Pageable pageable
    ){
        return new ResponseEntity<>(ApiResponse.<PageResponse<UserResponse>>builder()
                .success(true)
                .message("Lấy danh sách user thành công")
                .data(userService.getAll(role,isActive,pageable))
                .errors(null)
                .timestamp(LocalDateTime.now())
                .build(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Integer id){
        return new ResponseEntity<>(ApiResponse.<UserResponse>builder()
                .success(true)
                .message("Lấy user thành công")
                .data(userService.getUserById(id))
                .errors(null)
                .timestamp(LocalDateTime.now())
                .build(),HttpStatus.OK);
    }

    @PutMapping("/{userId}")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserById(@PathVariable Integer userId, @Valid @RequestBody UpdateUser request){
        return new ResponseEntity<>(ApiResponse.<UserResponse>builder()
                .success(true)
                .message("Update thông tin user thành công")
                .data(userService.updateInfo(userId,request))
                .errors(null)
                .timestamp(LocalDateTime.now())
                .build(),HttpStatus.OK);
    }

    @PutMapping("/{id}/role")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserRole(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateRoleRequest role
            ) {
        return new ResponseEntity<>(ApiResponse.<UserResponse>builder()
                .success(true)
                .message("Update role user thành công")
                .data(userService.updateRole(role,id))
                .errors(null)
                .timestamp(LocalDateTime.now())
                .build(),HttpStatus.OK);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserStatus(
            @PathVariable Integer id
    ) {
        return new ResponseEntity<>(ApiResponse.<UserResponse>builder()
                .success(true)
                .message("Update status user thành công")
                .data(userService.updateStatus(id))
                .errors(null)
                .timestamp(LocalDateTime.now())
                .build(),HttpStatus.OK);
    }

    @PutMapping("/{userId}/password")
    public ResponseEntity<ApiResponse<UserResponse>> resetPassword(@PathVariable Integer userId, @Valid @RequestBody ResetPassword request){
        return new ResponseEntity<>(ApiResponse.<UserResponse>builder()
                .success(true)
                .message("Đổi mật khẩu thành công")
                .data(userService.resetPassword(userId,request))
                .errors(null)
                .timestamp(LocalDateTime.now())
                .build(),HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteUser(
            @PathVariable Integer id
    ) {
        userService.delete(id);

        return new ResponseEntity<>(ApiResponse.<UserResponse>builder()
                .success(true)
                .message("Xóa user thành công")
                .data(null)
                .errors(null)
                .timestamp(LocalDateTime.now())
                .build(),HttpStatus.OK);
    }

    
}
