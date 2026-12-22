package bcu.sun_daniel_17.librarysystem.commands;

import bcu.sun_daniel_17.librarysystem.main.LibraryException;
import bcu.sun_daniel_17.librarysystem.model.Library;

import java.time.LocalDate;

/**
 * Command that shows the details of one patron, including the books they
 * have borrowed.
 */
public class ShowPatron implements Command {

    private final int patronId;

    /**
     * Create a new ShowPatron instance.
     *
     * @param patronId the id of the patron whose details will be displayed
     */
    public ShowPatron(int patronId) {
        this.patronId = patronId;
    }

    @Override
    public void execute(Library library, LocalDate currentDate) throws LibraryException {
        System.out.println(library.getPatronByID(patronId).getDetailsLong());
    }
}
