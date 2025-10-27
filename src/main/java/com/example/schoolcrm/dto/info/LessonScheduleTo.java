package com.example.schoolcrm.dto.info;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.Locale;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LessonScheduleTo {
    @NotNull
    DayOfWeek dayOfWeek;

    @NotNull
    LocalTime startTime;

    @NotNull
    LocalTime endTime;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public String getDayOfWeekDisplayName() {
        return dayOfWeek != null ?
                dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault()) : null;
    }

}
