package com.demo.Controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.demo.DTO.BorrowRequestDTO;
import com.demo.DTO.BorrowResponseDTO;
import com.demo.Messages.GlobalMessages;
import com.demo.Service.BorrowRecordService;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/borrow")
public class BorrowRecordController {

    private final BorrowRecordService borrowService;
    
    public BorrowRecordController(BorrowRecordService borrowService) {
        this.borrowService = borrowService;
    }
    
    @PostMapping("/borrow")
    public ResponseEntity<GlobalMessages> borrowBook(@Valid @RequestBody BorrowRequestDTO borrowRequest) {
        BorrowResponseDTO response = borrowService.borrowBook(borrowRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new GlobalMessages(HttpStatus.CREATED.value(), "Book borrowed successfully", response));
    }
    
    @PostMapping("/return")
    public ResponseEntity<GlobalMessages> returnBook(@Valid @RequestBody BorrowRequestDTO borrowRequest) {
        BorrowResponseDTO response = borrowService.returnBook(borrowRequest);
        return ResponseEntity.ok(new GlobalMessages(200, "Book returned successfully", response));
    }
    
    @PostMapping("/renew")
    public ResponseEntity<GlobalMessages> renewBook(@Valid @RequestBody BorrowRequestDTO borrowRequest) {
        BorrowResponseDTO response = borrowService.renewBook(borrowRequest);
        return ResponseEntity.ok(new GlobalMessages(200, "Book renewed successfully", response));
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<GlobalMessages> getUserBorrowHistory(
            @PathVariable Long userId,
            @RequestParam(required = false) String status) {
        List<BorrowResponseDTO> records = borrowService.getUserBorrowHistory(userId, status);
        return ResponseEntity.ok(new GlobalMessages(200, "Borrow history retrieved", records));
    }
    
    @GetMapping("/user/{userId}/active")
    public ResponseEntity<GlobalMessages> getUserActiveBorrows(@PathVariable Long userId) {
        List<BorrowResponseDTO> records = borrowService.getUserActiveBorrows(userId);
        return ResponseEntity.ok(new GlobalMessages(200, "Active borrows retrieved", records));
    }
    @GetMapping("/user/{userId}/history")
    public ResponseEntity<GlobalMessages> getUserBorrowHistoryPaginated(
            @PathVariable Long userId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "borrowDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        
        Sort sort = direction.equalsIgnoreCase("desc") 
            ? Sort.by(sortBy).descending() 
            : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<BorrowResponseDTO> records = borrowService
            .getUserBorrowHistoryPaginated(userId, status, pageable);
        
        return ResponseEntity.ok(new GlobalMessages(200, "Borrow history retrieved", records));
    }
}