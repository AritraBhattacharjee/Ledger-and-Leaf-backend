package com.demo.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.demo.DTO.BorrowRequestDTO;
import com.demo.DTO.QueueResponseDTO;
import com.demo.DTO.ReservationResponseDTO;
import com.demo.ExceptionHandler.BusinessException;
import com.demo.Model.Book;
import com.demo.Model.Reservation;
import com.demo.Model.User;
import com.demo.Repository.BookRepository;
import com.demo.Repository.ReservationRepository;
import com.demo.Repository.UserRepository;

@Service
public class ReservationService {
    
    @Autowired
    private ReservationRepository reservationRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private BookRepository bookRepository;
    
    @Autowired
    private BorrowRecordService borrowService;
    
    @Transactional
    public ReservationResponseDTO reserveBook(BorrowRequestDTO request) {
        // Get entities
        User user = getUserById(request.getUserId());
        Book book = getBookById(request.getBookId());
        
        // Check if book is actually unavailable
        if (book.getNumberOfBooksAvailable() > 0) {
            throw new BusinessException("Book is available. Please borrow directly instead of reserving.");
        }
        
        // Check if user already has active reservation
        reservationRepository.findQueuedReservationByBookAndUser(book, user)
            .ifPresent(r -> {
                throw new BusinessException("You already have an active reservation for this book");
            });
        
        // Get current queue size
        int queueSize = reservationRepository.countQueuedReservationsByBook(book);
        
        // Create reservation
        Reservation reservation = new Reservation();
        reservation.setBook(book);
        reservation.setUser(user);
        reservation.setStatus("QUEUED");
        reservation.setReservationDate(LocalDateTime.now());
        reservation.setExpiryDate(null); // No expiry until notified
        reservation.setQueuePosition(queueSize + 1);
        
        Reservation saved = reservationRepository.save(reservation);
        
        // Update user
        user.getReservations().add(saved);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        
        return new ReservationResponseDTO(saved);
    }
    
    @Transactional
    public ReservationResponseDTO cancelReservation(BorrowRequestDTO request) {
        User user = getUserById(request.getUserId());
        Book book = getBookById(request.getBookId());
        
        Reservation reservation = reservationRepository
            .findQueuedReservationByBookAndUser(book, user)
            .orElseThrow(() -> new BusinessException("No active reservation found for this book"));
        
        reservation.setStatus("CANCELLED");
        Reservation saved = reservationRepository.save(reservation);
        
        // Recalculate queue positions for remaining reservations
        recalculateQueuePositions(book);
        
        return new ReservationResponseDTO(saved);
    }
    
    @Transactional
    public ReservationResponseDTO claimReservedBook(BorrowRequestDTO request) {
        User user = getUserById(request.getUserId());
        Book book = getBookById(request.getBookId());
        
        // Find notified reservation
        Reservation reservation = reservationRepository
            .findNotifiedReservationByBookAndUser(book, user)
            .orElseThrow(() -> new BusinessException("No notified reservation found for this book"));
        
        // Check expiry
        if (reservation.getExpiryDate() == null || 
            reservation.getExpiryDate().isBefore(LocalDateTime.now())) {
            
            reservation.setStatus("EXPIRED");
            reservationRepository.save(reservation);
            
            // Make the book available again (it was reserved for this user)
            book.setNumberOfBooksAvailable(book.getNumberOfBooksAvailable() + 1);
            bookRepository.save(book);
            
            // Notify next in queue
            processReturnAndNotifyQueue(book);
            
            throw new BusinessException("Reservation has expired. Please make a new reservation.");
        }
        
        // Book should be available (1 copy was reserved for this user)
        if (book.getNumberOfBooksAvailable() <= 0) {
            throw new BusinessException("Reserved book not available. Please contact librarian.");
        }
        
        // Borrow the book - this will decrease available count by 1
        // Since the book was reserved, available count should be at least 1
        borrowService.borrowBook(request);
        
        // Mark reservation as fulfilled
        reservation.setStatus("FULFILLED");
        Reservation saved = reservationRepository.save(reservation);
        
        // Recalculate queue positions for remaining reservations
        recalculateQueuePositions(book);
        
        return new ReservationResponseDTO(saved);
    }
    
    @Transactional
    public void recalculateQueuePositions(Book book) {
        List<Reservation> queuedReservations = reservationRepository
            .findQueuedReservationsByBook(book);
        
        int position = 1;
        for (Reservation r : queuedReservations) {
            r.setQueuePosition(position++);
            reservationRepository.save(r);
        }
    }
    
    @Transactional
    public void processReturnAndNotifyQueue(Book book) {
        // Check if there are queued reservations
        List<Reservation> queuedReservations = reservationRepository
            .findQueuedReservationsByBook(book);
        
        if (!queuedReservations.isEmpty()) {
            // Get first in queue
            Reservation first = queuedReservations.get(0);
            
            // Only notify if not already notified
            if (!"NOTIFIED".equals(first.getStatus())) {
                first.setStatus("NOTIFIED");
                first.setExpiryDate(LocalDateTime.now().plusHours(48));
                reservationRepository.save(first);
                
                // Reserve one copy for this user (don't increase available count further)
                // The book was already made available (+1) in returnBook()
                // Now we're reserving it for this user, so no change to available count
                
                System.out.println("NOTIFIED: User " + first.getUser().getEmail() + 
                                 " for book '" + book.getBookName() + 
                                 "'. Expires: " + first.getExpiryDate());
                
                // TODO: Send actual email notification
            }
        }
    }
    
    @Transactional
    public void processExpiredReservations() {
        LocalDateTime now = LocalDateTime.now();
        
        List<Reservation> expiredReservations = reservationRepository
            .findExpiredNotifiedReservations(now);
        
        for (Reservation reservation : expiredReservations) {
            reservation.setStatus("EXPIRED");
            reservationRepository.save(reservation);
            
            // Return the book to available pool
            Book book = reservation.getBook();
            book.setNumberOfBooksAvailable(book.getNumberOfBooksAvailable() + 1);
            bookRepository.save(book);
            
            // Notify next in queue
            processReturnAndNotifyQueue(book);
            
            System.out.println("EXPIRED: User " + reservation.getUser().getEmail() + 
                             " for book '" + book.getBookName() + "'");
        }
    }
    
    public QueueResponseDTO getBookQueue(Long bookId) {
        Book book = getBookById(bookId);
        
        List<Reservation> queuedReservations = reservationRepository
            .findQueuedReservationsByBook(book);
        
        if (queuedReservations.isEmpty()) {
            throw new BusinessException("No active queue for this book");
        }
        
        return new QueueResponseDTO(bookId, book.getBookName(), queuedReservations);
    }
    
    public List<ReservationResponseDTO> getUserReservations(Long userId, String status) {
        User user = getUserById(userId);
        
        List<Reservation> reservations;
        if ("QUEUED".equals(status)) {
            reservations = reservationRepository.findQueuedReservationsByUser(user);
        } else if ("NOTIFIED".equals(status)) {
            reservations = reservationRepository.findNotifiedReservationsByUser(user);
        } else {
            reservations = user.getReservations();
        }
        
        return reservations.stream()
            .map(ReservationResponseDTO::new)
            .collect(Collectors.toList());
    }
    
    public boolean isBookReserved(Book book) {
        List<Reservation> queued = reservationRepository.findQueuedReservationsByBook(book);
        return !queued.isEmpty();
    }
    
    public boolean hasActiveReservation(User user, Book book) {
        return reservationRepository.findQueuedReservationByBookAndUser(book, user).isPresent();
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
}