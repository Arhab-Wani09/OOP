package bcu.sun_daniel_17.librarysystem.commands;

import bcu.sun_daniel_17.librarysystem.main.LibraryException;
import bcu.sun_daniel_17.librarysystem.model.Library;
import bcu.sun_daniel_17.librarysystem.model.Patron;

import java.time.LocalDate;

/**
 * Command that soft deletes a patron: the patron stays in the text file but
 * is flagged as deleted and is no longer shown.
 */
public class DeletePatron implements Command {

    private final int patronId;

    /**
     * Create a new DeletePatron instance.
     *
     * @param patronId the id of the patron to be deleted
     */
    public DeletePatron(int patronId) {
        this.patronId = patronId;
    }

    /**
     * Mark the patron as deleted. Only patrons with no books on loan can be
     * deleted.
     *
     * @param library the library that holds the patron
     * @param currentDate the current date (not used)
     * @throws LibraryException if the patron does not exist or has books on loan
     */
    @Override
    public void execute(Library library, LocalDate currentDate) throws LibraryException {
        Patron patron = library.getPatronByID(patronId);
        if (!patron.getBooks().isEmpty()) {
            throw new LibraryException(patron.getDetailsShort() + " has books on loan and cannot be deleted.");
        }
        patron.setDeleted(true);
        System.out.println(patron.getDetailsShort() + " has been deleted.");
    }

    @Override
    public boolean changesState() {
        return true;
    }
}
