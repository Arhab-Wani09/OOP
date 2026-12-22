package bcu.sun_daniel_17.librarysystem.gui;

import bcu.sun_daniel_17.librarysystem.commands.BorrowBook;
import bcu.sun_daniel_17.librarysystem.commands.Command;
import bcu.sun_daniel_17.librarysystem.commands.DeleteBook;
import bcu.sun_daniel_17.librarysystem.commands.DeletePatron;
import bcu.sun_daniel_17.librarysystem.commands.RenewBook;
import bcu.sun_daniel_17.librarysystem.commands.ReturnBook;
import bcu.sun_daniel_17.librarysystem.main.CommandRunner;
import bcu.sun_daniel_17.librarysystem.main.LibraryException;
import bcu.sun_daniel_17.librarysystem.model.Book;
import bcu.sun_daniel_17.librarysystem.model.Library;
import bcu.sun_daniel_17.librarysystem.model.Loan;
import bcu.sun_daniel_17.librarysystem.model.Patron;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;

/**
 * The main window of the GUI version of the library system. Every operation
 * that changes the library is done by creating a {@link Command} and running
 * it with {@link CommandRunner}, exactly like the command line version does.
 * All actions can be done with the mouse only (menus, tables and drop-downs).
 */
public class MainWindow extends JFrame implements ActionListener {

    private JMenuBar menuBar;
    private JMenu adminMenu;
    private JMenu booksMenu;
    private JMenu membersMenu;

    private JMenuItem adminExit;

    private JMenuItem booksView;
    private JMenuItem booksAdd;
    private JMenuItem booksDel;
    private JMenuItem booksIssue;
    private JMenuItem booksReturn;
    private JMenuItem booksRenew;

    private JMenuItem memView;
    private JMenuItem memAdd;
    private JMenuItem memDel;
    private JMenuItem memHistory;

    private Library library;

    /** which table is currently shown, so that it can be refreshed */
    private boolean showingPatrons = false;

    public MainWindow(Library library) {
        this.library = library;
        initialize();
        displayBooks();
    }

    public Library getLibrary() {
        return library;
    }

    /**
     * Initialize the contents of the frame.
     */
    private void initialize() {

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {

        }

        setTitle("Library Management System");

        menuBar = new JMenuBar();
        setJMenuBar(menuBar);

        //adding adminMenu menu and menu items
        adminMenu = new JMenu("Admin");
        menuBar.add(adminMenu);

        adminExit = new JMenuItem("Exit");
        adminMenu.add(adminExit);
        adminExit.addActionListener(this);

        // adding booksMenu menu and menu items
        booksMenu = new JMenu("Books");
        menuBar.add(booksMenu);

        booksView = new JMenuItem("View");
        booksAdd = new JMenuItem("Add");
        booksDel = new JMenuItem("Delete");
        booksIssue = new JMenuItem("Issue");
        booksReturn = new JMenuItem("Return");
        booksRenew = new JMenuItem("Renew");
        booksMenu.add(booksView);
        booksMenu.add(booksAdd);
        booksMenu.add(booksDel);
        booksMenu.add(booksIssue);
        booksMenu.add(booksReturn);
        booksMenu.add(booksRenew);
        for (int i = 0; i < booksMenu.getItemCount(); i++) {
            booksMenu.getItem(i).addActionListener(this);
        }

        // adding membersMenu menu and menu items
        membersMenu = new JMenu("Patrons");
        menuBar.add(membersMenu);

        memView = new JMenuItem("View");
        memAdd = new JMenuItem("Add");
        memDel = new JMenuItem("Delete");
        memHistory = new JMenuItem("Loan History");

        membersMenu.add(memView);
        membersMenu.add(memAdd);
        membersMenu.add(memDel);
        membersMenu.add(memHistory);

        memView.addActionListener(this);
        memAdd.addActionListener(this);
        memDel.addActionListener(this);
        memHistory.addActionListener(this);

        setSize(900, 500);
        setLocationRelativeTo(null);

        setVisible(true);
        setAutoRequestFocus(true);
        toFront();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
/* Uncomment the following line to not terminate the console app when the window is closed */
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

    }

/* Uncomment the following code to run the GUI version directly from the IDE */
//    public static void main(String[] args) throws IOException, LibraryException {
//        Library library = LibraryData.load();
//        new MainWindow(library);
//    }

