package org.example.Service;

import org.example.Model.*;

import java.util.ArrayList;
import java.util.Map;

public class CartServiceImpl implements CartService {

    private final Map<Long, Cart> carts;
    private final UserService userService;
    private final BookService bookService;
    private final OrderService orderService;

    public CartServiceImpl(Map<Long, Cart> carts,
            UserService userService,
            BookService bookService,
            OrderService orderService) {
        this.carts = carts;
        this.userService = userService;
        this.bookService = bookService;
        this.orderService = orderService;
    }

    @Override
    public void addToCart(Long userId, Long bookId, int quantity) {
        if (quantity <= 0) throw new RuntimeException("Quantity must be greater than 0");

        User user = userService.getUserOrThrow(userId);
        Book book = bookService.getBookOrThrow(bookId);

        if (book.getStockQuantity() <= 0) throw new RuntimeException("Book out of stock: " + book.getTitle());

        Cart cart = carts.computeIfAbsent(userId, id -> {
            Cart newCart = new Cart();
            newCart.setUser(user);
            newCart.setItems(new ArrayList<>());
            return newCart;
        });

        CartItem existingItem = cart.getItems().stream()
                .filter(i -> i.getBook().getId().equals(bookId))
                .findFirst()
                .orElse(null);

        int finalQuantity = (existingItem != null ? existingItem.getQuantity() : 0) + quantity;
        finalQuantity = Math.min(finalQuantity, book.getStockQuantity());

        if (existingItem != null) {
            existingItem.setQuantity(finalQuantity);
        } else {
            CartItem newItem = new CartItem();
            newItem.setBook(book);
            newItem.setQuantity(finalQuantity);
            cart.getItems().add(newItem);
        }
    }

    @Override
    public void purchase(Long userId) {
        Cart cart = carts.get(userId);
        if (cart == null || cart.getItems().isEmpty())
            throw new RuntimeException("Cart is empty for user: " + userId);

        for (CartItem item : cart.getItems()) {
            Book book;
            try {
                book = bookService.getBookOrThrow(item.getBook().getId());
            } catch (RuntimeException e) {
                throw new RuntimeException("Book not found: " + item.getBook().getTitle());
            }
            item.setBook(book);
        }

        for (CartItem item : cart.getItems()) {
            bookService.reduceStock(item.getBook(), item.getQuantity());
            orderService.createOrder(cart.getUser(), item.getBook(), item.getQuantity());
        }

        cart.getItems().clear();
    }
}
