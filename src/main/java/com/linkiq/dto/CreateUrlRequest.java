package com.linkiq.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;

public record CreateUrlRequest(
    @NotBlank(message = "Destination URL is required")
    String originalUrl,

    @Pattern(regexp = "^$|^[a-zA-Z0-9-_]{3,32}$", message = "Alias must be 3-32 alphanumeric characters")
    String customAlias,

    String title,
    LocalDate expiryDate,
    Integer maxClicks,
    String utmSource
) {}
