package bcu.sun_daniel_17.librarysystem.model;

import java.time.LocalDate;

/**
 * A Loan links a {@link Patron} to a {@link Book} for a period of time.
 * A loan with no return date is still active (the book is on loan); once the
 * book is returned the return date is set and the loan is kept as history.
 */
public class Loan {

    private Patron patron;
    private Book book;
    private LocalDate startDate;
    private LocalDate dueDate;
    private LocalDate returnDate;

    /**
     * Create a new Loan instance.
     *
     * @param patron the patron that borrowed the book
     * @param book the book that is on loan
     * @param startDate the start date of the loan as LocalDate
     * @param dueDate the due date of the loan as LocalDate
     */
    public Loan(Patron patron, Book book, LocalDate startDate, LocalDate dueDate) {
        this.patron = patron;
        this.book = book;
        this.startDate = startDate;
        this.dueDate = dueDate;
    }

    /** @return the loan's patron */
    public Patron getPatron() {
        return patron;
    }

    /** @param patron the patron to set on this loan */
    public void setPatron(Patron patron) {
        this.patron = patron;
    }

    /** @return the loan's book */
    public Book getBook() {
        return book;
    }

    /** @param book the book to set on this loan */
    public void setBook(Book book) {
        this.book = book;
    }

    /** @return the loan's start date */
    public LocalDate getStartDate() {
        return startDate;
    }

    /** @param startDate the start date to set */
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    /** @return the loan's due date */
    public LocalDate getDueDate() {
        return dueDate;
    }

    /** @param dueDate the due date to set */
    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    /**
     * Get the date the book was returned.
     *
     * @return the return date, or null if the book has not been returned yet
     */
    public LocalDate getReturnDate() {
        return returnDate;
    }

    /** @param returnDate the date the book was returned (null while active) */
    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    /** @return true if the book has been returned (the loan is only history) */
    public boolean isReturned() {
        return returnDate != null;
    }
}
