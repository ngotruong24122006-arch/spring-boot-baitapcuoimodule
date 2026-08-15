package com.example.baicuoimodule.service.impl;

import com.example.baicuoimodule.dto.request.CourseRequest;
import com.example.baicuoimodule.dto.request.UpdateStatusCourse;
import com.example.baicuoimodule.dto.response.*;
import com.example.baicuoimodule.entity.*;
import com.example.baicuoimodule.exception.ConflictException;
import com.example.baicuoimodule.exception.DuplicateException;
import com.example.baicuoimodule.exception.ResourceNotFoundException;
import com.example.baicuoimodule.repository.*;
import com.example.baicuoimodule.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final LessonRepository lessonRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final LessonProgressRepository lessonProgressRepository;

    @Override
    public PageResponse<CourseResponse> getCourses(String status, String keyword, Integer teacherId, Pageable pageable) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy user với username "+username));

        Specification<Course> specification = (root, query, cb) -> cb.conjunction();

        if (!user.getRole().equals(Role.ADMIN)){
            specification =
                    (root,query,cb) ->
                            cb.equal(
                                    root.get("status"), CourseStatus.PUBLISHED
                            );
        }

        if (status != null && user.getRole().equals(Role.ADMIN)) {
            specification = specification.and(
                    (root, query, cb) ->
                            cb.equal(
                                    root.get("status"),
                                    status
                            )
            );
        }

        if (keyword != null){
            specification = specification.and(
                    (root,query,cb) ->
                    cb.or(
                            cb.like(
                                    cb.lower(root.get("title")),
                                    "%"+keyword.toLowerCase()+"%"
                            ),
                            cb.like(
                                    cb.lower(root.get("description")),
                                    "%"+keyword.toLowerCase()+"%"
                            )
                    )
            );
        }

        if (teacherId != null){
            specification = specification.and(
                    (root,query,cb) ->
                            cb.equal(
                                    root.get("teacher").get("id"),
                                    teacherId
                            )
            );
        }

        Page<Course> page = courseRepository.findAll(specification,pageable);

        List<CourseResponse> item = page.getContent()
                .stream()
                .map(c -> CourseResponse.builder()
                        .id(c.getId())
                        .title(c.getTitle())
                        .price(c.getPrice())
                        .description(c.getDescription())
                        .duration(c.getDuration())
                        .teacher(c.getTeacher().getId())
                        .status(c.getStatus().name())
                        .build()).toList();

        PaginationResponse pagination = PaginationResponse.builder()
                .currentPage(page.getNumber()+1)
                .pageSize(pageable.getPageSize())
                .totalPages(page.getTotalPages())
                .totalItems(page.getTotalElements())
                .build();

        return PageResponse.<CourseResponse>builder()
                .items(item)
                .pagination(pagination)
                .build();
    }

    @Override
    public CourseResponse getCourse(Integer courseId) {
        Course c = courseRepository.findById(courseId).orElseThrow(()-> new ResourceNotFoundException("Không tìm thấy khóa học vơi id: "+courseId));

        return CourseResponse.builder()
                .id(c.getId())
                .title(c.getTitle())
                .price(c.getPrice())
                .description(c.getDescription())
                .duration(c.getDuration())
                .teacher(c.getTeacher().getId())
                .status(c.getStatus().name())
                .build();
    }

    @Override
    public CourseResponse addCourse(CourseRequest request) {
        User user = userRepository.findById(request.getTeacher()).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy user với id "+request.getTeacher()));

        if (courseRepository.existsByTitle(request.getTitle())){
            throw new DuplicateException("Tiêu đề đã tồn tại");
        }

        if (request.getStatus() == null){
            request.setStatus(CourseStatus.DRAFT.name());
        }

        if (user.getRole() != Role.TEACHER) {
            throw new ConflictException("User có id " + request.getTeacher() + " không phải là giảng viên");
        }

        Course c = Course.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .teacher(user)
                .price(request.getPrice())
                .duration(request.getDuration())
                .status(CourseStatus.valueOf(request.getStatus()))
                .build();

        c = courseRepository.save(c);

        return CourseResponse.builder()
                .id(c.getId())
                .title(c.getTitle())
                .price(c.getPrice())
                .description(c.getDescription())
                .duration(c.getDuration())
                .teacher(c.getTeacher().getId())
                .status(c.getStatus().name())
                .build();
    }

    @Override
    public CourseResponse updateCourse(CourseRequest request, Integer id) {
        Course course = courseRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy course với id = "+id));

        User user = userRepository.findById(request.getTeacher()).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy user với id "+request.getTeacher()));

        String reqTitle = request.getTitle();

        if (courseRepository.existsByTitle(request.getTitle()) && !reqTitle.equals(course.getTitle())){
            throw new DuplicateException("Tiêu đề đã tồn tại");
        }

        if (request.getStatus() == null){
            request.setStatus(CourseStatus.DRAFT.name());
        }

        if (user.getRole() != Role.TEACHER) {
            throw new ConflictException("User có id " + request.getTeacher() + " không phải là giảng viên");
        }

        course.setId(id);
        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setPrice(request.getPrice());
        course.setDuration(request.getDuration());
        course.setStatus(CourseStatus.valueOf(request.getStatus()));
        course.setTeacher(user);

        courseRepository.save(course);

        return CourseResponse.builder()
                .id(course.getId())
                .title(course.getTitle())
                .price(course.getPrice())
                .description(course.getDescription())
                .duration(course.getDuration())
                .teacher(course.getTeacher().getId())
                .status(course.getStatus().name())
                .build();
    }

    @Override
    public void deleteCourses(Integer id) {
        Course course = courseRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy course với id = "+id));

       if (enrollmentRepository.existsByCourse_Id(course.getId())){
           throw new ConflictException("Không thể xóa khóa học khi có học sinh đăng ký ");
       }

        courseRepository.delete(course);
    }

    @Override
    public CourseResponse updateCourseStatus(UpdateStatusCourse request, Integer id) {
        Course course = courseRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy course với id = "+id));

        if (request.getStatus() == null){
            request.setStatus(CourseStatus.DRAFT.name());
        }

        course.setId(id);
        course.setStatus(CourseStatus.valueOf(request.getStatus()));

        courseRepository.save(course);

        return CourseResponse.builder()
                .id(course.getId())
                .title(course.getTitle())
                .price(course.getPrice())
                .description(course.getDescription())
                .duration(course.getDuration())
                .teacher(course.getTeacher().getId())
                .status(course.getStatus().name())
                .build();
    }

    @Override
    public PageResponse<LessonResponse> getLessons(Integer courseId, Pageable pageable) {
        Page<Lesson> page = lessonRepository.findAllByCourseId(true,courseId,pageable);

        List<LessonResponse> item = page.getContent()
                .stream()
                .map(lesson -> LessonResponse.builder()
                        .id(lesson.getId())
                        .courseId(lesson.getCourse().getId())
                        .title(lesson.getTitle())
                        .contentUrl(lesson.getContentUrl())
                        .textContent(lesson.getTextContent())
                        .orderIndex(lesson.getOrderIndex())
                        .isPublished(lesson.getIsPublished())
                        .build()).toList();

        PaginationResponse pagination = PaginationResponse.builder()
                .currentPage(page.getNumber()+1)
                .pageSize(pageable.getPageSize())
                .totalPages(page.getTotalPages())
                .totalItems(page.getTotalElements())
                .build();

        return PageResponse.<LessonResponse>builder()
                .items(item)
                .pagination(pagination)
                .build();
    }

    @Override
    public PageResponse<CourseResponse> getTopCourses(Pageable pageable) {
        Page<Course> page = courseRepository.getTopCourses(pageable);

        List<CourseResponse> item = page.getContent()
                .stream()
                .map(c -> CourseResponse.builder()
                        .id(c.getId())
                        .title(c.getTitle())
                        .price(c.getPrice())
                        .description(c.getDescription())
                        .duration(c.getDuration())
                        .teacher(c.getTeacher().getId())
                        .status(c.getStatus().name())
                        .build()).toList();

        PaginationResponse pagination = PaginationResponse.builder()
                .currentPage(page.getNumber()+1)
                .pageSize(pageable.getPageSize())
                .totalPages(page.getTotalPages())
                .totalItems(page.getTotalElements())
                .build();

        return PageResponse.<CourseResponse>builder()
                .items(item)
                .pagination(pagination)
                .build();
    }

    @Override
    public StudentProgressResponse getStudentProgress(Integer studentId) {
        User user = userRepository.findById(studentId).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy user với id "+studentId));

        long totalCourse = enrollmentRepository.countByStudent_Id(studentId);
        long completedCouses = enrollmentRepository.countByStudent_IdAndStatus(studentId,EnrollmentStatus.COMPLETED);
        long inProgressCourses = enrollmentRepository.countByStudent_IdAndStatus(studentId,EnrollmentStatus.ENROLLED);

        List<Enrollment> enrollments = enrollmentRepository.findByStudent_Id(studentId);
        List<CourseProgressResponse> list = new ArrayList<>();

        for (Enrollment enrollment: enrollments){

            long completeLesson = lessonProgressRepository.countByEnrollment_IdAndIsCompleted(enrollment.getId(),true);
            long totalLesson = lessonRepository.countByCourse_IdAndIsPublished(enrollment.getCourse().getId(),true);

            list.add(CourseProgressResponse.builder()
                    .courseId(enrollment.getCourse().getId())
                    .courseName(enrollment.getCourse().getTitle())
                    .status(enrollment.getStatus())
                    .progressPercentage(enrollment.getProgressPercentage())
                    .completedLessons(completeLesson)
                    .totalLessons(totalLesson)
                    .build());

        }

        return StudentProgressResponse.builder()
                .studentId(user.getId())
                .studentName(user.getFullname())
                .totalCourses(totalCourse)
                .completedCourses(completedCouses)
                .inProgressCourses(inProgressCourses)
                .courses(list)
                .build();
    }

    @Override
    public TeacherCoursesOverviewResponse getTeacherCoursesOverview(Integer teacherId) {
        User user = userRepository.findById(teacherId).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy user với id "+teacherId));

        if (!user.getRole().equals(Role.TEACHER)){
            throw new ConflictException("User không phải là giáo viên");
        }

        long totalCourse = courseRepository.countByTeacher_Id(teacherId);
        long publishedCourses = courseRepository.countByTeacher_IdAndStatus(teacherId,CourseStatus.PUBLISHED);
        long draftCourses = courseRepository.countByTeacher_IdAndStatus(teacherId,CourseStatus.DRAFT);
        long totalStudents = enrollmentRepository.getTotalStudent(teacherId);

        List<Course> courses = courseRepository.findByTeacher_Id(teacherId);
        List<CourseOverviewResponse> list = new ArrayList<>();

        for (Course course : courses){

            long totalStudent = enrollmentRepository.countByCourse_Id(course.getId());
            long totalLesson = lessonRepository.countByCourse_IdAndIsPublished(course.getId(),true);

            list.add(CourseOverviewResponse.builder()
                    .courseId(course.getId())
                    .courseName(course.getTitle())
                    .status(course.getStatus())
                    .totalStudents(totalStudent)
                    .totalLessons(totalLesson)
                    .build());
        }

        return TeacherCoursesOverviewResponse.builder()
                .teacherId(user.getId())
                .teacherName(user.getFullname())
                .totalCourses(totalCourse)
                .publishedCourses(publishedCourses)
                .draftCourses(draftCourses)
                .totalStudents(totalStudents)
                .courses(list)
                .build();
    }
}
