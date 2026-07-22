package com.library.service;

import com.library.dao.*;
import com.library.database.DatabaseInitializer;
import com.library.exception.BookNotFoundException;
import com.library.exception.BookUnavailableException;
import com.library.exception.InvalidUserException;
import com.library.exception.MemberNotFoundException;
import com.library.model.*;
import com.library.util.DateUtil;
import org.junit.jupiter.api.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class IntegrationTest {

    private static UserService userService;
    private static BookService bookService;
    private static MemberService memberService;
    private static IssueService issueService;
    private static ReportService reportService;

    private static final String TEST_ISBN = "9781234567890";
    private static final String TEST_MEMBER_ID = "MEM-TEST-999";

    @BeforeAll
    public static void setUp() {
        // Initialize DB schema & seed data
        DatabaseInitializer.initializeDatabase();

        // Initialize DAOs and Services
        UserDAO userDAO = new UserDAOImpl();
        BookDAO bookDAO = new BookDAOImpl();
        MemberDAO memberDAO = new MemberDAOImpl();
        IssuedBookDAO issuedBookDAO = new IssuedBookDAOImpl();

        userService = new UserServiceImpl(userDAO);
        bookService = new BookServiceImpl(bookDAO);
        memberService = new MemberServiceImpl(memberDAO);
        issueService = new IssueServiceImpl(bookDAO, memberDAO, issuedBookDAO);
        reportService = new ReportServiceImpl(issuedBookDAO);

        // Clear any old garbage in case tests were aborted previously
        cleanupData();
    }

    @AfterAll
    public static void tearDown() {
        cleanupData();
    }

    private static void cleanupData() {
        try {
            Book book = bookService.getBookByIsbn(TEST_ISBN);
            bookService.deleteBook(book.getId());
        } catch (Exception e) {
            // Ignored
        }

        try {
            Member member = memberService.getMemberByMemberId(TEST_MEMBER_ID);
            memberService.deleteMember(member.getId());
        } catch (Exception e) {
            // Ignored
        }
    }

    @Test
    @Order(1)
    public void testAuthentication() throws InvalidUserException {
        // Authenticate with seeded Admin credentials
        User user = userService.login("admin", "admin123");
        assertNotNull(user);
        assertEquals("ADMIN", user.getRole());

        // Authenticate with seeded Librarian credentials
        User lib = userService.login("librarian", "lib123");
        assertNotNull(lib);
        assertEquals("LIBRARIAN", lib.getRole());

        // Verify invalid login throws exception
        assertThrows(InvalidUserException.class, () -> {
            userService.login("admin", "wrongpassword");
        });
    }

    @Test
    @Order(2)
    public void testBookCataloging() throws BookNotFoundException {
        Book book = new Book(0, TEST_ISBN, "Test Book Title", "Test Author", "Test Publisher", 2026, 5, 5);
        bookService.addBook(book);

        Book found = bookService.getBookByIsbn(TEST_ISBN);
        assertNotNull(found);
        assertEquals("Test Book Title", found.getTitle());
        assertEquals("Test Author", found.getAuthor());

        // Test duplicate ISBN restriction
        assertThrows(IllegalArgumentException.class, () -> {
            Book duplicate = new Book(0, TEST_ISBN, "Dup Title", "Dup Author", "Dup Pub", 2026, 1, 1);
            bookService.addBook(duplicate);
        });
    }

    @Test
    @Order(3)
    public void testMemberEnrollment() throws MemberNotFoundException {
        Member member = new Member(0, TEST_MEMBER_ID, "Test Patron", "test@patron.com", "+11234567890", new Date());
        memberService.registerMember(member);

        Member found = memberService.getMemberByMemberId(TEST_MEMBER_ID);
        assertNotNull(found);
        assertEquals("Test Patron", found.getName());

        // Validate bad email format checks
        assertThrows(IllegalArgumentException.class, () -> {
            Member badMail = new Member(0, "MEM-BAD", "Bad Email", "bademail", "+11234567890", new Date());
            memberService.registerMember(badMail);
        });

        // Validate bad phone format checks
        assertThrows(IllegalArgumentException.class, () -> {
            Member badPhone = new Member(0, "MEM-BAD2", "Bad Phone", "bad@phone.com", "123", new Date());
            memberService.registerMember(badPhone);
        });
    }

    @Test
    @Order(4)
    public void testCheckoutAndReturnFlow() throws Exception {
        // Issue Book
        issueService.issueBook(TEST_ISBN, TEST_MEMBER_ID, new Date());

        // Validate copies decremented
        Book book = bookService.getBookByIsbn(TEST_ISBN);
        assertEquals(4, book.getAvailableCopies());

        // Prevent duplicate issue
        assertThrows(IllegalArgumentException.class, () -> {
            issueService.issueBook(TEST_ISBN, TEST_MEMBER_ID, new Date());
        });

        // Test fine calculation on return
        // Clean active loan and start a mock checkout
        cleanupData();

        Book testBook = new Book(0, TEST_ISBN, "Test Book Title", "Test Author", "Test Publisher", 2026, 1, 1);
        bookService.addBook(testBook);
        Member testMember = new Member(0, TEST_MEMBER_ID, "Test Patron", "test@patron.com", "+11234567890", new Date());
        memberService.registerMember(testMember);

        // Issue book on 2026-07-01 (overdue after 2026-07-15)
        Date issueDate = DateUtil.parseDate("2026-07-01");
        issueService.issueBook(TEST_ISBN, TEST_MEMBER_ID, issueDate);

        // Return on 2026-07-19 (4 days overdue: 19 - 15 = 4 days)
        // 4 * $0.50 = $2.00 fine
        Date returnDate = DateUtil.parseDate("2026-07-19");
        double fine = issueService.returnBook(TEST_ISBN, TEST_MEMBER_ID, returnDate);

        assertEquals(2.00, fine);

        // Check availability restored
        Book restoredBook = bookService.getBookByIsbn(TEST_ISBN);
        assertEquals(1, restoredBook.getAvailableCopies());
    }

    @Test
    @Order(5)
    public void testStatisticsReport() {
        Map<String, Integer> stats = reportService.getLibraryStatistics();
        assertNotNull(stats);
        assertTrue(stats.containsKey("Total Unique Titles"));
        assertTrue(stats.containsKey("Registered Members"));
        assertTrue(stats.containsKey("Currently Issued Books"));
        assertTrue(stats.containsKey("Overdue Checkouts"));
    }
}
