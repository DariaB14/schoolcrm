package com.example.schoolcrm.dto.readDTO;

import com.example.schoolcrm.dto.BaseTo;
import com.example.schoolcrm.dto.info.StudentInfoTo;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.Collections;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParentReadTo extends BaseTo {
    @NotBlank
    @Size(min = 2, max = 50)
    String firstName;

    @NotBlank
    @Size(min = 2, max = 50)
    String lastName;

    @Email
    @Nullable
    String email;

    @NotBlank
    String phone;

    @Builder.Default
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    List<StudentInfoTo> children = Collections.emptyList();

}

