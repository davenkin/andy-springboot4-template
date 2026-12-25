# Distinguish various types of services

## Context

In programming, `Service` is a term that is abused. In order to distinguish various types of services, we should
categorize them based on their responsibilities and usage scenarios.

## Decision

We categorize services into below types:

- **ApplicationService**: They represent use cases. ApplicationService on its own should not contain business logic but
  orchestrate domain logic and coordinate between different domain services and repositories. In this project, we
  further categorize ApplicationService into `CommandService` and `QueryService`, which are used for command and query
  respectively.
    - **CommandService**: They handle operations that change the state of the system and should be named as
      `XxxCommandService`, such as `EquipmentCommandService`.
    - **QueryService**: They handle operations that retrieve data from the system and should be named as
      `XxxQueryService`, such as `EquipmentQueryService`.

- **DomainService**: They contain domain logic that is not naturally part of an AggregateRoot. They should be named as
  `XxxDomainService` or just `XxxService`, such as `EquipmentDomainService`. `DomainService` should be put under
  `domain/service` package.
