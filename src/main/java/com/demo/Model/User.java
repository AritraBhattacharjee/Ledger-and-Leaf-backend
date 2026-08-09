package com.demo.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "library_members")
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;
    
    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 100)
    private String fullName;
    
    @NotBlank(message = "Email is required")
    @Email
    @Column(unique = true)
    private String email;
    
    @Column
    @Pattern(regexp = "^\\d{10}$", message = "Phone must be 10 digits")
    private String phone;
    
    
    @Column
    private String password;
    
    @Column
    private String Role;
    
    
    @Column(nullable = true) // change from false to true, because while creation, I will nnot send this in request, so 
    //might cause some constraint issue
    private String membershipId;
    
    @Column 
    private boolean isActive;
    
    @Column
    private int maxBorrowLimit ; 
     
    @Column
    private int currentBorrowedCount;
    
    @Column
    private BigDecimal totalFines;
    
    @Column
    private LocalDateTime membershipStartDate;
    
    @Column
    private LocalDateTime membershipEndDate;
    
  
    @Column(name = "created_at")
    private LocalDateTime createdAt;
        
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    

	@Column
    private Integer maxRenewCount;
    
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<BorrowRecord> borrowRecords = new ArrayList<>();
    
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Reservation> reservations = new ArrayList<>();
    
    @Version
    protected int version;
    
    //String token;
    // Constructors, Getters, Setters, PrePersist
    @PrePersist
    protected void onCreate() {
    	createdAt=LocalDateTime.now();
    	updatedAt=LocalDateTime.now();
    	maxBorrowLimit=5;
    	membershipStartDate=LocalDateTime.now();
    	membershipEndDate =  null;
    	isActive=true;
    	currentBorrowedCount=0;
    	totalFines = BigDecimal.ZERO;
    	maxRenewCount=5;
    	Role = "ROLE_USER";
    	
        
    }
    public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	public String getRole() {
		return Role;
	}
	public void setRole(String role) {
		Role = role;
	}
	@PostPersist
    protected void afterCreate() {
    	membershipId = "MEM-" + 
                LocalDateTime.now().getYear() + "-" + this.userId; // Use userId after it's generated
        
    }
    
//    public String getToken() {
//		return token;
//	}
//	public void setToken(String token) {
//		this.token = token;
//	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getMembershipId() {
		return membershipId;
	}

	public void setMembershipId(String membershipId) {
		this.membershipId = membershipId;
	}

	public boolean isActive() {
		return isActive;
	}

	public void setActive(boolean isActive) {
		this.isActive = isActive;
	}

	public int getMaxBorrowLimit() {
		return maxBorrowLimit;
	}

	public void setMaxBorrowLimit(int maxBorrowLimit) {
		this.maxBorrowLimit = maxBorrowLimit;
	}

	public int getCurrentBorrowedCount() {
		return currentBorrowedCount;
	}

	public void setCurrentBorrowedCount(int currentBorrowedCount) {
		this.currentBorrowedCount = currentBorrowedCount;
	}

	public BigDecimal getTotalFines() {
		return totalFines;
	}

	public void setTotalFines(BigDecimal totalFines) {
		this.totalFines = totalFines;
	}

	public LocalDateTime getMembershipStartDate() {
		return membershipStartDate;
	}

	public void setMembershipStartDate(LocalDateTime membershipStartDate) {
		this.membershipStartDate = membershipStartDate;
	}

	public LocalDateTime getMembershipEndDate() {
		return membershipEndDate;
	}

	public void setMembershipEndDate(LocalDateTime membershipEndDate) {
		this.membershipEndDate = membershipEndDate;
	}

	public List<BorrowRecord> getBorrowRecords() {
		return borrowRecords;
	}

	public void setBorrowRecords(List<BorrowRecord> borrowRecords) {
		this.borrowRecords = borrowRecords;
	}

	public List<Reservation> getReservations() {
		return reservations;
	}

	public void setReservations(List<Reservation> reservations) {
		this.reservations = reservations;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}

	public int getVersion() {
		return version;
	}

	public void setVersion(int version) {
		this.version = version;
	}
	public Integer getMaxRenewCount() {
		return maxRenewCount;
	}
	public void setMaxRenewCount(Integer maxRenewCount) {
		this.maxRenewCount = maxRenewCount;
	}
    
    
}