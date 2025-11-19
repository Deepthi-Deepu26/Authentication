package com.project.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.project.payload.LoginDto;
import com.project.payload.UserDto;
import com.project.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService; // make sure this exact name is used below
    
    @Autowired
    private AuthenticationManager authenticationManager;

    @PostMapping
    public ResponseEntity<UserDto> createUser(@RequestBody UserDto userDto) {
    	return new ResponseEntity<>(userService.createUser(userDto), HttpStatus.CREATED);
    }
    
    @PostMapping("/login")
    public ResponseEntity<String> loginUser(@RequestBody LoginDto loginDto){
    	Authentication authentication = 
    		authenticationManager.authenticate(
    				new UsernamePasswordAuthenticationToken(loginDto.getEmail(), loginDto.getPassword())
    				);
    	SecurityContextHolder.getContext().setAuthentication(authentication);
    	return new ResponseEntity<>("User Login Successfully",HttpStatus.OK);
    	}
}
