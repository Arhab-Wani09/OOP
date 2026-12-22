package bcu.sun_daniel_17.librarysystem.commands;

import bcu.sun_daniel_17.librarysystem.main.LibraryException;
import bcu.sun_daniel_17.librarysystem.model.Book;
import bcu.sun_daniel_17.librarysystem.model.Library;
import bcu.sun_daniel_17.librarysystem.model.Patron;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Command that returns a borrowed book to the library.
 */
public class ReturnBook implements Command {

    private final int patronId;
    private final int bookId;

    /**
     * Create a new ReturnBook instance.
     *
     * @param patronId the id of the patron that has borrowed the book
     * @param bookId the id of the book to be returned
     */
    public ReturnBook(int patronId, int bookId) {
        this.patronId = patronId;
        this.bookId = bookId;
    }

    /**
     * Return a book that is on loan back to the library. If the current date
     * is after the due date, the number of overdue days is displayed.
     *
     * @throws LibraryException if the patron or book does not exist, or the
     *         book is not on loan to that patron
     */
    @Override
    public void execute(Library library, LocalDate currentDate) throws LibraryException {
        Patron patron = library.getPatronByID(patronId);
        Book book = library.getBookByID(bookId);

        LocalDate dueDate = book.getDueDate();
        patron.returnBook(book, currentDate);
        System.out.println(book.getDetailsShort() + " has been returned.");

        if (dueDate != null && currentDate.isAfter(dueDate)) {
            long daysOverdue = ChronoUnit.DAYS.between(dueDate, currentDate);
            System.out.println("The book is overdue by " + daysOverdue + " day(s).");
        }
    }

    @Override
    public boolean changesState() {
        return true;
    }
}
