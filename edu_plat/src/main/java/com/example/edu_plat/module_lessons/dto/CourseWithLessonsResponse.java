package com.example.edu_plat.module_lessons.dto;

import java.util.List;

public record CourseWithLessonsResponse(
    Long courseId,
    String courseTitle,
    List<LessonResponse> lessons // Используем ваш существующий LessonResponse
) {}
