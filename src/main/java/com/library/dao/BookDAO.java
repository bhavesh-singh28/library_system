package com.library.dao;

import com.library.model.Book;
import java.util.List;

/**
 * Interface defining operations for Book data access.
 * Demonstrates Abstraction.
 */
public interface BookDAO {
    
    void add(Book book);
    
    void update(Book book);
    
    void delete(int id);
    
    Book findById(int id);
    
    Book findByIsbn(String isbn);
    
    /**
     * Searches for books matching title, author, or ISBN.
     *
     * @param query Search keywords.
     * @return List of matching books.
     */
    List<Book> search(String query);
    
    List<Book> findAll();
}
