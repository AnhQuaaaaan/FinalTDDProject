package org.example.Service;

import org.example.Model.Book;

public interface BookService {
    Book getBookOrThrow(Long bookId);
    void reduceStock(Book book, int quantity);
    void restoreStock(Book book, int quantity);
    void addBook(Book book);
}
