package repro;

import io.avaje.jsonb.Jsonb;

import java.util.ArrayList;
import java.util.List;

/**
 * Two bad numbers followed by a good string. With a custom int adapter the whole object is read
 * and both problems are collected (jsonb 3.16). From 3.17 the adapter is refused and the generated
 * code reads the number itself, so the first bad number ends the parse.
 */
public final class Main {

    private static final String JSON = """
            {"quantity": "many", "boxes": "few", "note": "leave at the door"}""";

    public static void main(String[] args) {
        System.out.println("avaje-jsonb " + Jsonb.class.getPackage().getImplementationVersion());
        System.out.println("input: " + JSON);

        List<String> problems = new ArrayList<>();
        Jsonb jsonb;
        try {
            jsonb = Jsonb.builder()
                    .add(int.class, new LenientInt(problems))
                    .add(Integer.class, new LenientInt(problems))
                    .build();
            System.out.println("1. custom int adapter: registered");
        } catch (IllegalArgumentException e) {
            System.out.println("1. custom int adapter: REFUSED, " + e.getMessage());
            jsonb = Jsonb.builder().build();
        }

        try {
            Order order = jsonb.type(Order.class).fromJson(JSON);
            System.out.println("2. parse: read to the end, " + order);
            System.out.println("   problems collected: " + problems);
        } catch (RuntimeException e) {
            System.out.println("2. parse: STOPPED, " + e.getClass().getName() + ": " + e.getMessage());
            System.out.println("   problems collected: " + problems);
        }
    }
}
