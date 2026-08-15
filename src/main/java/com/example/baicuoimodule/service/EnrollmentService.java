package com.example.baicuoimodule.service;

import com.example.baicuoimodule.dto.request.RegistEnrollmentRequest;
import com.example.baicuoimodule.dto.response.EnrollmentResponse;
import com.example.baicuoimodule.dto.response.PageResponse;
import org.springframework.data.domain.Pageable;

public interface EnrollmentService {
    PageResponse<EnrollmentResponse> getEnrollments(Pageable pageable);
    EnrollmentResponse registEnrollment(RegistEnrollmentRequest request);
    EnrollmentResponse getEnrollments(Integer enrollmentId);
    EnrollmentResponse updateLessonComplete(Integer enrollmentId,Integer lessonId);
}
