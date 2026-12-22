package bcu.sun_daniel_17.librarysystem.data;

import bcu.sun_daniel_17.librarysystem.model.Library;
import bcu.sun_daniel_17.librarysystem.model.Patron;
import bcu.sun_daniel_17.librarysystem.main.LibraryException;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

/**
 * Loads and stores the patrons. Line format:
 * id::name::phone::email::deleted::
 * (older files with only the first three values can still be loaded).
 */
public class PatronDataManager implements DataManager {

    private final String RESOURCE = "./resources/data/patrons.txt";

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
                if (properties.length < 3) {
                    throw new LibraryException("Invalid patron data on line " + line_idx);
                }
                try {
                    int id = Integer.parseInt(properties[0]);
                    String name = properties[1];
                    String phone = properties[2];
                    String email = properties.length > 3 ? properties[3] : "";
                    boolean deleted = properties.length > 4 && Boolean.parseBoolean(properties[4]);
                    Patron patron = new Patron(id, name, phone, email);
                    patron.setDeleted(deleted);
                    library.addPatron(patron);
                } catch (NumberFormatException ex) {
                    throw new LibraryException("Unable to parse patron id " + properties[0] + " on line " + line_idx
                        + "\nError: " + ex);
                } catch (IllegalArgumentException ex) {
                    throw new LibraryException("Invalid patron on line " + line_idx + ": " + ex.getMessage());
                }
                line_idx++;
            }
        }
    }

    @Override
    public void storeData(Library library) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(RESOURCE))) {
            // deleted patrons are kept in the file (soft delete)
            for (Patron patron : library.getAllPatrons()) {
                out.print(patron.getId() + SEPARATOR);
                out.print(patron.getName() + SEPARATOR);
                out.print(patron.getPhone() + SEPARATOR);
                out.print(patron.getEmail() + SEPARATOR);
                out.print(patron.isDeleted() + SEPARATOR);
                out.println();
            }
        }
    }
}
