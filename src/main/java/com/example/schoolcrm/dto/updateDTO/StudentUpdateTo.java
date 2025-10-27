package com.example.schoolcrm.dto.updateDTO;

import com.example.schoolcrm.dto.BaseTo;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true)
public class StudentUpdateTo extends BaseTo {
    @NotBlank
    @Size(min = 2, max = 50)
    String firstName;

    @NotBlank
    @Size(min = 2, max = 50)
    String lastName;

    @NotNull
    LocalDate birthDate;

    @Email
    @Nullable
    String email;

    @Nullable
    String phone;

    boolean isChild;

    @Nullable
    Long parentId;
}
