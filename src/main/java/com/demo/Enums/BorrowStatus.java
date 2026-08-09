package com.demo.Enums;

/*
 *	 BORROWED  — currently out, not yet due
 *   RETURNED  — returned on time
 *   RETURNED_LATE — returned after due date (fine applied)
 *   OVERDUE   — still out and past due date (set by the scheduled job)
 */
public enum BorrowStatus {
    BORROWED,
    RETURNED,
    RETURNED_LATE,
    OVERDUE
}