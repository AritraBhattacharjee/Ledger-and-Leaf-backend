package com.demo.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.demo.DTO.BorrowRequestDTO;
import com.demo.DTO.BorrowResponseDTO;
import com.demo.ExceptionHandler.BusinessException;
import com.demo.Model.Book;
import com.demo.Model.BorrowRecord;
import com.demo.Model.User;
import com.demo.Repository.BookRepository;
import com.demo.Repository.BorrowRecordRepository;
import com.demo.Repository.UserRepository;

@Service
public class BorrowRecordService {

    @Autowired
    private BorrowRecordRepository borrowRecordRepository;
    
    @Autowired 
    private BookRepository bookRepository;
    
    @Autowired 
    private UserRepository userRepository;
    
    @Autowired
    private ReservationService reservationService;
    
    private final BigDecimal DAILY_FINE = BigDecimal.valueOf(5.00);
    
    @Transactional
    public BorrowResponseDTO borrowBook(BorrowRequestDTO request) {
        // Validate request
        validateBorrowRequest(request);
        
        // Get entities
        User user = getAuthorizedUser(request.getUserId());
        Book book = getBookById(request.getBookId());
        
        // Business validations
        validateUserCanBorrow(user, book);
        validateBookAvailability(book);
        
        // Update book count
        book.setNumberOfBooksAvailable(book.getNumberOfBooksAvailable() - 1);
        book.setUpdatedAt(LocalDateTime.now());
        bookRepository.save(book);
        
        // Create borrow record
        BorrowRecord borrowRecord = new BorrowRecord();
        borrowRecord.setUser(user);
        borrowRecord.setBook(book);
        borrowRecord.setBorrowDate(LocalDateTime.now());
        borrowRecord.setDueDate(LocalDateTime.now().plusDays(14));
        borrowRecord.setStatus("BORROWED");
        borrowRecord.setFineAmount(BigDecimal.ZERO);
        borrowRecord.setRenewCount(0);
        
        BorrowRecord saved = borrowRecordRepository.save(borrowRecord);
        
        // Update user
        user.setCurrentBorrowedCount(user.getCurrentBorrowedCount() + 1);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        
        return new BorrowResponseDTO(saved);
    }
    
    @Transactional
    public BorrowResponseDTO returnBook(BorrowRequestDTO request) {
        // Get entities
        validateBorrowRequest(request);
        User user = getAuthorizedUser(request.getUserId());
        Book book = getBookById(request.getBookId());
        
        // Find active borrow record
        BorrowRecord record = borrowRecordRepository
            .findByUserAndBookAndStatusIn(user, book, List.of("BORROWED", "OVERDUE"))
            .orElseThrow(() -> new BusinessException("No active borrow record found for this user and book"));
        
        LocalDateTime now = LocalDateTime.now();
        
        // Calculate fine if overdue
        if (now.isAfter(record.getDueDate())) {
            long daysLate = ChronoUnit.DAYS.between(record.getDueDate(), now);
            BigDecimal fine = DAILY_FINE.multiply(BigDecimal.valueOf(daysLate));
            BigDecimal previousFine = record.getFineAmount() != null ? record.getFineAmount() : BigDecimal.ZERO;
            record.setFineAmount(fine);
            record.setStatus("RETURNED");
            record.setOverdue(true);
            
            BigDecimal currentFines = user.getTotalFines() != null ? user.getTotalFines() : BigDecimal.ZERO;
            user.setTotalFines(currentFines.subtract(previousFine).add(fine).max(BigDecimal.ZERO));
        } else {
            record.setStatus("RETURNED");
        }
        
        // Update record
        record.setReturnDate(now);
        record.setReturned(true);
        borrowRecordRepository.save(record);
        
        // Update book availability
        book.setNumberOfBooksAvailable(book.getNumberOfBooksAvailable() + 1);
        book.setUpdatedAt(now);
        bookRepository.save(book);
        
        // Update user
        user.setCurrentBorrowedCount(Math.max(0, user.getCurrentBorrowedCount() - 1));
        user.setUpdatedAt(now);
        userRepository.save(user);
        
        // Check if there are reservations for this book and notify next in queue
        reservationService.processReturnAndNotifyQueue(book);
        
        return new BorrowResponseDTO(record);
    }
    
