package com.example.baicuoimodule.exception;

import com.example.baicuoimodule.dto.response.ApiResponse;
import com.example.baicuoimodule.dto.response.ErroResponse;
import io.jsonwebtoken.JwtException;
import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String,String>>> handleValidation(MethodArgumentNotValidException e){
        Map<String,String> errors = new HashMap<>();

        e.getBindingResult()
                .getFieldErrors().forEach(ex -> errors.put(ex.getField(),ex.getDefaultMessage()));

        return new ResponseEntity<>(ApiResponse.<Map<String, String>>builder()
                .success(false)
                .message("Lỗi validate")
                .data(null)
                .errors(ErroResponse.<Map<String, String>>builder()
                        .errors(errors)
                        .build())
                .timestamp(LocalDateTime.now())
                .build(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(DuplicateException.class)
    public ResponseEntity<ApiResponse<String>> handleDuplicate(DuplicateException ex){
        return new ResponseEntity<>(ApiResponse.<String>builder()
                .success(false)
                .message("Lỗi trùng lặp dữ liệu")
                .data(null)
                .errors(ErroResponse.<String>builder()
                        .errors(ex.getMessage())
                        .build())
                .timestamp(LocalDateTime.now())
                .build(), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ApiResponse<String>> handleUsernameNotFound(UsernameNotFoundException ex){
        return new ResponseEntity<>(ApiResponse.<String>builder()
                .success(false)
                .message("Không tìm thấy user")
                .data(null)
                .errors(ErroResponse.<String>builder()
                        .errors(ex.getMessage())
                        .build())
                .timestamp(LocalDateTime.now())
                .build(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<String>> handleResourceNotFound(ResourceNotFoundException ex){
        return new ResponseEntity<>(ApiResponse.<String>builder()
                .success(false)
                .message("Lỗi không tìm thấy dữ liệu")
                .data(null)
                .errors(ErroResponse.<String>builder()
                        .errors(ex.getMessage())
                        .build())
                .timestamp(LocalDateTime.now())
                .build(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<String>> handleBadCredentials(BadCredentialsException ex){
        return new ResponseEntity<>(ApiResponse.<String>builder()
                .success(false)
                .message("Tài khoản hoặc mật khẩu không đúng")
                .data(null)
                .errors(ErroResponse.<String>builder()
                        .errors("Tài khoản hoặc mật khẩu không đúng")
                        .build())
                .timestamp(LocalDateTime.now())
                .build(), HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ApiResponse<String>> handleDisabled(DisabledException ex){
        return new ResponseEntity<>(ApiResponse.<String>builder()
                .success(false)
                .message("Tài khoản đã bị vô hiệu hóa")
                .data(null)
                .errors(ErroResponse.<String>builder()
                        .errors("Tài khoản đã bị vô hiệu hóa")
                        .build())
                .timestamp(LocalDateTime.now())
                .build(), HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<String>> handleAccessDenied(AccessDeniedException ex){
        return new ResponseEntity<>(ApiResponse.<String>builder()
                .success(false)
                .message("Tài khoản không đủ quyền truy cập")
                .data(null)
                .errors(ErroResponse.<String>builder()
                        .errors(ex.getMessage())
                        .build())
                .timestamp(LocalDateTime.now())
                .build(), HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<String>> handleAccessDenied(MethodArgumentTypeMismatchException ex){
        return new ResponseEntity<>(ApiResponse.<String>builder()
                .success(false)
                .message("Lỗi sai kiểu dữ liệu ")
                .data(null)
                .errors(ErroResponse.<String>builder()
                        .errors("Lỗi sai kiểu dữ liệu ")
                        .build())
                .timestamp(LocalDateTime.now())
                .build(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiResponse<String>> handleConflictException(ConflictException ex){
        return new ResponseEntity<>(ApiResponse.<String>builder()
                .success(false)
                .message("Có vấn đề ")
                .data(null)
                .errors(ErroResponse.<String>builder()
                        .errors(ex.getMessage())
                        .build())
                .timestamp(LocalDateTime.now())
                .build(), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<String>> handleException(Exception ex){
        return new ResponseEntity<>(ApiResponse.<String>builder()
                .success(false)
                .message("Lỗi hệ thống")
                .data(null)
                .errors(ErroResponse.<String>builder()
                        .errors("Lỗi hệ thống")
                        .build())
                .timestamp(LocalDateTime.now())
                .build(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
