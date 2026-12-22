# CMP5332 Interactive Library System: viva notes

Use this to understand and explain the code. In the viva you must be able to explain every feature you claim,
so read the classes mentioned here and run the system yourself before the viva.

## How to run
- Command line: run `bcu.cmp5332.librarysystem.main.Main`, then type `help`. `loadgui` opens the GUI from the command line.
- Unit tests: right-click `src/.../test` > Run As > JUnit Test (JUnit 4 is already on the build path).
- Working directory must be the project folder (the data files are read from `./resources/data/`).

## Feature map (checklist number to where it lives)
| Checklist | What | Where |
|---|---|---|
| 4.1 | Add patrons | `AddPatron`, `Patron`, `Library.addPatron` |
| 4.2 | Show book | `ShowBook`, `Book.getDetailsLong()` |
| 4.3 | Show patron + borrowed books | `ShowPatron`, `Patron.getDetailsLong()` |
| 4.4 | List patrons | `ListPatrons` |
| 4.5 | Borrow (creates a `Loan`) | `BorrowBook`, `Patron.borrowBook`, `Loan` |
| 4.6 | Return | `ReturnBook`, `Patron.returnBook` |
| 4.7 | Renew | `RenewBook`, `Patron.renewBook`, `Book.setDueDate` |
| 4.8 | Save/load 3 files | `BookDataManager`, `PatronDataManager`, `LoanDataManager`, `LibraryData`, `Main` (saves on `exit`) |
| 5.1 / 5.2 | publisher / email, saved + loaded | `Book`, `Patron`, `AddBook`, `AddPatron`, the data managers, `AddBookWindow`, `AddPatronWindow` |
| 5.3 | Unit tests | `test/BookTest`, `PatronTest` (plus `LibraryTest`, `CommandsTest`) |
| 6.1 to 6.4 | GUI popups, patron view, add patron | `MainWindow`, `AddPatronWindow` |
| 6.5 | Save after each change + rollback | `CommandRunner`, `Library.copy()` / `restoreFrom()` |
| 7.1 / 7.2 | Soft delete | `DeleteBook`, `DeletePatron`, `deleted` flag in `Book` / `Patron` |
| 7.3 | Borrow limit (default 2) | `Library.getMaxBooksPerPatron()`, checked in `BorrowBook` |
| 7.4 | GUI delete | `MainWindow.deleteBook()` / `deletePatron()` |
| 7.5 | Javadoc | `DeleteBook`, `DeletePatron`, `Book/Patron.setDeleted/isDeleted`, the `doc` folder |
| 8.1 | Loan history | `LoanHistory` command, `Patron.getLoanHistory()`, GUI: Patrons > Loan History |
| 8.2 to 8.4 | GUI Issue / Return / Renew | `MainWindow.issueBook()` / `returnBook()` / `renewBook()` |

## Design decisions you should be able to justify
1. **Command pattern.** Every operation is a `Command` object (`execute(Library, LocalDate)`). The command-line parser and the GUI
   create the *same* commands, so the rules (limit, soft delete, validation) exist in one place. The brief requires the GUI to use Commands.
2. **`CommandRunner`.** All commands go through it. For a command whose `changesState()` is true it: (a) takes a snapshot with `Library.copy()`,
   (b) executes, (c) saves with `LibraryData.store`. If executing or saving fails, `Library.restoreFrom(snapshot)` rolls back memory,
   the old state is written back to the files (best effort), and the user gets an error message. Success messages are held back
   until the save has worked, so the user is never told "added" for something that was rolled back.
3. **Soft delete.** `getBooks()`/`getPatrons()` hide deleted items (so the views and commands never see them); `getAllBooks()`/`getAllPatrons()`
   include them (used when saving, and to create new ids, so an id is never reused).
4. **Loan history.** A `Loan` has a `returnDate`. Returning a book sets it and keeps the loan in `Patron.loanHistory`; `Patron.books` only holds the books currently on loan.
   `loans.txt` stores all loans: `patronId::bookId::start::due::returnDate::` (returnDate empty while still on loan).
5. **File format is backward compatible.** Old 4-column `books.txt` and 3-column `patrons.txt` still load (missing columns get defaults).
6. **Skeleton rules respected.** No existing method was removed; constructors, `getDetailsShort()`, `loadData`, etc. keep their signatures.
   New things were added (extra constructors, `Command.changesState()`, new commands/classes).
7. **Validation.** `InputValidator` rejects empty titles/names and any text containing `::` or a new line (it would corrupt the text files).

## Things the checklist asks that this code does NOT do for you
- **Package rename.** The skeleton asks you to rename `cmp5332` to your group number. This is still `bcu.cmp5332...`. Do it in Eclipse (Refactor > Rename on the package) and re-run the tests.
- **"Implemented by / Reviewed by".** The checklist says each feature must be implemented by one team member and reviewed by another.
  Fill in the table honestly with your real split, and each of you should read the features you reviewed.
- **Mouse-only (80%+ band, Note 2).** Issue / Return / Renew / Delete use drop-down lists and tables only. The *Add* forms necessarily contain text fields (you must type a title or name).
  Check with your tutor that this reading of the note is what they expect.

## Likely viva questions (practise answering these)
- Why a `Command` interface instead of putting logic in the GUI? What happens if you add a new operation?
- What is the difference between `getBooks()` and `getAllBooks()`? Why does `AddBook` use `getNextBookId()`?
- Walk through `BorrowBook`: which objects are created/changed (`Loan`, `Book.loan`, `Patron.books`, `Patron.loanHistory`)?
- How does rollback work? What if the first file saves and the second fails?
- Why is `Library.copy()` a *deep* copy, and what would go wrong with a shallow one?
- How would you change the borrow limit, or the loan period?
- Which parts are encapsulated (private fields, unmodifiable lists), and why?
