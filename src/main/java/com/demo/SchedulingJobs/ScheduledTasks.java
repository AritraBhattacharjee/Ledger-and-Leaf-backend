package com.demo.SchedulingJobs;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.demo.Model.BorrowRecord;
import com.demo.Model.User;
import com.demo.Repository.BorrowRecordRepository;
import com.demo.Repository.UserRepository;
import com.demo.Service.ReservationService;

@Component
@EnableScheduling
public class ScheduledTasks {
    
    @Autowired
    private BorrowRecordRepository borrowRecordRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ReservationService reservationService;
    
    private final BigDecimal DAILY_FINE = BigDecimal.valueOf(5.00);
    
    /**
     * TASK 1: Calculate overdue fines - Runs daily at midnight
     */
    @Scheduled(cron = "0 0 0 * * *")
    //@Scheduled(cron = "*/1 * * * * *") // for testing
    @Transactional
    public void calculateOverdueFines() {
        System.out.println("=== Running overdue fine calculation ===");
        
        LocalDateTime now = LocalDateTime.now();
        
        // Find all BORROWED records that are past due date
        List<BorrowRecord> overdueRecords = borrowRecordRepository
            .findByStatusAndDueDateBefore("BORROWED", now);
        
        int fineCount = 0;
        for (BorrowRecord record : overdueRecords) {
            // Calculate days between due date and now
            long daysLate = ChronoUnit.DAYS.between(record.getDueDate(), now);
            if (daysLate <= 0) continue;
            
            BigDecimal fine = DAILY_FINE.multiply(BigDecimal.valueOf(daysLate));
            
            // Update record
            record.setFineAmount(fine);
            record.setStatus("OVERDUE");
            record.setOverdue(true);
            borrowRecordRepository.save(record);
            
            // Update user's total fines
            User user = record.getUser();
            BigDecimal currentFines = user.getTotalFines() != null ? 
                user.getTotalFines() : BigDecimal.ZERO;
            user.setTotalFines(currentFines.add(fine));
            user.setUpdatedAt(now);
            userRepository.save(user);
            
            fineCount++;
            System.out.printf("Fine applied: User %s - Rs.%.2f for book '%s'%n",
                user.getEmail(), fine, record.getBook().getBookName());
        }
        
        System.out.println("=== Fine calculation complete. Applied " + fineCount + " fines ===");
    }
    
    /**
     * TASK 2: Process expired reservations - Runs every hour
     */
    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void processExpiredReservations() {
        System.out.println("=== Checking for expired reservations ===");
        reservationService.processExpiredReservations();
        System.out.println("=== Expired reservation check complete ===");
    }
    
    /**
     * TASK 3: Send due date reminders - Runs daily at 9 AM
     */
    @Scheduled(cron = "0 0 9 * * *")
    @Transactional
    public void sendDueDateReminders() {
        System.out.println("=== Sending due date reminders ===");
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime twoDaysFromNow = now.plusDays(2);
        
        // Find books due in the next 2 days
        List<BorrowRecord> dueSoonRecords = borrowRecordRepository
            .findByStatusAndDueDateBetween("BORROWED", now, twoDaysFromNow);
        
        int reminderCount = 0;
        for (BorrowRecord record : dueSoonRecords) {
            long daysUntilDue = ChronoUnit.DAYS.between(now, record.getDueDate());
            
            System.out.printf("REMINDER: User %s - Book '%s' due in %d days%n",
                record.getUser().getEmail(),
                record.getBook().getBookName(),
                daysUntilDue);
            
            // TODO: Send actual email reminder
            reminderCount++;
        }
        
        System.out.println("=== Reminders sent: " + reminderCount + " ===");
    }
    
    /**
     * TASK 4: Reconcile books with spare copies against anyone still queued -
     * Runs every 15 minutes. This is the safety net described above
     * processReturnAndNotifyQueue(): most notifications happen instantly on
     * a return or an expiry, but this sweep catches anything that slipped
     * through (e.g. a restock, or a missed trigger) so no one is left
     * waiting on a copy that's actually sitting on the shelf.
     */
    @Scheduled(fixedRate = 900_000) // every 15 minutes
    public void syncReservationQueues() {
        System.out.println("=== Reconciling reservation queues against available copies ===");
        int notified = reservationService.syncQueueNotifications();
        System.out.println("=== Queue reconciliation complete. Notified " + notified + " ===");
    }
   /* @Scheduled(fixedRate = 3_600_000) // every 1 hour
    public void cleanupExpiredReservations() {
        log.info("Reservation expiry scan started at {}", LocalDateTime.now());
        try {
            reservationService.processExpiredReservations();
        } catch (Exception e) {
            // Catch here so one bad reservation doesn't kill the entire scheduled run
            log.error("Error during reservation expiry cleanup", e);
        }
        log.info("Reservation expiry scan completed at {}", LocalDateTime.now());
    }*/
}