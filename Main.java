import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final String DATA_FILE = "library-books.csv";

    public static void main(String[] args) {
        LibraryFileStorage storage = new LibraryFileStorage(DATA_FILE);
        Library library = new Library();

        try {
            for (Book book : storage.loadBooks()) {
                if (!library.addBook(book)) {
                    throw new IOException("Duplicate ISBN found: " + book.getIsbn());
                }
            }
        } catch (IOException ex) {
            System.err.println("Could not load the library data: " + ex.getMessage());
            return;
        }

        System.out.println("Library Management System");
        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                printMenu();
                String choice = prompt(scanner, "Choose an option: ");
                switch (choice) {
                    case "1":
                        addBook(scanner, library, storage);
                        break;
                    case "2":
                        listBooks(library);
                        break;
                    case "3":
                        changeBookStatus(scanner, library, storage, true);
                        break;
                    case "4":
                        changeBookStatus(scanner, library, storage, false);
                        break;
                    case "5":
                        running = false;
                        break;
                    default:
                        System.out.println("Please choose a number from 1 to 5.");
                }
            }
        }
        System.out.println("Goodbye.");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1. Add a book");
        System.out.println("2. List all books");
        System.out.println("3. Borrow a book");
        System.out.println("4. Return a book");
        System.out.println("5. Exit");
    }

    private static void addBook(Scanner scanner, Library library, LibraryFileStorage storage) {
        try {
            String isbn = prompt(scanner, "ISBN: ");
            String title = prompt(scanner, "Title: ");
            String author = prompt(scanner, "Author: ");
            Book book = new Book(isbn, title, author, true);
            if (!library.addBook(book)) {
                System.out.println("A book with that ISBN already exists.");
                return;
            }
            save(library, storage);
        } catch (IllegalArgumentException ex) {
            System.out.println("Invalid book: " + ex.getMessage());
        }
    }

    private static void listBooks(Library library) {
        List<Book> books = library.getAllBooks();
        if (books.isEmpty()) {
            System.out.println("No books in the library yet.");
            return;
        }

        System.out.printf("%-18s %-30s %-25s %s%n", "ISBN", "TITLE", "AUTHOR", "STATUS");
        for (Book book : books) {
            String status = book.isAvailable() ? "Available" : "Borrowed";
            System.out.printf("%-18s %-30s %-25s %s%n",
                    book.getIsbn(), book.getTitle(), book.getAuthor(), status);
        }
    }

    private static void changeBookStatus(Scanner scanner, Library library,
            LibraryFileStorage storage, boolean borrowing) {
        String isbn = prompt(scanner, "ISBN: ");
        boolean changed = borrowing ? library.borrowBook(isbn) : library.returnBook(isbn);
        if (!changed) {
            System.out.println("Book not found or its status does not allow this action.");
            return;
        }
        save(library, storage);
    }

    private static void save(Library library, LibraryFileStorage storage) {
        try {
            storage.saveBooks(library.getAllBooks());
            System.out.println("Library data saved.");
        } catch (IOException ex) {
            System.err.println("Could not save library data: " + ex.getMessage());
        }
    }

    private static String prompt(Scanner scanner, String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }
}
