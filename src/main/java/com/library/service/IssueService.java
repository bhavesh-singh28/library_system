package com.library.service;

import com.library.exception.BookNotFoundException;
import com.library.exception.BookUnavailableException;
import com.library.exception.MemberNotFoundException;
import com.library.model.IssuedBook;

import java.util.Date;
import java.util.List;

/**
 * Interface defining services for borrowing operations (issue, return, due date management, fine calculation).
 * Demonstrates Abstraction.
 */
public interface IssueService {

    /**
     * Issues a book to a member. Calculates due date automatically (14 days).
     * Prevents issuing if book is unavailable or if book is already checked out by the member.
     *
     * @param isbn     ISBN of the book.
     * @param memberId Member ID string.
     * @param issueDate Date of issue.
     * @throws BookNotFoundException     if book isn't cataloged.
     * @throws MemberNotFoundException   if member isn't registered.
     * @throws BookUnavailableException  if available copies are 0.
     * @throws IllegalArgumentException  if duplicate checkout is attempted.
     */
    void issueBook(String isbn, String memberId, Date issueDate)
            throws BookNotFoundException, MemberNotFoundException, BookUnavailableException;

    /**
     * Returns an issued book. Calculates any overdue fine.
     *
     * @param isbn       ISBN of the book.
     * @param memberId   Member ID string.
     * @param returnDate Date of return.
     * @return Accumulated fine amount (0.00 if returned on time).
     * @throws BookNotFoundException   if book isn't cataloged.
     * @throws MemberNotFoundException if member isn't registered.
     */
    double returnBook(String isbn, String memberId, Date returnDate)
            throws BookNotFoundException, MemberNotFoundException;

    List<IssuedBook> getOverdueBooks();

    List<IssuedBook> getActiveIssues();

    List<IssuedBook> getAllTransactions();
}
