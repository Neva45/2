package com.example.edu_plat.module_lessons.repository;

import com.example.edu_plat.module_lessons.model.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LessonRepository extends JpaRepository<Lesson, Long> {
    List<Lesson> findByCourseId(Long courseId);
    List<Lesson> findByCourseIdIn(List<Long> courseIds);
}
