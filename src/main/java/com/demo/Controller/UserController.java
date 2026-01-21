 package com.demo.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.demo.Messages.GlobalMessages;
import com.demo.Model.User;
import com.demo.Service.UserService;

@RestController
@RequestMapping("/users")
public class UserController {
	
	private UserService userService;
	
	public UserController (UserService userService) {
		this.userService=userService;
	}
	@PostMapping("/registerUser")
	public ResponseEntity<?> createUser(@RequestBody User user) {
		
		User foundUser = userService.createUser(user);
		if(foundUser == null) {
			return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).body(new GlobalMessages(HttpStatus.NOT_IMPLEMENTED.value(), "User not created"));
		}
		else return ResponseEntity.status(HttpStatus.OK).body(new GlobalMessages(HttpStatus.OK.value(),"User created",foundUser));
		
	}
	
	@GetMapping("/getuserbyname")
	public ResponseEntity<?> getUserByName(@RequestParam String name)
	{
		User foundUser = userService.createUser(userService.getUserbyName(name));
		if(foundUser == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new GlobalMessages(HttpStatus.NOT_FOUND.value(), "User with the given Name not found"));

		}
		else return ResponseEntity.status(HttpStatus.OK).body(new GlobalMessages(HttpStatus.OK.value(),"User Found",foundUser));
		
	}
	@GetMapping("/getuserbyid")
	public ResponseEntity<?> getUserByID(@RequestParam Long id)
	{
		User foundUser = userService.getUserbyID(id);
		if(foundUser == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new GlobalMessages(HttpStatus.NOT_FOUND.value(), "User with the given ID not found"));
		}
		else return ResponseEntity.status(HttpStatus.OK).body(new GlobalMessages(HttpStatus.NOT_IMPLEMENTED.value(),"User Found",foundUser));
		 
	}
}
