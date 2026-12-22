package bcu.sun_daniel_17.librarysystem.commands;

import bcu.sun_daniel_17.librarysystem.model.Book;
import bcu.sun_daniel_17.librarysystem.model.Library;
import bcu.sun_daniel_17.librarysystem.main.LibraryException;
import java.time.LocalDate;

/**
 * Command that adds a new book to the library.
 */
public class AddBook implements Command {

    private final String title;
    private final String author;
    private final String publicationYear;
    private final String publisher;

    /**
     * Create a new AddBook instance without a publisher.
     *
     * @param title the title of the new book
     * @param author the author of the new book
     * @param publicationYear the publication year of the new book
     */
    public AddBook(String title, String author, String publicationYear) {
        this(title, author, publicationYear, "");
    }

    /**
     * Create a new AddBook instance.
     *
     * @param title the title of the new book
     * @param author the author of the new book
     * @param publicationYear the publication year of the new book
     * @param publisher the publisher of the new book (may be empty)
     */
    public AddBook(String title, String author, String publicationYear, String publisher) {
        this.title = title;
        this.author = author;
        this.publicationYear = publicationYear;
        this.publisher = publisher;
    }

    /**
     * Create a new Book with a new unique id and add it to the library.
     *
     * @throws LibraryException if the title or author is empty, or a value
     *         cannot be saved in the storage
     */
    @Override
    public void execute(Library library, LocalDate currentDate) throws LibraryException {
        String cleanTitle = InputValidator.requireText(title, "Title");
        String cleanAuthor = InputValidator.requireText(author, "Author");
        String cleanYear = InputValidator.optionalText(publicationYear, "Publication year");
        String cleanPublisher = InputValidator.optionalText(publisher, "Publisher");

        Book book = new Book(library.getNextBookId(), cleanTitle, cleanAuthor, cleanYear, cleanPublisher);
        library.addBook(book);
        System.out.println("Book #" + book.getId() + " added.");
    }

    @Override
    public boolean changesState() {
        return true;
    }
}
