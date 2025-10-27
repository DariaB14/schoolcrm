package com.example.schoolcrm.dto.readDTO;

import com.example.schoolcrm.dto.BaseTo;
import com.example.schoolcrm.dto.info.GroupInfoTo;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentReadTo extends BaseTo {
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

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    boolean active;

    @Nullable
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    ParentReadTo parent;

    @Nullable
    Long parentId;

    @Builder.Default
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    List<GroupInfoTo> groups = Collections.emptyList();
}
