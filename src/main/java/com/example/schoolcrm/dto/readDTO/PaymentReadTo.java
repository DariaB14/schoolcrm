package com.example.schoolcrm.dto.readDTO;

import com.example.schoolcrm.dto.BaseTo;
import com.example.schoolcrm.enums.PaymentStatus;
import com.example.schoolcrm.enums.PaymentType;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentReadTo extends BaseTo {
    @NotNull
    @DecimalMin("0.0")
    BigDecimal amount;

    @Nullable
    LocalDateTime paymentDate;

    @NotNull
    PaymentType paymentType;

    @NotNull
    PaymentStatus status;

    @Nullable
    @Size(max = 500)
    String description;

    @NotNull
    Long studentId;

    @Nullable
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    String studentName;

    @Nullable
    Long groupId;

    @Nullable
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    String groupName;

    @NotBlank
    @Pattern(regexp = "\\d{4}-\\d{2}")
    String period;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public String getPaymentTypeDisplayName() {
        return paymentType != null ? paymentType.getDisplayName() : null;
    }

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public String getStatusDisplayName() {
        return status != null ? status.getDisplayName() : null;
    }
}
