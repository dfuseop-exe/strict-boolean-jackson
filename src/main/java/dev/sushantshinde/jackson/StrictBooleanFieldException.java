package dev.sushantshinde.jackson;

import com.fasterxml.jackson.core.JsonProcessingException;

/**
 * Field-specific deserialization error preserving the exact JSON property name
 * so API exception handlers can return actionable HTTP 400 responses.
 */
public final class StrictBooleanFieldException extends JsonProcessingException {

  private final String fieldName;

  public StrictBooleanFieldException(String fieldName, String reason) {
    super("Invalid boolean value for field '" + fieldName + "': " + reason);
    this.fieldName = fieldName;
  }

  public String getFieldName() {
    return fieldName;
  }
}
