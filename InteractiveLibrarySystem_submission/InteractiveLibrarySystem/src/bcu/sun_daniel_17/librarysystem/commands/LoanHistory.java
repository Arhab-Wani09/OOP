package bcu.sun_daniel_17.librarysystem.commands;

import bcu.sun_daniel_17.librarysystem.main.LibraryException;
import bcu.sun_daniel_17.librarysystem.model.Library;
import bcu.sun_daniel_17.librarysystem.model.Loan;
import bcu.sun_daniel_17.librarysystem.model.Patron;

import java.time.LocalDate;

/**
 * Command that prints every loan (current and returned) of a patron.
 */
public class LoanHistory implements Command {

    private final int patronId;

    /**
     * Create a new LoanHistory instance.
     *
     * @param patronId the id of the patron whose loan history is shown
     */
    public LoanHistory(int patronId) {
        this.patronId = patronId;
    }

    @Override
    public void execute(Library library, LocalDate currentDate) throws LibraryException {
        Patron patron = library.getPatronByID(patronId);
        System.out.println("Loan history of " + patron.getDetailsShort());
        for (Loan loan : patron.getLoanHistory()) {
            String returned = loan.isReturned() ? "returned " + loan.getReturnDate() : "not returned yet";
            System.out.println("  " + loan.getBook().getDetailsShort() + " | borrowed "
                    + loan.getStartDate() + " | due " + loan.getDueDate() + " | " + returned);
        }
        System.out.println(patron.getLoanHistory().size() + " loan(s)");
    }
}
