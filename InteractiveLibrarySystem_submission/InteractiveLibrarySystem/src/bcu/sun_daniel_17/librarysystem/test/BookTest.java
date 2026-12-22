package bcu.sun_daniel_17.librarysystem.test;

import static org.junit.Assert.*;

import bcu.sun_daniel_17.librarysystem.main.LibraryException;
import bcu.sun_daniel_17.librarysystem.model.Book;
import bcu.sun_daniel_17.librarysystem.model.Patron;
import java.time.LocalDate;
import org.junit.Test;

/** Unit tests for the Book class (including the new publisher property). */
public class BookTest {

    @Test
    public void testFourArgumentConstructorHasEmptyPublisher() {
        Book book = new Book(1, "Dune", "Frank Herbert", "1965");
        assertEquals("", book.getPublisher());
    }

    @Test
    public void testPublisherIsStored() {
        Book book = new Book(1, "Dune", "Frank Herbert", "1965", "Chilton Books");
        assertEquals("Chilton Books", book.getPublisher());
    }

    @Test
    public void testNullPublisherBecomesEmpty() {
        Book book = new Book(1, "Dune", "Frank Herbert", "1965", null);
        assertEquals("", book.getPublisher());
        book.setPublisher(null);
        assertEquals("", book.getPublisher());
    }

    @Test
    public void testSetPublisher() {
        Book book = new Book(1, "Dune", "Frank Herbert", "1965");
        book.setPublisher("Ace");
        assertEquals("Ace", book.getPublisher());
    }

    @Test
    public void testDetailsShort() {
        Book book = new Book(43, "The War of The Worlds", "H.G. Wells", "1898");
        assertEquals("Book #43 - The War of The Worlds", book.getDetailsShort());
    }

    @Test
    public void testDetailsLongContainsPublisher() {
        Book book = new Book(43, "The War of The Worlds", "H.G. Wells", "1898", "Heinemann");
        String details = book.getDetailsLong();
        assertTrue(details.contains("Book #43"));
        assertTrue(details.contains("Title: The War of The Worlds"));
        assertTrue(details.contains("Author: H.G. Wells"));
        assertTrue(details.contains("Publication year: 1898"));
        assertTrue(details.contains("Publisher: Heinemann"));
        assertFalse(details.contains("Loaned to"));
    }

    @Test
    public void testDetailsLongWithoutPublisherHasNoPublisherLine() {
        Book book = new Book(1, "Dune", "Frank Herbert", "1965");
        assertFalse(book.getDetailsLong().contains("Publisher"));
    }

    @Test
    public void testDetailsLongShowsPatronAndDueDateWhenOnLoan() throws LibraryException {
        Book book = new Book(1, "Dune", "Frank Herbert", "1965");
        Patron patron = new Patron(7, "Ada", "0711");
        patron.borrowBook(book, LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 8));
        String details = book.getDetailsLong();
        assertTrue(details.contains("Loaned to: Ada"));
        assertTrue(details.contains("Due date: 2027-01-08"));
    }

    @Test
    public void testStatusAndDueDate() throws LibraryException {
        Book book = new Book(1, "Dune", "Frank Herbert", "1965");
        assertEquals("Available", book.getStatus());
        assertNull(book.getDueDate());

        new Patron(1, "Ada", "0711").borrowBook(book, LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 8));
        assertEquals("On loan", book.getStatus());
        assertEquals(LocalDate.of(2027, 1, 8), book.getDueDate());
    }

    @Test(expected = LibraryException.class)
    public void testSetDueDateOfBookNotOnLoanFails() throws LibraryException {
        new Book(1, "Dune", "Frank Herbert", "1965").setDueDate(LocalDate.of(2027, 1, 8));
    }

    @Test
    public void testSoftDeleteFlag() {
        Book book = new Book(1, "Dune", "Frank Herbert", "1965");
        assertFalse(book.isDeleted());
        book.setDeleted(true);
        assertTrue(book.isDeleted());
    }
}
