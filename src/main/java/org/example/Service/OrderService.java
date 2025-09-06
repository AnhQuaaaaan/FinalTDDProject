package org.example.Service;

import org.example.Model.Book;
import org.example.Model.Order;
import org.example.Model.User;

public interface OrderService {
    void createOrder(User user, Book book, int quantity);
    void cancelOrder(Long orderId);
}
