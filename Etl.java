import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Pattern;

/** Simple ETL: Extract a raw CSV, Transform (clean/validate/dedupe), Load a clean CSV. */
public class Etl {
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[\\w.-]+$");

    static String titleCase(String s) {
        StringBuilder sb = new StringBuilder();
        for (String w : s.trim().toLowerCase().split("\\s+")) {
            if (w.isEmpty()) continue;
            sb.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1)).append(' ');
        }
        return sb.toString().trim();
    }

    public static void main(String[] args) throws IOException {
        Path in = Paths.get(args.length > 0 ? args[0] : "raw_customers.csv");
        Path out = Paths.get(args.length > 1 ? args[1] : "clean_customers.csv");

        List<String> lines = Files.readAllLines(in);                       // EXTRACT
        List<String> clean = new ArrayList<>();
        clean.add("id,name,email,country,age");
        Set<String> seenEmails = new HashSet<>();
        int rejected = 0;

        for (String line : lines.subList(1, lines.size())) {               // TRANSFORM
            String[] c = line.split(",", -1);
            if (c.length < 5) { rejected++; continue; }
            String name = titleCase(c[1]);
            String email = c[2].trim().toLowerCase();
            String country = titleCase(c[3]);
            int age;
            try { age = Integer.parseInt(c[4].trim()); } catch (NumberFormatException e) { rejected++; continue; }
            if (name.isEmpty() || !EMAIL.matcher(email).matches() || !seenEmails.add(email)) { rejected++; continue; }
            clean.add(String.join(",", c[0].trim(), name, email, country, String.valueOf(age)));
        }

        Files.write(out, clean);                                           // LOAD
        System.out.printf("Read %d rows, kept %d, rejected %d -> %s%n",
                lines.size() - 1, clean.size() - 1, rejected, out);
    }
}
