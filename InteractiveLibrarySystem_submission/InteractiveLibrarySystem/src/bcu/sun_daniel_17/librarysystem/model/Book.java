package bcu.sun_daniel_17.librarysystem.model;

import bcu.sun_daniel_17.librarysystem.main.LibraryException;
import java.time.LocalDate;

/**
 * A book that is held by the library. A book can be on loan to one patron at
 * a time and can be soft deleted (flagged as deleted but kept in the storage).
 */
public class Book {

    private int id;
    private String title;
    private String author;
    private String publicationYear;
    private String publisher;
    private boolean deleted;

    private Loan loan;

    /**
     * Create a new Book instance without a publisher.
     *
     * @param id the book's id
     * @param title the book's title
     * @param author the book's author
     * @param publicationYear the book's publication year
     */
    public Book(int id, String title, String author, String publicationYear) {
        this(id, title, author, publicationYear, "");
    }

    /**
     * Create a new Book instance.
     *
     * @param id the book's id
     * @param title the book's title
     * @param author the book's author
     * @param publicationYear the book's publication year
     * @param publisher the book's publisher (null is treated as empty)
     */
    public Book(int id, String title, String author, String publicationYear, String publisher) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.publicationYear = publicationYear;
        this.publisher = (publisher == null) ? "" : publisher;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getPublicationYear() {
        return publicationYear;
    }

    public void setPublicationYear(String publicationYear) {
        this.publicationYear = publicationYear;
    }

    /**
     * Get the book's publisher.
     *
     * @return the publisher as String (empty if none was given)
     */
    public String getPublisher() {
        return publisher;
    }

    /**
     * Set the book's publisher.
     *
     * @param publisher the publisher (null is treated as empty)
     */
    public void setPublisher(String publisher) {
        this.publisher = (publisher == null) ? "" : publisher;
    }

    /**
     * Check if the book has been soft deleted.
     *
     * @return true if the book is flagged as deleted
     */
    public boolean isDeleted() {
        return deleted;
    }

    /**
     * Flag the book as deleted (or restore it). The book itself is never
     * removed from the storage, only this flag changes.
     *
     * @param deleted true to mark the book as deleted
     */
    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    /**
     * Get short description for the book, e.g. "Book #43 - The War of The Worlds".
     *
     * @return the book's short description as String
     */
    public String getDetailsShort() {
        return "Book #" + id + " - " + title;
    }

    /**
     * Get detailed info for the book. If the book is on loan, the name of the
     * patron and the due date are included.
     *
     * @return detailed information about the book as String
     */
    public String getDetailsLong() {
        StringBuilder sb = new StringBuilder();
        sb.append("Book #").append(id).append("\n");
        sb.append("Title: ").append(title).append("\n");
        sb.append("Author: ").append(author).append("\n");
        sb.append("Publication year: ").append(publicationYear);
        if (!publisher.isEmpty()) {
            sb.append("\nPublisher: ").append(publisher);
        }
        if (isOnLoan()) {
            sb.append("\nLoaned to: ").append(loan.getPatron().getName());
            sb.append("\nDue date: ").append(loan.getDueDate());
        }
        return sb.toString();
    }

    public boolean isOnLoan() {
        return (loan != null);
    }

    /**
     * Get the book status.
     *
     * @return "On loan" if the book is on loan, otherwise "Available"
     */
    public String getStatus() {
        return isOnLoan() ? "On loan" : "Available";
    }

    /**
     * Get the due date of a book that is on loan.
     *
     * @return the due date, or null if the book is not on loan
     */
    public LocalDate getDueDate() {
        return isOnLoan() ? loan.getDueDate() : null;
    }

    /**
     * Set (change) the due date of a book that is currently on loan.
     *
     * @param dueDate the new due date
     * @throws LibraryException if the book is not on loan
     */
    public void setDueDate(LocalDate dueDate) throws LibraryException {
        if (!isOnLoan()) {
            throw new LibraryException("The due date cannot be set because "
                    + getDetailsShort() + " is not on loan.");
        }
        loan.setDueDate(dueDate);
    }

    public Loan getLoan() {
        return loan;
    }

    public void setLoan(Loan loan) {
        this.loan = loan;
    }

    public void returnToLibrary() {
        loan = null;
    }
}
