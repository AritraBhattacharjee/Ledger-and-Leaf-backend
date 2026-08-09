package com.demo.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.demo.Model.Book;
import com.demo.Model.BorrowRecord;
import com.demo.Model.User;

@Repository
public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {
    Optional<BorrowRecord> findByUserAndBookAndStatus(User user, Book book, String status);
    
    List<BorrowRecord> findByStatusAndDueDateBefore(String status, LocalDateTime date);
    
    List<BorrowRecord> findByStatusAndDueDateBetween(String status, LocalDateTime start, LocalDateTime end);
    
    @Query("SELECT b FROM BorrowRecord b WHERE b.user.userId = :userId AND b.status = 'BORROWED'")
    List<BorrowRecord> findActiveBorrowsByUserId(@Param("userId") Long userId);
    
    @Query("SELECT b FROM BorrowRecord b WHERE b.status = 'OVERDUE'")
    List<BorrowRecord> findAllOverdueRecords();
    
    @Query("SELECT COUNT(b) FROM BorrowRecord b WHERE b.user.userId = :userId AND b.status = 'BORROWED'")
    int countActiveBorrowsByUser(@Param("userId") Long userId);
    
    boolean existsByUserAndBookAndStatus(User user, Book book, String status);
    Optional<BorrowRecord> findByUserAndBookAndStatusIn(User user, Book book, Collection<String> statuses);
    Page<BorrowRecord> findByUser(User user, Pageable pageable);
    Page<BorrowRecord> findByUserAndStatus(User user, String status, Pageable pageable);
    
    @Query("SELECT b FROM BorrowRecord b WHERE b.user.userId = :userId")
    List<BorrowRecord> findByUserId(@Param("userId") Long userId);

    @Query("SELECT b FROM BorrowRecord b WHERE b.user.userId = :userId AND b.status = :status")
    List<BorrowRecord> findByUserIdAndStatus(@Param("userId") Long userId, @Param("status") String status);

}
