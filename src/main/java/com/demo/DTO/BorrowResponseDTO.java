package com.demo.DTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.demo.Model.BorrowRecord;

public class BorrowResponseDTO {
    
    private Long recordId;
    private Long userId;
    private String userName;
    private Long bookId;
    private String bookName;
    private LocalDateTime borrowDate;
    private LocalDateTime dueDate;
    private LocalDateTime returnDate;
    private BigDecimal fineAmount;
    private String status;
    private int renewCount;
    private boolean isOverdue;
    
    public BorrowResponseDTO() {}
    
    public BorrowResponseDTO(BorrowRecord record) {
        this.recordId = record.getRecordId();
        this.userId = record.getUser().getUserId();
        this.userName = record.getUser().getFullName();
        this.bookId = record.getBook().getBookId();
        this.bookName = record.getBook().getBookName();
        this.borrowDate = record.getBorrowDate();
        this.dueDate = record.getDueDate();
        this.returnDate = record.getReturnDate();
        this.fineAmount = record.getFineAmount();
        this.status = record.getStatus();
        this.renewCount = record.getRenewCount();
        this.isOverdue = record.isOverdue();
    }
    
    // Getters and Setters
    public Long getRecordId() { return recordId; }
    public void setRecordId(Long recordId) { this.recordId = recordId; }
    
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    
    public Long getBookId() { return bookId; }
    public void setBookId(Long bookId) { this.bookId = bookId; }
    
    public String getBookName() { return bookName; }
    public void setBookName(String bookName) { this.bookName = bookName; }
    
    public LocalDateTime getBorrowDate() { return borrowDate; }
    public void setBorrowDate(LocalDateTime borrowDate) { this.borrowDate = borrowDate; }
    
    public LocalDateTime getDueDate() { return dueDate; }
    public void setDueDate(LocalDateTime dueDate) { this.dueDate = dueDate; }
    
    public LocalDateTime getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDateTime returnDate) { this.returnDate = returnDate; }
    
    public BigDecimal getFineAmount() { return fineAmount; }
    public void setFineAmount(BigDecimal fineAmount) { this.fineAmount = fineAmount; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public int getRenewCount() { return renewCount; }
    public void setRenewCount(int renewCount) { this.renewCount = renewCount; }
    
    public boolean isOverdue() { return isOverdue; }
    public void setOverdue(boolean isOverdue) { this.isOverdue = isOverdue; }
}