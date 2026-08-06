package com.order.management.System.config;

import com.order.management.System.entity.Order;
import com.order.management.System.entity.OrderItem;
import com.order.management.System.entity.User;
import com.order.management.System.enums.OrderStatus;
import com.order.management.System.enums.UserRole;
import com.order.management.System.repository.OrderRepository;
import com.order.management.System.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Database already seeded. Skipping initialization.");
            return;
        }

        log.info("Seeding database with initial data...");

        // Create users
        User alice = createUser("alice", "Alice Johnson", "alice@office.com", UserRole.CREATOR);
        User bob = createUser("bob", "Bob Smith", "bob@office.com", UserRole.CREATOR);
        User charlie = createUser("charlie", "Charlie Manager", "charlie@office.com", UserRole.PURCHASER);
        User diana = createUser("diana", "Diana Admin", "diana@office.com", UserRole.ADMIN);

        userRepository.saveAll(List.of(alice, bob, charlie, diana));
        log.info("Created users: alice (CREATOR), bob (CREATOR), charlie (PURCHASER), diana (ADMIN)");

        // Create sample orders
        // Draft order by Alice
        Order draft = buildOrder("Office Stationery Q1", "Monthly stationery supplies", alice,
                LocalDate.now().plusDays(30), OrderStatus.DRAFT);
        addItem(draft, "A4 Paper Ream", 10, "White 80gsm");
        addItem(draft, "Blue Pens (Box)", 5, null);

        // Submitted order by Bob
        Order submitted = buildOrder("IT Equipment - Keyboards", "Replacement keyboards for IT dept", bob,
                LocalDate.now().plusDays(45), OrderStatus.SUBMITTED);
        addItem(submitted, "Mechanical Keyboard", 3, "Cherry MX Blue");
        addItem(submitted, "USB Hub", 2, "4-port USB 3.0");

        // Completed order by Alice
        Order completed = buildOrder("Cleaning Supplies", "Monthly cleaning supplies", alice,
                LocalDate.now().plusDays(20), OrderStatus.COMPLETED);
        completed.setTxnReference("TXN-2024-001");
        completed.setPurchaser(charlie);
        addItem(completed, "Hand Sanitizer (500ml)", 20, null);
        addItem(completed, "Disinfectant Wipes", 10, "Pack of 72");

        // Rejected order by Bob
        Order rejected = buildOrder("Office Furniture", "New chairs for conference room", bob,
                LocalDate.now().plusDays(60), OrderStatus.REJECTED);
        rejected.setRejectionNote("Budget exceeded for this quarter. Please split into smaller orders.");
        rejected.setPurchaser(charlie);
        addItem(rejected, "Ergonomic Chair", 5, "Model EX-500");

        orderRepository.saveAll(List.of(draft, submitted, completed, rejected));
        log.info("Created 4 sample orders (DRAFT, SUBMITTED, COMPLETED, REJECTED)");
        log.info("==============================================");
        log.info("Login credentials:");
        log.info("  alice / password123  (CREATOR)");
        log.info("  bob   / password123  (CREATOR)");
        log.info("  charlie / password123  (PURCHASER)");
        log.info("  diana / password123  (ADMIN)");
        log.info("==============================================");
    }

    private User createUser(String username, String fullName, String email, UserRole role) {
        return User.builder()
                .username(username)
                .password(passwordEncoder.encode("password123"))
                .fullName(fullName)
                .email(email)
                .role(role)
                .build();
    }

    private Order buildOrder(String title, String desc, User creator, LocalDate expiry, OrderStatus status) {
        return Order.builder()
                .title(title)
                .description(desc)
                .creator(creator)
                .expiryDate(expiry)
                .status(status)
                .build();
    }

    private void addItem(Order order, String name, int qty, String notes) {
        OrderItem item = OrderItem.builder()
                .order(order)
                .itemName(name)
                .quantity(qty)
                .notes(notes)
                .build();
        order.getItems().add(item);
    }
}
