package com.example.baicuoimodule.service;

import com.example.baicuoimodule.dto.request.ReviewRequest;
import com.example.baicuoimodule.dto.response.PageResponse;
import com.example.baicuoimodule.dto.response.ReviewResponse;
import org.springframework.data.domain.Pageable;

public interface ReviewService {
    PageResponse<ReviewResponse> getAllReview(Integer courseId, Pageable pageable);
    ReviewResponse addReview(Integer courseId, ReviewRequest request);
    ReviewResponse updateReview(Integer reviewId, ReviewRequest request);
    void deleteReview(Integer reviewId);
}
