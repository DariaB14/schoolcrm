package com.example.schoolcrm.dto.readDTO;

import com.example.schoolcrm.dto.BaseTo;
import com.example.schoolcrm.dto.info.LessonScheduleTo;
import com.example.schoolcrm.dto.info.StudentInfoTo;
import com.example.schoolcrm.dto.info.TeacherInfoTo;
import com.example.schoolcrm.enums.Language;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.Collections;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Builder
public class GroupReadTo extends BaseTo {
    @NotBlank
    @Size(min = 2, max = 100)
    String name;

    @NotNull
    Language language;

    @NotNull
    Long teacherId;

    @Nullable
    private TeacherInfoTo teacher;

    boolean active;

    @Builder.Default
    private List<LessonScheduleTo> schedule = Collections.emptyList();

    @Builder.Default
    private List<StudentInfoTo> students = Collections.emptyList();

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public String getLanguageDisplayName() {
        return language != null ? language.getDisplayName() : null;
    }

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public Integer getCurrentStudentsCount() {
        return students != null ? students.size() : 0;
    }
}
