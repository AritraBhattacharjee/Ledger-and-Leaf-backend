package com.demo.Controller;



import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.demo.DTO.LoginRequestResponse;
import com.demo.DTO.UserResponse;
import com.demo.Messages.GlobalMessages;
import com.demo.Model.User;
import com.demo.Service.UserService;

import jakarta.validation.Valid;

 
@RestController
@RequestMapping("/users")
public class UserController {
    
    private final UserService userService;
    
    public UserController(UserService userService) {
        this.userService = userService;
    }
    
    @PostMapping("/registerUser")
    public ResponseEntity<GlobalMessages> createUser(@Valid @RequestBody User user) {
        UserResponse createdUser = userService.createUser(user);
        return ResponseEntity.status(201)
            .body(new GlobalMessages(201, "User created", createdUser));
    }
    
    @PostMapping("/login")
    public ResponseEntity<GlobalMessages> loginUser(@Valid @RequestBody LoginRequestResponse loginRequest) {
        LoginRequestResponse loggedInUser = userService.loggedInUser(loginRequest);
        return ResponseEntity.status(201)
            .body(new GlobalMessages(201, "Login Successful", loggedInUser));
    }
   
    // Any authenticated user (USER or ADMIN) can resolve their own profile.
    // The email is taken from the verified JWT subject, never from client input,
    // so a user can only ever fetch their own record through this route.
    @GetMapping("/me")
    public ResponseEntity<GlobalMessages> getCurrentUser(Authentication authentication) {
        String email = authentication.getName();
        UserResponse user = userService.getCurrentUserByEmail(email);
        return ResponseEntity.ok(new GlobalMessages(HttpStatus.OK.value(), "Current user retrieved", user));
    }

    @GetMapping("/search")
    public ResponseEntity<GlobalMessages> searchUsersByName(
            @RequestParam String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "fullName") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        
        Page<UserResponse> users = userService.getUsersByName(name, page, size, direction, sortBy);
        return ResponseEntity.ok(new GlobalMessages(HttpStatus.OK.value(), "Users found", users));
    }
    
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<GlobalMessages> getUserById(@PathVariable Long id) {
        UserResponse user = userService.getUserById(id);
        return ResponseEntity.ok(new GlobalMessages(HttpStatus.OK.value(), "User found", user));
    }
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/active")
    public ResponseEntity<GlobalMessages> getActiveUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "fullName") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        
        Page<UserResponse> users = userService.getActiveUsers(page, size, direction, sortBy);
        return ResponseEntity.ok(new GlobalMessages(HttpStatus.OK.value(), "Active users retrieved", users));
    }
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<GlobalMessages> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "userId") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        
        Page<UserResponse> users = userService.getAllUsers(page, size, direction, sortBy);
        return ResponseEntity.ok(new GlobalMessages(HttpStatus.OK.value(), "All users retrieved", users));
    }
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<GlobalMessages> deactivateUser(@PathVariable Long id) {
        userService.deactivateUser(id);
        return ResponseEntity.ok(new GlobalMessages(HttpStatus.OK.value(), "User deactivated successfully"));
    }
    
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<GlobalMessages> updateUser(
            @PathVariable Long id, 
            @Valid @RequestBody User user) {
        UserResponse updatedUser = userService.updateUser(id, user);
        return ResponseEntity.ok(new GlobalMessages(HttpStatus.OK.value(), "User updated successfully", updatedUser));
    }
}