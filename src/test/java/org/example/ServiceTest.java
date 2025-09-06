package org.example;

import org.example.Model.*;
import org.example.Service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ServiceTest {

    private UserService userService;
    private BookService bookService;
    private OrderService orderService;
    private CartService cartService;
    private Map<Long, User> users;
    private Map<Long, Book> books;
    private Map<Long, Cart> carts;
    private Map<Long, Order> orders;

    private User testUser;
    private Book testBook;

    @BeforeEach
    void setUp() {
        users = new HashMap<>();
        books = new HashMap<>();
        carts = new HashMap<>();
        orders = new HashMap<>();

        // Test user
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setRole(UserRole.CUSTOMER);
        users.put(1L, testUser);

        // Test book
        testBook = new Book();
        testBook.setId(1L);
        testBook.setTitle("Test Book");
        testBook.setAuthor("Test Author");
        testBook.setPrice(19.99);
        testBook.setStockQuantity(10);
        books.put(1L, testBook);

        userService = new UserServiceImpl(users);
        bookService = new BookServiceImpl(books);
        orderService = new OrderServiceImpl(orders, bookService);
        cartService = new CartServiceImpl(carts, userService, bookService, orderService);
    }

    // TEST CASE 1: User không tồn tại
    @Test
    void addToCart_WhenUserNotFound_ShouldThrow() {
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> cartService.addToCart(999L, 1L, 2));
        assertEquals("User not found: 999", ex.getMessage());
    }

    // TEST CASE 2: Book không tồn tại
    @Test
    void addToCart_WhenBookNotFound_ShouldThrow() {
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> cartService.addToCart(1L, 999L, 2));
        assertEquals("Book not found: 999", ex.getMessage());
    }

    // TEST CASE 3: Book out of stock
    @Test
    void addToCart_WhenBookOutOfStock_ShouldThrow() {
        testBook.setStockQuantity(0);
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> cartService.addToCart(1L, 1L, 2));
        assertEquals("Book out of stock: Test Book", ex.getMessage());
    }

    // TEST CASE 4: Quantity exceeds stock
    @Test
    void addToCart_WhenQuantityExceedsStock_ShouldLimit() {
        testBook.setStockQuantity(5);
        cartService.addToCart(1L, 1L, 10);
        Cart cart = carts.get(1L);
        assertEquals(5, cart.getItems().get(0).getQuantity());
    }

    // TEST CASE 5: Add successfully
    @Test
    void addToCart_WhenStockSufficient_ShouldAdd() {
        cartService.addToCart(1L, 1L, 3);
        Cart cart = carts.get(1L);
        assertEquals(3, cart.getItems().get(0).getQuantity());
        assertEquals(testBook, cart.getItems().get(0).getBook());
    }

    // TEST CASE 6: Update quantity
    @Test
    void addToCart_WhenItemExists_ShouldUpdateQuantity() {
        cartService.addToCart(1L, 1L, 2);
        cartService.addToCart(1L, 1L, 3);
        Cart cart = carts.get(1L);
        assertEquals(5, cart.getItems().get(0).getQuantity());
    }

    // TEST CASE 7: Update quantity exceeds stock
    @Test
    void addToCart_WhenUpdateExceedsStock_ShouldLimit() {
        testBook.setStockQuantity(8);
        cartService.addToCart(1L, 1L, 5);
        cartService.addToCart(1L, 1L, 6);
        Cart cart = carts.get(1L);
        assertEquals(8, cart.getItems().get(0).getQuantity());
    }

    // TEST CASE 8: purchase empty cart
    @Test
    void purchase_WhenCartEmpty_ShouldThrow() {
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> cartService.purchase(1L));
        assertEquals("Cart is empty for user: 1", ex.getMessage());
    }

    // TEST CASE 9: purchase reduces stock
    @Test
    void purchase_WhenSuccessful_ShouldReduceStock() {
        cartService.addToCart(1L, 1L, 3);
        cartService.purchase(1L);

        assertEquals(7, testBook.getStockQuantity());
        assertEquals(1, orders.size());

        Order order = orders.values().iterator().next();
        assertEquals(testUser, order.getUser());
        assertEquals(testBook, order.getBook());
        assertEquals(3, order.getQuantity());

        Cart cart = carts.get(1L);
        assertTrue(cart.getItems().isEmpty());
    }

    // TEST CASE 10: Multiple items purchase
    @Test
    void purchase_WithMultipleItems_ShouldCreateMultipleOrders() {
        Book book2 = new Book();
        book2.setId(2L);
        book2.setTitle("Book 2");
        book2.setPrice(15.99);
        book2.setStockQuantity(5);
        books.put(2L, book2);

        cartService.addToCart(1L, 1L, 2);
        cartService.addToCart(1L, 2L, 1);

        cartService.purchase(1L);

        assertEquals(2, orders.size());
        assertEquals(8, testBook.getStockQuantity());
        assertEquals(4, book2.getStockQuantity());
    }

    // TEST CASE 11: Cancel order not exists
    @Test
    void cancelOrder_WhenNotExist_ShouldThrow() {
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> orderService.cancelOrder(999L));
        assertEquals("Order not found", ex.getMessage());
    }

    // TEST CASE 12: Cancel restores stock
    @Test
    void cancelOrder_WhenSuccessful_ShouldRestoreStock() {
        cartService.addToCart(1L, 1L, 3);
        cartService.purchase(1L);
        Long orderId = orders.keySet().iterator().next();

        orderService.cancelOrder(orderId);

        assertEquals(10, testBook.getStockQuantity());
        assertFalse(orders.containsKey(orderId));
    }

    // TEST CASE 13: purchase insufficient stock
    @Test
    void purchase_WhenStockInsufficient_ShouldThrow() {
        cartService.addToCart(1L, 1L, 5);
        testBook.setStockQuantity(3);
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> cartService.purchase(1L));
        assertEquals("Insufficient stock for book: Test Book", ex.getMessage());
    }

    // TEST CASE 14: Add quantity <=0
    @Test
    void addToCart_WhenQuantityZeroOrNegative_ShouldThrow() {
        RuntimeException ex1 = assertThrows(RuntimeException.class,
                () -> cartService.addToCart(1L, 1L, 0));
        assertEquals("Quantity must be greater than 0", ex1.getMessage());

        RuntimeException ex2 = assertThrows(RuntimeException.class,
                () -> cartService.addToCart(1L, 1L, -5));
        assertEquals("Quantity must be greater than 0", ex2.getMessage());
    }

    // TEST CASE 15: Book deleted after add
    @Test
    void purchase_WhenBookDeleted_ShouldThrow() {
        Book book2 = new Book();
        book2.setId(2L);
        book2.setTitle("Book 2");
        book2.setPrice(25.99);
        book2.setStockQuantity(8);
        books.put(2L, book2);

        cartService.addToCart(1L, 1L, 3);
        cartService.addToCart(1L, 2L, 2);

        books.remove(2L);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> cartService.purchase(1L));
        assertEquals("Book not found: Book 2", ex.getMessage());
    }

    // CASE16: purchase stock reduced but enough
    @Test
    void purchase_WhenStockReducedButEnough_ShouldSucceed() {
        cartService.addToCart(1L, 1L, 5);
        testBook.setStockQuantity(6);
        cartService.purchase(1L);

        assertEquals(5, orders.values().iterator().next().getQuantity());
        assertTrue(carts.get(1L).getItems().isEmpty());
    }

    // CASE17: Cancel twice
    @Test
    void cancelOrder_WhenCalledTwice_ShouldThrowSecondTime() {
        cartService.addToCart(1L, 1L, 2);
        cartService.purchase(1L);
        Long orderId = orders.keySet().iterator().next();

        orderService.cancelOrder(orderId);
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> orderService.cancelOrder(orderId));
        assertEquals("Order not found", ex.getMessage());
    }

    // CASE18: Cancel when book deleted
    @Test
    void cancelOrder_WhenBookDeleted_ShouldStillRestoreStock() {
        cartService.addToCart(1L, 1L, 2);
        cartService.purchase(1L);
        Long orderId = orders.keySet().iterator().next();

        books.remove(1L);
        orderService.cancelOrder(orderId);

        assertEquals(10, testBook.getStockQuantity());
        assertFalse(orders.containsKey(orderId));
    }

    // CASE19: Add very large quantity
    @Test
    void addToCart_WithVeryLargeQuantity_ShouldLimitStock() {
        testBook.setStockQuantity(50);
        cartService.addToCart(1L, 1L, Integer.MAX_VALUE);
        assertEquals(50, carts.get(1L).getItems().get(0).getQuantity());
    }

    // CASE20: Add after book deleted
    @Test
    void addToCart_WhenBookDeletedBeforeAdd_ShouldThrow() {
        books.remove(1L);
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> cartService.addToCart(1L, 1L, 1));
        assertEquals("Book not found: 1", ex.getMessage());
    }
}
