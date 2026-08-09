package com.demo.Service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.demo.DTO.UserResponse;
import com.demo.ExceptionHandler.BusinessException;
import com.demo.Model.User;
import com.demo.Repository.UserRepository;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Transactional
    public UserResponse createUser(User user) {
        // Check if email already exists
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new BusinessException("Email already exists: " + user.getEmail());
        }
        
        // Validate required fields
        if (user.getFullName() == null || user.getFullName().trim().isEmpty()) {
            throw new BusinessException("Full name is required");
        }
        
        User savedUser = userRepository.save(user);
        return new UserResponse(savedUser);
    }
    
    public Page<UserResponse> getUsersByName(
            String name, 
            int page, 
            int size, 
            String direction, 
            String sortBy) {
        
        validateSearchParams(name, page, size);
        
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<User> userPage = userRepository.findUsersByNameContaining(name.toLowerCase(), pageable);
        
        if (userPage.getTotalPages() < page) {
            throw new BusinessException("No more records to show. Requested page " + page + 
                                      " but only " + userPage.getTotalPages() + " pages available");
        }
        
        if (userPage.isEmpty()) {
            throw new BusinessException("No users found with name containing: " + name);
        }
        
        return userPage.map(UserResponse::new);
    }
    
    public UserResponse getUserById(Long id) {
        if (id == null) {
            throw new BusinessException("User ID cannot be null");
        }
        
        User user = userRepository.findById(id)
            .orElseThrow(() -> new BusinessException("User not found with ID: " + id));
        
        return new UserResponse(user);
    }
    
    public Page<UserResponse> getActiveUsers(
            int page, 
            int size, 
            String direction, 
            String sortBy) {
        
        validatePaginationParams(page, size);
        
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<User> userPage = userRepository.findActiveUsers(pageable);
        
        if (userPage.getTotalPages() < page) {
            throw new BusinessException("No more records to show. Requested page " + page + 
                                      " but only " + userPage.getTotalPages() + " pages available");
        }
        
        if (userPage.isEmpty()) {
            throw new BusinessException("No active users found");
        }
        
        return userPage.map(UserResponse::new);
    }
    public Page<UserResponse> getAllUsers(
            int page, 
            int size, 
            String direction, 
            String sortBy) {
        
        validatePaginationParams(page, size);
        
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<User> userPage = userRepository.findAll(pageable);
        
        if (userPage.getTotalPages() < page) {
            throw new BusinessException("No more records to show. Requested page " + page + 
                                      " but only " + userPage.getTotalPages() + " pages available");
        }
        
        return userPage.map(UserResponse::new);
    }
    @Transactional
    public void deactivateUser(Long id) {
        if (id == null) {
            throw new BusinessException("User ID cannot be null");
        }
        
        User user = userRepository.findById(id)
            .orElseThrow(() -> new BusinessException("User not found with ID: " + id));
        
        if (!user.isActive()) {
            throw new BusinessException("User is already inactive");
        }
        
        user.setActive(false);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }
    @Transactional
    public UserResponse updateUser(Long id, User updatedUser) {
        User existingUser = userRepository.findById(id)
            .orElseThrow(() -> new BusinessException("User not found with ID: " + id));
        
        // Update only allowed fields
        if (updatedUser.getFullName() != null && !updatedUser.getFullName().trim().isEmpty()) {
            existingUser.setFullName(updatedUser.getFullName());
        }
        
        if (updatedUser.getPhone() != null) {
            existingUser.setPhone(updatedUser.getPhone());
        }
        
        // Email update requires uniqueness check
        if (updatedUser.getEmail() != null && !updatedUser.getEmail().equals(existingUser.getEmail())) {
            if (userRepository.existsByEmail(updatedUser.getEmail())) {
                throw new BusinessException("Email already in use: " + updatedUser.getEmail());
            }
            existingUser.setEmail(updatedUser.getEmail());
        }
        
        existingUser.setUpdatedAt(LocalDateTime.now());
        
        User savedUser = userRepository.save(existingUser);
        return new UserResponse(savedUser);
    }
	    private void validatePaginationParams(int page, int size) {
	        if (page < 0) {
	            throw new BusinessException("Page number cannot be negative: " + page);
	        }
	        if (size < 1) {
	            throw new BusinessException("Page size must be at least 1: " + size);
	        }
	        if (size > 100) {
	            throw new BusinessException("Page size cannot exceed 100: " + size);
	        }
	    }
	    
	    private void validateSearchParams(String searchTerm, int page, int size) {
	        if (searchTerm == null || searchTerm.trim().isEmpty()) {
	            throw new BusinessException("Search term cannot be empty");
	        }
	        validatePaginationParams(page, size);
	    }
}