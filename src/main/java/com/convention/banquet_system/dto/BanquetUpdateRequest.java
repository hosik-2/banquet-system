package com.convention.banquet_system.dto;

import com.convention.banquet_system.domain.Venue;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class BanquetUpdateRequest {

    @NotBlank
    @Size(max = 255)
    private String banquetName;

    @NotNull
    private LocalDate banquetDate;

    @NotNull
    private LocalTime startTime;

    @NotNull
    private LocalTime endTime;

    @Positive
    private Long inChargeId;

    @NotNull
    private Venue venue;

    @PositiveOrZero
    private Integer guarantee;

    @NotNull
    private Long version;

}
