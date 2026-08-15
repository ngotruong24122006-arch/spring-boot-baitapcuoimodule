package com.example.baicuoimodule.service.impl;

import com.example.baicuoimodule.dto.request.ReviewRequest;
import com.example.baicuoimodule.dto.response.PageResponse;
import com.example.baicuoimodule.dto.response.PaginationResponse;
import com.example.baicuoimodule.dto.response.ReviewResponse;
import com.example.baicuoimodule.entity.*;
import com.example.baicuoimodule.exception.ConflictException;
import com.example.baicuoimodule.exception.ResourceNotFoundException;
import com.example.baicuoimodule.repository.CourseRepository;
import com.example.baicuoimodule.repository.EnrollmentRepository;
import com.example.baicuoimodule.repository.ReviewRepository;
import com.example.baicuoimodule.repository.UserRepository;
import com.example.baicuoimodule.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;

    @Override
    public PageResponse<ReviewResponse> getAllReview(Integer courseId, Pageable pageable) {
        Course c = courseRepository.findById(courseId).orElseThrow(()-> new ResourceNotFoundException("Không tìm thấy khóa học vơi id: "+courseId));

        Page<Review> page = reviewRepository.findByCourse_Id(courseId,pageable);

        List<ReviewResponse> item = page.getContent()
                .stream()
                .map(review -> ReviewResponse.builder()
                        .id(review.getId())
                        .courseId(review.getCourse().getId())
                        .courseName(review.getCourse().getTitle())
                        .studentId(review.getStudent().getId())
                        .studentName(review.getStudent().getFullname())
                        .rating(review.getRating())
                        .comment(review.getComment())
                        .createdAt(review.getCreatedAt())
                        .updatedAt(review.getUpdatedAt())
                        .build()).toList();

        PaginationResponse pagination = PaginationResponse.builder()
                .currentPage(page.getNumber()+1)
                .pageSize(pageable.getPageSize())
                .totalPages(page.getTotalPages())
                .totalItems(page.getTotalElements())
                .build();

        return PageResponse.<ReviewResponse>builder()
                .items(item)
                .pagination(pagination)
                .build();
    }

    @Override
    public ReviewResponse addReview(Integer courseId, ReviewRequest request) {
        Course c = courseRepository.findById(courseId).orElseThrow(()-> new ResourceNotFoundException("Không tìm thấy khóa học vơi id: "+courseId));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy user với username "+username));

        if (enrollmentRepository.existsByStudent_IdAndCourse_IdAndStatus(user.getId(),courseId, EnrollmentStatus.COMPLETED)){
            throw new AccessDeniedException("Bạn chưa hoàn thành khóa học nên không thể đánh giá");
        }

        if (reviewRepository.existsByCourse_IdAndStudent_Id(courseId, user.getId())) {
            throw new ConflictException("Bạn đã đánh giá khóa học này rồi");
        }

        Review review = reviewRepository.save(Review.builder()
                .course(c)
                .student(user)
                .rating(request.getRating())
                .comment(request.getComment())
                .build());

        return ReviewResponse.builder()
                .id(review.getId())
                .courseId(review.getCourse().getId())
                .courseName(review.getCourse().getTitle())
                .studentId(review.getStudent().getId())
                .studentName(review.getStudent().getFullname())
                .rating(review.getRating())
                .comment(review.getComment())
                .createdAt(review.getCreatedAt())
                .updatedAt(review.getUpdatedAt())
                .build();
    }

    @Override
    public ReviewResponse updateReview(Integer reviewId, ReviewRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy user với username "+username));

        Review review = reviewRepository.findById(reviewId).orElseThrow(()->new ResourceNotFoundException("Không tìm thấy đánh giá với id = "+reviewId));

        if (!user.getRole().equals(Role.ADMIN) && !user.getId().equals(review.getStudent().getId())){
            throw new AccessDeniedException("Bạn không đủ quyền để update user này vì bạn không phải là chủ của review và bạn không phải là admin");
        }

        review.setRating(request.getRating());
        review.setComment(request.getComment());

        review = reviewRepository.save(review);

        return ReviewResponse.builder()
                .id(review.getId())
                .courseId(review.getCourse().getId())
                .courseName(review.getCourse().getTitle())
                .studentId(review.getStudent().getId())
                .studentName(review.getStudent().getFullname())
                .rating(review.getRating())
                .comment(review.getComment())
                .createdAt(review.getCreatedAt())
                .updatedAt(review.getUpdatedAt())
                .build();
    }

    @Override
    public void deleteReview(Integer reviewId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy user với username "+username));

        Review review = reviewRepository.findById(reviewId).orElseThrow(()->new ResourceNotFoundException("Không tìm thấy đánh giá với id = "+reviewId));

        if (!user.getRole().equals(Role.ADMIN) && !user.getId().equals(review.getStudent().getId())){
            throw new AccessDeniedException("Bạn không đủ quyền để update user này vì bạn không phải là chủ của review và bạn không phải là admin");
        }

        reviewRepository.delete(review);
    }
}
