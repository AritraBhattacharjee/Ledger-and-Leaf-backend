package com.demo.DTO;

import java.time.LocalDateTime;

import com.demo.Model.Reservation;

public class ReservationResponseDTO {
    
    private Long reservationId;
    private Long userId;
    private String userName;
    private Long bookId;
    private String bookName;
    private LocalDateTime reservationDate;
    private LocalDateTime expiryDate;
    private String status;
    private int queuePosition;
    
    public ReservationResponseDTO() {}
    
    public ReservationResponseDTO(Reservation reservation) {
        this.reservationId = reservation.getReservationId();
        this.userId = reservation.getUser().getUserId();
        this.userName = reservation.getUser().getFullName();
        this.bookId = reservation.getBook().getBookId();
        this.bookName = reservation.getBook().getBookName();
        this.reservationDate = reservation.getReservationDate();
        this.expiryDate = reservation.getExpiryDate();
        this.status = reservation.getStatus();
        this.queuePosition = reservation.getQueuePosition();
    }
    
    // Getters and Setters
    public Long getReservationId() { return reservationId; }
    public void setReservationId(Long reservationId) { this.reservationId = reservationId; }
    
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    
    public Long getBookId() { return bookId; }
    public void setBookId(Long bookId) { this.bookId = bookId; }
    
    public String getBookName() { return bookName; }
    public void setBookName(String bookName) { this.bookName = bookName; }
    
    public LocalDateTime getReservationDate() { return reservationDate; }
    public void setReservationDate(LocalDateTime reservationDate) { this.reservationDate = reservationDate; }
    
    public LocalDateTime getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDateTime expiryDate) { this.expiryDate = expiryDate; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public int getQueuePosition() { return queuePosition; }
    public void setQueuePosition(int queuePosition) { this.queuePosition = queuePosition; }
}