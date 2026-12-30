package dev.sushantshinde.jackson;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class StrictBooleanDeserializerTest {

  private final ObjectMapper mapper = new ObjectMapper();

  static final class FlagPayload {
    @StrictBoolean public Boolean restrictChangeOrder;

    @StrictBoolean(onNull = StrictBoolean.DefaultNullPolicy.FALSE)
    public Boolean notifyCustomer;

    @StrictBoolean(allowZeroOne = false)
    public Boolean strictOnly;

    public Boolean standardJacksonField;
  }

  @Test
  void acceptsNativeBooleansAndReturnsCachedSingletons() throws Exception {
    FlagPayload p =
        mapper.readValue(
            """
            {"restrictChangeOrder": true, "notifyCustomer": false, "strictOnly": true}
            """,
            FlagPayload.class);
    assertSame(Boolean.TRUE, p.restrictChangeOrder);
    assertSame(Boolean.FALSE, p.notifyCustomer);
    assertSame(Boolean.TRUE, p.strictOnly);
  }

  @Test
  void acceptsStrictZeroAndOneWhenEnabled() throws Exception {
    FlagPayload p =
        mapper.readValue(
            """
            {"restrictChangeOrder": 1, "notifyCustomer": 0}
            """,
            FlagPayload.class);
    assertSame(Boolean.TRUE, p.restrictChangeOrder);
    assertSame(Boolean.FALSE, p.notifyCustomer);
  }

  @Test
  void appliesConfiguredNullFallback() throws Exception {
    FlagPayload p =
        mapper.readValue(
            """
            {"restrictChangeOrder": null, "notifyCustomer": null}
            """,
            FlagPayload.class);
    assertNull(p.restrictChangeOrder);
    assertSame(Boolean.FALSE, p.notifyCustomer);
  }

  @ParameterizedTest
  @ValueSource(strings = {"\"true\"", "\"false\"", "\"1\"", "\"0\"", "\"\"", "\"abc\"", "2", "1.0", "{}"})
  void rejectsInvalidTokensWithFieldSpecificError(String badLiteral) {
    String json = "{\"restrictChangeOrder\": " + badLiteral + "}";
    StrictBooleanFieldException ex =
        assertThrows(
            StrictBooleanFieldException.class, () -> mapper.readValue(json, FlagPayload.class));
    assertEquals("restrictChangeOrder", ex.getFieldName());
    assertTrue(ex.getMessage().contains("restrictChangeOrder"));
  }

  @Test
  void rejectsZeroOneWhenDisabled() {
    StrictBooleanFieldException ex =
        assertThrows(
            StrictBooleanFieldException.class,
            () -> mapper.readValue("{\"strictOnly\": 1}", FlagPayload.class));
    assertEquals("strictOnly", ex.getFieldName());
  }

  @Test
  void doesNotAlterGlobalObjectMapperCoercion() throws Exception {
    FlagPayload p = mapper.readValue("{\"standardJacksonField\": \"true\"}", FlagPayload.class);
    assertTrue(p.standardJacksonField);
    FlagPayload p2 = mapper.readValue("{\"standardJacksonField\": \"false\"}", FlagPayload.class);
    assertFalse(p2.standardJacksonField);
  }
}
