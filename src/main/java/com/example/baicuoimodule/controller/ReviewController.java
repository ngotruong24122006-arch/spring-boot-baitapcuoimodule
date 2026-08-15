package com.example.baicuoimodule.controller;

import com.example.baicuoimodule.dto.request.ReviewRequest;
import com.example.baicuoimodule.dto.response.ApiResponse;
import com.example.baicuoimodule.dto.response.ReviewResponse;
import com.example.baicuoimodule.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewService reviewService;

    @PutMapping("/{reviewId}")
    public ResponseEntity<ApiResponse<ReviewResponse>> addReview(
            @PathVariable Integer reviewId, @Valid @RequestBody ReviewRequest request
    ){
        return new ResponseEntity<>(
                ApiResponse.<ReviewResponse>builder()
                        .success(true)
                        .message("Update review cho khóa học thành công")
                        .data(reviewService.updateReview(reviewId,request))
                        .errors(null)
                        .timestamp(LocalDateTime.now())
                        .build(), HttpStatus.OK);
    }

    @DeleteMapping("/{reviewId}")
    public ResponseEntity<ApiResponse<Void>> deleteReview(
            @PathVariable Integer reviewId
    ){
        reviewService.deleteReview(reviewId);
        return new ResponseEntity<>(
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("Xóa review cho khóa học thành công")
                        .data(null)
                        .errors(null)
                        .timestamp(LocalDateTime.now())
                        .build(), HttpStatus.OK);
    }
}
