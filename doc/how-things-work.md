### How Micrometer context propagation works across threads ?

For observability, `ContextPropagatingTaskDecorator` handles the context propagation across threads,
in [TaskExecutorConfiguration](../src/main/java/com/company/andy/common/configuration/TaskExecutorConfiguration.java),
it's been configured as:

```java
@Bean
public TaskDecorator taskDecorator() {
    return new CompositeTaskDecorator(List.of(new ContextPropagatingTaskDecorator()));
}
```

The `ContextPropagatingTaskDecorator` handles the following scenarios:

- Logback MDC: this is achieved by registering `Slf4jThreadLocalAccessor` explicitly
  in [TaskExecutorConfiguration](../src/main/java/com/company/andy/common/configuration/TaskExecutorConfiguration.java):

```java
    public TaskExecutorConfiguration() {
    ContextRegistry.getInstance().registerThreadLocalAccessor(new Slf4jThreadLocalAccessor());
}
```

- Spring Security Context: this is achieved by `SecurityContextHolderThreadLocalAccessor`, which Spring Boot Security
  auto-configuration registers automatically.
- Micrometer Observation Context: this is achieved by Spring Boot Micrometer auto-configuration automatically.

### How Kafka messages are deserialized into Java objects ?

- Firstly the Kafka message is deserialized into `byte[]` at Kafka level, this is achieved by configuring
  `ByteArrayDeserializer`
  in [EventConfiguration](../src/main/java/com/company/andy/common/event/EventConfiguration.java):

```java
    @Bean
public DefaultKafkaConsumerFactoryCustomizer consumerFactoryCustomizer() {
    // Use ByteArrayDeserializer for Kafka level, then ByteArrayJacksonJsonMessageConverter will be used for deserializing to Java object, which is more flexible and can handle type information automatically.
    return consumerFactory -> consumerFactory.updateConfigs(Map.of(VALUE_DESERIALIZER_CLASS_CONFIG, ByteArrayDeserializer.class));
}
```

- Then the `byte[]` is deserialized into Java objects by `ByteArrayJacksonJsonMessageConverter`, which is configured
  in [EventConfiguration](../src/main/java/com/company/andy/common/event/EventConfiguration.java):

```java
    @Bean
RecordMessageConverter recordMessageConverter(JsonMapper jsonMapper) {
    // ByteArrayJacksonJsonMessageConverter will convert byte[] into Java object at specified as parameters in @KafkaListener annotated methods
    return new ByteArrayJacksonJsonMessageConverter(jsonMapper);
}
```

- `ByteArrayJacksonJsonMessageConverter` can automatically get the desitination Java type from the parameter type of the method
  annotated with `@KafkaListener`, and then deserialize the `byte[]` into that Java type accordingly.
- There is no need to specify the type information in the Kafka message header such as `__TypeId__`.