package com.demo.Repository;

import java.time.LocalDateTime;
import java.util.List;
//import java.util.Optional;
import java.util.Optional;

//import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.demo.Model.Book;
import com.demo.Model.Reservation;
import com.demo.Model.User;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
	
	@Query("SELECT R from Reservation R WHERE R.book=:book AND R.user=:user AND R.status=:status ORDER BY R.reservationDate asc")
	Reservation findQueuePostionByBookAndUserAndStatus(Book book,User user,String status);
	@Query("SELECT R from Reservation R WHERE R.book=:book AND R.status=:status ORDER BY R.reservationDate asc")
	List<Reservation> findQueuePostionByBookAndStatus(Book book,String status);
	
	@Query("SELECT DISTINCT R.user from Reservation R WHERE R.book=:book AND R.status=:status ")
	List<User> getUsersByBookId(Book book,String status);
	
	@Query("SELECT DISTINCT R.book from Reservation R WHERE R.user=:user AND R.status=:status  ")
	List<Book> getBooksByUserId(User user,String status);
	
	@Query("SELECT DISTINCT R from Reservation R WHERE R.status=:status AND R.queuePosition=1 ORDER BY R.reservationDate asc ")
	List<Reservation> getTopPriorityReservations(String status);
///
	 // Find queued reservation for a specific user and book
    @Query("SELECT r FROM Reservation r WHERE r.book = :book AND r.user = :user AND r.status = 'QUEUED'")
    Optional<Reservation> findQueuedReservationByBookAndUser(@Param("book") Book book, @Param("user") User user);
    
    // Find notified reservation for a specific user and book
    @Query("SELECT r FROM Reservation r WHERE r.book = :book AND r.user = :user AND r.status = 'NOTIFIED'")
    Optional<Reservation> findNotifiedReservationByBookAndUser(@Param("book") Book book, @Param("user") User user);
    
    // Get all QUEUED reservations for a book (ordered by date)
    @Query("SELECT r FROM Reservation r WHERE r.book = :book AND r.status = 'QUEUED' ORDER BY r.reservationDate ASC")
    List<Reservation> findQueuedReservationsByBook(@Param("book") Book book);
    
    // Get all ACTIVE reservations (QUEUED or NOTIFIED) for a book
    @Query("SELECT r FROM Reservation r WHERE r.book = :book AND (r.status = 'QUEUED' OR r.status = 'NOTIFIED') ORDER BY r.reservationDate ASC")
    List<Reservation> findActiveReservationsByBook(@Param("book") Book book);
    
    // Get all QUEUED reservations for a user
    @Query("SELECT r FROM Reservation r WHERE r.user = :user AND r.status = 'QUEUED'")
    List<Reservation> findQueuedReservationsByUser(@Param("user") User user);
    
    // Get all NOTIFIED reservations for a user
    @Query("SELECT r FROM Reservation r WHERE r.user = :user AND r.status = 'NOTIFIED'")
    List<Reservation> findNotifiedReservationsByUser(@Param("user") User user);
    
    // Find expired notified reservations
    @Query("SELECT r FROM Reservation r WHERE r.status = 'NOTIFIED' AND r.expiryDate < :now")
    List<Reservation> findExpiredNotifiedReservations(@Param("now") LocalDateTime now);
    
    // Get users in queue for a book
    @Query("SELECT r.user FROM Reservation r WHERE r.book = :book AND r.status = 'QUEUED' ORDER BY r.reservationDate ASC")
    List<User> findUsersInQueueByBook(@Param("book") Book book);
    
    // Get books reserved by a user
    @Query("SELECT r.book FROM Reservation r WHERE r.user = :user AND r.status = 'QUEUED'")
    List<Book> findBooksReservedByUser(@Param("user") User user);
    
    // Count QUEUED reservations for a book
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.book = :book AND r.status = 'QUEUED'")
    int countQueuedReservationsByBook(@Param("book") Book book);

    // Safety-net sweep: every distinct book that currently has at least one
    // QUEUED reservation. Used to catch cases where a book's available count
    // increases through a path other than a return/expiry (e.g. an admin
    // restocking copies), which wouldn't otherwise trigger a NOTIFIED check.
    @Query("SELECT DISTINCT r.book FROM Reservation r WHERE r.status = 'QUEUED'")
    List<Book> findDistinctBooksWithQueuedReservations();

    
}
