package bcu.sun_daniel_17.librarysystem.commands;

import bcu.sun_daniel_17.librarysystem.data.DataManager;
import bcu.sun_daniel_17.librarysystem.main.LibraryException;

/**
 * Small helper used by the commands that add new data. It makes sure that the
 * text entered by the user can be safely saved in the text file storage.
 */
public class InputValidator {

    private InputValidator() {
    }

    /**
     * Check that a value is not empty and can be saved in the storage.
     *
     * @param value the text entered by the user
     * @param fieldName the name of the field, used in the error message
     * @return the value without leading and trailing spaces
     * @throws LibraryException if the value is empty or not allowed
     */
    public static String requireText(String value, String fieldName) throws LibraryException {
        String text = optionalText(value, fieldName);
        if (text.isEmpty()) {
            throw new LibraryException(fieldName + " must not be empty.");
        }
        return text;
    }

    /**
     * Check that a value can be saved in the storage. The value may be empty.
     *
     * @param value the text entered by the user (null is treated as empty)
     * @param fieldName the name of the field, used in the error message
     * @return the value without leading and trailing spaces
     * @throws LibraryException if the value contains a separator or a new line
     */
    public static String optionalText(String value, String fieldName) throws LibraryException {
        if (value == null) {
            return "";
        }
        String text = value.trim();
        if (text.contains(DataManager.SEPARATOR) || text.contains("\n") || text.contains("\r")) {
            throw new LibraryException(fieldName + " must not contain '" + DataManager.SEPARATOR
                    + "' or a new line.");
        }
        return text;
    }
}
