package com.order.management.System.service;

import com.order.management.System.dto.*;
import com.order.management.System.entity.Order;
import com.order.management.System.entity.OrderItem;
import com.order.management.System.entity.User;
import com.order.management.System.enums.OrderStatus;
import com.order.management.System.enums.UserRole;
import com.order.management.System.exception.BusinessException;
import com.order.management.System.repository.OrderRepository;
import com.order.management.System.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    // -------------------------------------------------------------------------
    // READ
    // -------------------------------------------------------------------------

    public List<OrderResponse> getOrdersForUser(String username) {
        User user = getUser(username);
        List<Order> orders;

        if (user.getRole() == UserRole.CREATOR) {
            orders = orderRepository.findByCreatorOrderByCreatedAtDesc(user);
        } else {
            // PURCHASER / ADMIN see all orders
            orders = orderRepository.findAllByOrderByCreatedAtDesc();
        }

        return orders.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public OrderResponse getOrderById(Long id, String username) {
        Order order = findOrderOrThrow(id);
        User user = getUser(username);

        if (user.getRole() == UserRole.CREATOR && !order.getCreator().getId().equals(user.getId())) {
            throw new BusinessException("Access denied: you can only view your own orders", HttpStatus.FORBIDDEN);
        }

        return toResponse(order);
    }

    // -------------------------------------------------------------------------
    // CREATE / UPDATE
    // -------------------------------------------------------------------------

    @Transactional
    public OrderResponse createOrder(OrderRequest request, String username) {
        User creator = getUser(username);

        if (creator.getRole() != UserRole.CREATOR) {
            throw new BusinessException("Only CREATOR users can create orders", HttpStatus.FORBIDDEN);
        }

        Order order = Order.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .expiryDate(request.getExpiryDate())
                .creator(creator)
                .status(OrderStatus.DRAFT)
                .build();

        populateItems(order, request.getItems());
        return toResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse updateOrder(Long id, OrderRequest request, String username) {
        Order order = findOrderOrThrow(id);
        User user = getUser(username);

        validateEditPermission(order, user);

        order.setTitle(request.getTitle());
        order.setDescription(request.getDescription());
        order.setExpiryDate(request.getExpiryDate());
        order.getItems().clear();
        populateItems(order, request.getItems());

        return toResponse(orderRepository.save(order));
    }

    // -------------------------------------------------------------------------
    // SUBMIT
    // -------------------------------------------------------------------------

    @Transactional
    public OrderResponse submitOrder(Long id, String username) {
        Order order = findOrderOrThrow(id);
        User user = getUser(username);

        validateEditPermission(order, user);

        if (order.getItems().isEmpty()) {
            throw new BusinessException("Cannot submit an order with no items");
        }

        // Uniqueness check: no item in this order can be in any other SUBMITTED order
        checkItemUniqueness(order);

        order.setStatus(OrderStatus.SUBMITTED);
        return toResponse(orderRepository.save(order));
    }

    // -------------------------------------------------------------------------
    // PURCHASER ACTIONS
    // -------------------------------------------------------------------------

    @Transactional
    public OrderResponse completeOrder(Long id, PurchaserActionRequest request, String username) {
        Order order = findOrderOrThrow(id);
        User purchaser = getUser(username);

        if (purchaser.getRole() != UserRole.PURCHASER && purchaser.getRole() != UserRole.ADMIN) {
            throw new BusinessException("Only PURCHASER or ADMIN can complete orders", HttpStatus.FORBIDDEN);
        }

        if (order.getStatus() != OrderStatus.SUBMITTED) {
            throw new BusinessException("Only SUBMITTED orders can be completed");
        }

        if (!StringUtils.hasText(request.getTxnReference())) {
            throw new BusinessException("Transaction reference is required to complete an order");
        }

        order.setStatus(OrderStatus.COMPLETED);
        order.setTxnReference(request.getTxnReference());
        order.setPurchaser(purchaser);

        return toResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse rejectOrder(Long id, PurchaserActionRequest request, String username) {
        Order order = findOrderOrThrow(id);
        User purchaser = getUser(username);

        if (purchaser.getRole() != UserRole.PURCHASER && purchaser.getRole() != UserRole.ADMIN) {
            throw new BusinessException("Only PURCHASER or ADMIN can reject orders", HttpStatus.FORBIDDEN);
        }

        if (order.getStatus() != OrderStatus.SUBMITTED) {
            throw new BusinessException("Only SUBMITTED orders can be rejected");
        }

        if (!StringUtils.hasText(request.getRejectionNote())) {
            throw new BusinessException("A rejection note is required");
        }

        order.setStatus(OrderStatus.REJECTED);
        order.setRejectionNote(request.getRejectionNote());
        order.setPurchaser(purchaser);

        return toResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse resubmitOrder(Long id, String username) {
        Order order = findOrderOrThrow(id);
        User user = getUser(username);

        if (!order.getCreator().getId().equals(user.getId())) {
            throw new BusinessException("Only the order creator can resubmit it", HttpStatus.FORBIDDEN);
        }

        if (order.getStatus() != OrderStatus.REJECTED) {
            throw new BusinessException("Only REJECTED orders can be resubmitted");
        }

        // Uniqueness check again on resubmit
        checkItemUniqueness(order);

        order.setStatus(OrderStatus.SUBMITTED);
        order.setRejectionNote(null);

        return toResponse(orderRepository.save(order));
    }

    // -------------------------------------------------------------------------
    // HELPERS
    // -------------------------------------------------------------------------

    private void validateEditPermission(Order order, User user) {
        if (user.getRole() != UserRole.CREATOR) {
            throw new BusinessException("Only CREATOR users can edit orders", HttpStatus.FORBIDDEN);
        }
        if (!order.getCreator().getId().equals(user.getId())) {
            throw new BusinessException("You can only edit your own orders", HttpStatus.FORBIDDEN);
        }
        if (order.getStatus() != OrderStatus.DRAFT && order.getStatus() != OrderStatus.REJECTED) {
            throw new BusinessException("Only DRAFT or REJECTED orders can be edited");
        }
    }

    private void checkItemUniqueness(Order order) {
        List<String> existingItemNames = orderRepository.findSubmittedItemNamesExcluding(order.getId());
        Set<String> existingSet = existingItemNames.stream()
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        List<String> conflicting = order.getItems().stream()
                .map(i -> i.getItemName().toLowerCase())
                .filter(existingSet::contains)
                .collect(Collectors.toList());

        if (!conflicting.isEmpty()) {
            throw new BusinessException(
                    "Items already exist in another submitted order: " + String.join(", ", conflicting)
            );
        }
    }

    private void populateItems(Order order, List<OrderItemRequest> itemRequests) {
        for (OrderItemRequest req : itemRequests) {
            OrderItem item = OrderItem.builder()
                    .order(order)
                    .itemName(req.getItemName().trim())
                    .quantity(req.getQuantity())
                    .notes(req.getNotes())
                    .build();
            order.getItems().add(item);
        }
    }

    private Order findOrderOrThrow(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Order not found with id: " + id, HttpStatus.NOT_FOUND));
    }

    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("User not found: " + username, HttpStatus.NOT_FOUND));
    }

    private OrderResponse toResponse(Order order) {
        List<OrderItemResponse> itemResponses = order.getItems().stream()
                .map(i -> OrderItemResponse.builder()
                        .id(i.getId())
                        .itemName(i.getItemName())
                        .quantity(i.getQuantity())
                        .notes(i.getNotes())
                        .build())
                .collect(Collectors.toList());

        return OrderResponse.builder()
                .id(order.getId())
                .title(order.getTitle())
                .description(order.getDescription())
                .status(order.getStatus().name())
                .expiryDate(order.getExpiryDate())
                .creatorName(order.getCreator().getFullName())
                .creatorUsername(order.getCreator().getUsername())
                .creatorId(order.getCreator().getId())
                .purchaserName(order.getPurchaser() != null ? order.getPurchaser().getFullName() : null)
                .txnReference(order.getTxnReference())
                .rejectionNote(order.getRejectionNote())
                .items(itemResponses)
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}
