package dev.sushantshinde.jackson;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Enforces field-isolated strict boolean deserialization without changing global
 * Jackson ObjectMapper coercion rules.
 *
 * <p>Accepted tokens: native JSON {@code true}/{@code false}, and optional strict integers
 * {@code 1}/{@code 0}. String values such as {@code "true"}, {@code "1"}, or {@code ""}
 * raise {@link StrictBooleanFieldException} naming the offending field.
 */
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@JacksonAnnotationsInside
@JsonDeserialize(using = StrictBooleanDeserializer.class)
public @interface StrictBoolean {

  /** Fallback value returned when JSON value is explicitly {@code null}. */
  DefaultNullPolicy onNull() default DefaultNullPolicy.NULL;

  /** Whether integer {@code 1} and {@code 0} are accepted as boolean literals. */
  boolean allowZeroOne() default true;

  enum DefaultNullPolicy {
    NULL,
    TRUE,
    FALSE
  }
}
