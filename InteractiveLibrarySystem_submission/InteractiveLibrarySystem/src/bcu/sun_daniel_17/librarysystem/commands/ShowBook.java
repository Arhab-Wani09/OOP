package bcu.sun_daniel_17.librarysystem.commands;

import bcu.sun_daniel_17.librarysystem.main.LibraryException;
import bcu.sun_daniel_17.librarysystem.model.Library;

import java.time.LocalDate;

/**
 * Command that shows the details of one book.
 */
public class ShowBook implements Command {

    private final int bookId;

    /**
     * Create a new ShowBook instance.
     *
     * @param bookId the id of the book whose details will be displayed
     */
    public ShowBook(int bookId) {
        this.bookId = bookId;
    }

    @Override
    public void execute(Library library, LocalDate currentDate) throws LibraryException {
        System.out.println(library.getBookByID(bookId).getDetailsLong());
    }
}
