package bcu.sun_daniel_17.librarysystem.test;

import static org.junit.Assert.*;

import bcu.sun_daniel_17.librarysystem.main.LibraryException;
import bcu.sun_daniel_17.librarysystem.model.Book;
import bcu.sun_daniel_17.librarysystem.model.Loan;
import bcu.sun_daniel_17.librarysystem.model.Patron;
import java.time.LocalDate;
import org.junit.Test;

/** Unit tests for the Patron class (including the new email property). */
public class PatronTest {

    private static final LocalDate START = LocalDate.of(2027, 1, 1);
    private static final LocalDate DUE = LocalDate.of(2027, 1, 8);

    @Test
    public void testThreeArgumentConstructorHasEmptyEmail() {
        Patron patron = new Patron(1, "Ada", "0711");
        assertEquals("", patron.getEmail());
    }

    @Test
    public void testEmailIsStored() {
        Patron patron = new Patron(1, "Ada", "0711", "ada@example.com");
        assertEquals("ada@example.com", patron.getEmail());
    }

    @Test
    public void testNullEmailBecomesEmpty() {
        Patron patron = new Patron(1, "Ada", "0711", null);
        assertEquals("", patron.getEmail());
        patron.setEmail(null);
        assertEquals("", patron.getEmail());
    }

    @Test
    public void testSetEmail() {
        Patron patron = new Patron(1, "Ada", "0711");
        patron.setEmail("new@example.com");
        assertEquals("new@example.com", patron.getEmail());
    }

    @Test
    public void testDetailsLongShowsEmailAndBooks() throws LibraryException {
        Patron patron = new Patron(1, "Ada", "0711", "ada@example.com");
        patron.borrowBook(new Book(5, "Dune", "Frank Herbert", "1965"), START, DUE);
        String details = patron.getDetailsLong();
        assertTrue(details.contains("Email: ada@example.com"));
        assertTrue(details.contains("Books on loan: 1"));
        assertTrue(details.contains("Book #5 - Dune"));
    }

    @Test
    public void testBorrowCreatesLoanAndUpdatesBookAndPatron() throws LibraryException {
        Patron patron = new Patron(1, "Ada", "0711");
        Book book = new Book(5, "Dune", "Frank Herbert", "1965");
        patron.borrowBook(book, START, DUE);

        assertTrue(book.isOnLoan());
        Loan loan = book.getLoan();
        assertSame(patron, loan.getPatron());
        assertSame(book, loan.getBook());
        assertEquals(START, loan.getStartDate());
        assertEquals(DUE, loan.getDueDate());
        assertTrue(patron.getBooks().contains(book));
    }

    @Test(expected = LibraryException.class)
    public void testBorrowBookAlreadyOnLoanFails() throws LibraryException {
        Book book = new Book(5, "Dune", "Frank Herbert", "1965");
        new Patron(1, "Ada", "0711").borrowBook(book, START, DUE);
        new Patron(2, "Bob", "0722").borrowBook(book, START, DUE);
    }

    @Test
    public void testReturnMakesBookAvailableAndKeepsHistory() throws LibraryException {
        Patron patron = new Patron(1, "Ada", "0711");
        Book book = new Book(5, "Dune", "Frank Herbert", "1965");
        patron.borrowBook(book, START, DUE);
        patron.returnBook(book, LocalDate.of(2027, 1, 5));

        assertFalse(book.isOnLoan());
        assertEquals("Available", book.getStatus());
        assertFalse(patron.getBooks().contains(book));
        assertEquals(1, patron.getLoanHistory().size());
        assertTrue(patron.getLoanHistory().get(0).isReturned());
        assertEquals(LocalDate.of(2027, 1, 5), patron.getLoanHistory().get(0).getReturnDate());
    }

    @Test(expected = LibraryException.class)
    public void testReturnBookNotBorrowedFails() throws LibraryException {
        new Patron(1, "Ada", "0711").returnBook(new Book(5, "Dune", "Frank Herbert", "1965"), START);
    }

    @Test
    public void testRenewChangesDueDate() throws LibraryException {
        Patron patron = new Patron(1, "Ada", "0711");
        Book book = new Book(5, "Dune", "Frank Herbert", "1965");
        patron.borrowBook(book, START, DUE);
        patron.renewBook(book, LocalDate.of(2027, 1, 15));
        assertEquals(LocalDate.of(2027, 1, 15), book.getDueDate());
    }

    @Test(expected = LibraryException.class)
    public void testRenewBookNotBorrowedFails() throws LibraryException {
        new Patron(1, "Ada", "0711").renewBook(new Book(5, "Dune", "Frank Herbert", "1965"), DUE);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testBooksListIsUnmodifiable() {
        new Patron(1, "Ada", "0711").getBooks().add(new Book(5, "Dune", "Frank Herbert", "1965"));
    }

    @Test
    public void testSoftDeleteFlag() {
        Patron patron = new Patron(1, "Ada", "0711");
        assertFalse(patron.isDeleted());
        patron.setDeleted(true);
        assertTrue(patron.isDeleted());
    }
}
