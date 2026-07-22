package com.library.model;

import java.util.Date;

/**
 * Class representing a book check-out record.
 * Demonstrates Composition/Association and Encapsulation.
 */
public class IssuedBook {
    private int id;
    private Book book;          // Composition: Composed of Book
    private Member member;      // Composition: Composed of Member
    private Date issueDate;
    private Date dueDate;
    private Date returnDate;    // Null if not returned yet
    private double fineAmount;

    public IssuedBook() {}

    public IssuedBook(int id, Book book, Member member, Date issueDate, Date dueDate, Date returnDate, double fineAmount) {
        this.id = id;
        this.book = book;
        this.member = member;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.fineAmount = fineAmount;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public Member getMember() {
        return member;
    }

    public void setMember(Member member) {
        this.member = member;
    }

    public Date getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(Date issueDate) {
        this.issueDate = issueDate;
    }

    public Date getDueDate() {
        return dueDate;
    }

    public void setDueDate(Date dueDate) {
        this.dueDate = dueDate;
    }

    public Date getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(Date returnDate) {
        this.returnDate = returnDate;
    }

    public double getFineAmount() {
        return fineAmount;
    }

    public void setFineAmount(double fineAmount) {
        this.fineAmount = fineAmount;
    }

    /**
     * Determines whether the checkout transaction is currently overdue.
     */
    public boolean isOverdue() {
        if (returnDate != null) {
            return false;
        }
        return new Date().after(dueDate);
    }
}