    @Transactional
    public BorrowResponseDTO renewBook(BorrowRequestDTO request) {
        // Get entities
        validateBorrowRequest(request);
        User user = getAuthorizedUser(request.getUserId());
        Book book = getBookById(request.getBookId());
        
        // Find active borrow record
        BorrowRecord record = borrowRecordRepository
            .findByUserAndBookAndStatus(user, book, "BORROWED")
            .orElseThrow(() -> new BusinessException("No active borrow record found"));
        
        // Validation checks
        if (record.getFineAmount().compareTo(BigDecimal.ZERO) > 0) {
            throw new BusinessException("Cannot renew: Fine of Rs." + record.getFineAmount() + " pending");
        }
        
        if (user.getTotalFines().compareTo(BigDecimal.ZERO) > 0) {
            throw new BusinessException("Please clear pending fines before renewal");
        }
        
        if (record.getRenewCount() >= user.getMaxRenewCount()) {
            throw new BusinessException("Maximum renewals (" + user.getMaxRenewCount() + ") reached");
        }
        
        // Check if book is reserved by someone else
        if (reservationService.isBookReserved(book)) {
            throw new BusinessException("Cannot renew: Book is reserved by another user");
        }
        
        // Renew the book
        record.setDueDate(LocalDateTime.now().plusDays(14));
        record.setRenewCount(record.getRenewCount() + 1);
        
        BorrowRecord updated = borrowRecordRepository.save(record);
        
        return new BorrowResponseDTO(updated);
    }
    
    public List<BorrowResponseDTO> getUserBorrowHistory(Long userId, String status) {
        User user = getAuthorizedUser(userId);
        
        List<BorrowRecord> records;
        if (status != null && !status.isEmpty()) {
            records = user.getBorrowRecords().stream()
                .filter(r -> status.equals(r.getStatus()))
                .collect(Collectors.toList());
        } else {
            records = user.getBorrowRecords();
        }
        
        return records.stream()
            .map(BorrowResponseDTO::new)
            .collect(Collectors.toList());
    }
    
    public List<BorrowResponseDTO> getUserActiveBorrows(Long userId) {
        getAuthorizedUser(userId);
        List<BorrowRecord> records = borrowRecordRepository.findActiveBorrowsByUserId(userId);
        return records.stream()
            .map(BorrowResponseDTO::new)
            .collect(Collectors.toList());
    }
    
    // ========== PRIVATE HELPER METHODS ==========
    
    private User getUserById(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new BusinessException("User not found with ID: " + id));
    }
    
    private Book getBookById(Long id) {
        return bookRepository.findById(id)
            .orElseThrow(() -> new BusinessException("Book not found with ID: " + id));
    }
    
    private void validateBorrowRequest(BorrowRequestDTO request) {
        if (request == null) {
            throw new BusinessException("Request cannot be null");
        }
        if (request.getUserId() == null) {
            throw new BusinessException("User ID is required");
        }
        if (request.getBookId() == null) {
            throw new BusinessException("Book ID is required");
        }
    }
    
    private void validateUserCanBorrow(User user, Book book) {
        if (!user.isActive()) {
            throw new BusinessException("User account is inactive");
        }
        
        if (user.getTotalFines().compareTo(BigDecimal.ZERO) > 0) {
            throw new BusinessException("Please clear pending fines of Rs." + user.getTotalFines());
        }
        
        // Check if user already has this book
        boolean alreadyBorrowed = borrowRecordRepository
            .existsByUserAndBookAndStatus(user, book, "BORROWED");
        
        if (alreadyBorrowed) {
            throw new BusinessException("You already have a copy of this book");
        }

        if (reservationService.isBookHeldForAnotherUser(user, book)) {
            throw new BusinessException("This book copy is reserved for another user");
        }
        
        // Check borrow limit
        int activeCount = borrowRecordRepository.countActiveBorrowsByUser(user.getUserId());
        
        if (activeCount >= user.getMaxBorrowLimit()) {
            throw new BusinessException("You have reached maximum borrow limit of " + 
                user.getMaxBorrowLimit());
        }
    }
    
    private void validateBookAvailability(Book book) {
        if (!book.isActive()) {
            throw new BusinessException("Book is inactive");
        }
        
        if (book.getNumberOfBooksAvailable() <= 0) {
            throw new BusinessException("No copies available for borrowing");
        }
    }
    public Page<BorrowResponseDTO> getUserBorrowHistoryPaginated(Long userId, String status, Pageable pageable) {
        User user = getAuthorizedUser(userId);
        
        Page<BorrowRecord> recordPage;
        if (status != null && !status.isEmpty()) {
            // You'll need to add this method to repository
            recordPage = borrowRecordRepository.findByUserAndStatus(user, status, pageable);
        } else {
            recordPage = borrowRecordRepository.findByUser(user, pageable);
        }
        
        return recordPage.map(BorrowResponseDTO::new);
    }

    private User getAuthorizedUser(Long requestedUserId) {
        User user = getUserById(requestedUserId);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            throw new BusinessException("Authentication is required");
        }

        boolean isAdmin = authentication.getAuthorities().stream()
            .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));

        if (!isAdmin && !authentication.getName().equalsIgnoreCase(user.getEmail())) {
            throw new BusinessException("You are not allowed to access another user's records");
        }

        return user;
    }
}
