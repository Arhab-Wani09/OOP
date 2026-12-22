package bcu.sun_daniel_17.librarysystem.commands;

import bcu.sun_daniel_17.librarysystem.main.LibraryException;
import bcu.sun_daniel_17.librarysystem.model.Library;
import bcu.sun_daniel_17.librarysystem.model.Patron;

import java.time.LocalDate;
import java.util.List;

/**
 * Command that prints all patrons (deleted patrons are not shown).
 */
public class ListPatrons implements Command {

    @Override
    public void execute(Library library, LocalDate currentDate) throws LibraryException {
        List<Patron> patrons = library.getPatrons();
        for (Patron patron : patrons) {
            System.out.println(patron.getDetailsShort() + " - " + patron.getPhone()
                    + " - " + patron.getBooks().size() + " book(s) on loan");
        }
        System.out.println(patrons.size() + " patron(s)");
    }
}
