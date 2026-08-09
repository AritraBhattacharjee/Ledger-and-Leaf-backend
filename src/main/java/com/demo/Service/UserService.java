package com.demo.Service;


import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;


//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.demo.DTO.LoginRequestResponse;
import com.demo.DTO.UserResponse;
import com.demo.ExceptionHandler.BusinessException;
import com.demo.Model.User;
import com.demo.Repository.UserRepository;
import com.demo.config.JwtUtil;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
  /*  @Autowired
    private AuthenticationManager authenticationManager;*/
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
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
        String password = user.getPassword();
        String encodedPassword = passwordEncoder.encode(password);
        user.setPassword(encodedPassword);
        User savedUser = userRepository.save(user);
        /*Authentication authentication = authenticationManager.authenticate(
        		new UsernamePasswordAuthenticationToken(
        				user.getEmail(),
        				user.getPassword()
        				));*/
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole());
        
        return new UserResponse(savedUser,token);
    }
    public LoginRequestResponse loggedInUser(LoginRequestResponse loginRequest)
    {
    	Optional<User> user = userRepository.findByEmail(loginRequest.getUsername());
    	if(user.isEmpty()) {
    		throw new BusinessException("Email doesnot Exists");
    	}
    	boolean isPasswordCorrect = passwordEncoder.matches(loginRequest.getPassword(), user.get().getPassword());
    	if(!isPasswordCorrect) {
    		throw new BusinessException("Password Is Invalid");
    	}
    	/*Authentication authentication = authenticationManager.authenticate(
    			new UsernamePasswordAuthenticationToken(
    					loginRequest.getUsername(),
    					loginRequest.getPassword()));*/
    	//String token = jwtUtil.generateToken(authentication.getName(),"ROLE_USER");
    	String token = jwtUtil.generateToken(user.get().getEmail(),user.get().getRole());
    	
    	return new LoginRequestResponse(loginRequest.getUsername(), token, LocalDateTime.now());
    	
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
    
    // Used by GET /users/me so the frontend can resolve the logged-in user's
    // own profile (userId, fines, membership dates, etc) straight from the
    // JWT identity, without needing the ADMIN-only /users/{id} endpoint.
    public UserResponse getCurrentUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new BusinessException("No account found for the logged-in session"));
        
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