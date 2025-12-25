package com.demo.Model;

import java.time.LocalDate;

public class User {
	String Member_ID;
	String Name;
	String Phone;
	String Email;
	double Security_Deposit;
	LocalDate Date_Joining;
	double outstandingFine;
	public String getMember_ID() {
		return Member_ID;
	}
	public void setMember_ID(String member_ID) {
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
	public double getSecurity_Deposit() {
		return Security_Deposit;
	}
	public void setSecurity_Deposit(double security_Deposit) {
		Security_Deposit = security_Deposit;
	}
	public LocalDate getDate_Joining() {
		return Date_Joining;
	}
	public void setDate_Joining(LocalDate date_Joining) {
		Date_Joining = date_Joining;
	}
	public double getOutstandingFine() {
		return outstandingFine;
	}
	public void setOutstandingFine(double outstandingFine) {
		this.outstandingFine = outstandingFine;
	}

}
