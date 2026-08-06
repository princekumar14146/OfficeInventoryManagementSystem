package com.order.management.System.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private Long id;
    private String title;
    private String description;
    private String status;
    private LocalDate expiryDate;
    private String creatorName;
    private String creatorUsername;
    private Long creatorId;
    private String purchaserName;
    private String txnReference;
    private String rejectionNote;
    private List<OrderItemResponse> items;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
