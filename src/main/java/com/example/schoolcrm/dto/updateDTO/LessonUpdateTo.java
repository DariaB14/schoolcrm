package com.example.schoolcrm.dto.updateDTO;

import com.example.schoolcrm.dto.BaseTo;
import com.example.schoolcrm.enums.LessonStatus;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true)
public class LessonUpdateTo extends BaseTo {
    @NotNull
    Long groupId;

    @NotNull
    LocalDate lessonDate;

    @NotNull
    LocalTime lessonTime;

    @NotNull
    @Min(30)
    Integer durationMinutes;

    @NotNull
    LessonStatus status;
}
