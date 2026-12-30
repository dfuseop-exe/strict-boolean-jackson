# strict-boolean-jackson

Field-isolated, zero-allocation Jackson `StdDeserializer` for strict boolean validation in Spring Boot / JVM APIs.

## Why

By default, Jackson coerces strings such as `"true"`, `"false"`, or `""` into booleans or throws generic `HttpMessageNotReadableException` payloads that hide which property failed. Flipping global `ObjectMapper` coercion flags risks breaking unrelated services.

`@StrictBoolean` isolates strict checking to annotated fields only:

- Accepts native JSON `true` / `false` (returns cached `Boolean.TRUE` / `Boolean.FALSE` singletons — **0 bytes** heap allocation on the hot path)
- Optionally accepts strict integer `1` / `0` (`allowZeroOne = true` by default)
- Supports explicit `null` fallbacks (`NULL`, `TRUE`, `FALSE`)
- Throws `StrictBooleanFieldException` containing the exact property name for actionable HTTP `400` responses

## Usage

```java
public record UpdateRequest(
    @StrictBoolean(onNull = StrictBoolean.DefaultNullPolicy.FALSE)
    Boolean restrictChangeOrder
) {}
```

## Run Tests

```bash
mvn -B test
```

> Note: This standalone public sample was scaffolded in a Node-only environment; run `mvn -B test` locally or via GitHub Actions before tagging a release or linking it publicly.

## License

MIT — see [LICENSE](LICENSE).
