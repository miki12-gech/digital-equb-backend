package com.miki.digitalequb.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class JoinEqubRequest {
    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Equb Group ID is required")
    private Long equbGroupId;
}