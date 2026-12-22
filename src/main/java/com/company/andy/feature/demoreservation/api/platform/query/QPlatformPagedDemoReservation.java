package com.company.andy.feature.demoreservation.api.platform.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.Instant;

// Query response object's name should be prefixed with "Q".
// Here QPlatformPagedDemoReservation belongs to the Platform API plane and should be prefixed with "QPlatform".

@Builder
@Schema(description = "Paged demo reservation")
public record QPlatformPagedDemoReservation(
        @Schema(description = "ID of the demo reservation")
        String id,
        @Schema(description = "Mobile number of the demo reservation")
        String mobileNumber,
        @Schema(description = "Create time of the demo reservation")
        Instant createdAt) {
}
