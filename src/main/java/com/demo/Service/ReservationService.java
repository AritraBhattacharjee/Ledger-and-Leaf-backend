package com.demo.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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
        User user = getAuthorizedUser(request.getUserId());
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
        User user = getAuthorizedUser(request.getUserId());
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
        User user = getAuthorizedUser(request.getUserId());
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
        
        // Temporarily release the held copy so the common borrow flow can consume it.
        book.setNumberOfBooksAvailable(book.getNumberOfBooksAvailable() + 1);
        bookRepository.save(book);
        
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
                
                // Hold one available copy for this reservation until it is claimed or expires.
                book.setNumberOfBooksAvailable(Math.max(0, book.getNumberOfBooksAvailable() - 1));
                bookRepository.save(book);
                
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
            
            // Return the held copy to the available pool.
            Book book = reservation.getBook();
            book.setNumberOfBooksAvailable(book.getNumberOfBooksAvailable() + 1);
            bookRepository.save(book);
            
            // Notify next in queue
            processReturnAndNotifyQueue(book);
            
            System.out.println("EXPIRED: User " + reservation.getUser().getEmail() + 
                             " for book '" + book.getBookName() + "'");
        }
    }
    
    /**
     * Safety-net sweep, intended to run on a schedule. Reconciles any book
     * that currently has available copies AND a non-empty queue, notifying
     * as many people as there are copies to spare. This exists because
     * processReturnAndNotifyQueue() is otherwise only triggered reactively
     * (on a return, or an expiry) — it protects against any other code path
     * that changes numberOfBooksAvailable without going through that trigger
     * (e.g. an admin restocking a title), and against missed/failed calls.
     */
    @Transactional
    public int syncQueueNotifications() {
        List<Book> booksWithQueue = reservationRepository.findDistinctBooksWithQueuedReservations();
        int notifiedCount = 0;
        
        for (Book book : booksWithQueue) {
            // Re-fetch to make sure we're working off the latest available count.
            Book current = bookRepository.findById(book.getBookId()).orElse(book);
            
            // A book can have multiple free copies and multiple queued people at
            // once (e.g. after a restock) - notify one person per available copy,
            // capped by however many are still queued, so we don't loop forever.
            int guard = reservationRepository.countQueuedReservationsByBook(current);
            while (current.getNumberOfBooksAvailable() > 0 && guard-- > 0) {
                int beforeCount = reservationRepository.countQueuedReservationsByBook(current);
                if (beforeCount == 0) break;
                
                processReturnAndNotifyQueue(current);
                notifiedCount++;
                
                // Refresh state before deciding whether to notify another copy's worth.
                current = bookRepository.findById(current.getBookId()).orElse(current);
            }
        }
        
        return notifiedCount;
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
        User user = getAuthorizedUser(userId);
        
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

    public boolean isBookHeldForAnotherUser(User user, Book book) {
        return reservationRepository.findActiveReservationsByBook(book).stream()
            .anyMatch(reservation -> "NOTIFIED".equals(reservation.getStatus())
                && !reservation.getUser().getUserId().equals(user.getUserId()));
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
