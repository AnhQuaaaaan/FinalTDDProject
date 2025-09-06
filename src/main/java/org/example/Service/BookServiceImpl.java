package org.example.Service;

import org.example.Model.Book;

import java.util.Map;

public class BookServiceImpl implements BookService {

    private final Map<Long, Book> books;

    public BookServiceImpl(Map<Long, Book> books) {
        this.books = books;
    }

    @Override
    public Book getBookOrThrow(Long bookId) {
        Book book = books.get(bookId);
        if (book == null) throw new RuntimeException("Book not found: " + bookId);
        return book;
    }

    @Override
    public void reduceStock(Book book, int quantity) {
        if (book.getStockQuantity() < quantity)
            throw new RuntimeException("Insufficient stock for book: " + book.getTitle());
        book.setStockQuantity(book.getStockQuantity() - quantity);
    }

    @Override
    public void restoreStock(Book book, int quantity) {
        book.setStockQuantity(book.getStockQuantity() + quantity);
    }

    @Override
    public void addBook(Book book) {
        books.put(book.getId(), book);
    }
}
