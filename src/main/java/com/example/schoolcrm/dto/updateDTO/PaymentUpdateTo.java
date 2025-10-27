package com.example.schoolcrm.dto.updateDTO;

import com.example.schoolcrm.dto.BaseTo;
import com.example.schoolcrm.enums.PaymentStatus;
import com.example.schoolcrm.enums.PaymentType;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true)
public class PaymentUpdateTo extends BaseTo {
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
    Long groupId;

    @NotBlank
    @Pattern(regexp = "\\d{4}-\\d{2}")
    String period;
}