    @Override
    public void actionPerformed(ActionEvent ae) {

        if (ae.getSource() == adminExit) {
            System.exit(0);
        } else if (ae.getSource() == booksView) {
            displayBooks();
        } else if (ae.getSource() == booksAdd) {
            new AddBookWindow(this);
        } else if (ae.getSource() == booksDel) {
            deleteBook();
        } else if (ae.getSource() == booksIssue) {
            issueBook();
        } else if (ae.getSource() == booksReturn) {
            returnBook();
        } else if (ae.getSource() == booksRenew) {
            renewBook();
        } else if (ae.getSource() == memView) {
            displayPatrons();
        } else if (ae.getSource() == memAdd) {
            new AddPatronWindow(this);
        } else if (ae.getSource() == memDel) {
            deletePatron();
        } else if (ae.getSource() == memHistory) {
            showLoanHistory();
        }
    }

    // ------------------------------------------------------------------
    // Views
    // ------------------------------------------------------------------

    /**
     * Show all books (that are not deleted) in a table. Clicking a book that
     * is on loan opens a popup with the details of the patron who has it.
     */
    public void displayBooks() {
        showingPatrons = false;
        final List<Book> booksList = library.getBooks();
        // headers for the table
        String[] columns = new String[]{"ID", "Title", "Author", "Pub Date", "Publisher", "Status", "Due Date"};

        Object[][] data = new Object[booksList.size()][columns.length];
        for (int i = 0; i < booksList.size(); i++) {
            Book book = booksList.get(i);
            data[i][0] = book.getId();
            data[i][1] = book.getTitle();
            data[i][2] = book.getAuthor();
            data[i][3] = book.getPublicationYear();
            data[i][4] = book.getPublisher();
            data[i][5] = book.getStatus();
            data[i][6] = book.isOnLoan() ? book.getDueDate() : "";
        }

        final JTable table = createTable(columns, data);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                if (row >= 0 && row < booksList.size()) {
                    Book book = booksList.get(row);
                    if (book.isOnLoan()) {
                        JOptionPane.showMessageDialog(MainWindow.this,
                                book.getDetailsShort() + " is on loan to:\n\n"
                                + book.getLoan().getPatron().getDetailsLong()
                                + "\n\nDue date: " + book.getDueDate(),
                                "Patron details", JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            }
        });
        showTable(table, "Click a book that is on loan to see who has borrowed it.");
    }

