package com.example.baicuoimodule.service.impl;

import com.example.baicuoimodule.dto.request.*;
import com.example.baicuoimodule.dto.response.LoginResponse;
import com.example.baicuoimodule.dto.response.PageResponse;
import com.example.baicuoimodule.dto.response.PaginationResponse;
import com.example.baicuoimodule.dto.response.UserResponse;
import com.example.baicuoimodule.entity.Role;
import com.example.baicuoimodule.entity.User;
import com.example.baicuoimodule.exception.ConflictException;
import com.example.baicuoimodule.exception.DuplicateException;
import com.example.baicuoimodule.exception.ResourceNotFoundException;
import com.example.baicuoimodule.repository.UserRepository;
import com.example.baicuoimodule.security.jwt.JwtProvider;
import com.example.baicuoimodule.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtProvider jwtProvider;
    private final TokenBlacklistService blacklistService;

    @Override
    public UserResponse register(RegisterRequest request) {

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateException("Username đã tồn tại");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateException("email đã tồn tại");
        }

        if (request.getRole() == null)
            request.setRole(Role.STUDENT.name());

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .role(Role.valueOf(request.getRole()))
                .isActive(true)
                .fullname(request.getFullName())
                .build();

        userRepository.save(user);

        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole().toString())
                .fullname(request.getFullName())
                .enabled(user.getIsActive())
                .build();
    }

    @Override
    public LoginResponse login(LoginRequest request) {

        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        UserDetails details = (UserDetails) authentication.getPrincipal();

        String token = jwtProvider.genarateToken(details.getUsername());

        return LoginResponse.builder()
                .username(details.getUsername())
                .token(token)
                .authorities(details.getAuthorities())
                .enabled(details.isEnabled())
                .build();
    }

    @Override
    public String verifyToken(String token) {
        if (jwtProvider.validToken(token.substring(7)))
            return "Token hợp lệ";
        return "Token Không hợp lệ";
    }

    @Override
    public UserResponse getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();

        User user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy user với username " + username));

        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole().name())
                .enabled(user.getIsActive())
                .fullname(user.getFullname())
                .build();
    }

    @Override
    public PageResponse<UserResponse> getAll(String role, Boolean isActive, Pageable pageable) {

        Page<User> page = userRepository.findAll(role, isActive, pageable);

        List<UserResponse> items = page.getContent()
                .stream()
                .map(user -> UserResponse.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .email(user.getEmail())
                        .fullname(user.getFullname())
                        .role(user.getRole().name())
                        .enabled(user.getIsActive())
                        .build()).toList();

        PaginationResponse pagination = PaginationResponse.builder()
                .currentPage(page.getNumber() + 1)
                .pageSize(page.getSize())
                .totalPages(page.getTotalPages())
                .totalItems(page.getTotalElements())
                .build();

        return PageResponse.<UserResponse>builder()
                .items(items)
                .pagination(pagination)
                .build();
    }

    @Override
    public UserResponse getUserById(Integer userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy user với id " + userId));

        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole().name())
                .enabled(user.getIsActive())
                .fullname(user.getFullname())
                .build();
    }

    @Override
    public UserResponse updateRole(UpdateRoleRequest role, Integer userId) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User currentUser = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy user với username " + username));


        User targetUser = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy user với id " + userId));

        if (targetUser.getRole().equals(Role.ADMIN) && !targetUser.getUsername().equals(currentUser.getUsername()))
            throw new AccessDeniedException("Không thể update role của 1 admin khác ");

        targetUser.setRole(Role.valueOf(role.getRole()));

        User user = userRepository.save(targetUser);

        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole().name())
                .enabled(user.getIsActive())
                .fullname(user.getFullname())
                .build();
    }

    @Override
    public UserResponse updateStatus(Integer id) {
        User targetUser = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy user với id " + id));

        targetUser.setIsActive(!targetUser.getIsActive());

        User user = userRepository.save(targetUser);

        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole().name())
                .enabled(user.getIsActive())
                .fullname(user.getFullname())
                .build();
    }

    @Override
    public void delete(Integer id) {
        User targetUser = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy user với id " + id));

        userRepository.delete(targetUser);
    }

    @Override
    public UserResponse updateInfo(Integer userId, UpdateUser request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User currentUser = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy user với username " + username));

        if (!currentUser.getRole().equals(Role.ADMIN) && !currentUser.getId().equals(userId)) {
            throw new AccessDeniedException("Bạn không có quyền cập nhật user này");
        }

        User targetUser = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy user với id " + userId));

        if (targetUser.getRole().equals(Role.ADMIN) && !currentUser.getId().equals(targetUser.getId())) {
            throw new AccessDeniedException("Bạn không có quyền cập nhật user này");
        }

        if (userRepository.existsByEmail(request.getEmail()) && !request.getEmail().equals(targetUser.getEmail())) {
            throw new DuplicateException("email đã tồn tại");
        }

        targetUser.setEmail(request.getEmail());
        targetUser.setFullname(request.getFullName());

        User user = userRepository.save(targetUser);

        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole().name())
                .enabled(user.getIsActive())
                .fullname(user.getFullname())
                .build();
    }

    @Override
    public UserResponse resetPassword(Integer userId, ResetPassword request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User currentUser = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy user với username " + username));

        if (!currentUser.getRole().equals(Role.ADMIN) && !currentUser.getId().equals(userId)) {
            throw new AccessDeniedException("Bạn không có quyền cập nhật user này");
        }

        User targetUser = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy user với id " + userId));

        if (targetUser.getRole().equals(Role.ADMIN) && !currentUser.getId().equals(targetUser.getId())) {
            throw new AccessDeniedException("Bạn không có quyền cập nhật user này");
        }

        if (!passwordEncoder.matches(request.getOldPassword(), targetUser.getPassword())) {
            throw new ConflictException("Mật khẩu cũ không đúng");
        }

        if (!request.getNewPassword().equals(request.getReNewPassword())) {
            throw new ConflictException("Mật khẩu nhập lại không đúng");
        }

        targetUser.setPassword(passwordEncoder.encode(request.getNewPassword()));
        User user = userRepository.save(targetUser);

        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole().name())
                .enabled(user.getIsActive())
                .fullname(user.getFullname())
                .build();
    }
}
