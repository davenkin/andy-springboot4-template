package com.company.andy.feature.demoreservation.api.platform;

import com.company.andy.common.configuration.profile.EnableOnlyForLocal;
import com.company.andy.common.model.actor.PlatformActor;
import com.company.andy.common.utils.PagedResponse;
import com.company.andy.feature.demoreservation.api.platform.query.PlatformDemoReservationQueryService;
import com.company.andy.feature.demoreservation.api.platform.query.PlatformPageDemoReservationsQuery;
import com.company.andy.feature.demoreservation.api.platform.query.QPlatformPagedDemoReservation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Controllers should be thin and delegate to CommandService and QueryService.
// Here PlatformDemoReservationController belongs to the Platform API plane and should be prefixed with "Platform".

@EnableOnlyForLocal
@Tag(name = "DemoReservationController", description = "Demo reservation APIs for Platform API plane")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/platform/demo-reservations")
public class PlatformDemoReservationController {
    private final PlatformDemoReservationQueryService platformDemoReservationQueryService;

    @Operation(summary = "Query demo reservations")
    @PostMapping("/paged")
    public PagedResponse<QPlatformPagedDemoReservation> pageDemoReservations(@RequestBody @Valid PlatformPageDemoReservationsQuery query,
                                                                             @AuthenticationPrincipal @NotNull PlatformActor platformActor) {
        return this.platformDemoReservationQueryService.pageDemoReservations(query, platformActor);
    }
}
