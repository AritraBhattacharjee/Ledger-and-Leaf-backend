package com.demo.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.demo.DTO.BorrowRequestDTO;
import com.demo.DTO.QueueResponseDTO;
import com.demo.DTO.ReservationResponseDTO;
import com.demo.Messages.GlobalMessages;
import com.demo.Service.ReservationService;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/reservation")
public class ReservationController {
    
    private final ReservationService reservationService;
    
    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }
    
    @PostMapping("/reserve")
    public ResponseEntity<GlobalMessages> reserveBook(@Valid @RequestBody BorrowRequestDTO borrowRequest) {
        ReservationResponseDTO response = reservationService.reserveBook(borrowRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new GlobalMessages(HttpStatus.CREATED.value(), "Book reserved successfully", response));
    }
    
    @PostMapping("/claim")
    public ResponseEntity<GlobalMessages> claimReservedBook(@Valid @RequestBody BorrowRequestDTO borrowRequest) {
        ReservationResponseDTO response = reservationService.claimReservedBook(borrowRequest);
        return ResponseEntity.ok(new GlobalMessages(200, "Book claimed and borrowed successfully", response));
    }
    
    @DeleteMapping("/cancel")
    public ResponseEntity<GlobalMessages> cancelReservation(@Valid @RequestBody BorrowRequestDTO borrowRequest) {
        ReservationResponseDTO response = reservationService.cancelReservation(borrowRequest);
        return ResponseEntity.ok(new GlobalMessages(200, "Reservation cancelled successfully", response));
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<GlobalMessages> getUserReservations(
            @PathVariable Long userId,
            @RequestParam(required = false) String status) {
        List<ReservationResponseDTO> reservations = reservationService.getUserReservations(userId, status);
        return ResponseEntity.ok(new GlobalMessages(200, "User reservations retrieved", reservations));
    }
    
    @GetMapping("/book/{bookId}/queue")
    public ResponseEntity<GlobalMessages> getBookQueue(@PathVariable Long bookId) {
        QueueResponseDTO queue = reservationService.getBookQueue(bookId);
        return ResponseEntity.ok(new GlobalMessages(200, "Book queue retrieved", queue));
    }
}