package com.order.management.System.enums;

public enum OrderStatus {
    DRAFT,       // Created but not yet submitted
    SUBMITTED,   // Submitted to Purchaser
    COMPLETED,   // Purchaser marked as complete (with txn reference)
    REJECTED     // Purchaser rejected (Creator can amend and resubmit)
}
