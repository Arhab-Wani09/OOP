package bcu.sun_daniel_17.librarysystem.model;

import bcu.sun_daniel_17.librarysystem.main.LibraryException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A patron (member) of the library. A patron keeps the list of books they
 * currently have on loan and the complete history of their loans.
 */
public class Patron {

    private int id;
    private String name;
    private String phone;
    private String email;
    private boolean deleted;
    private final List<Book> books = new ArrayList<>();
    private final List<Loan> loanHistory = new ArrayList<>();

    /**
     * Create a new Patron instance without an email address.
     *
     * @param id the patron's id
     * @param name the patron's name
     * @param phone the patron's phone
     */
    public Patron(int id, String name, String phone) {
        this(id, name, phone, "");
    }

    /**
     * Create a new Patron instance.
     *
     * @param id the patron's id
     * @param name the patron's name
     * @param phone the patron's phone
     * @param email the patron's email (null is treated as empty)
     */
    public Patron(int id, String name, String phone, String email) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = (email == null) ? "" : email;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    /**
     * Get the patron's email address.
     *
     * @return the email as String (empty if none was given)
     */
    public String getEmail() {
        return email;
    }

    /**
     * Set the patron's email address.
     *
     * @param email the email (null is treated as empty)
     */
    public void setEmail(String email) {
        this.email = (email == null) ? "" : email;
    }

    /**
     * Check if the patron has been soft deleted.
     *
     * @return true if the patron is flagged as deleted
     */
    public boolean isDeleted() {
        return deleted;
    }

    /**
     * Flag the patron as deleted (or restore them). The patron is never
     * removed from the storage, only this flag changes.
     *
     * @param deleted true to mark the patron as deleted
     */
    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    /**
     * Get a list of books that the patron has currently borrowed.
     *
     * @return an unmodifiable list of books that the patron has borrowed
     */
    public List<Book> getBooks() {
        return Collections.unmodifiableList(books);
    }

    /**
     * Get every loan of this patron, oldest first, including loans whose book
     * has already been returned.
     *
     * @return an unmodifiable list of the patron's loans
     */
    public List<Loan> getLoanHistory() {
        return Collections.unmodifiableList(loanHistory);
    }

    /**
     * Get short description for the patron, e.g. "Patron #1 - Jane Doe".
     *
     * @return the short description as String
     */
    public String getDetailsShort() {
        return "Patron #" + id + " - " + name;
    }

    /**
     * Get detailed info for the patron, including the books they have on loan.
     *
     * @return detailed information about the patron as String
     */
    public String getDetailsLong() {
        StringBuilder sb = new StringBuilder();
        sb.append("Patron #").append(id).append("\n");
        sb.append("Name: ").append(name).append("\n");
        sb.append("Phone: ").append(phone).append("\n");
        sb.append("Email: ").append(email.isEmpty() ? "-" : email).append("\n");
        sb.append("Books on loan: ").append(books.size());
        for (Book book : books) {
            sb.append("\n  ").append(book.getDetailsShort())
              .append(" (due ").append(book.getDueDate()).append(")");
        }
        return sb.toString();
    }

    /**
     * Borrow a book from the library, starting the loan today.
     *
     * @param book the book that will be borrowed by the patron
     * @param dueDate the due date of the loan
     * @throws LibraryException if the book is already on loan or is deleted
     */
    public void borrowBook(Book book, LocalDate dueDate) throws LibraryException {
        borrowBook(book, LocalDate.now(), dueDate);
    }

    /**
     * Borrow a book from the library. A new Loan object is created, given to
     * the book, and the book is added to this patron's borrowed books.
     *
     * @param book the book that will be borrowed by the patron
     * @param startDate the date the loan starts
     * @param dueDate the due date of the loan
     * @throws LibraryException if the book is already on loan or is deleted
     */
    public void borrowBook(Book book, LocalDate startDate, LocalDate dueDate) throws LibraryException {
        if (book.isDeleted()) {
            throw new LibraryException("There is no such book with that ID.");
        }
        if (book.isOnLoan()) {
            throw new LibraryException(book.getDetailsShort() + " is currently on loan.");
        }
        Loan loan = new Loan(this, book, startDate, dueDate);
        book.setLoan(loan);
        books.add(book);
        loanHistory.add(loan);
    }

    /**
     * Renew the due date of a book this patron has on loan.
     *
     * @param book the book to be renewed
     * @param dueDate the new due date
     * @throws LibraryException if the book is not on loan to this patron
     */
    public void renewBook(Book book, LocalDate dueDate) throws LibraryException {
        if (!books.contains(book)) {
            throw new LibraryException(book.getDetailsShort() + " is not on loan to this patron.");
        }
        book.setDueDate(dueDate);
    }

    /**
     * Return a book to the library, recording today as the return date.
     *
     * @param book the book to be returned
     * @throws LibraryException if the book is not on loan to this patron
     */
    public void returnBook(Book book) throws LibraryException {
        returnBook(book, LocalDate.now());
    }

    /**
     * Return a book to the library. The book is removed from the patron's
     * borrowed books, the loan is marked as returned (and kept in the loan
     * history) and the book becomes available again.
     *
     * @param book the book to be returned
     * @param returnDate the date the book is returned
     * @throws LibraryException if the book is not on loan to this patron
     */
    public void returnBook(Book book, LocalDate returnDate) throws LibraryException {
        if (!books.contains(book)) {
            throw new LibraryException(book.getDetailsShort() + " is not on loan to this patron.");
        }
        Loan loan = book.getLoan();
        if (loan != null) {
            loan.setReturnDate(returnDate);
        }
        books.remove(book);
        book.returnToLibrary();
    }

    /**
     * Add a book to the patron's list of borrowed books. Used when loading
     * data from the storage; the book must already have its loan set.
     *
     * @param book the book to be added to the patron's list of borrowed books
     */
    public void addBook(Book book) {
        if (!books.contains(book)) {
            books.add(book);
        }
    }

    /**
     * Add a loan to the patron's loan history. Used when loading data from
     * the storage.
     *
     * @param loan the loan to add to the history
     */
    public void addLoanToHistory(Loan loan) {
        loanHistory.add(loan);
    }
}
