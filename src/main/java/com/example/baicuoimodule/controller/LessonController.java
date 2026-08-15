package com.example.baicuoimodule.controller;

import com.example.baicuoimodule.dto.request.LessonRequest;
import com.example.baicuoimodule.dto.request.UpdatePublishedLesson;
import com.example.baicuoimodule.dto.response.ApiResponse;
import com.example.baicuoimodule.dto.response.LessonResponse;
import com.example.baicuoimodule.service.LessonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/lessons")
@RequiredArgsConstructor
public class LessonController {

    private final LessonService lessonService;

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LessonResponse>> getLesson(@PathVariable Integer id){
        return new ResponseEntity<>(ApiResponse.<LessonResponse>builder()
                .success(true)
                .message("Lấy thông tin bài học thành công")
                .data(lessonService.getLesson(id))
                .errors(null)
                .timestamp(LocalDateTime.now())
                .build(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LessonResponse>> getLessonPreview(@PathVariable Integer id){
        return new ResponseEntity<>(ApiResponse.<LessonResponse>builder()
                .success(true)
                .message("Lấy thông tin bài học thành công")
                .data(lessonService.getLessonPreview(id))
                .errors(null)
                .timestamp(LocalDateTime.now())
                .build(), HttpStatus.OK);
    }

    @PostMapping("/{courseId}")
    public ResponseEntity<ApiResponse<LessonResponse>> addLesson(@PathVariable Integer courseId, @Valid @RequestBody LessonRequest request){
        return new ResponseEntity<>(ApiResponse.<LessonResponse>builder()
                .success(true)
                .message("Thêm bài học thành công")
                .data(lessonService.addLesson(courseId,request))
                .errors(null)
                .timestamp(LocalDateTime.now())
                .build(), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<LessonResponse>> updateLesson(@PathVariable Integer id, @Valid @RequestBody LessonRequest request){
        return new ResponseEntity<>(ApiResponse.<LessonResponse>builder()
                .success(true)
                .message("Sửa thông tin bài học thành công")
                .data(lessonService.updateLesson(id,request))
                .errors(null)
                .timestamp(LocalDateTime.now())
                .build(), HttpStatus.OK);
    }

    @PutMapping("/{id}/publish")
    public ResponseEntity<ApiResponse<LessonResponse>> updateLessonPublish(@PathVariable Integer id, @Valid @RequestBody UpdatePublishedLesson request){
        return new ResponseEntity<>(ApiResponse.<LessonResponse>builder()
                .success(true)
                .message("Sửa thông tin bài học thành công")
                .data(lessonService.updateLessonStatus(id,request))
                .errors(null)
                .timestamp(LocalDateTime.now())
                .build(), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteLesson(@PathVariable Integer id){
        lessonService.deleteLesson(id);

        return new ResponseEntity<>(ApiResponse.<Void>builder()
                .success(true)
                .message("Xóa bài học thành công")
                .data(null)
                .errors(null)
                .timestamp(LocalDateTime.now())
                .build(),HttpStatus.OK);
    }
}
