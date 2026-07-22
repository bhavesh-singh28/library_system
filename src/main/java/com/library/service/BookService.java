package com.library.service;

import com.library.exception.BookNotFoundException;
import com.library.model.Book;
import java.util.List;

/**
 * Interface defining services for Book management.
 * Demonstrates Abstraction.
 */
public interface BookService {

    void addBook(Book book);

    void updateBook(Book book) throws BookNotFoundException;

    void deleteBook(int id) throws BookNotFoundException;

    Book getBookById(int id) throws BookNotFoundException;

    Book getBookByIsbn(String isbn) throws BookNotFoundException;

    List<Book> searchBooks(String query);

    List<Book> getAllBooks();

    boolean isAvailable(String isbn) throws BookNotFoundException;
}
