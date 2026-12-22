package bcu.sun_daniel_17.librarysystem.commands;

import bcu.sun_daniel_17.librarysystem.main.LibraryException;
import bcu.sun_daniel_17.librarysystem.model.Library;
import bcu.sun_daniel_17.librarysystem.model.Patron;

import java.time.LocalDate;

/**
 * Command that adds a new patron to the library.
 */
public class AddPatron implements Command {

    private final String name;
    private final String phone;
    private final String email;

    /**
     * Create a new AddPatron instance without an email address.
     *
     * @param name the name of the new patron
     * @param phone the phone number of the new patron
     */
    public AddPatron(String name, String phone) {
        this(name, phone, "");
    }

    /**
     * Create a new AddPatron instance.
     *
     * @param name the name of the new patron
     * @param phone the phone number of the new patron
     * @param email the email address of the new patron (may be empty)
     */
    public AddPatron(String name, String phone, String email) {
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    /**
     * Create a new Patron with a new unique id and add it to the library.
     *
     * @throws LibraryException if the name or phone is empty, the email is
     *         not valid, or a value cannot be saved in the storage
     */
    @Override
    public void execute(Library library, LocalDate currentDate) throws LibraryException {
        String cleanName = InputValidator.requireText(name, "Name");
        String cleanPhone = InputValidator.requireText(phone, "Phone");
        String cleanEmail = InputValidator.optionalText(email, "Email");
        if (!cleanEmail.isEmpty() && !cleanEmail.contains("@")) {
            throw new LibraryException("Email must contain an '@'.");
        }

        Patron patron = new Patron(library.getNextPatronId(), cleanName, cleanPhone, cleanEmail);
        library.addPatron(patron);
        System.out.println("Patron #" + patron.getId() + " added.");
    }

    @Override
    public boolean changesState() {
        return true;
    }
}
