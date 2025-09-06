package org.example.Service;

public interface CartService {
    void addToCart(Long userId, Long bookId, int quantity);
    void purchase(Long userId);
}
