package repro;

import io.avaje.json.JsonAdapter;
import io.avaje.json.JsonReader;
import io.avaje.json.JsonWriter;

import java.util.List;

/**
 * Reads a number that arrives as text. A value that is not a number is written down as a problem
 * and read as 0, so the rest of the object is still read and every problem is reported at once.
 */
final class LenientInt implements JsonAdapter<Integer> {

    private final List<String> problems;

    LenientInt(List<String> problems) {
        this.problems = problems;
    }

    @Override
    public Integer fromJson(JsonReader reader) {
        String text = reader.readString();
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            problems.add("'" + text + "' is not a number");
            return 0;
        }
    }

    @Override
    public void toJson(JsonWriter writer, Integer value) {
        writer.value(value);
    }
}
