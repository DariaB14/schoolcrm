package com.example.schoolcrm.dto.readDTO;

import com.example.schoolcrm.dto.BaseTo;
import com.example.schoolcrm.enums.LessonStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true)
public class LessonReadTo extends BaseTo {
    @NotNull
    Long groupId;

    @Nullable
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    String groupName;

    @NotNull
    LocalDate lessonDate;

    @NotNull
    LocalTime lessonTime;

    @NotNull
    @Min(30)
    Integer durationMinutes;

    @NotNull
    LessonStatus status;

    @Nullable
    String teacherName;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public String getStatusDisplayName() {
        return status != null ? status.getDisplayName() : null;
    }
}
