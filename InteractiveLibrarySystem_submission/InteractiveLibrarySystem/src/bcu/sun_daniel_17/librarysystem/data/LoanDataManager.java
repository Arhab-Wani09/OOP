package bcu.sun_daniel_17.librarysystem.data;

import bcu.sun_daniel_17.librarysystem.main.LibraryException;
import bcu.sun_daniel_17.librarysystem.model.Book;
import bcu.sun_daniel_17.librarysystem.model.Library;
import bcu.sun_daniel_17.librarysystem.model.Loan;
import bcu.sun_daniel_17.librarysystem.model.Patron;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Loads and stores the loans (the current ones and the returned ones, which
 * form the loan history). Line format:
 * patronId::bookId::startDate::dueDate::returnDate::
 * where returnDate is empty while the book is still on loan.
 * Books and patrons must be loaded before the loans.
 */
public class LoanDataManager implements DataManager {

    public final String RESOURCE = "./resources/data/loans.txt";

    @Override
    public void loadData(Library library) throws IOException, LibraryException {
        try (Scanner sc = new Scanner(new File(RESOURCE))) {
            int line_idx = 1;
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                if (line.trim().isEmpty()) {
                    line_idx++;
                    continue;
                }
                String[] properties = line.split(SEPARATOR, -1);
                if (properties.length < 4) {
                    throw new LibraryException("Invalid loan data on line " + line_idx);
                }
                try {
                    int patronId = Integer.parseInt(properties[0]);
                    int bookId = Integer.parseInt(properties[1]);
                    LocalDate startDate = LocalDate.parse(properties[2]);
                    LocalDate dueDate = LocalDate.parse(properties[3]);
                    boolean returned = properties.length > 4 && !properties[4].isEmpty();

                    Patron patron = library.findPatronIncludingDeleted(patronId);
                    Book book = library.findBookIncludingDeleted(bookId);

                    Loan loan = new Loan(patron, book, startDate, dueDate);
                    patron.addLoanToHistory(loan);
                    if (returned) {
                        loan.setReturnDate(LocalDate.parse(properties[4]));
                    } else {
                        book.setLoan(loan);
                        patron.addBook(book);
                    }
                } catch (NumberFormatException | DateTimeParseException ex) {
                    throw new LibraryException("Unable to parse loan on line " + line_idx
                        + "\nError: " + ex);
                } catch (LibraryException ex) {
                    throw new LibraryException("Invalid loan on line " + line_idx + ": " + ex.getMessage());
                }
                line_idx++;
            }
        }
    }

    @Override
    public void storeData(Library library) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(RESOURCE))) {
            for (Patron patron : library.getAllPatrons()) {
                for (Loan loan : patron.getLoanHistory()) {
                    out.print(patron.getId() + SEPARATOR);
                    out.print(loan.getBook().getId() + SEPARATOR);
                    out.print(loan.getStartDate() + SEPARATOR);
                    out.print(loan.getDueDate() + SEPARATOR);
                    out.print((loan.isReturned() ? loan.getReturnDate().toString() : "") + SEPARATOR);
                    out.println();
                }
            }
        }
    }

}
