package com.example.schoolcrm.dto.info;

import com.example.schoolcrm.enums.Language;
import jakarta.validation.constraints.*;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherInfoTo {
    @NotNull
    Long id;

    @NotBlank
    String firstName;

    @NotBlank
    String lastName;

    @NotNull
    Language language;

}
