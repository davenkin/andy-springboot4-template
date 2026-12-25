package com.company.andy.common.event.consume.infrastructure;

import java.lang.reflect.Type;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.support.converter.JacksonJsonMessageConverter;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

public class JsonNodeAwareJacksonJsonMessageConverter
    extends JacksonJsonMessageConverter {

  public JsonNodeAwareJacksonJsonMessageConverter(JsonMapper jsonMapper) {
    super(jsonMapper);
  }

  @Override
  protected Object extractAndConvertValue(
      ConsumerRecord<?, ?> record,
      Type type) {

    Object value = record.value();

    // Only customize JsonNode payloads.
    // Keep the original JacksonJsonMessageConverter behavior
    // for byte[], Bytes and String.
    if (!(value instanceof JsonNode jsonNode)) {
      return super.extractAndConvertValue(record, type);
    }

    // No target type: preserve JsonNode.
    if (type == null) {
      return jsonNode;
    }

    JsonMapper mapper = getJsonMapper();

    // Resolve the target type, including generic types.
    JavaType targetType = mapper.constructType(type);

    // Already compatible with the requested type.
    if (targetType.getRawClass().isAssignableFrom(value.getClass())) {
      return jsonNode;
    }

    // JsonNode -> target Java type.
    // Supports @JsonTypeInfo and @JsonSubTypes.
    return mapper.convertValue(jsonNode, targetType);
  }
}
