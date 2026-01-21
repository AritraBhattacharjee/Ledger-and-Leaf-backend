package com.demo.Model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name="User")
public class User {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	Long Member_ID;
	@Column(name="Name",nullable=false)
	String Name;
	@Column(name="Phone", nullable = false)
	String Phone;
	@Column(name="Email", unique = true)
	String Email;
	@Column(name="SecurityDeposit")
	double SecurityDeposit;
	@Column(name="DateOfJoining")
	LocalDateTime DateOfJoining;
	@Column(name="OutStandingFine")
	double OutStandingFine;
	
	@Column(name="UpdatedAt")
	LocalDateTime updatedAt;
	
	@PrePersist
	 protected void onCreate() {
			DateOfJoining = LocalDateTime.now();
	    }
	    
	    @PreUpdate
	    protected void onUpdate() {
	        updatedAt = LocalDateTime.now();
	    }
	
	public Long getMember_ID() {
		return Member_ID;
	}
	public void setMember_ID(Long member_ID) {
		Member_ID = member_ID;
	}
	public String getName() {
		return Name;
	}
	public void setName(String name) {
		Name = name;
	}
	public String getPhone() {
		return Phone;
	}
	public void setPhone(String phone) {
		Phone = phone;
	}
	public String getEmail() {
		return Email;
	}
	public void setEmail(String email) {
		Email = email;
	}
	public double getSecurityDeposit() {
		return SecurityDeposit;
	}
	public void setSecurityDeposit(double securityDeposit) {
		SecurityDeposit = securityDeposit;
	}
	public LocalDateTime getDateOfJoining() {
		return DateOfJoining;
	}
	public void setDateOfJoining(LocalDateTime dateOfJoining) {
		DateOfJoining = dateOfJoining;
	}
	public double getOutStandingFine() {
		return OutStandingFine;
	}
	public void setOutStandingFine(double outStandingFine) {
		OutStandingFine = outStandingFine;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}
	

}
