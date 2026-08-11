package com.example.baicuoimodule.service.impl;

import com.example.baicuoimodule.dto.request.RegistEnrollmentRequest;
import com.example.baicuoimodule.dto.response.EnrollmentResponse;
import com.example.baicuoimodule.dto.response.PageResponse;
import com.example.baicuoimodule.dto.response.PaginationResponse;
import com.example.baicuoimodule.entity.*;
import com.example.baicuoimodule.exception.ConflictException;
import com.example.baicuoimodule.exception.ResourceNotFoundException;
import com.example.baicuoimodule.repository.*;
import com.example.baicuoimodule.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EnrollmentServiceImpl implements EnrollmentService {
    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;
    private final LessonProgressRepository lessonProgressRepository;

    @Override
    public PageResponse<EnrollmentResponse> getEnrollments(Pageable pageable) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy user với username "+username));

        Page<Enrollment> page = enrollmentRepository.findAllByStudent_Id(user.getId(),pageable);

        List<EnrollmentResponse> item = page
                .stream()
                .map(enrollment -> EnrollmentResponse.builder()
                        .id(enrollment.getId())
                        .studentId(enrollment.getStudent().getId())
                        .courseId(enrollment.getCourse().getId())
                        .courseTitle(enrollment.getCourse().getTitle())
                        .enrollmentDate(enrollment.getEnrollmentDate())
                        .status(enrollment.getStatus().name())
                        .progressPercentage(enrollment.getProgressPercentage())
                        .completionDate(enrollment.getCompletionDate())
                        .build()).toList();

        PaginationResponse pagination = PaginationResponse.builder()
                .currentPage(page.getNumber()+1)
                .pageSize(pageable.getPageSize())
                .totalPages(page.getTotalPages())
                .totalItems(page.getTotalElements())
                .build();

        return PageResponse.<EnrollmentResponse>builder()
                .items(item)
                .pagination(pagination)
                .build();
    }

    @Override
    public EnrollmentResponse registEnrollment(RegistEnrollmentRequest request) {
        Course course = courseRepository.findByIdAndStatus(request.getCourseId(),CourseStatus.PUBLISHED).orElseThrow(()->new ResourceNotFoundException("Không tìm thấy khóa học"));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy user với username "+username));

        if (enrollmentRepository.existsByStudent_IdAndCourse_Id(user.getId(), request.getCourseId()))
            throw new ConflictException("Học sinh đã đăng ký khóa học này");

        Enrollment enrollment = enrollmentRepository.save(Enrollment.builder()
                .student(user)
                .course(course)
                .enrollmentDate(LocalDateTime.now())
                .completionDate(null)
                .build());

        return EnrollmentResponse.builder()
                .id(enrollment.getId())
                .studentId(enrollment.getStudent().getId())
                .courseId(enrollment.getCourse().getId())
                .courseTitle(enrollment.getCourse().getTitle())
                .enrollmentDate(enrollment.getEnrollmentDate())
                .status(enrollment.getStatus().name())
                .progressPercentage(enrollment.getProgressPercentage())
                .completionDate(enrollment.getCompletionDate())
                .build();
    }

    @Override
    public EnrollmentResponse getEnrollments(Integer enrollmentId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy user với username "+username));

        Enrollment enrollment = enrollmentRepository.findByIdAndStudent_Id(enrollmentId,user.getId()).orElseThrow(()->new ResourceNotFoundException("Không tìm thấy đăng ký của bạn với id = "+enrollmentId));

        return EnrollmentResponse.builder()
                .id(enrollment.getId())
                .studentId(enrollment.getStudent().getId())
                .courseId(enrollment.getCourse().getId())
                .courseTitle(enrollment.getCourse().getTitle())
                .enrollmentDate(enrollment.getEnrollmentDate())
                .status(enrollment.getStatus().name())
                .progressPercentage(enrollment.getProgressPercentage())
                .completionDate(enrollment.getCompletionDate())
                .build();
    }

    @Override
    public EnrollmentResponse updateLessonComplete(Integer enrollmentId, Integer lessonId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy user với username "+username));

        Enrollment enrollment = enrollmentRepository.findByIdAndStudent_Id(enrollmentId,user.getId()).orElseThrow(()->new ResourceNotFoundException("Không tìm thấy đăng ký của bạn với id = "+enrollmentId));

        Lesson lesson = lessonRepository.findByIdAndCourse_IdAndIsPublished(lessonId,enrollment.getCourse().getId(),true).orElseThrow(()->new ResourceNotFoundException("Trong khóa học này không tìm thấy bài học với id = "+lessonId));

        LessonProgress lessonProgress = lessonProgressRepository.findByEnrollment_IdAndLesson_Id(enrollmentId,lessonId).orElseGet(() -> LessonProgress.builder()
                .enrollment(enrollment)
                .lesson(lesson)
                .isCompleted(false)
                .build());

        if (!lessonProgress.getIsCompleted()){
            lessonProgress.setIsCompleted(true);
            lessonProgress.setCompletedAt(LocalDateTime.now());

            lessonProgressRepository.save(lessonProgress);
        }

        long totalLesson = lessonRepository.countByCourse_IdAndIsPublished(enrollment.getCourse().getId(),true);
        long completedLesson = lessonProgressRepository.countByEnrollment_IdAndIsCompleted(enrollmentId,true);

        BigDecimal percentage = BigDecimal.ZERO;

        if (totalLesson > 0) {
            percentage = BigDecimal.valueOf(completedLesson)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(
                            BigDecimal.valueOf(totalLesson),
                            2,
                            RoundingMode.HALF_UP
                    );
        }

        enrollment.setProgressPercentage(percentage);

        if (percentage.compareTo(BigDecimal.valueOf(100)) == 0){
            enrollment.setStatus(EnrollmentStatus.COMPLETED);
            enrollment.setCompletionDate(LocalDateTime.now());
        }

        Enrollment enrollment1 = enrollmentRepository.save(enrollment);

        return EnrollmentResponse.builder()
                .id(enrollment1.getId())
                .studentId(enrollment1.getStudent().getId())
                .courseId(enrollment1.getCourse().getId())
                .courseTitle(enrollment1.getCourse().getTitle())
                .enrollmentDate(enrollment1.getEnrollmentDate())
                .status(enrollment1.getStatus().name())
                .progressPercentage(enrollment1.getProgressPercentage())
                .completionDate(enrollment1.getCompletionDate())
                .build();
    }
}
