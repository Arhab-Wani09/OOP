package bcu.sun_daniel_17.librarysystem.model;

import bcu.sun_daniel_17.librarysystem.main.LibraryException;
import java.util.*;

/**
 * The Library holds all books and patrons of the system. Books and patrons
 * that were soft deleted stay in the library (so that they are saved in the
 * storage) but they are hidden from the normal getters.
 */
public class Library {

    private final int loanPeriod = 7;
    private int maxBooksPerPatron = 2;
    private final Map<Integer, Patron> patrons = new TreeMap<>();
    private final Map<Integer, Book> books = new TreeMap<>();

    /**
     * Get the predefined loan period in days.
     *
     * @return the loan period in days as integer
     */
    public int getLoanPeriod() {
        return loanPeriod;
    }

    /**
     * Get the maximum number of books a patron can borrow at the same time.
     *
     * @return the maximum number of books per patron (default 2)
     */
    public int getMaxBooksPerPatron() {
        return maxBooksPerPatron;
    }

    /**
     * Set the maximum number of books a patron can borrow at the same time.
     *
     * @param maxBooksPerPatron the new limit (must be at least 1)
     */
    public void setMaxBooksPerPatron(int maxBooksPerPatron) {
        if (maxBooksPerPatron < 1) {
            throw new IllegalArgumentException("The limit must be at least 1.");
        }
        this.maxBooksPerPatron = maxBooksPerPatron;
    }

    /**
     * Get a list of all patrons that have not been deleted.
     *
     * @return an unmodifiable List of the patrons shown in the library
     */
    public List<Patron> getPatrons() {
        List<Patron> out = new ArrayList<>();
        for (Patron patron : patrons.values()) {
            if (!patron.isDeleted()) {
                out.add(patron);
            }
        }
        return Collections.unmodifiableList(out);
    }

    /**
     * Get a list of every patron, including the deleted ones. Used for
     * saving to the storage and for generating new ids.
     *
     * @return an unmodifiable List of all patrons
     */
    public List<Patron> getAllPatrons() {
        return Collections.unmodifiableList(new ArrayList<>(patrons.values()));
    }

    /**
     * Get a list of all books that have not been deleted.
     *
     * @return an unmodifiable List of the books shown in the library
     */
    public List<Book> getBooks() {
        List<Book> out = new ArrayList<>();
        for (Book book : books.values()) {
            if (!book.isDeleted()) {
                out.add(book);
            }
        }
        return Collections.unmodifiableList(out);
    }

    /**
     * Get a list of every book, including the deleted ones. Used for saving
     * to the storage and for generating new ids.
     *
     * @return an unmodifiable List of all books
     */
    public List<Book> getAllBooks() {
        return Collections.unmodifiableList(new ArrayList<>(books.values()));
    }

    /**
     * Get a book based on its id. Deleted books are treated as not existing.
     *
     * @param id the id of the book to be found
     * @return the Book with the given id
     * @throws LibraryException if there is no (undeleted) book with that id
     */
    public Book getBookByID(int id) throws LibraryException {
        Book book = books.get(id);
        if (book == null || book.isDeleted()) {
            throw new LibraryException("There is no such book with that ID.");
        }
        return book;
    }

    /**
     * Get a book based on its id, even if it was deleted. Used when loading
     * old loans from the storage.
     *
     * @param id the id of the book to be found
     * @return the Book with the given id
     * @throws LibraryException if there is no book at all with that id
     */
    public Book findBookIncludingDeleted(int id) throws LibraryException {
        if (!books.containsKey(id)) {
            throw new LibraryException("There is no such book with that ID.");
        }
        return books.get(id);
    }

    /**
     * Get a patron based on their id. Deleted patrons are treated as not
     * existing.
     *
     * @param id the id of the patron to be found
     * @return the Patron with the given id
     * @throws LibraryException if there is no (undeleted) patron with that id
     */
    public Patron getPatronByID(int id) throws LibraryException {
        Patron patron = patrons.get(id);
        if (patron == null || patron.isDeleted()) {
            throw new LibraryException("There is no such patron with that ID.");
        }
        return patron;
    }

