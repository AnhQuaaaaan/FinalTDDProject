package org.example.Service;

import org.example.Model.Book;
import org.example.Model.Order;
import org.example.Model.User;

import java.util.Map;

public class OrderServiceImpl implements OrderService {

    private final Map<Long, Order> orders;
    private Long orderIdCounter = 1L;
    private final BookService bookService;

    public OrderServiceImpl(Map<Long, Order> orders, BookService bookService) {
        this.orders = orders;
        this.bookService = bookService;
    }

    @Override
    public void createOrder(User user, Book book, int quantity) {
        Order order = new Order();
        order.setId(orderIdCounter++);
        order.setUser(user);
        order.setBook(book);
        order.setQuantity(quantity);
        orders.put(order.getId(), order);
    }

    @Override
    public void cancelOrder(Long orderId) {
        Order order = orders.get(orderId);
        if (order == null) throw new RuntimeException("Order not found");

        bookService.restoreStock(order.getBook(), order.getQuantity());
        orders.remove(orderId);
    }
}
