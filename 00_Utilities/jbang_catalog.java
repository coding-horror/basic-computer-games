///usr/bin/env jbang "$0" "$@" ; exit $?
//DEPS com.fasterxml.jackson.core:jackson-databind:2.17.2

import com.fasterxml.jackson.core.util.DefaultIndenter;
import com.fasterxml.jackson.core.util.DefaultPrettyPrinter;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

/**
 * Adds missing Java games to jbang-catalog.json. Existing aliases are kept as-is,
 * so hand edits (descriptions, chosen version) survive. Output is sorted by script-ref.
 *
 * Usage (from repo root): jbang 00_Utilities/jbang_catalog.java [--check]
 *   --check  exit 1 if the catalog is out of date (for CI), don't write
 */
public class jbang_catalog {
    static final Path CATALOG = Path.of("jbang-catalog.json");
    static final ObjectMapper JSON = new ObjectMapper();

    public static void main(String[] args) throws IOException {
        boolean check = List.of(args).contains("--check");
        ObjectNode old = Files.exists(CATALOG) ? (ObjectNode) JSON.readTree(CATALOG.toFile()) : JSON.createObjectNode();
        ObjectNode aliases = old.has("aliases") ? (ObjectNode) old.get("aliases") : JSON.createObjectNode();

        aliases.properties().forEach(e -> {
            if (!Files.exists(Path.of(e.getValue().path("script-ref").asText())))
                System.err.println("WARN " + e.getKey() + ": script-ref no longer exists");
        });

        List<Path> games;
        try (var s = Files.list(Path.of("."))) {
            games = s.filter(p -> p.getFileName().toString().matches("\\d\\d_.*"))
                    .filter(p -> Files.isDirectory(p.resolve("java"))).sorted().toList();
        }
        for (Path game : games) {
            String dir = game.getFileName().toString();
            boolean known = aliases.properties().stream()
                    .anyMatch(e -> e.getValue().path("script-ref").asText().startsWith(dir + "/"));
            if (!known) addGame(aliases, dir);
        }

        // rebuild sorted by script-ref so output is deterministic
        ObjectNode sorted = JSON.createObjectNode();
        aliases.properties().stream()
                .sorted(Comparator.comparing(e -> e.getValue().path("script-ref").asText()))
                .forEach(e -> sorted.set(e.getKey(), e.getValue()));
        old.set("aliases", sorted);

        var indent = new DefaultIndenter("  ", "\n");
        String out = JSON.writer(new DefaultPrettyPrinter().withObjectIndenter(indent).withArrayIndenter(indent))
                .writeValueAsString(old).replace("\" : ", "\": ") + "\n";
        String current = Files.exists(CATALOG) ? Files.readString(CATALOG) : "";
        if (out.equals(current)) { System.out.println("jbang-catalog.json is up to date"); return; }
        if (check) { System.err.println("jbang-catalog.json is out of date; run jbang 00_Utilities/jbang_catalog.java"); System.exit(1); }
        Files.writeString(CATALOG, out);
        System.out.println("Updated jbang-catalog.json");
    }

    static void addGame(ObjectNode aliases, String dir) throws IOException {
        List<Path> javaFiles;
        try (var s = Files.walk(Path.of(dir, "java"))) {
            javaFiles = s.filter(p -> p.toString().endsWith(".java"))
                    .filter(p -> !p.toString().contains("/test/")).sorted().toList();
        }
        if (javaFiles.isEmpty()) return; // README-only placeholder, nothing to add yet
        String name = dir.substring(3).toLowerCase();
        if (!name.matches("[a-z][a-z0-9_-]*")) {
            System.err.println("SKIP " + dir + ": '" + name + "' is not a valid alias name, add it by hand");
            return;
        }
        List<Path> mains = javaFiles.stream().filter(jbang_catalog::hasMain).toList();
        if (mains.isEmpty()) { System.err.println("SKIP " + dir + ": no main method found"); return; }
        Path main = mains.get(0);
        if (mains.size() > 1)
            System.err.println("WARN " + dir + ": several mains " + mains + ", picked " + main + "; edit the catalog if wrong");

        ObjectNode alias = aliases.putObject(name);
        alias.put("script-ref", main.toString());
        alias.put("description", description(Path.of(dir, "README.md")));
        var sources = alias.putArray("sources");
        javaFiles.stream().filter(p -> !p.equals(main) && main.getParent().equals(p.getParent()))
                .forEach(p -> sources.add(p.toString()));
        if (sources.isEmpty()) alias.remove("sources");
        System.out.println("ADD  " + name + " -> " + main);
    }

    static boolean hasMain(Path p) {
        try { return Files.readString(p).matches("(?s).*static\\s+void\\s+main\\s*\\(.*"); }
        catch (IOException e) { throw new RuntimeException(e); }
    }

    /** First sentence of the first prose line in the README, cut to fit `jbang catalog list`. */
    static String description(Path readme) throws IOException {
        if (!Files.exists(readme)) return "";
        // only the intro above the first '---'; below it are links and porting notes
        String line = Files.readAllLines(readme).stream().map(String::strip)
                .takeWhile(l -> !l.startsWith("---") && !l.startsWith("As published"))
                .filter(l -> !l.isEmpty() && !l.matches("^[#\\-\\[|`>*].*") && !l.matches("^(As published|Downloaded|Original source|Conversion to|http).*"))
                .findFirst().orElse("");
        String s = line.split("(?<=[.!?])\\s")[0].replaceAll("[_*]", "");
        if (s.length() <= 70) return s;
        return s.substring(0, s.lastIndexOf(' ', 67)) + "...";
    }
}