    /**
     * Get a patron based on their id, even if they were deleted. Used when
     * loading old loans from the storage.
     *
     * @param id the id of the patron to be found
     * @return the Patron with the given id
     * @throws LibraryException if there is no patron at all with that id
     */
    public Patron findPatronIncludingDeleted(int id) throws LibraryException {
        if (!patrons.containsKey(id)) {
            throw new LibraryException("There is no such patron with that ID.");
        }
        return patrons.get(id);
    }

    /**
     * Get an unused id for a new book (one more than the highest id, deleted
     * books included).
     *
     * @return the next free book id
     */
    public int getNextBookId() {
        int maxId = 0;
        for (int id : books.keySet()) {
            maxId = Math.max(maxId, id);
        }
        return maxId + 1;
    }

    /**
     * Get an unused id for a new patron (one more than the highest id,
     * deleted patrons included).
     *
     * @return the next free patron id
     */
    public int getNextPatronId() {
        int maxId = 0;
        for (int id : patrons.keySet()) {
            maxId = Math.max(maxId, id);
        }
        return maxId + 1;
    }

    /**
     * Add a book to the library.
     *
     * @param book the Book to be added to the library
     * @throws IllegalArgumentException if a book with that id already exists
     */
    public void addBook(Book book) {
        if (books.containsKey(book.getId())) {
            throw new IllegalArgumentException("Duplicate book ID.");
        }
        books.put(book.getId(), book);
    }

    /**
     * Add a patron to the library.
     *
     * @param patron the Patron to be added to the library
     * @throws IllegalArgumentException if a patron with that id already exists
     */
    public void addPatron(Patron patron) {
        if (patrons.containsKey(patron.getId())) {
            throw new IllegalArgumentException("Duplicate patron ID.");
        }
        patrons.put(patron.getId(), patron);
    }

    /**
     * Create a deep copy of the library (new Book, Patron and Loan objects
     * with the same data). It is used as a snapshot so that a change can be
     * rolled back with {@link #restoreFrom(Library)}.
     *
     * @return an independent copy of this library
     */
    public Library copy() {
        Library copy = new Library();
        copy.maxBooksPerPatron = this.maxBooksPerPatron;

        for (Book b : books.values()) {
            Book nb = new Book(b.getId(), b.getTitle(), b.getAuthor(),
                    b.getPublicationYear(), b.getPublisher());
            nb.setDeleted(b.isDeleted());
            copy.books.put(nb.getId(), nb);
        }
        for (Patron p : patrons.values()) {
            Patron np = new Patron(p.getId(), p.getName(), p.getPhone(), p.getEmail());
            np.setDeleted(p.isDeleted());
            copy.patrons.put(np.getId(), np);
        }
        for (Patron p : patrons.values()) {
            Patron np = copy.patrons.get(p.getId());
            for (Loan l : p.getLoanHistory()) {
                Book nb = copy.books.get(l.getBook().getId());
                Loan nl = new Loan(np, nb, l.getStartDate(), l.getDueDate());
                nl.setReturnDate(l.getReturnDate());
                np.addLoanToHistory(nl);
                if (!nl.isReturned()) {
                    nb.setLoan(nl);
                    np.addBook(nb);
                }
            }
        }
        return copy;
    }

    /**
     * Replace the content of this library with the content of a snapshot made
     * by {@link #copy()}. This object stays the same, so everything that holds
     * a reference to the library (e.g. the GUI) sees the restored data.
     *
     * @param snapshot the library whose content will be taken over
     */
    public void restoreFrom(Library snapshot) {
        books.clear();
        books.putAll(snapshot.books);
        patrons.clear();
        patrons.putAll(snapshot.patrons);
        maxBooksPerPatron = snapshot.maxBooksPerPatron;
    }
}
