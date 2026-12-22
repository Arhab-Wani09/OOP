package bcu.sun_daniel_17.librarysystem.test;

import static org.junit.Assert.*;

import bcu.sun_daniel_17.librarysystem.commands.*;
import bcu.sun_daniel_17.librarysystem.main.LibraryException;
import bcu.sun_daniel_17.librarysystem.model.Book;
import bcu.sun_daniel_17.librarysystem.model.Library;
import bcu.sun_daniel_17.librarysystem.model.Patron;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDate;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/** Unit tests for the commands (they run on a Library in memory, no files are used). */
public class CommandsTest {

    private static final LocalDate TODAY = LocalDate.of(2027, 1, 1);

    private Library library;
    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream output;

    @Before
    public void setUp() {
        library = new Library();
        library.addBook(new Book(1, "Book One", "Author", "2001"));
        library.addBook(new Book(2, "Book Two", "Author", "2002"));
        library.addBook(new Book(3, "Book Three", "Author", "2003"));
        library.addPatron(new Patron(1, "Ada", "0711"));
        library.addPatron(new Patron(2, "Bob", "0722"));
        output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
    }

    @After
    public void tearDown() {
        System.setOut(originalOut);
    }

    @Test
    public void testAddBookCreatesNextIdWithPublisher() throws LibraryException {
        new AddBook("Dune", "Frank Herbert", "1965", "Chilton Books").execute(library, TODAY);
        Book book = library.getBookByID(4);
        assertEquals("Dune", book.getTitle());
        assertEquals("Chilton Books", book.getPublisher());
    }

    @Test(expected = LibraryException.class)
    public void testAddBookWithEmptyTitleFails() throws LibraryException {
        new AddBook("  ", "Frank Herbert", "1965", "").execute(library, TODAY);
    }

    @Test(expected = LibraryException.class)
    public void testAddBookWithSeparatorFails() throws LibraryException {
        new AddBook("Bad::Title", "Frank Herbert", "1965", "").execute(library, TODAY);
    }

    @Test
    public void testAddPatronCreatesNextIdWithEmail() throws LibraryException {
        new AddPatron("Cy", "0733", "cy@example.com").execute(library, TODAY);
        assertEquals("cy@example.com", library.getPatronByID(3).getEmail());
    }

    @Test(expected = LibraryException.class)
    public void testAddPatronWithInvalidEmailFails() throws LibraryException {
        new AddPatron("Cy", "0733", "not-an-email").execute(library, TODAY);
    }

    @Test
    public void testBorrowSetsDueDateUsingLoanPeriod() throws LibraryException {
        new BorrowBook(1, 1).execute(library, TODAY);
        assertEquals(TODAY.plusDays(library.getLoanPeriod()), library.getBookByID(1).getDueDate());
        assertEquals(1, library.getPatronByID(1).getBooks().size());
    }

    @Test(expected = LibraryException.class)
    public void testBorrowBookOnLoanFails() throws LibraryException {
        new BorrowBook(1, 1).execute(library, TODAY);
        new BorrowBook(2, 1).execute(library, TODAY);
    }

    @Test
    public void testBorrowLimitOfTwoBooks() throws LibraryException {
        new BorrowBook(1, 1).execute(library, TODAY);
        new BorrowBook(1, 2).execute(library, TODAY);
        try {
            new BorrowBook(1, 3).execute(library, TODAY);
            fail("the third book must be refused");
        } catch (LibraryException expected) {
            assertTrue(expected.getMessage().contains("maximum of 2"));
        }
        assertFalse(library.getBookByID(3).isOnLoan());
    }

    @Test
    public void testBorrowLimitCanBeChanged() throws LibraryException {
        library.setMaxBooksPerPatron(3);
        new BorrowBook(1, 1).execute(library, TODAY);
        new BorrowBook(1, 2).execute(library, TODAY);
        new BorrowBook(1, 3).execute(library, TODAY);
        assertEquals(3, library.getPatronByID(1).getBooks().size());
    }

