import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Library {
    private final Map<String, Book> books = new LinkedHashMap<String, Book>();

    public boolean addBook(Book book) {
        if (book == null || books.containsKey(book.getIsbn())) {
            return false;
        }
        books.put(book.getIsbn(), book);
        return true;
    }

    public Book findBook(String isbn) {
        return books.get(isbn);
    }

    public List<Book> getAllBooks() {
        return Collections.unmodifiableList(new ArrayList<Book>(books.values()));
    }

    public boolean borrowBook(String isbn) {
        Book book = findBook(isbn);
        if (book == null || !book.isAvailable()) {
            return false;
        }
        book.borrow();
        return true;
    }

    public boolean returnBook(String isbn) {
        Book book = findBook(isbn);
        if (book == null || book.isAvailable()) {
            return false;
        }
        book.giveBack();
        return true;
    }
}
