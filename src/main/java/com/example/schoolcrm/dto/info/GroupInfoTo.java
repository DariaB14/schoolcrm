package com.example.schoolcrm.dto.info;

import com.example.schoolcrm.enums.Language;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupInfoTo {
    @NotNull
    Long id;

    @NotBlank
    String name;

    @NotNull
    Language language;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public String getLanguageDisplayName() {
        return language != null ? language.getDisplayName() : null;
    }

}
