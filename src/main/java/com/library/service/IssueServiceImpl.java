package com.library.service;

import com.library.dao.BookDAO;
import com.library.dao.IssuedBookDAO;
import com.library.dao.MemberDAO;
import com.library.exception.BookNotFoundException;
import com.library.exception.BookUnavailableException;
import com.library.exception.MemberNotFoundException;
import com.library.model.Book;
import com.library.model.IssuedBook;
import com.library.model.Member;
import com.library.util.DateUtil;

import java.util.Date;
import java.util.List;

/**
 * Service implementation containing logic for checking out/returning books and computing overdue penalties.
 */
public class IssueServiceImpl implements IssueService {

    private static final int STANDARD_BORROW_DAYS = 14;
    private static final double FINE_RATE_PER_DAY = 0.50; // $0.50 per day overdue

    private final BookDAO bookDAO;
    private final MemberDAO memberDAO;
    private final IssuedBookDAO issuedBookDAO;

    public IssueServiceImpl(BookDAO bookDAO, MemberDAO memberDAO, IssuedBookDAO issuedBookDAO) {
        this.bookDAO = bookDAO;
        this.memberDAO = memberDAO;
        this.issuedBookDAO = issuedBookDAO;
    }

    @Override
    public void issueBook(String isbn, String memberId, Date issueDate)
            throws BookNotFoundException, MemberNotFoundException, BookUnavailableException {

        // 1. Resolve and Validate Book
        String normalizedIsbn = isbn.replaceAll("[\\s-]", "");
        Book book = bookDAO.findByIsbn(normalizedIsbn);
        if (book == null) {
            throw new BookNotFoundException("Checkout failed: Book with ISBN " + isbn + " is not cataloged.");
        }

        // 2. Resolve and Validate Member
        Member member = memberDAO.findByMemberId(memberId);
        if (member == null) {
            throw new MemberNotFoundException("Checkout failed: Member ID " + memberId + " is not registered.");
        }

        // 3. Prevent duplicate checkouts (same book currently held by same member)
        IssuedBook activeIssue = issuedBookDAO.findActiveIssue(book.getId(), member.getId());
        if (activeIssue != null) {
            throw new IllegalArgumentException("Checkout failed: Book '" + book.getTitle() + "' is already checked out by member '" + member.getName() + "'.");
        }

        // 4. Verify book availability
        if (book.getAvailableCopies() <= 0) {
            throw new BookUnavailableException("Checkout failed: All copies of '" + book.getTitle() + "' are currently issued out.");
        }

        // 5. Calculate due date (standard period is 14 days)
        Date dueDate = DateUtil.addDays(issueDate, STANDARD_BORROW_DAYS);

        // 6. Perform database transaction
        issuedBookDAO.issueBook(book.getId(), member.getId(), issueDate, dueDate);
    }

    @Override
    public double returnBook(String isbn, String memberId, Date returnDate)
            throws BookNotFoundException, MemberNotFoundException {

        String normalizedIsbn = isbn.replaceAll("[\\s-]", "");
        Book book = bookDAO.findByIsbn(normalizedIsbn);
        if (book == null) {
            throw new BookNotFoundException("Return failed: Book with ISBN " + isbn + " is not cataloged.");
        }

        Member member = memberDAO.findByMemberId(memberId);
        if (member == null) {
            throw new MemberNotFoundException("Return failed: Member ID " + memberId + " is not registered.");
        }

        // Locate active checkout record
        IssuedBook activeIssue = issuedBookDAO.findActiveIssue(book.getId(), member.getId());
        if (activeIssue == null) {
            throw new IllegalArgumentException("Return failed: No active checkout record found for Book '" + book.getTitle() + "' issued to member '" + member.getName() + "'.");
        }

        if (returnDate.before(activeIssue.getIssueDate())) {
            throw new IllegalArgumentException("Return failed: Return date cannot be earlier than checkout issue date (" + DateUtil.formatDate(activeIssue.getIssueDate()) + ").");
        }

        // Calculate fine dynamically
        double fineAmount = 0.00;
        int overdueDays = DateUtil.getDaysBetween(activeIssue.getDueDate(), returnDate);
        if (overdueDays > 0) {
            fineAmount = overdueDays * FINE_RATE_PER_DAY;
        }

        // Perform database transaction to return the book and update copies count
        issuedBookDAO.returnBook(activeIssue.getId(), returnDate, fineAmount);

        return fineAmount;
    }

    @Override
    public List<IssuedBook> getOverdueBooks() {
        return issuedBookDAO.findOverdueIssues();
    }

    @Override
    public List<IssuedBook> getActiveIssues() {
        return issuedBookDAO.findActiveIssues();
    }

    @Override
    public List<IssuedBook> getAllTransactions() {
        return issuedBookDAO.findAll();
    }
}
