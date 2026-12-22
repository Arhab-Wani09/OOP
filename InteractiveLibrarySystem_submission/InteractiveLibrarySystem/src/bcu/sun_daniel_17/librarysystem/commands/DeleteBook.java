package bcu.sun_daniel_17.librarysystem.commands;

import bcu.sun_daniel_17.librarysystem.main.LibraryException;
import bcu.sun_daniel_17.librarysystem.model.Book;
import bcu.sun_daniel_17.librarysystem.model.Library;

import java.time.LocalDate;

/**
 * Command that soft deletes a book: the book stays in the text file but is
 * flagged as deleted and is no longer shown.
 */
public class DeleteBook implements Command {

    private final int bookId;

    /**
     * Create a new DeleteBook instance.
     *
     * @param bookId the id of the book to be deleted
     */
    public DeleteBook(int bookId) {
        this.bookId = bookId;
    }

    /**
     * Mark the book as deleted. Only books that are not on loan can be
     * deleted.
     *
     * @param library the library that holds the book
     * @param currentDate the current date (not used)
     * @throws LibraryException if the book does not exist or is on loan
     */
    @Override
    public void execute(Library library, LocalDate currentDate) throws LibraryException {
        Book book = library.getBookByID(bookId);
        if (book.isOnLoan()) {
            throw new LibraryException(book.getDetailsShort() + " is on loan and cannot be deleted.");
        }
        book.setDeleted(true);
        System.out.println(book.getDetailsShort() + " has been deleted.");
    }

    @Override
    public boolean changesState() {
        return true;
    }
}
