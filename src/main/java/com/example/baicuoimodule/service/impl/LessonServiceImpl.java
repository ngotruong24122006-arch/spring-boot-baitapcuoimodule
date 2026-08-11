package com.example.baicuoimodule.service.impl;

import com.example.baicuoimodule.dto.request.LessonRequest;
import com.example.baicuoimodule.dto.request.UpdatePublishedLesson;
import com.example.baicuoimodule.dto.response.LessonResponse;
import com.example.baicuoimodule.entity.Course;
import com.example.baicuoimodule.entity.Lesson;
import com.example.baicuoimodule.entity.Role;
import com.example.baicuoimodule.entity.User;
import com.example.baicuoimodule.exception.DuplicateException;
import com.example.baicuoimodule.exception.ResourceNotFoundException;
import com.example.baicuoimodule.repository.CourseRepository;
import com.example.baicuoimodule.repository.LessonRepository;
import com.example.baicuoimodule.repository.UserRepository;
import com.example.baicuoimodule.service.LessonService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LessonServiceImpl implements LessonService {
    private final LessonRepository lessonRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    @Override
    public LessonResponse getLesson(Integer lessonId) {
        Lesson lesson = lessonRepository.findByIdAndIsPublished(lessonId,true).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài học với id = "+lessonId+" hoặc bài học chưa công khai"));

        return LessonResponse.builder()
                .id(lesson.getId())
                .courseId(lesson.getCourse().getId())
                .title(lesson.getTitle())
                .contentUrl(lesson.getContentUrl())
                .textContent(lesson.getTextContent())
                .orderIndex(lesson.getOrderIndex())
                .isPublished(lesson.getIsPublished())
                .build();
    }

    @Override
    public LessonResponse getLessonPreview(Integer lessonId) {
        Lesson lesson = lessonRepository.findByIdAndIsPublished(lessonId,true).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài học với id = "+lessonId+" hoặc bài học chưa công khai"));

        return LessonResponse.builder()
                .id(lesson.getId())
                .courseId(lesson.getCourse().getId())
                .title(lesson.getTitle())
                .contentUrl(lesson.getContentUrl())
                .textContent(lesson.getTextContent().substring(10,100))
                .orderIndex(lesson.getOrderIndex())
                .isPublished(lesson.getIsPublished())
                .build();
    }

    @Override
    public LessonResponse addLesson(Integer courseId, LessonRequest request) {
        Course course = courseRepository.findById(courseId).orElseThrow(()->new ResourceNotFoundException("Không tìm thấy khóa học với id = "+courseId));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy user với username "+username));
        Role role = user.getRole();
        if (role.equals(Role.TEACHER) && user.getId() != course.getTeacher().getId()){
            throw new AccessDeniedException("Bạn không phải là giáo viên phụ trách của khóa học");
        }

        if (lessonRepository.existsByTitle(request.getTitle())){
            throw new DuplicateException("Tiêu đề đã tồn tại");
        }

        if (lessonRepository.existsByCourse_IdAndOrderIndex(course.getId(),request.getOrderIndex())){
            throw new DuplicateException("Khóa học này đã tồn tại orderIndex = "+request.getOrderIndex());
        }

        if (request.getIsPublished() == null)
            request.setIsPublished(false);
        Lesson lesson = lessonRepository.save(Lesson.builder()
                .course(course)
                .title(request.getTitle())
                .contentUrl(request.getContentUrl())
                .textContent(request.getTextContent())
                .orderIndex(request.getOrderIndex())
                .isPublished(request.getIsPublished())
                .build());

        return LessonResponse.builder()
                .id(lesson.getId())
                .courseId(lesson.getCourse().getId())
                .title(lesson.getTitle())
                .contentUrl(lesson.getContentUrl())
                .textContent(lesson.getTextContent())
                .orderIndex(lesson.getOrderIndex())
                .isPublished(lesson.getIsPublished())
                .build();
    }

    @Override
    public LessonResponse updateLesson(Integer lessonId, LessonRequest request) {
        Lesson lesson = lessonRepository.findById(lessonId).orElseThrow(()->new ResourceNotFoundException("Không tìm thấy bài học với id = "+lessonId));

        Course course = courseRepository.findById(lesson.getCourse().getId()).orElseThrow(()->new ResourceNotFoundException("Không tìm thấy khóa học"));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy user với username "+username));
        Role role = user.getRole();
        if (role.equals(Role.TEACHER) && user.getId() != course.getTeacher().getId()){
            throw new AccessDeniedException("Bạn không phải là giáo viên phụ trách của khóa học");
        }

        if (lessonRepository.existsByTitleAndIdNot(request.getTitle(),lesson.getId())){
            throw new DuplicateException("Tiêu đề đã tồn tại");
        }

        if (lessonRepository.existsByCourse_IdAndOrderIndexAndIdNot(course.getId(),request.getOrderIndex(),lesson.getId())){
            throw new DuplicateException("Khóa học này đã tồn tại orderIndex = "+request.getOrderIndex());
        }

        lesson.setTitle(request.getTitle());
        lesson.setContentUrl(request.getContentUrl());
        lesson.setTextContent(request.getTextContent());
        lesson.setOrderIndex(request.getOrderIndex());
        if (request.getIsPublished() != null)
            lesson.setIsPublished(request.getIsPublished());

        lesson = lessonRepository.save(lesson);

        return LessonResponse.builder()
                .id(lesson.getId())
                .courseId(lesson.getCourse().getId())
                .title(lesson.getTitle())
                .contentUrl(lesson.getContentUrl())
                .textContent(lesson.getTextContent())
                .orderIndex(lesson.getOrderIndex())
                .isPublished(lesson.getIsPublished())
                .build();
    }

    @Override
    public LessonResponse updateLessonStatus(Integer lessonId, UpdatePublishedLesson request) {
        Lesson lesson = lessonRepository.findById(lessonId).orElseThrow(()->new ResourceNotFoundException("Không tìm thấy bài học với id = "+lessonId));

        Course course = courseRepository.findById(lesson.getCourse().getId()).orElseThrow(()->new ResourceNotFoundException("Không tìm thấy khóa học"));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy user với username "+username));
        Role role = user.getRole();
        if (role.equals(Role.TEACHER) && user.getId() != course.getTeacher().getId()){
            throw new AccessDeniedException("Bạn không phải là giáo viên phụ trách của khóa học");
        }

        lesson.setIsPublished(request.getIsPublished());
        lesson = lessonRepository.save(lesson);

        return LessonResponse.builder()
                .id(lesson.getId())
                .courseId(lesson.getCourse().getId())
                .title(lesson.getTitle())
                .contentUrl(lesson.getContentUrl())
                .textContent(lesson.getTextContent())
                .orderIndex(lesson.getOrderIndex())
                .isPublished(lesson.getIsPublished())
                .build();
    }

    @Override
    public void deleteLesson(Integer lessonId) {
        Lesson lesson = lessonRepository.findById(lessonId).orElseThrow(()->new ResourceNotFoundException("Không tìm thấy bài học với id = "+lessonId));

        Course course = courseRepository.findById(lesson.getCourse().getId()).orElseThrow(()->new ResourceNotFoundException("Không tìm thấy khóa học"));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy user với username "+username));
        Role role = user.getRole();
        if (role.equals(Role.TEACHER) && user.getId() != course.getTeacher().getId()){
            throw new AccessDeniedException("Bạn không phải là giáo viên phụ trách của khóa học");
        }

        lessonRepository.delete(lesson);
    }
}
