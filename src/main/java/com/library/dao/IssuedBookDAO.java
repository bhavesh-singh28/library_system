package com.library.dao;

import com.library.model.IssuedBook;
import java.util.List;

/**
 * Interface defining operations for checkout and return transactions.
 * Demonstrates Abstraction.
 */
public interface IssuedBookDAO {

    void issueBook(int bookId, int memberId, java.util.Date issueDate, java.util.Date dueDate);

    void returnBook(int issueId, java.util.Date returnDate, double fineAmount);

    IssuedBook findActiveIssue(int bookId, int memberId);

    IssuedBook findById(int id);

    List<IssuedBook> findOverdueIssues();

    List<IssuedBook> findActiveIssues();

    List<IssuedBook> findAll();

    int getIssuedBooksCount();

    int getOverdueCount();
}
