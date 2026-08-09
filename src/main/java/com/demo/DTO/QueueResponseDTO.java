package com.demo.DTO;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import com.demo.Model.Reservation;

public class QueueResponseDTO {
    
    private Long bookId;
    private String bookName;
    private int totalInQueue;
    private List<QueueEntryDTO> queue;
    
    public QueueResponseDTO(Long bookId, String bookName, List<Reservation> reservations) {
        this.bookId = bookId;
        this.bookName = bookName;
        this.totalInQueue = reservations.size();
        this.queue = reservations.stream()
                .map(QueueEntryDTO::new)
                .collect(Collectors.toList());
    }
    
    // Getters and Setters
    public Long getBookId() { return bookId; }
    public void setBookId(Long bookId) { this.bookId = bookId; }
    
    public String getBookName() { return bookName; }
    public void setBookName(String bookName) { this.bookName = bookName; }
    
    public int getTotalInQueue() { return totalInQueue; }
    public void setTotalInQueue(int totalInQueue) { this.totalInQueue = totalInQueue; }
    
    public List<QueueEntryDTO> getQueue() { return queue; }
    public void setQueue(List<QueueEntryDTO> queue) { this.queue = queue; }
}

class QueueEntryDTO {
    private int position;
    private Long userId;
    private String userName;
    private LocalDateTime reservedSince;
    private String status;
    
    public QueueEntryDTO(Reservation reservation) {
        this.position = reservation.getQueuePosition();
        this.userId = reservation.getUser().getUserId();
        this.userName = reservation.getUser().getFullName();
        this.reservedSince = reservation.getReservationDate();
        this.status = reservation.getStatus();
    }
    
    // Getters and Setters
    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }
    
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    
    public LocalDateTime getReservedSince() { return reservedSince; }
    public void setReservedSince(LocalDateTime reservedSince) { this.reservedSince = reservedSince; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}