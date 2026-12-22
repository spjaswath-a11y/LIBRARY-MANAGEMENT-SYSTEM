import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class LibraryFileStorage {
    private static final String HEADER = "isbn,title,author,available";
    private final Path filePath;

    public LibraryFileStorage(String fileName) {
        this.filePath = Paths.get(fileName);
    }

    public List<Book> loadBooks() throws IOException {
        List<Book> books = new ArrayList<Book>();
        if (!Files.exists(filePath)) {
            return books;
        }

        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
        if (lines.isEmpty()) {
            return books;
        }
        if (!HEADER.equals(lines.get(0))) {
            throw new IOException("Unexpected CSV header in " + filePath);
        }

        Set<String> seenIsbns = new HashSet<String>();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.trim().isEmpty()) {
                continue;
            }
            try {
                List<String> fields = parseCsvLine(line);
                if (fields.size() != 4) {
                    throw new IllegalArgumentException("Expected four fields.");
                }
                if (!"true".equals(fields.get(3)) && !"false".equals(fields.get(3))) {
                    throw new IllegalArgumentException("Availability must be true or false.");
                }

                Book book = new Book(fields.get(0), fields.get(1), fields.get(2),
                        Boolean.parseBoolean(fields.get(3)));
                if (!seenIsbns.add(book.getIsbn())) {
                    throw new IllegalArgumentException("Duplicate ISBN: " + book.getIsbn());
                }
                books.add(book);
            } catch (IllegalArgumentException ex) {
                throw new IOException("Invalid data at line " + (i + 1) + " in " + filePath
                        + ": " + ex.getMessage(), ex);
            }
        }
        return books;
    }

    public void saveBooks(List<Book> books) throws IOException {
        Path parent = filePath.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        List<String> lines = new ArrayList<String>();
        lines.add(HEADER);
        for (Book book : books) {
            lines.add(csvField(book.getIsbn()) + ","
                    + csvField(book.getTitle()) + ","
                    + csvField(book.getAuthor()) + ","
                    + book.isAvailable());
        }
        Files.write(filePath, lines, StandardCharsets.UTF_8);
    }

    private static String csvField(String value) {
        String escaped = value.replace("\"", "\"\"");
        if (escaped.indexOf(',') >= 0 || escaped.indexOf('"') >= 0) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }

    private static List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<String>();
        StringBuilder field = new StringBuilder();
        boolean insideQuotes = false;
        boolean closedQuote = false;

        for (int i = 0; i < line.length(); i++) {
            char current = line.charAt(i);
            if (insideQuotes) {
                if (current == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        field.append('"');
                        i++;
                    } else {
                        insideQuotes = false;
                        closedQuote = true;
                    }
                } else {
                    field.append(current);
                }
            } else if (current == ',') {
                fields.add(field.toString());
                field.setLength(0);
                closedQuote = false;
            } else if (current == '"' && field.length() == 0 && !closedQuote) {
                insideQuotes = true;
            } else if (closedQuote) {
                throw new IllegalArgumentException("Unexpected character after a quoted field.");
            } else {
                field.append(current);
            }
        }

        if (insideQuotes) {
            throw new IllegalArgumentException("Unclosed quoted field.");
        }
        fields.add(field.toString());
        return fields;
    }
}
