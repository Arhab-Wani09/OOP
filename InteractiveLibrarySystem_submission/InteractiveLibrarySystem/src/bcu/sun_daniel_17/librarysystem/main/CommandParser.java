package bcu.sun_daniel_17.librarysystem.main;

import bcu.sun_daniel_17.librarysystem.commands.AddBook;
import bcu.sun_daniel_17.librarysystem.commands.AddPatron;
import bcu.sun_daniel_17.librarysystem.commands.BorrowBook;
import bcu.sun_daniel_17.librarysystem.commands.Command;
import bcu.sun_daniel_17.librarysystem.commands.DeleteBook;
import bcu.sun_daniel_17.librarysystem.commands.DeletePatron;
import bcu.sun_daniel_17.librarysystem.commands.Help;
import bcu.sun_daniel_17.librarysystem.commands.ListBooks;
import bcu.sun_daniel_17.librarysystem.commands.ListPatrons;
import bcu.sun_daniel_17.librarysystem.commands.LoadGUI;
import bcu.sun_daniel_17.librarysystem.commands.LoanHistory;
import bcu.sun_daniel_17.librarysystem.commands.RenewBook;
import bcu.sun_daniel_17.librarysystem.commands.ReturnBook;
import bcu.sun_daniel_17.librarysystem.commands.ShowBook;
import bcu.sun_daniel_17.librarysystem.commands.ShowPatron;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class CommandParser {

    /** The single reader of the keyboard, shared by Main and the parser. */
    public static final BufferedReader INPUT = new BufferedReader(new InputStreamReader(System.in));

    /**
     * Get the user input as String and return the corresponding
     * implementation of the Command interface based on that input.
     *
     * @param line the command given by the user as String
     * @return the appropriate implementation of the Command interface
     * @throws IOException if something goes wrong when reading additional input
     * @throws LibraryException if the command given by the user is not valid
     */
    public static Command parse(String line) throws IOException, LibraryException {
        try {
            String[] parts = line.trim().split("\\s+");
            String cmd = parts[0];

            if (parts.length == 1) {
                if (cmd.equals("addbook")) {
                    String title = prompt("Title: ");
                    String author = prompt("Author: ");
                    String publicationYear = prompt("Publication Year: ");
                    String publisher = prompt("Publisher: ");
                    return new AddBook(title, author, publicationYear, publisher);
                } else if (cmd.equals("addpatron")) {
                    String name = prompt("Name: ");
                    String phone = prompt("Phone: ");
                    String email = prompt("Email: ");
                    return new AddPatron(name, phone, email);
                } else if (cmd.equals("loadgui")) {
                    return new LoadGUI();
                } else if (cmd.equals("listbooks")) {
                    return new ListBooks();
                } else if (cmd.equals("listpatrons")) {
                    return new ListPatrons();
                } else if (cmd.equals("help")) {
                    return new Help();
                }
            } else if (parts.length == 2) {
                int id = Integer.parseInt(parts[1]);

                if (cmd.equals("showbook")) {
                    return new ShowBook(id);
                } else if (cmd.equals("showpatron")) {
                    return new ShowPatron(id);
                } else if (cmd.equals("deletebook")) {
                    return new DeleteBook(id);
                } else if (cmd.equals("deletepatron")) {
                    return new DeletePatron(id);
                } else if (cmd.equals("loanhistory")) {
                    return new LoanHistory(id);
                }
            } else if (parts.length == 3) {
                int patronID = Integer.parseInt(parts[1]);
                int bookID = Integer.parseInt(parts[2]);

                if (cmd.equals("borrow")) {
                    return new BorrowBook(patronID, bookID);
                } else if (cmd.equals("renew")) {
                    return new RenewBook(patronID, bookID);
                } else if (cmd.equals("return")) {
                    return new ReturnBook(patronID, bookID);
                }
            }
        } catch (NumberFormatException ex) {
            throw new LibraryException("Invalid command: the IDs must be whole numbers.");
        }

        throw new LibraryException("Invalid command.");
    }

    // shows a prompt and reads one line of input (an empty text if the input ended)
    private static String prompt(String message) throws IOException {
        System.out.print(message);
        String answer = INPUT.readLine();
        return (answer == null) ? "" : answer;
    }
}