    /**
     * Show all patrons (that are not deleted) in a table, with the number of
     * books they have on loan. Clicking a patron who has books on loan opens
     * a popup with the details of those books.
     */
    public void displayPatrons() {
        showingPatrons = true;
        final List<Patron> patronList = library.getPatrons();
        String[] columns = new String[]{"ID", "Name", "Phone", "Email", "Books on loan"};

        Object[][] data = new Object[patronList.size()][columns.length];
        for (int i = 0; i < patronList.size(); i++) {
            Patron patron = patronList.get(i);
            data[i][0] = patron.getId();
            data[i][1] = patron.getName();
            data[i][2] = patron.getPhone();
            data[i][3] = patron.getEmail();
            data[i][4] = patron.getBooks().size();
        }

        final JTable table = createTable(columns, data);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                if (row >= 0 && row < patronList.size()) {
                    Patron patron = patronList.get(row);
                    if (!patron.getBooks().isEmpty()) {
                        showBooksOfPatron(patron);
                    }
                }
            }
        });
        showTable(table, "Click a patron who has books on loan to see those books.");
    }

    // shows whichever table is currently displayed again (after a change)
    private void refresh() {
        if (showingPatrons) {
            displayPatrons();
        } else {
            displayBooks();
        }
    }

    private JTable createTable(String[] columns, Object[][] data) {
        DefaultTableModel model = new DefaultTableModel(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        if (columns[0].equals("ID")) {
            // narrow ID column, wider title/name column
            table.getColumnModel().getColumn(0).setPreferredWidth(40);
            table.getColumnModel().getColumn(1).setPreferredWidth(260);
        }
        return table;
    }

    private void showTable(JTable table, String hint) {
        this.getContentPane().removeAll();
        this.getContentPane().add(new JScrollPane(table), BorderLayout.CENTER);
        this.getContentPane().add(new JLabel(" " + hint), BorderLayout.SOUTH);
        this.revalidate();
        this.repaint();
    }

    private void showBooksOfPatron(Patron patron) {
        StringBuilder sb = new StringBuilder();
        sb.append(patron.getName()).append(" has ").append(patron.getBooks().size())
          .append(" book(s) on loan:\n");
        for (Book book : patron.getBooks()) {
            sb.append("\n").append(book.getDetailsLong()).append("\n");
        }
        showText(sb.toString(), "Books on loan");
    }

    private void showText(String text, String title) {
        JTextArea area = new JTextArea(text, 14, 40);
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), title, JOptionPane.INFORMATION_MESSAGE);
    }

    // ------------------------------------------------------------------
    // Operations (all of them run the matching Command)
    // ------------------------------------------------------------------

    /**
     * Run a command, show the error if it fails, and refresh the table.
     *
     * @return true if the command worked
     */
    private boolean runCommand(Command command) {
        try {
            CommandRunner.run(command, library, LocalDate.now());
            return true;
        } catch (LibraryException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        } finally {
            refresh();
        }
    }

    // Menu -> Books -> Issue: choose a patron and a book from drop-downs
    private void issueBook() {
        List<Patron> patrons = library.getPatrons();
        List<Book> available = new ArrayList<>();
        for (Book book : library.getBooks()) {
            if (!book.isOnLoan()) {
                available.add(book);
            }
        }
        if (patrons.isEmpty() || available.isEmpty()) {
            JOptionPane.showMessageDialog(this, "There must be at least one patron and one available book.",
                    "Issue book", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        List<String> patronNames = new ArrayList<>();
        for (Patron p : patrons) {
            patronNames.add(p.getDetailsShort() + " (" + p.getBooks().size() + " on loan)");
        }
        List<String> bookNames = new ArrayList<>();
        for (Book b : available) {
            bookNames.add(b.getDetailsShort());
        }
        JComboBox<String> patronBox = new JComboBox<>(patronNames.toArray(new String[0]));
        JComboBox<String> bookBox = new JComboBox<>(bookNames.toArray(new String[0]));

        int result = JOptionPane.showConfirmDialog(this,
                new Object[]{"Patron:", patronBox, "Book:", bookBox},
                "Issue a book", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        Patron patron = patrons.get(patronBox.getSelectedIndex());
        Book book = available.get(bookBox.getSelectedIndex());
        if (runCommand(new BorrowBook(patron.getId(), book.getId()))) {
            JOptionPane.showMessageDialog(this, book.getDetailsShort() + " was issued to "
                    + patron.getName() + ".\nDue date: " + book.getDueDate(),
                    "Book issued", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // Menu -> Books -> Return: choose a book that is on loan
    private void returnBook() {
        List<Book> onLoan = booksOnLoan();
        int index = choose("Return a book", "Book to return:", describeLoans(onLoan),
                "No books are on loan.");
        if (index < 0) {
            return;
        }
        Book book = onLoan.get(index);
        Patron patron = book.getLoan().getPatron();
        LocalDate dueDate = book.getDueDate();
        if (runCommand(new ReturnBook(patron.getId(), book.getId()))) {
            String message = book.getDetailsShort() + " was returned by " + patron.getName() + ".";
            if (LocalDate.now().isAfter(dueDate)) {
                message += "\nThe book is overdue by "
                        + ChronoUnit.DAYS.between(dueDate, LocalDate.now()) + " day(s).";
            }
            JOptionPane.showMessageDialog(this, message, "Book returned", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // Menu -> Books -> Renew: choose a book that is on loan
    private void renewBook() {
        List<Book> onLoan = booksOnLoan();
        int index = choose("Renew a book", "Book to renew:", describeLoans(onLoan),
                "No books are on loan.");
        if (index < 0) {
            return;
        }
        Book book = onLoan.get(index);
        Patron patron = book.getLoan().getPatron();
        if (runCommand(new RenewBook(patron.getId(), book.getId()))) {
            JOptionPane.showMessageDialog(this, book.getDetailsShort() + " was renewed.\nNew due date: "
                    + book.getDueDate(), "Book renewed", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // Menu -> Books -> Delete: choose one of the books that are not on loan
    private void deleteBook() {
        List<Book> deletable = new ArrayList<>();
        List<String> names = new ArrayList<>();
        for (Book book : library.getBooks()) {
            if (!book.isOnLoan()) {
                deletable.add(book);
                names.add(book.getDetailsShort());
            }
        }
        int index = choose("Delete a book", "Book to delete:", names,
                "There are no books that can be deleted (books on loan cannot be deleted).");
        if (index >= 0) {
            runCommand(new DeleteBook(deletable.get(index).getId()));
        }
    }

    // Menu -> Patrons -> Delete: choose one of the patrons without books on loan
    private void deletePatron() {
        List<Patron> deletable = new ArrayList<>();
        List<String> names = new ArrayList<>();
        for (Patron patron : library.getPatrons()) {
            if (patron.getBooks().isEmpty()) {
                deletable.add(patron);
                names.add(patron.getDetailsShort());
            }
        }
        int index = choose("Delete a patron", "Patron to delete:", names,
                "There are no patrons that can be deleted (patrons with books on loan cannot be deleted).");
        if (index >= 0) {
            runCommand(new DeletePatron(deletable.get(index).getId()));
        }
    }

    // Menu -> Patrons -> Loan History: choose a patron and see all of their loans
    private void showLoanHistory() {
        List<Patron> patrons = library.getPatrons();
        List<String> names = new ArrayList<>();
        for (Patron p : patrons) {
            names.add(p.getDetailsShort());
        }
        int index = choose("Loan history", "Patron:", names, "There are no patrons.");
        if (index < 0) {
            return;
        }
        Patron patron = patrons.get(index);

        String[] columns = {"Book", "Borrowed", "Due", "Returned"};
        List<Loan> loans = patron.getLoanHistory();
        Object[][] data = new Object[loans.size()][columns.length];
        for (int i = 0; i < loans.size(); i++) {
            Loan loan = loans.get(i);
            data[i][0] = loan.getBook().getDetailsShort();
            data[i][1] = loan.getStartDate();
            data[i][2] = loan.getDueDate();
            data[i][3] = loan.isReturned() ? loan.getReturnDate().toString() : "Not returned yet";
        }
        JScrollPane pane = new JScrollPane(createTable(columns, data));
        pane.setPreferredSize(new Dimension(560, 200));
        JOptionPane.showMessageDialog(this, pane, "Loan history of " + patron.getName(),
                JOptionPane.INFORMATION_MESSAGE);
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private List<Book> booksOnLoan() {
        List<Book> onLoan = new ArrayList<>();
        for (Book book : library.getBooks()) {
            if (book.isOnLoan()) {
                onLoan.add(book);
            }
        }
        return onLoan;
    }

    private List<String> describeLoans(List<Book> onLoan) {
        List<String> names = new ArrayList<>();
        for (Book book : onLoan) {
            names.add(book.getDetailsShort() + " (" + book.getLoan().getPatron().getName()
                    + ", due " + book.getDueDate() + ")");
        }
        return names;
    }

    /**
     * Show a drop-down list and let the user pick one option with the mouse.
     *
     * @return the index of the chosen option, or -1 if there was nothing to
     *         choose or the user cancelled
     */
    private int choose(String title, String message, List<String> options, String emptyMessage) {
        if (options.isEmpty()) {
            JOptionPane.showMessageDialog(this, emptyMessage, title, JOptionPane.INFORMATION_MESSAGE);
            return -1;
        }
        JComboBox<String> box = new JComboBox<>(options.toArray(new String[0]));
        int result = JOptionPane.showConfirmDialog(this, new Object[]{message, box}, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        return (result == JOptionPane.OK_OPTION) ? box.getSelectedIndex() : -1;
    }
}
