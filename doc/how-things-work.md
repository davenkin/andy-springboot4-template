
### How Micrometer context propagation works across threads
For observability, `ContextPropagatingTaskDecorator` handles the context propagation across threads, in [TaskExecutorConfiguration](../src/main/java/com/company/andy/common/configuration/TaskExecutorConfiguration.java), it's been configured as:
```java
@Bean
public TaskDecorator taskDecorator() {
  return new CompositeTaskDecorator(List.of(new ContextPropagatingTaskDecorator()));
}
```

The `ContextPropagatingTaskDecorator` handles the following scenarios:
- Logback MDC: this is achieved by registering `Slf4jThreadLocalAccessor` explicitly in [TaskExecutorConfiguration](../src/main/java/com/company/andy/common/configuration/TaskExecutorConfiguration.java):
```java
    public TaskExecutorConfiguration() {
        ContextRegistry.getInstance().registerThreadLocalAccessor(new Slf4jThreadLocalAccessor());
    }
```
  - Spring Security Context: this is achieved by `SecurityContextHolderThreadLocalAccessor`, which Spring Boot Security auto-configuration registers automatically.
  - Micrometer Observation Context: this is achieved by Spring Boot Micrometer auto-configuration automatically.
