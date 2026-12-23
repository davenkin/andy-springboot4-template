package com.company.andy.feature.demoreservation.api.platform.query;

import com.company.andy.common.utils.PageQuery;
import com.fasterxml.jackson.annotation.JsonCreator;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import static lombok.AccessLevel.PRIVATE;

// All pagination queries should extends from PageQuery.
// Here PlatformPageDemoReservationsQuery belongs to the Platform API plane and should be prefixed with "Platform".

@Getter
@SuperBuilder
@NoArgsConstructor(access = PRIVATE, onConstructor_ = @JsonCreator)
public class PlatformPageDemoReservationsQuery extends PageQuery {
  @Schema(description = "Search text")
  @Size(max = 50)
  private String search;
}

