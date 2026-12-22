package com.company.andy.feature.demoreservation.api.org;

import com.company.andy.common.configuration.profile.EnableOnlyForLocal;
import com.company.andy.common.utils.ResponseId;
import com.company.andy.feature.demoreservation.api.org.command.CreateDemoReservationCommand;
import com.company.andy.feature.demoreservation.api.org.command.DemoReservationCommandService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.HttpStatus.CREATED;

// Controllers should be thin and delegate to CommandService and QueryService.

@EnableOnlyForLocal
@Tag(name = "DemoReservationController", description = "Demo reservation APIs")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/demo-reservations")
public class DemoReservationController {
    private final DemoReservationCommandService demoReservationCommandService;

    // This API is for anonymous access
    @PostMapping
    @ResponseStatus(CREATED)
    @Operation(summary = "Create a demo reservation")
    public ResponseId createDemoReservation(
            @RequestBody @Valid CreateDemoReservationCommand command) {
        return new ResponseId(this.demoReservationCommandService.createDemoReservation(command));
    }

}
