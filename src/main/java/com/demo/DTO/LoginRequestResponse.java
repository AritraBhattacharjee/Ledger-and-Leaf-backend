package com.demo.DTO;

import java.time.LocalDateTime;

//import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;

public class LoginRequestResponse {

	private String username;
	@JsonInclude(JsonInclude.Include.NON_NULL)
	//@JsonIgnore
	private String password;
	private LocalDateTime time;
	private String token;
	public String getUsername() {
		return username;
	}
	public void setUsername(String username) {
		this.username = username;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public LoginRequestResponse() {}
	
	public LocalDateTime getTime() {
		return time;
	}
	public void setTime(LocalDateTime time) {
		this.time = time;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	public LoginRequestResponse(String userName, String password) {
		//super();
		this.username = userName;
		this.password = password;
	}
	public LoginRequestResponse(String userName, String token, LocalDateTime localdatetime) {
		//super();
		this.username = userName;
		this.token = token;
		this.time = LocalDateTime.now();
	}
}
