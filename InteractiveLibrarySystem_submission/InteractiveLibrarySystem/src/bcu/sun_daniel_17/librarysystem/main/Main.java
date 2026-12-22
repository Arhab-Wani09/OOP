package bcu.sun_daniel_17.librarysystem.main;

import bcu.sun_daniel_17.librarysystem.data.LibraryData;
import bcu.sun_daniel_17.librarysystem.commands.Command;
import bcu.sun_daniel_17.librarysystem.model.Library;

import java.io.*;
import java.time.LocalDate;

public class Main {

    /**
     * Start the application: load the data, then read and run commands until
     * the user enters "exit". The data is saved again when the program exits.
     */
    public static void main(String[] args) throws IOException, LibraryException {

        Library library = LibraryData.load();

        System.out.println("Library system");
        System.out.println("Enter 'help' to see a list of available commands.");
        while (true) {
            System.out.print("> ");
            String line = CommandParser.INPUT.readLine();
            if (line == null || line.trim().equals("exit")) {
                break;
            }
            if (line.trim().isEmpty()) {
                continue;
            }

            try {
                Command command = CommandParser.parse(line);
                CommandRunner.run(command, library, LocalDate.now());
            } catch (LibraryException ex) {
                System.out.println(ex.getMessage());
            }
        }
        try {
            LibraryData.store(library);
        } catch (IOException ex) {
            System.out.println("The data could not be saved on exit: " + ex.getMessage());
        }
        System.exit(0);
    }
}
