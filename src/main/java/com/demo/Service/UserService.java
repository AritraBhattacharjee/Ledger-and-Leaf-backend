package com.demo.Service;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;

import com.demo.ExceptionHandler.BusinessException;
import com.demo.Model.User;
import com.demo.Repository.UserRepository;

@Service
public class UserService {
	
	@Autowired
	private UserRepository userRepository;
	
	public User createUser(User user){
		if(userRepository.isExistsByEmail(user.getEmail())) {
			throw new BusinessException("Email Already Exists");
		}
		else 
		return userRepository.save(user);
		
	}
	
	public User getUserbyName(String name) {
		return userRepository.getUserByName(name);
	}
	
	public User getUserbyID(Long ID) {
		return userRepository.getUserByID(ID);
	}
	
	
} 
