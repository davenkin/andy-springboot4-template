# Project structure

## Context

When structure software projects, there are mainly two approaches:

- Structure by technical layers first: create technical layer packages first, such as `controller`, `service`,
  `infrastructure`, then put business objects into these layers.
- Structure by business first: create business packages first, then put technical layers inside these packages.

## Decision

We choose "**business first, technical layers second**" approach as the project structure, which means we organize the
code by business entities([AggregateRoot](https://martinfowler.com/bliki/DDD_Aggregate.html)) first, and then by
technical layers.

This approach is more intuitive and easier to understand, as it allows developers to focus on the business first.
Developers can easily get an overall idea of what this application does by a simple glimpse at the high level business
packages.

## Implementation

At the top level, there are two packages:

- `common`: contains all common code, such as Spring configuration, event infrastructure and database migration etc.
- `feature`: contains all domain feature code categorised by business entities

Keep the folder structure as flat as possible. The AggregateRoot is at the highest level under the
`feature` package, then followed by other technical layers.

The `1` in `(class:1)` and `(package:1)` indicates there can be only one class/package under the parent package, `(class:N)` for multiple.

### Package structure under `feature` package:

- **Feature name** (package:N): Example: `equipment`. Top level package for a feature, normally it's the name of the AggregateRoot in lowercase.
    - **api** (package:1): Contains API related classes, including Controller, Query, Response, CommandService, QueryService. It's further divided into three API planes: `Org API plane`, `Platform API plane` and `Device API plane`.
        - **org** (package:1): Contains all API related classes under `Org API plane`
            - **command** (package:1): Contains command related classes, "command" represents the "C"
              in [CQRS](https://microservices.io/patterns/data/cqrs.html).
                - **XxxCommandService** (class:N): Example: `EquipmentCommandService`. CommandService is the facade ApplicationService for sending commands to the application.
                - **XxxCommand** (class:N): Example: `UpdateEquipmentNameCommand`. Command classes which contain mutation data sent to the
                  application.
            - **query** (package:1): Contains query related classes, "query" represents the "Q"
              in [CQRS](https://microservices.io/patterns/data/cqrs.html).
                - **XxxQueryService** (class:N): Example: `EquipmentQueryService`. QueryService is the facade ApplicationService for querying data from the application.
                - **XxxQuery** (class:N): Example: `PageEquipmentsQuery`. Classes for sending query requests to the application.
                - **QXxx** (class:N): Example: `QDetailedEquipment`. Query response classes.
            - **XxxController** (class:1): Example: `EquipmentController`. A single Spring MVC controller for both "command" and "query".
        - **platform** (package:1): Contains all API related classes under `Platform API plane`
            - **command** (package:1): Contains command related classes, "command" represents the "C"
              in [CQRS](https://microservices.io/patterns/data/cqrs.html).
                - **PlatformXxxCommandService** (class:N): Example: `PlatformSystemSettingsCommandService`. CommandService is the facade ApplicationService for sending commands to the application.
                - **PlatformXxxCommand** (class:N): Example: `PlatformUpdateSystemBaseSettingsCommand`. Command classes which contain mutation data sent to the application.
            - **query** (package:1): Contains query related classes, "query" represents the "Q"
              in [CQRS](https://microservices.io/patterns/data/cqrs.html).
                - **PlatformXxxQueryService** (class:N): Example: `PlatformSystemSettingsQueryService`. QueryService is the facade ApplicationService for querying data from the application.
                - **PlatformXxxQuery** (class:N): Classes for sending query requests to the application.
                - **QPlatformXxx** (class:N): Example: `QPlatformSystemSettings`. Query response classes.
            - **PlatformXxxController** (class:1): Example: `PlatformDemoReservationController`. A single Spring MVC controller for both "command" and "query".
        - **device** (package:1): Contains all API related classes under `Device API plane`, follows the same structure as `org` and `platform` packages.
    - **domain** (package:1): Contains domain models for the feature, including AggregateRoot, DomainService, Repository, Factory, Runner etc.
        - **Xxx** (class:N): Example: `Equipment`. Domain objects such as AggregateRoots, Entities and ValueObjects.
        - **XxxRepository** (class:1): Example: `EquipmentRepository`. Repository for the AggregateRoot.
        - **XxxFactory** (class:1): Example: `EquipmentFactory`. Factory for creating the AggregateRoot.
        - **event** (package:1): Contains DomainEvents that are raised by the AggregateRoot.
            - **XxxEvent** (class:N): Example: `EquipmentCreatedEvent`. DomainEvents raised by the AggregateRoot.
        - **runner** (package:1): Contains various background runners related to the AggregateRoot.
            - **XxxRunner** (class:N): Example: `CountMaintenanceRecordsForEquipmentRunner`. Background runners.
        - **service** (package:1): Contains DomainServices related to the AggregateRoot.
            - **XxxDomainService**/**XxxService** (class:N): Example: `EquipmentDomainService`. DomainServices hold business logic that is not suitable to put inside the AggregateRoot.
    - **eventhandler** (package:1): Contains all the EventHandler classes.
        - **XxxEventHandler** (class:N): Example: `EquipmentNameUpdatedEventHandler`. EventHandler classes.
    - **infrastructure** (package:1): Contains infrastructure classes.
