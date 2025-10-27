package com.example.schoolcrm.dto.readDTO;

import com.example.schoolcrm.dto.BaseTo;
import com.example.schoolcrm.dto.info.GroupInfoTo;
import com.example.schoolcrm.enums.Language;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Builder
public class TeacherReadTo extends BaseTo {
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

    boolean active;

    @Builder.Default
    private List<GroupInfoTo> groups = Collections.emptyList();

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public String getLanguageDisplayName() {
        return language != null ? language.getDisplayName() : null;
    }

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public Integer getGroupCount() {
        return groups != null ? groups.size() : 0;
    }
}
