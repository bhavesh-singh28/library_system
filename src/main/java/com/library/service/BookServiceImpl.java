package com.library.service;

import com.library.dao.BookDAO;
import com.library.exception.BookNotFoundException;
import com.library.model.Book;
import com.library.util.InputValidator;

import java.util.List;

/**
 * Service implementation containing logic for Book catalog management.
 */
public class BookServiceImpl implements BookService {

    private final BookDAO bookDAO;

    public BookServiceImpl(BookDAO bookDAO) {
        this.bookDAO = bookDAO;
    }

    @Override
    public void addBook(Book book) {
        validateBookData(book);
        
        // Normalize ISBN representation
        String normalizedIsbn = book.getIsbn().replaceAll("[\\s-]", "");
        book.setIsbn(normalizedIsbn);

        Book existing = bookDAO.findByIsbn(normalizedIsbn);
        if (existing != null) {
            throw new IllegalArgumentException("Validation failed: A book with ISBN " + normalizedIsbn + " already exists.");
        }
        bookDAO.add(book);
    }

    @Override
    public void updateBook(Book book) throws BookNotFoundException {
        Book existing = bookDAO.findById(book.getId());
        if (existing == null) {
            throw new BookNotFoundException("Update failed: Book with database ID " + book.getId() + " not found.");
        }
        validateBookData(book);

        String normalizedIsbn = book.getIsbn().replaceAll("[\\s-]", "");
        book.setIsbn(normalizedIsbn);

        Book withIsbn = bookDAO.findByIsbn(normalizedIsbn);
        if (withIsbn != null && withIsbn.getId() != book.getId()) {
            throw new IllegalArgumentException("Update failed: Another book with ISBN " + normalizedIsbn + " already exists.");
        }
        
        bookDAO.update(book);
    }

    @Override
    public void deleteBook(int id) throws BookNotFoundException {
        Book existing = bookDAO.findById(id);
        if (existing == null) {
            throw new BookNotFoundException("Deletion failed: Book with database ID " + id + " not found.");
        }
        bookDAO.delete(id);
    }

    @Override
    public Book getBookById(int id) throws BookNotFoundException {
        Book book = bookDAO.findById(id);
        if (book == null) {
            throw new BookNotFoundException("Book with database ID " + id + " not found.");
        }
        return book;
    }

    @Override
    public Book getBookByIsbn(String isbn) throws BookNotFoundException {
        String normalizedIsbn = isbn.replaceAll("[\\s-]", "");
        Book book = bookDAO.findByIsbn(normalizedIsbn);
        if (book == null) {
            throw new BookNotFoundException("Book with ISBN '" + isbn + "' not found.");
        }
        return book;
    }

    @Override
    public List<Book> searchBooks(String query) {
        if (!InputValidator.isNotEmpty(query)) {
            return bookDAO.findAll();
        }
        return bookDAO.search(query.trim());
    }

    @Override
    public List<Book> getAllBooks() {
        return bookDAO.findAll();
    }

    @Override
    public boolean isAvailable(String isbn) throws BookNotFoundException {
        Book book = getBookByIsbn(isbn);
        return book.getAvailableCopies() > 0;
    }

    private void validateBookData(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("Book details cannot be empty.");
        }
        if (!InputValidator.isValidIsbn(book.getIsbn())) {
            throw new IllegalArgumentException("Invalid ISBN format. Must be 10 or 13 alphanumeric digits.");
        }
        if (!InputValidator.isNotEmpty(book.getTitle())) {
            throw new IllegalArgumentException("Book title cannot be empty.");
        }
        if (!InputValidator.isNotEmpty(book.getAuthor())) {
            throw new IllegalArgumentException("Book author cannot be empty.");
        }
        if (!InputValidator.isNotEmpty(book.getPublisher())) {
            throw new IllegalArgumentException("Book publisher cannot be empty.");
        }
        if (book.getPublishedYear() < 1000 || book.getPublishedYear() > 2100) {
            throw new IllegalArgumentException("Invalid published year. Year must be between 1000 and 2100.");
        }
        if (!InputValidator.isNonNegative(book.getTotalCopies())) {
            throw new IllegalArgumentException("Total copies count cannot be negative.");
        }
        if (!InputValidator.isNonNegative(book.getAvailableCopies())) {
            throw new IllegalArgumentException("Available copies count cannot be negative.");
        }
        if (book.getAvailableCopies() > book.getTotalCopies()) {
            throw new IllegalArgumentException("Available copies cannot exceed total copies.");
        }
    }
}
