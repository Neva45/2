package com.example.edu_plat.module_lessons.controller;

import com.example.edu_plat.module_catalog.dto.CourseResponse;
import com.example.edu_plat.module_catalog.service.CourseService;
import com.example.edu_plat.module_lessons.model.Lesson;
import com.example.edu_plat.module_lessons.repository.LessonRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/test-n-plus-one")
public class CourseLessonsController {

    private final CourseService courseService; // Теперь доступен!
    private final LessonRepository lessonRepository;

    public CourseLessonsController(CourseService courseService, LessonRepository lessonRepository) {
        this.courseService = courseService;
        this.lessonRepository = lessonRepository;
    }

    // Простой локальный DTO для уроков, чтобы не зависеть от полей LessonResponse
    public record SimpleLessonDto(Long id, String title) {}

    // DTO для ответа
    public record CourseWithLessons(Long courseId, String title, List<SimpleLessonDto> lessons) {}

    // ==========================================
    // 1. ПЛОХОЙ ВАРИАНТ (Проблема N+1)
    // ==========================================
    @GetMapping("/naive")
    public List<CourseWithLessons> getNaive() {
        List<CourseResponse> courses = courseService.getAllCourses();

        return courses.stream().map(course -> {
            // N запросов: для каждого курса отдельно идем в БД за уроками
            List<Lesson> lessons = lessonRepository.findByCourseId(course.getId());
            
            List<SimpleLessonDto> lessonDtos = lessons.stream()
                    .map(l -> new SimpleLessonDto(l.getId(), l.getTitle())) 
                    .toList();

            return new CourseWithLessons(course.getId(), course.getTitle(), lessonDtos);
        }).toList();
    }

    // ==========================================
    // 2. ХОРОШИЙ ВАРИАНТ (Решение N+1)
    // ==========================================
    @GetMapping("/optimized")
    public List<CourseWithLessons> getOptimized() {
        List<CourseResponse> courses = courseService.getAllCourses();
        
        List<Long> courseIds = courses.stream().map(CourseResponse::getId).toList();

        // 2-й запрос: достаем ВСЕ уроки разом
        List<Lesson> allLessons = lessonRepository.findByCourseIdIn(courseIds);

        // Группируем уроки по courseId в памяти
        Map<Long, List<SimpleLessonDto>> lessonsByCourseId = allLessons.stream()
                .collect(Collectors.groupingBy(
                        Lesson::getCourseId,
                        Collectors.mapping(l -> new SimpleLessonDto(l.getId(), l.getTitle()), Collectors.toList())
                ));

        return courses.stream()
                .map(course -> new CourseWithLessons(
                        course.getId(),
                        course.getTitle(),
                        lessonsByCourseId.getOrDefault(course.getId(), List.of())
                )).toList();
    }
}