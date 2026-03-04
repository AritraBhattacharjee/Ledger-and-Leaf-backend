package com.demo.Enums;

public enum ReservationStatus {
    QUEUED,      // Waiting in queue
    NOTIFIED,    // Book available, 48h to claim
    FULFILLED,   // Successfully borrowed
    EXPIRED,     // Didn't claim in time
    CANCELLED    // User cancelled
}