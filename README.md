# avaje-jsonb 3.17: a bad number ends the parse

Up to 3.16 a custom adapter for `int`/`Integer` could catch a value that is not a number, note the
problem and carry on, so one pass reports every bad property. From 3.17 the builder refuses such an
adapter and the generated adapter reads the number straight off the reader, so the first bad number
throws out of `fromJson` and nothing after it is read.

Run it against either version (with a Gradle wrapper or a local `gradle`):

    gradle -q run showGenerated -Pjsonb=3.16
    gradle -q run showGenerated -Pjsonb=3.17

`run` parses `{"quantity": "many", "boxes": "few", "note": "leave at the door"}` into
`Order(int quantity, Integer boxes, String note)`; `showGenerated` prints the three read lines of the
generated `OrderJsonAdapter`.

| | 3.16 | 3.17 |
|---|---|---|
| `Jsonb.builder().add(int.class, …)` | registered | `IllegalArgumentException`: Custom adapters are not supported for direct scalar type 'int' |
| `fromJson` | reads to the end, `Order[quantity=0, boxes=0, note=leave at the door]`, two problems collected | `JsonDataException` at `"many"`, nothing collected |
| generated read of `quantity` | `pintJsonAdapter.fromJson(reader)` | `reader.readInt()` |
| generated read of `boxes` | `integerJsonAdapter.fromJson(reader)` | `reader.isNullValue() ? null : reader.readInt()` |
