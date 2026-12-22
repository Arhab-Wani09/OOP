package bcu.sun_daniel_17.librarysystem.test;

import static org.junit.Assert.*;

import bcu.sun_daniel_17.librarysystem.main.LibraryException;
import bcu.sun_daniel_17.librarysystem.model.Book;
import bcu.sun_daniel_17.librarysystem.model.Library;
import bcu.sun_daniel_17.librarysystem.model.Patron;
import java.time.LocalDate;
import org.junit.Before;
import org.junit.Test;

/** Unit tests for the Library class: lookups, soft delete, ids and rollback snapshots. */
public class LibraryTest {

    private Library library;

    @Before
    public void setUp() {
        library = new Library();
        library.addBook(new Book(15, "Pride and Prejudice", "Jane Austen", "1813", "T. Egerton"));
        library.addBook(new Book(23, "Nineteen Eighty-Four", "George Orwell", "1949"));
        library.addPatron(new Patron(1, "Ada", "0711", "ada@example.com"));
    }

    @Test
    public void testLookupByID() throws LibraryException {
        assertEquals("Pride and Prejudice", library.getBookByID(15).getTitle());
        assertEquals("Ada", library.getPatronByID(1).getName());
    }

    @Test(expected = LibraryException.class)
    public void testUnknownBookFails() throws LibraryException {
        library.getBookByID(999);
    }

    @Test(expected = LibraryException.class)
    public void testUnknownPatronFails() throws LibraryException {
        library.getPatronByID(999);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDuplicateBookIdFails() {
        library.addBook(new Book(15, "Other", "Someone", "2000"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDuplicatePatronIdFails() {
        library.addPatron(new Patron(1, "Other", "0000"));
    }

    @Test
    public void testDeletedBookIsHiddenButKept() throws LibraryException {
        library.getBookByID(23).setDeleted(true);
        assertEquals(1, library.getBooks().size());
        assertEquals(2, library.getAllBooks().size());
        try {
            library.getBookByID(23);
            fail("a deleted book must not be found");
        } catch (LibraryException expected) {
            // ok
        }
        assertEquals("Nineteen Eighty-Four", library.findBookIncludingDeleted(23).getTitle());
    }

    @Test
    public void testDeletedPatronIsHiddenButKept() throws LibraryException {
        library.getPatronByID(1).setDeleted(true);
        assertTrue(library.getPatrons().isEmpty());
        assertEquals(1, library.getAllPatrons().size());
    }

    @Test
    public void testNewIdsNeverReuseDeletedOnes() throws LibraryException {
        library.getBookByID(23).setDeleted(true);   // 23 is the highest id
        assertEquals(24, library.getNextBookId());
        library.getPatronByID(1).setDeleted(true);
        assertEquals(2, library.getNextPatronId());
    }

    @Test
    public void testDefaultBorrowLimitIsTwo() {
        assertEquals(2, library.getMaxBooksPerPatron());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBorrowLimitMustBePositive() {
        library.setMaxBooksPerPatron(0);
    }

    @Test
    public void testCopyIsIndependentAndRestoreWorks() throws LibraryException {
        Library snapshot = library.copy();

        // change the live library
        library.getPatronByID(1).borrowBook(library.getBookByID(15),
                LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 8));
        library.getBookByID(23).setDeleted(true);
        library.addBook(new Book(30, "New", "Someone", "2020"));

        // the snapshot did not change
        assertFalse(snapshot.getBookByID(15).isOnLoan());
        assertEquals(2, snapshot.getBooks().size());
        assertTrue(snapshot.getPatronByID(1).getBooks().isEmpty());

        // restoring brings the old state back
        library.restoreFrom(snapshot);
        assertFalse(library.getBookByID(15).isOnLoan());
        assertEquals(2, library.getBooks().size());
        assertTrue(library.getPatronByID(1).getBooks().isEmpty());
        assertEquals("T. Egerton", library.getBookByID(15).getPublisher());
        assertEquals("ada@example.com", library.getPatronByID(1).getEmail());
    }

    @Test
    public void testCopyKeepsLoansAndHistory() throws LibraryException {
        Patron patron = library.getPatronByID(1);
        patron.borrowBook(library.getBookByID(15), LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 8));
        patron.borrowBook(library.getBookByID(23), LocalDate.of(2027, 1, 2), LocalDate.of(2027, 1, 9));
        patron.returnBook(library.getBookByID(23), LocalDate.of(2027, 1, 3));

        Library copy = library.copy();
        Patron copied = copy.getPatronByID(1);
        assertEquals(1, copied.getBooks().size());
        assertEquals(15, copied.getBooks().get(0).getId());
        assertEquals(2, copied.getLoanHistory().size());
        assertSame(copy.getBookByID(15), copied.getBooks().get(0));      // linked to the copy, not the original
        assertNotSame(library.getBookByID(15), copy.getBookByID(15));
        assertTrue(copied.getLoanHistory().get(1).isReturned());
    }
}
