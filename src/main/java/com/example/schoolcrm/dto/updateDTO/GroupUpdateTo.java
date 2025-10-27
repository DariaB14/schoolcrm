package com.example.schoolcrm.dto.updateDTO;

import com.example.schoolcrm.dto.BaseTo;
import com.example.schoolcrm.enums.Language;
import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true)
public class GroupUpdateTo extends BaseTo {
    @NotBlank
    @Size(min = 2, max = 100)
    String name;

    @NotNull
    Language language;

    @NotNull
    Long teacherId;
}