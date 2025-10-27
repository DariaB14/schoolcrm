package com.example.schoolcrm.dto.updateDTO;

import com.example.schoolcrm.dto.BaseTo;
import com.example.schoolcrm.enums.Language;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true)
public class TeacherUpdateTo extends BaseTo {
    @NotBlank
    @Size(min = 2, max = 50)
    String firstName;

    @NotBlank
    @Size(min = 2, max = 50)
    String lastName;

    @Email
    @Nullable
    String email;

    @Nullable
    String phone;

    @NotNull
    Language language;

    @NotNull
    @DecimalMin("0.0")
    BigDecimal hourlyRate;
}
