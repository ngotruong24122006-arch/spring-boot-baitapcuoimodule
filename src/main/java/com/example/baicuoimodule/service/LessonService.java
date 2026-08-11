package com.example.baicuoimodule.service;

import com.example.baicuoimodule.dto.request.LessonRequest;
import com.example.baicuoimodule.dto.request.UpdatePublishedLesson;
import com.example.baicuoimodule.dto.response.LessonResponse;

public interface LessonService {
    LessonResponse getLesson(Integer lessonId);
    LessonResponse getLessonPreview(Integer lessonId);
    LessonResponse addLesson(Integer courseId, LessonRequest request);
    LessonResponse updateLesson(Integer lessonId, LessonRequest request);
    LessonResponse updateLessonStatus(Integer lessonId, UpdatePublishedLesson request);
    void deleteLesson(Integer lessonId);
}
