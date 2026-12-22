package bcu.sun_daniel_17.librarysystem.commands;

import bcu.sun_daniel_17.librarysystem.main.LibraryException;
import bcu.sun_daniel_17.librarysystem.model.Book;
import bcu.sun_daniel_17.librarysystem.model.Library;
import bcu.sun_daniel_17.librarysystem.model.Patron;

import java.time.LocalDate;

/**
 * Command that renews the loan of a book.
 */
public class RenewBook implements Command {

    private final int patronId;
    private final int bookId;

    /**
     * Create a new RenewBook instance.
     *
     * @param patronId the id of the patron that has borrowed the book
     * @param bookId the id of the book whose due date will be renewed
     */
    public RenewBook(int patronId, int bookId) {
        this.patronId = patronId;
        this.bookId = bookId;
    }

    /**
     * Renew the due date of a book that is on loan. The new due date is the
     * current due date plus the library's loan period.
     *
     * @throws LibraryException if the patron or book does not exist, or the
     *         book is not on loan to that patron
     */
    @Override
    public void execute(Library library, LocalDate currentDate) throws LibraryException {
        Patron patron = library.getPatronByID(patronId);
        Book book = library.getBookByID(bookId);

        if (!patron.getBooks().contains(book)) {
            throw new LibraryException(book.getDetailsShort() + " is not on loan to " + patron.getName() + ".");
        }

        LocalDate newDueDate = book.getDueDate().plusDays(library.getLoanPeriod());
        patron.renewBook(book, newDueDate);
        System.out.println(book.getDetailsShort() + " has been renewed. New due date: " + newDueDate);
    }

    @Override
    public boolean changesState() {
        return true;
    }
}
