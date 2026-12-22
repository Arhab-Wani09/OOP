package bcu.sun_daniel_17.librarysystem.commands;

import bcu.sun_daniel_17.librarysystem.main.LibraryException;
import bcu.sun_daniel_17.librarysystem.model.Book;
import bcu.sun_daniel_17.librarysystem.model.Library;
import bcu.sun_daniel_17.librarysystem.model.Patron;

import java.time.LocalDate;

/**
 * Command that lends a book to a patron.
 */
public class BorrowBook implements Command {

    private final int patronId;
    private final int bookId;

    /**
     * Create a new BorrowBook instance.
     *
     * @param patronId the id of the patron that will borrow the book
     * @param bookId the id of the book that will be borrowed
     */
    public BorrowBook(int patronId, int bookId) {
        this.patronId = patronId;
        this.bookId = bookId;
    }

    /**
     * Lend a book to a patron. The due date is the current date plus the
     * library's loan period.
     *
     * @throws LibraryException if the patron or book does not exist, the
     *         book is already on loan, or the patron has reached the limit
     *         of books they can borrow
     */
    @Override
    public void execute(Library library, LocalDate currentDate) throws LibraryException {
        Patron patron = library.getPatronByID(patronId);
        Book book = library.getBookByID(bookId);

        if (patron.getBooks().size() >= library.getMaxBooksPerPatron()) {
            throw new LibraryException(patron.getName() + " has already borrowed the maximum of "
                    + library.getMaxBooksPerPatron() + " book(s).");
        }

        LocalDate dueDate = currentDate.plusDays(library.getLoanPeriod());
        patron.borrowBook(book, currentDate, dueDate);
        System.out.println(book.getDetailsShort() + " has been borrowed by " + patron.getName()
                + ". Due date: " + dueDate);
    }

    @Override
    public boolean changesState() {
        return true;
    }
}
