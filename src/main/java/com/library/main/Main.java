package com.library.main;

import com.library.dao.*;
import com.library.database.DatabaseInitializer;
import com.library.exception.*;
import com.library.model.*;
import com.library.service.*;
import com.library.util.*;

import java.text.ParseException;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Console entry-point for the Library Management System.
 * Implements a menu-driven, role-based dashboard.
 */
public class Main {

    private static UserService userService;
    private static BookService bookService;
    private static MemberService memberService;
    private static IssueService issueService;
    private static ReportService reportService;

    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println("     Welcome to the Library Management System     ");
        System.out.println("=================================================");
        System.out.println("Initializing database and checking schemas...");

        try {
            // Run automatic schema checks and migrations
            DatabaseInitializer.initializeDatabase();
            System.out.println("Database initialization completed successfully.\n");
        } catch (Exception e) {
            System.err.println("[CRITICAL ERROR] Failed to initialize the database: " + e.getMessage());
            System.err.println("Please verify your MySQL service is running and db.properties config is correct.");
            System.exit(1);
        }

        // Initialize DAOs
        UserDAO userDAO = new UserDAOImpl();
        BookDAO bookDAO = new BookDAOImpl();
        MemberDAO memberDAO = new MemberDAOImpl();
        IssuedBookDAO issuedBookDAO = new IssuedBookDAOImpl();

