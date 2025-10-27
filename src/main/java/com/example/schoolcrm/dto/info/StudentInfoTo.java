package com.example.schoolcrm.dto.info;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.*;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentInfoTo {
    @NotNull
    Long id;

    @NotBlank
    String firstName;

    @NotBlank
    String lastName;

    boolean isChild;

    @Nullable
    String parentName;

}
