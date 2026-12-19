package repro;

import io.avaje.jsonb.Json;

/** Three properties; the two numbers arrive as text and may be wrong. */
@Json
public record Order(int quantity, Integer boxes, String note) {
}
