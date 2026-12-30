package dev.sushantshinde.jackson;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.deser.ContextualDeserializer;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import java.io.IOException;

/**
 * Field-isolated, zero-allocation Jackson deserializer returning cached
 * {@link Boolean#TRUE} / {@link Boolean#FALSE} singletons on the hot path.
 */
public final class StrictBooleanDeserializer extends StdDeserializer<Boolean>
    implements ContextualDeserializer {

  private final Boolean nullFallback;
  private final boolean allowZeroOne;
  private final String configuredFieldName;

  public StrictBooleanDeserializer() {
    this(null, true, null);
  }

  public StrictBooleanDeserializer(
      Boolean nullFallback, boolean allowZeroOne, String configuredFieldName) {
    super(Boolean.class);
    this.nullFallback = nullFallback;
    this.allowZeroOne = allowZeroOne;
    this.configuredFieldName = configuredFieldName;
  }

  @Override
  public JsonDeserializer<?> createContextual(
      DeserializationContext ctx, BeanProperty property) {
    if (property == null) {
      return this;
    }
    StrictBoolean ann = property.getAnnotation(StrictBoolean.class);
    if (ann == null) {
      ann = property.getContextAnnotation(StrictBoolean.class);
    }
    if (ann == null) {
      return new StrictBooleanDeserializer(null, true, property.getName());
    }
    Boolean fallback =
        switch (ann.onNull()) {
          case TRUE -> Boolean.TRUE;
          case FALSE -> Boolean.FALSE;
          case NULL -> null;
        };
    return new StrictBooleanDeserializer(fallback, ann.allowZeroOne(), property.getName());
  }

  @Override
  public Boolean deserialize(JsonParser p, DeserializationContext ctx) throws IOException {
    JsonToken token = p.currentToken();
    if (token == JsonToken.VALUE_TRUE) {
      return Boolean.TRUE;
    }
    if (token == JsonToken.VALUE_FALSE) {
      return Boolean.FALSE;
    }
    if (token == JsonToken.VALUE_NULL) {
      return nullFallback;
    }
    if (allowZeroOne && token == JsonToken.VALUE_NUMBER_INT) {
      int v = p.getIntValue();
      if (v == 1) {
        return Boolean.TRUE;
      }
      if (v == 0) {
        return Boolean.FALSE;
      }
    }
    String field =
        configuredFieldName != null
            ? configuredFieldName
            : (p.currentName() != null ? p.currentName() : "<unknown>");
    String expected = allowZeroOne ? "true/false or integer 1/0" : "native JSON true/false";
    throw new StrictBooleanFieldException(field, "expected " + expected + " but got " + token);
  }

  @Override
  public Boolean getNullValue(DeserializationContext ctx) {
    return nullFallback;
  }
}
