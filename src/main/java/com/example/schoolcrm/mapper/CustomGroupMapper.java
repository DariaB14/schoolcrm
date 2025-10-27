package com.example.schoolcrm.mapper;

import com.example.schoolcrm.dto.info.LessonScheduleTo;
import com.example.schoolcrm.entity.Lesson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class CustomGroupMapper {

    @Autowired
    private GroupMapper groupMapper;

    public List<LessonScheduleTo> toLessonScheduleToList(List<Lesson> lessons) {
        if (lessons == null) return Collections.emptyList();

        return lessons.stream()
                .map(lesson -> new LessonScheduleTo(
                        lesson.getDate().getDayOfWeek(),
                        lesson.getTime(),
                        lesson.getTime().plusMinutes(lesson.getDurationMinutes())
                ))
                .distinct()
                .collect(Collectors.toList());
    }
}
