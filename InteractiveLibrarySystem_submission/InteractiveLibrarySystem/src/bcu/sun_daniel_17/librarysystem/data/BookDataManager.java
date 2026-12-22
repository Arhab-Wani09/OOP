package bcu.sun_daniel_17.librarysystem.data;

import bcu.sun_daniel_17.librarysystem.model.Book;
import bcu.sun_daniel_17.librarysystem.model.Library;
import bcu.sun_daniel_17.librarysystem.main.LibraryException;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

/**
 * Loads and stores the books. Line format:
 * id::title::author::publicationYear::publisher::deleted::
 * (older files with only the first four values can still be loaded).
 */
public class BookDataManager implements DataManager {

    private final String RESOURCE = "./resources/data/books.txt";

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
                    throw new LibraryException("Invalid book data on line " + line_idx);
                }
                try {
                    int id = Integer.parseInt(properties[0]);
                    String title = properties[1];
                    String author = properties[2];
                    String publicationYear = properties[3];
                    String publisher = properties.length > 4 ? properties[4] : "";
                    boolean deleted = properties.length > 5 && Boolean.parseBoolean(properties[5]);
                    Book book = new Book(id, title, author, publicationYear, publisher);
                    book.setDeleted(deleted);
                    library.addBook(book);
                } catch (NumberFormatException ex) {
                    throw new LibraryException("Unable to parse book id " + properties[0] + " on line " + line_idx
                        + "\nError: " + ex);
                } catch (IllegalArgumentException ex) {
                    throw new LibraryException("Invalid book on line " + line_idx + ": " + ex.getMessage());
                }
                line_idx++;
            }
        }
    }

    @Override
    public void storeData(Library library) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(RESOURCE))) {
            // deleted books are kept in the file (soft delete)
            for (Book book : library.getAllBooks()) {
                out.print(book.getId() + SEPARATOR);
                out.print(book.getTitle() + SEPARATOR);
                out.print(book.getAuthor() + SEPARATOR);
                out.print(book.getPublicationYear() + SEPARATOR);
                out.print(book.getPublisher() + SEPARATOR);
                out.print(book.isDeleted() + SEPARATOR);
                out.println();
            }
        }
    }
}