        // Initialize Services
        userService = new UserServiceImpl(userDAO);
        bookService = new BookServiceImpl(bookDAO);
        memberService = new MemberServiceImpl(memberDAO);
        issueService = new IssueServiceImpl(bookDAO, memberDAO, issuedBookDAO);
        reportService = new ReportServiceImpl(issuedBookDAO);

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n=================================");
            System.out.println("        SYSTEM HOME MENU         ");
            System.out.println("=================================");
            System.out.println("1. Login to Portal");
            System.out.println("2. System Shutdown");
            System.out.print("Please select an option (1-2): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    handleLoginFlow(scanner);
                    break;
                case "2":
                    System.out.println("\nShutting down Library Management System. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("[Error] Invalid selection. Please enter 1 or 2.");
            }
        }
        scanner.close();
    }

    private static void handleLoginFlow(Scanner scanner) {
        System.out.println("\n--- USER LOGIN PORTAL ---");
        System.out.print("Enter Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine().trim();

        try {
            User loggedUser = userService.login(username, password);
            System.out.println("\nLogin Successful!");
            
            // Polymorphically display dashboard description
            loggedUser.displayDashboard();

            if ("ADMIN".equalsIgnoreCase(loggedUser.getRole())) {
                runAdminMenu(scanner, loggedUser);
            } else if ("LIBRARIAN".equalsIgnoreCase(loggedUser.getRole())) {
                runLibrarianMenu(scanner, loggedUser);
            }
        } catch (InvalidUserException e) {
            System.out.println("\n[Login Failed] " + e.getMessage());
        }
    }

    // ==========================================
    // ADMINISTRATOR SUB-SYSTEMS
    // ==========================================

    private static void runAdminMenu(Scanner scanner, User user) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\n----------------------------------");
            System.out.println("  ADMIN CONTROL MENU (" + user.getUsername() + ")");
            System.out.println("----------------------------------");
            System.out.println("1. Book Catalog Management");
            System.out.println("2. Member Enrollment Management");
            System.out.println("3. Circulation & Issue Desk");
            System.out.println("4. System Reports & Analytics");
            System.out.println("5. Register New User Account");
            System.out.println("6. Logout / Exit Portal");
            System.out.print("Select department (1-6): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    runBookMenu(scanner);
                    break;
                case "2":
                    runMemberMenu(scanner);
                    break;
                case "3":
                    runCirculationMenu(scanner);
                    break;
                case "4":
                    viewSystemReports();
                    break;
                case "5":
                    handleRegisterUser(scanner);
                    break;
                case "6":
                    System.out.println("Logging out Administrator. Returning to Home...");
                    loggedIn = false;
                    break;
                default:
                    System.out.println("[Error] Invalid option. Select 1 to 6.");
            }
        }
    }

    private static void handleRegisterUser(Scanner scanner) {
        System.out.println("\n--- Create New System Account ---");
        String username = readString(scanner, "Enter Username: ", true);
        String password = readString(scanner, "Enter Password: ", true);
        String email = readEmail(scanner, "Enter Contact Email: ");
        String phone = readPhone(scanner, "Enter Phone Number: ");
        
        System.out.print("Enter Role (ADMIN / LIBRARIAN): ");
        String role = scanner.nextLine().trim().toUpperCase();

        try {
            userService.registerUser(username, password, email, phone, role);
            System.out.println("\n[Success] User '" + username + "' enrolled successfully with role " + role + ".");
        } catch (IllegalArgumentException e) {
            System.out.println("\n[Error] Failed to create user: " + e.getMessage());
        }
    }

    private static void runBookMenu(Scanner scanner) {
        boolean active = true;
        while (active) {
            System.out.println("\n--- Book Catalog Management ---");
            System.out.println("1. Add New Book");
            System.out.println("2. Update Book Details");
            System.out.println("3. Remove Book from Catalog");
            System.out.println("4. Search Book Catalog");
            System.out.println("5. View All Cataloged Books");
            System.out.println("6. Check Book Availability");
            System.out.println("7. Return to main dashboard");
            System.out.print("Select catalog action (1-7): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    handleAddBook(scanner);
                    break;
                case "2":
                    handleUpdateBook(scanner);
                    break;
                case "3":
                    handleDeleteBook(scanner);
                    break;
                case "4":
                    handleSearchBooks(scanner);
                    break;
                case "5":
                    handleViewAllBooks();
                    break;
                case "6":
                    handleCheckAvailability(scanner);
                    break;
                case "7":
                    active = false;
                    break;
                default:
                    System.out.println("[Error] Selection out of bounds.");
            }
        }
    }

    private static void handleAddBook(Scanner scanner) {
        System.out.println("\n--- Add Book details ---");
        String isbn = readIsbn(scanner, "Enter ISBN: ");
        String title = readString(scanner, "Enter Title: ", true);
        String author = readString(scanner, "Enter Author: ", true);
        String publisher = readString(scanner, "Enter Publisher: ", true);
        int publishedYear = readIntRange(scanner, "Enter Published Year (1000-2100): ", 1000, 2100);
        int totalCopies = readPositiveInt(scanner, "Enter Total Copies: ");

        Book book = new Book(0, isbn, title, author, publisher, publishedYear, totalCopies, totalCopies);
        try {
            bookService.addBook(book);
            System.out.println("\n[Success] Book '" + title + "' added to catalog successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println("\n[Error] " + e.getMessage());
        }
    }

    private static void handleUpdateBook(Scanner scanner) {
        System.out.println("\n--- Update Book details ---");
        int id = readInt(scanner, "Enter Book database ID to modify: ");
        try {
            Book existing = bookService.getBookById(id);
            System.out.println("Modifying: " + existing.getTitle() + " by " + existing.getAuthor());

            System.out.print("Enter ISBN [" + existing.getIsbn() + "] (Press enter to skip): ");
            String isbnInput = scanner.nextLine().trim();
            String isbn = isbnInput.isEmpty() ? existing.getIsbn() : isbnInput;
            if (!isbnInput.isEmpty() && !InputValidator.isValidIsbn(isbn)) {
                System.out.println("[Error] Invalid ISBN format. Update aborted.");
                return;
            }

            System.out.print("Enter Title [" + existing.getTitle() + "] (Press enter to skip): ");
            String titleInput = scanner.nextLine().trim();
            String title = titleInput.isEmpty() ? existing.getTitle() : titleInput;

            System.out.print("Enter Author [" + existing.getAuthor() + "] (Press enter to skip): ");
            String authorInput = scanner.nextLine().trim();
            String author = authorInput.isEmpty() ? existing.getAuthor() : authorInput;

            System.out.print("Enter Publisher [" + existing.getPublisher() + "] (Press enter to skip): ");
            String publisherInput = scanner.nextLine().trim();
            String publisher = publisherInput.isEmpty() ? existing.getPublisher() : publisherInput;

            System.out.print("Enter Published Year [" + existing.getPublishedYear() + "] (Press enter to skip): ");
            String yearInput = scanner.nextLine().trim();
            int year = yearInput.isEmpty() ? existing.getPublishedYear() : Integer.parseInt(yearInput);

            int totalCopies = readPositiveInt(scanner, "Enter new Total Copies: ");
            int availableCopies = readPositiveInt(scanner, "Enter new Available Copies: ");

            Book book = new Book(id, isbn, title, author, publisher, year, totalCopies, availableCopies);
            bookService.updateBook(book);
            System.out.println("\n[Success] Book ID " + id + " updated successfully.");
        } catch (BookNotFoundException | IllegalArgumentException e) {
            System.out.println("\n[Error] " + e.getMessage());
        }
    }

    private static void handleDeleteBook(Scanner scanner) {
        System.out.println("\n--- Remove Book from catalog ---");
        int id = readInt(scanner, "Enter Book Database ID to delete: ");
        try {
            bookService.deleteBook(id);
            System.out.println("\n[Success] Book deleted successfully.");
        } catch (BookNotFoundException e) {
            System.out.println("\n[Error] " + e.getMessage());
        }
    }

    private static void handleSearchBooks(Scanner scanner) {
        System.out.print("\nEnter keyword to search (Title/Author/ISBN): ");
        String query = scanner.nextLine().trim();
        List<Book> list = bookService.searchBooks(query);
        printBookTable(list);
    }

    private static void handleViewAllBooks() {
        List<Book> list = bookService.getAllBooks();
        printBookTable(list);
    }

    private static void handleCheckAvailability(Scanner scanner) {
        System.out.print("\nEnter ISBN to verify status: ");
        String isbn = scanner.nextLine().trim();
        try {
            Book book = bookService.getBookByIsbn(isbn);
            System.out.println("\nBook Found: '" + book.getTitle() + "'");
            System.out.println("  Total Inventory: " + book.getTotalCopies() + " copies");
            System.out.println("  Available Now:   " + book.getAvailableCopies() + " copies");
            if (book.getAvailableCopies() > 0) {
                System.out.println("  Status:          AVAILABLE");
            } else {
                System.out.println("  Status:          OUT OF STOCK");
            }
        } catch (BookNotFoundException e) {
            System.out.println("\n[Error] " + e.getMessage());
        }
    }

    private static void printBookTable(List<Book> list) {
        if (list.isEmpty()) {
            System.out.println("\nNo books matched the specified description.");
            return;
        }
        System.out.println("\n" + "=".repeat(128));
        System.out.printf("| %-4s | %-13s | %-35s | %-25s | %-25s | %-4s | %-5s | %-5s |\n",
                "ID", "ISBN", "Title", "Author", "Publisher", "Year", "Total", "Avail");
        System.out.println("-".repeat(128));
        for (Book b : list) {
            System.out.printf("| %-4d | %-13s | %-35.35s | %-25.25s | %-25.25s | %-4d | %-5d | %-5d |\n",
                    b.getId(), b.getIsbn(), b.getTitle(), b.getAuthor(), b.getPublisher(), b.getPublishedYear(), b.getTotalCopies(), b.getAvailableCopies());
        }
        System.out.println("=".repeat(128));
    }

    private static void runMemberMenu(Scanner scanner) {
        boolean active = true;
        while (active) {
            System.out.println("\n--- Member Enrollment Management ---");
            System.out.println("1. Register Member");
            System.out.println("2. Update Member Details");
            System.out.println("3. Revoke/Delete Member Account");
            System.out.println("4. Search Member by Member ID");
            System.out.println("5. View All Enrolled Members");
            System.out.println("6. Return to main dashboard");
            System.out.print("Select enrollment action (1-6): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    handleRegisterMember(scanner);
                    break;
                case "2":
                    handleUpdateMember(scanner);
                    break;
                case "3":
                    handleDeleteMember(scanner);
                    break;
                case "4":
                    handleSearchMember(scanner);
                    break;
                case "5":
                    handleViewAllMembers();
                    break;
                case "6":
                    active = false;
                    break;
                default:
                    System.out.println("[Error] Selection out of bounds.");
            }
        }
    }

    private static void handleRegisterMember(Scanner scanner) {
        System.out.println("\n--- Register Member ---");
        String memberId = readString(scanner, "Enter Member ID (e.g. MEM-1001): ", true);
        String name = readString(scanner, "Enter Name: ", true);
        String email = readEmail(scanner, "Enter Email: ");
        String phone = readPhone(scanner, "Enter Phone: ");

        Member member = new Member(0, memberId, name, email, phone, new Date());
        try {
            memberService.registerMember(member);
            System.out.println("\n[Success] Member '" + name + "' enrolled successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println("\n[Error] " + e.getMessage());
        }
    }

    private static void handleUpdateMember(Scanner scanner) {
        System.out.println("\n--- Update Member ---");
        int id = readInt(scanner, "Enter Member database ID to edit: ");
        try {
            Member existing = memberService.getMemberById(id);
            System.out.println("Editing Profile: " + existing.getName() + " (" + existing.getMemberId() + ")");

            System.out.print("Enter Member ID [" + existing.getMemberId() + "] (Press enter to skip): ");
            String idInput = scanner.nextLine().trim();
            String memberId = idInput.isEmpty() ? existing.getMemberId() : idInput;

            System.out.print("Enter Name [" + existing.getName() + "] (Press enter to skip): ");
            String nameInput = scanner.nextLine().trim();
            String name = nameInput.isEmpty() ? existing.getName() : nameInput;

            System.out.print("Enter Email [" + existing.getEmail() + "] (Press enter to skip): ");
            String emailInput = scanner.nextLine().trim();
            String email = emailInput.isEmpty() ? existing.getEmail() : emailInput;
            if (!emailInput.isEmpty() && !InputValidator.isValidEmail(email)) {
                System.out.println("[Error] Invalid email format. Update aborted.");
                return;
            }

            System.out.print("Enter Phone [" + existing.getPhone() + "] (Press enter to skip): ");
            String phoneInput = scanner.nextLine().trim();
            String phone = phoneInput.isEmpty() ? existing.getPhone() : phoneInput;
            if (!phoneInput.isEmpty() && !InputValidator.isValidPhone(phone)) {
                System.out.println("[Error] Invalid phone format. Update aborted.");
                return;
            }

            Member updated = new Member(id, memberId, name, email, phone, existing.getRegisteredDate());
            memberService.updateMember(updated);
            System.out.println("\n[Success] Member Profile updated successfully.");
        } catch (MemberNotFoundException | IllegalArgumentException e) {
            System.out.println("\n[Error] " + e.getMessage());
        }
    }

    private static void handleDeleteMember(Scanner scanner) {
        System.out.println("\n--- Remove Member profile ---");
        int id = readInt(scanner, "Enter Member database ID to delete: ");
        try {
            memberService.deleteMember(id);
            System.out.println("\n[Success] Member enrollment record deleted successfully.");
        } catch (MemberNotFoundException e) {
            System.out.println("\n[Error] " + e.getMessage());
        }
    }

    private static void handleSearchMember(Scanner scanner) {
        System.out.print("\nEnter Member ID (e.g. MEM-1001) to look up: ");
        String memberId = scanner.nextLine().trim();
        try {
            Member member = memberService.getMemberByMemberId(memberId);
            System.out.println("\nMember Profile Found:");
            System.out.println("  DB ID:           " + member.getId());
            System.out.println("  Member ID:       " + member.getMemberId());
            System.out.println("  Name:            " + member.getName());
            System.out.println("  Email Address:   " + member.getEmail());
            System.out.println("  Phone Number:    " + member.getPhone());
            System.out.println("  Registered Date: " + DateUtil.formatDate(member.getRegisteredDate()));
        } catch (MemberNotFoundException e) {
            System.out.println("\n[Error] " + e.getMessage());
        }
    }

    private static void handleViewAllMembers() {
        List<Member> list = memberService.getAllMembers();
        if (list.isEmpty()) {
            System.out.println("\nNo members registered in the database.");
            return;
        }
        System.out.println("\n" + "=".repeat(108));
        System.out.printf("| %-4s | %-12s | %-25s | %-30s | %-15s | %-10s |\n",
                "ID", "Member ID", "Name", "Email", "Phone", "Reg Date");
        System.out.println("-".repeat(108));
        for (Member m : list) {
            System.out.printf("| %-4d | %-12s | %-25.25s | %-30.30s | %-15s | %-10s |\n",
                    m.getId(), m.getMemberId(), m.getName(), m.getEmail(), m.getPhone(), DateUtil.formatDate(m.getRegisteredDate()));
        }
        System.out.println("=".repeat(108));
    }

    private static void runCirculationMenu(Scanner scanner) {
        boolean active = true;
        while (active) {
            System.out.println("\n--- Circulation & Issue Desk ---");
            System.out.println("1. Issue Book to Member");
            System.out.println("2. Check-in/Return Borrowed Book");
            System.out.println("3. View Active Loan Registry");
            System.out.println("4. List Overdue Accounts");
            System.out.println("5. View All Checkout Transactions");
            System.out.println("6. Return to main dashboard");
            System.out.print("Select action (1-6): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    handleIssueBook(scanner);
                    break;
                case "2":
                    handleReturnBook(scanner);
                    break;
                case "3":
                    handleViewActiveIssues();
                    break;
                case "4":
                    handleViewOverdueBooks();
                    break;
                case "5":
                    handleViewAllTransactions();
                    break;
                case "6":
                    active = false;
                    break;
                default:
                    System.out.println("[Error] Choice is invalid.");
            }
        }
    }

    private static void handleIssueBook(Scanner scanner) {
        System.out.println("\n--- Issue Book Checkout ---");
        String isbn = readIsbn(scanner, "Enter Book ISBN: ");
        String memberId = readString(scanner, "Enter Member ID: ", true);

        System.out.print("Enter Issue Date (yyyy-MM-dd) [Leave blank for today]: ");
        String dateStr = scanner.nextLine().trim();
        Date issueDate = new Date();
        if (!dateStr.isEmpty()) {
            try {
                issueDate = DateUtil.parseDate(dateStr);
            } catch (ParseException e) {
                System.out.println("[Error] Date parsing failed. Using current timestamp instead.");
            }
        }

        try {
            issueService.issueBook(isbn, memberId, issueDate);
            System.out.println("\n[Success] Checkout complete. Book issued successfully.");
            System.out.println("  Due Date (14 Days): " + DateUtil.formatDate(DateUtil.addDays(issueDate, 14)));
        } catch (BookNotFoundException | MemberNotFoundException | BookUnavailableException | IllegalArgumentException e) {
            System.out.println("\n[Checkout Failed] " + e.getMessage());
        }
    }

    private static void handleReturnBook(Scanner scanner) {
        System.out.println("\n--- Check-in Return Book ---");
        String isbn = readIsbn(scanner, "Enter Book ISBN: ");
        String memberId = readString(scanner, "Enter Member ID: ", true);

        System.out.print("Enter Return Date (yyyy-MM-dd) [Leave blank for today]: ");
        String dateStr = scanner.nextLine().trim();
        Date returnDate = new Date();
        if (!dateStr.isEmpty()) {
            try {
                returnDate = DateUtil.parseDate(dateStr);
            } catch (ParseException e) {
                System.out.println("[Error] Date parsing failed. Using current timestamp instead.");
            }
        }

        try {
            double fine = issueService.returnBook(isbn, memberId, returnDate);
            System.out.println("\n[Success] Return processed successfully.");
            if (fine > 0.00) {
                System.out.printf("  Status: Overdue! Fines accumulated: $%.2f\n", fine);
            } else {
                System.out.println("  Status: Returned on time. No outstanding fines.");
            }
        } catch (BookNotFoundException | MemberNotFoundException | IllegalArgumentException e) {
            System.out.println("\n[Return Failed] " + e.getMessage());
        }
    }

    private static void handleViewActiveIssues() {
        List<IssuedBook> activeList = issueService.getActiveIssues();
        printIssuedBooksTable(activeList, "ACTIVE LOAN REGISTRY");
    }

    private static void handleViewOverdueBooks() {
        List<IssuedBook> overdueList = issueService.getOverdueBooks();
        printIssuedBooksTable(overdueList, "OVERDUE BOOK ALERTS");
    }

    private static void handleViewAllTransactions() {
        List<IssuedBook> list = issueService.getAllTransactions();
        printIssuedBooksTable(list, "ALL HISTORICAL TRANSACTIONS");
    }

    private static void printIssuedBooksTable(List<IssuedBook> list, String header) {
        System.out.println("\n" + "=".repeat(128));
        System.out.println("                       " + header);
        System.out.println("=".repeat(128));
        if (list.isEmpty()) {
            System.out.println("No matching transaction files found.");
            return;
        }
        System.out.printf("| %-4s | %-25s | %-12s | %-20s | %-10s | %-10s | %-10s | %-8s |\n",
                "ID", "Book Title", "Member ID", "Member Name", "Issue Date", "Due Date", "Ret Date", "Fine");
        System.out.println("-".repeat(128));
        for (IssuedBook ib : list) {
            String retVal = ib.getReturnDate() == null ? "Not Ret" : DateUtil.formatDate(ib.getReturnDate());
            System.out.printf("| %-4d | %-25.25s | %-12s | %-20.20s | %-10s | %-10s | %-10s | $%-6.2f |\n",
                    ib.getId(), ib.getBook().getTitle(), ib.getMember().getMemberId(), ib.getMember().getName(),
                    DateUtil.formatDate(ib.getIssueDate()), DateUtil.formatDate(ib.getDueDate()), retVal, ib.getFineAmount());
        }
        System.out.println("=".repeat(128));
    }

    private static void viewSystemReports() {
        Map<String, Integer> metrics = reportService.getLibraryStatistics();
        System.out.println("\n================================================");
        System.out.println("       LIBRARY REPORT INDEX & STATS             ");
        System.out.println("================================================");
        System.out.printf("| %-30s | %-8s |\n", "Metric Category Description", "Count");
        System.out.println("-".repeat(48));
        for (Map.Entry<String, Integer> entry : metrics.entrySet()) {
            System.out.printf("| %-30s | %-8d |\n", entry.getKey(), entry.getValue());
        }
        System.out.println("================================================");
    }

    // ==========================================
    // LIBRARIAN SUB-SYSTEMS
    // ==========================================

    private static void runLibrarianMenu(Scanner scanner, User user) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\n----------------------------------");
            System.out.println(" LIBRARIAN CONTROL MENU (" + user.getUsername() + ")");
            System.out.println("----------------------------------");
            System.out.println("1. Search Book Catalog");
            System.out.println("2. View All Cataloged Books");
            System.out.println("3. Check Book Availability");
            System.out.println("4. View Enrolled Members");
            System.out.println("5. Issue Book (Circulation Desk)");
            System.out.println("6. Return Book (Circulation Desk)");
            System.out.println("7. View Active Loan Registry");
            System.out.println("8. View Overdue Alerts");
            System.out.println("9. Logout / Exit Portal");
            System.out.print("Select action (1-9): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    handleSearchBooks(scanner);
                    break;
                case "2":
                    handleViewAllBooks();
                    break;
                case "3":
                    handleCheckAvailability(scanner);
                    break;
                case "4":
                    handleViewAllMembers();
                    break;
                case "5":
                    handleIssueBook(scanner);
                    break;
                case "6":
                    handleReturnBook(scanner);
                    break;
                case "7":
                    handleViewActiveIssues();
                    break;
                case "8":
                    handleViewOverdueBooks();
                    break;
                case "9":
                    System.out.println("Logging out Librarian. Returning to Home...");
                    loggedIn = false;
                    break;
                default:
                    System.out.println("[Error] Selection out of bounds.");
            }
        }
    }

    // ==========================================
    // CLI SAFE INPUT CONVERSIONS & VALIDATORS
    // ==========================================

    private static String readString(Scanner scanner, String prompt, boolean required) {
        while (true) {
            System.out.print(prompt);
            String val = scanner.nextLine().trim();
            if (required && val.isEmpty()) {
                System.out.println("[Error] Required field. Cannot be blank.");
                continue;
            }
            return val;
        }
    }

    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String val = scanner.nextLine().trim();
            try {
                return Integer.parseInt(val);
            } catch (NumberFormatException e) {
                System.out.println("[Error] Please enter a valid numerical ID.");
            }
        }
    }

    private static int readPositiveInt(Scanner scanner, String prompt) {
        while (true) {
            int val = readInt(scanner, prompt);
            if (val < 0) {
                System.out.println("[Error] Value must be non-negative.");
                continue;
            }
            return val;
        }
    }

    private static int readIntRange(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            int val = readInt(scanner, prompt);
            if (val < min || val > max) {
                System.out.printf("[Error] Value must be within range %d to %d.\n", min, max);
                continue;
            }
            return val;
        }
    }

    /**
     * Reads a valid email from the user via CLI.
     * Validates pattern matches standard email format.
     */
    private static String readEmail(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String email = scanner.nextLine().trim();
            if (email.isEmpty()) {
                System.out.println("[Error] Email is required.");
                continue;
            }
            if (!InputValidator.isValidEmail(email)) {
                System.out.println("[Error] Invalid email address pattern (e.g. user@domain.com).");
                continue;
            }
            return email;
        }
    }

    /**
     * Reads a valid phone number from the user via CLI.
     * Validates format allows starting '+' and 10 to 15 digits.
     */
    private static String readPhone(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String phone = scanner.nextLine().trim();
            if (phone.isEmpty()) {
                System.out.println("[Error] Phone number is required.");
                continue;
            }
            if (!InputValidator.isValidPhone(phone)) {
                System.out.println("[Error] Invalid phone format. Must contain 10 to 15 digits.");
                continue;
            }
            return phone;
        }
    }

    /**
     * Reads a valid ISBN (10 or 13 digits) from the user via CLI.
     */
    private static String readIsbn(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String isbn = scanner.nextLine().trim();
            if (isbn.isEmpty()) {
                System.out.println("[Error] ISBN code is required.");
                continue;
            }
            if (!InputValidator.isValidIsbn(isbn)) {
                System.out.println("[Error] Invalid ISBN format. Should be 10 or 13 digits.");
                continue;
            }
            return isbn;
        }
    }
}
