package com.demo.DTO;

import jakarta.validation.constraints.NotBlank;

public class BookDeleteDTO {
    @NotBlank(message = "Book name is required")
    private String bookName;
    
    // Getters and Setters
    public String getBookName() {
        return bookName;
    }
    
    public void setBookName(String bookName) {
        this.bookName = bookName;
    }
}
