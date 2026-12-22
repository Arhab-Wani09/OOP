package bcu.sun_daniel_17.librarysystem.commands;

import bcu.sun_daniel_17.librarysystem.main.LibraryException;
import bcu.sun_daniel_17.librarysystem.model.Library;

import java.time.LocalDate;

public interface Command {

    /**
     * The message to be shown to the user when the help command is given.
     */
    public static final String HELP_MESSAGE = "Commands:\n"
            + "\tlistbooks                       print all books*\n"
            + "\tlistpatrons                     print all patrons\n"
            + "\taddbook                         add a new book*\n"
            + "\taddpatron                       add a new patron\n"
            + "\tshowbook <bookId>               show book details\n"
            + "\tshowpatron <patronId>           show patron details\n"
            + "\tborrow <patronId> <bookId>      borrow a book\n"
            + "\trenew <patronId> <bookId>       renew a book\n"
            + "\treturn <patronId> <bookId>      return a book\n"
            + "\tdeletebook <bookId>             delete a book (soft delete)\n"
            + "\tdeletepatron <patronId>         delete a patron (soft delete)\n"
            + "\tloanhistory <patronId>          show the loan history of a patron\n"
            + "\tloadgui                         loads the GUI version of the app*\n"
            + "\thelp                            prints this help message*\n"
            + "\texit                            exits the program*";

    /**
     * The function that executes the Command given by the user. All classes
     * that implement the Command interface must provide an implementation of
     * this method.
     *
     * @param library the library the command works on
     * @param currentDate the current date (used e.g. to calculate due dates)
     * @throws LibraryException if the command cannot be executed
     */
    public void execute(Library library, LocalDate currentDate) throws LibraryException;

    /**
     * Tell whether this command modifies the library data. Commands that
     * change the state of the system override this to return true, so that
     * the data is saved after they run (and rolled back if saving fails).
     *
     * @return true if the command changes the library, false otherwise
     */
    public default boolean changesState() {
        return false;
    }

}
