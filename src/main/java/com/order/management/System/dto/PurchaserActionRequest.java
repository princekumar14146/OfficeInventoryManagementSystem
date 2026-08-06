package com.order.management.System.dto;

import lombok.Data;

@Data
public class PurchaserActionRequest {
    /** Required for COMPLETE action */
    private String txnReference;

    /** Required for REJECT action */
    private String rejectionNote;
}
