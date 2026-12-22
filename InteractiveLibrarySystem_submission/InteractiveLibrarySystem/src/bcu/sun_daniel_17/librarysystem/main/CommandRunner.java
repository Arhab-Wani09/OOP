package bcu.sun_daniel_17.librarysystem.main;

import bcu.sun_daniel_17.librarysystem.commands.Command;
import bcu.sun_daniel_17.librarysystem.data.LibraryData;
import bcu.sun_daniel_17.librarysystem.model.Library;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.time.LocalDate;

/**
 * Runs commands for both the command line and the GUI. Commands that change
 * the library are followed by saving the data to the text files. If the
 * command or the saving fails, every change is rolled back and the user is
 * informed with a LibraryException.
 */
public class CommandRunner {

    private CommandRunner() {
    }

    /**
     * Execute a command and, if it changes the library, save the data.
     *
     * @param command the command to run
     * @param library the library the command works on
     * @param currentDate the current date
     * @throws LibraryException if the command fails, or if the data could not
     *         be saved (in both cases the library is left unchanged)
     */
    public static void run(Command command, Library library, LocalDate currentDate) throws LibraryException {
        if (!command.changesState()) {
            command.execute(library, currentDate);
            return;
        }

        // keep a copy of the current state so that it can be restored
        Library snapshot = library.copy();

        // the messages of the command are held back until the data has been
        // saved, so the user is never told "added" for a change that is rolled back
        PrintStream console = System.out;
        ByteArrayOutputStream held = new ByteArrayOutputStream();
        System.setOut(new PrintStream(held, true));
        try {
            command.execute(library, currentDate);
        } catch (LibraryException | RuntimeException ex) {
            library.restoreFrom(snapshot);
            throw ex;
        } finally {
            System.setOut(console);
        }

        try {
            LibraryData.store(library);
            console.print(held.toString());
        } catch (IOException ex) {
            library.restoreFrom(snapshot);
            // some files may already have been written, so write the old state back (best effort)
            try {
                LibraryData.store(library);
            } catch (IOException ignored) {
                // the same problem will probably happen again; nothing more can be done
            }
            throw new LibraryException("The data could not be saved (" + ex.getMessage()
                    + "). The change has been rolled back.");
        }
    }
}
