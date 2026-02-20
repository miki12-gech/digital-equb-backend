package com.miki.digitalequb.dto;

import com.miki.digitalequb.entity.EqubType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class EqubCreateRequest {

    @NotBlank(message = "Equb name is required")
    private String name;

    private String description;

    @NotNull(message = "Amount is required")
    @Min(value = 100, message = "Minimum amount is 100 Birr")
    private Double amountPerRound;

    @NotNull(message = "Max members is required")
    @Min(value = 2, message = "At least 2 members required")
    private Integer maxMembers;

    @NotNull(message = "Equb type is required")
    private EqubType equbType; // WEEKLY, MONTHLY...

    private LocalDate startDate;

    @NotNull(message = "Creator User ID is required")
    private Long createdByUserId; // ማን እንደፈጠረው ለማወቅ
}