    @Test(expected = LibraryException.class)
    public void testBorrowUnknownPatronFails() throws LibraryException {
        new BorrowBook(99, 1).execute(library, TODAY);
    }

    @Test
    public void testRenewAddsLoanPeriodToDueDate() throws LibraryException {
        new BorrowBook(1, 1).execute(library, TODAY);
        LocalDate oldDue = library.getBookByID(1).getDueDate();
        new RenewBook(1, 1).execute(library, TODAY);
        assertEquals(oldDue.plusDays(library.getLoanPeriod()), library.getBookByID(1).getDueDate());
    }

    @Test(expected = LibraryException.class)
    public void testRenewBookOfAnotherPatronFails() throws LibraryException {
        new BorrowBook(1, 1).execute(library, TODAY);
        new RenewBook(2, 1).execute(library, TODAY);
    }

    @Test
    public void testReturnMakesBookAvailable() throws LibraryException {
        new BorrowBook(1, 1).execute(library, TODAY);
        new ReturnBook(1, 1).execute(library, TODAY.plusDays(2));
        assertFalse(library.getBookByID(1).isOnLoan());
        assertTrue(library.getPatronByID(1).getBooks().isEmpty());
        assertFalse(output.toString().contains("overdue"));
    }

    @Test
    public void testReturnLateReportsOverdueDays() throws LibraryException {
        new BorrowBook(1, 1).execute(library, TODAY);
        LocalDate due = library.getBookByID(1).getDueDate();
        new ReturnBook(1, 1).execute(library, due.plusDays(3));
        assertTrue(output.toString().contains("overdue by 3 day(s)"));
    }

    @Test(expected = LibraryException.class)
    public void testReturnBookNotOnLoanFails() throws LibraryException {
        new ReturnBook(1, 1).execute(library, TODAY);
    }

    @Test
    public void testDeleteBookIsSoftDelete() throws LibraryException {
        new DeleteBook(2).execute(library, TODAY);
        assertEquals(2, library.getBooks().size());
        assertEquals(3, library.getAllBooks().size());
        assertTrue(library.findBookIncludingDeleted(2).isDeleted());
    }

    @Test(expected = LibraryException.class)
    public void testDeleteBookOnLoanFails() throws LibraryException {
        new BorrowBook(1, 1).execute(library, TODAY);
        new DeleteBook(1).execute(library, TODAY);
    }

    @Test(expected = LibraryException.class)
    public void testDeletedBookCannotBeBorrowed() throws LibraryException {
        new DeleteBook(2).execute(library, TODAY);
        new BorrowBook(1, 2).execute(library, TODAY);
    }

    @Test
    public void testDeletePatronIsSoftDelete() throws LibraryException {
        new DeletePatron(2).execute(library, TODAY);
        assertEquals(1, library.getPatrons().size());
        assertEquals(2, library.getAllPatrons().size());
    }

    @Test(expected = LibraryException.class)
    public void testDeletePatronWithBooksFails() throws LibraryException {
        new BorrowBook(1, 1).execute(library, TODAY);
        new DeletePatron(1).execute(library, TODAY);
    }

    @Test
    public void testLoanHistoryListsReturnedAndCurrentLoans() throws LibraryException {
        new BorrowBook(1, 1).execute(library, TODAY);
        new ReturnBook(1, 1).execute(library, TODAY.plusDays(1));
        new BorrowBook(1, 2).execute(library, TODAY.plusDays(2));
        output.reset();
        new LoanHistory(1).execute(library, TODAY);
        String text = output.toString();
        assertTrue(text.contains("returned 2027-01-02"));
        assertTrue(text.contains("not returned yet"));
        assertTrue(text.contains("2 loan(s)"));
    }

    @Test
    public void testOnlyChangingCommandsReportStateChange() {
        assertTrue(new AddBook("t", "a", "1").changesState());
        assertTrue(new BorrowBook(1, 1).changesState());
        assertTrue(new DeleteBook(1).changesState());
        assertFalse(new ListBooks().changesState());
        assertFalse(new ShowBook(1).changesState());
        assertFalse(new LoanHistory(1).changesState());
    }
}
