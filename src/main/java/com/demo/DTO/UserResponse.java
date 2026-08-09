package com.demo.DTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.demo.Model.User;

public class UserResponse {
	
	private Long userId;
	private String fullName;
	private String email;
	private String phone;
	private BigDecimal totalFines;
	private LocalDateTime membershipStartDate;
	private LocalDateTime membershipEndDate;
	private String membershipId;
	
	private boolean active;
	private String token;
	public UserResponse() {}
	public UserResponse(User user) {
		this.userId=user.getUserId();
		this.fullName = user.getFullName();
		this.email = user.getEmail();
		this.phone = user.getPhone();
		this.totalFines = user.getTotalFines();
		this.membershipStartDate = user.getMembershipStartDate();
		this.membershipEndDate=user.getMembershipEndDate();
		this.membershipId = user.getMembershipId();
		this.active = user.isActive();
		
	}
	public UserResponse(User user,String token) {
		this.userId=user.getUserId();
		this.fullName = user.getFullName();
		this.email = user.getEmail();
		this.phone = user.getPhone();
		this.totalFines = user.getTotalFines();
		this.membershipStartDate = user.getMembershipStartDate();
		this.membershipEndDate=user.getMembershipEndDate();
		this.active = user.isActive();
		this.token = token;
		this.membershipId = user.getMembershipId();
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public static List<UserResponse> UserResponses(List<User> users) {
		List<UserResponse> response= new ArrayList<UserResponse>();
		for(User user :users) 
		{
			
			UserResponse temp = new UserResponse();
			temp.userId=user.getUserId();
			temp.fullName = user.getFullName();
			temp.email = user.getEmail();
			temp.phone = user.getPhone();
			temp.totalFines = user.getTotalFines();
			temp.membershipStartDate = user.getMembershipStartDate();
			temp.membershipEndDate=user.getMembershipEndDate();
			temp.active = user.isActive();
			temp.membershipId = user.getMembershipId();
			response.add(temp);
		}
		return response;
	}
	/* alternative to the above method
	  public static List<UserResponse> fromUsers(List<User> users) {
        return users.stream()
                .map(UserResponse::new)
                .collect(Collectors.toList());
    }
	 */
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
	public boolean isActive() {
		return active;
	}
	public void setActive(boolean active) {
		this.active = active;
	}
	public String getMembershipId() {
		return membershipId;
	}
	public void setMembershipId(String membershipId) {
		this.membershipId = membershipId;
	}
	
}
