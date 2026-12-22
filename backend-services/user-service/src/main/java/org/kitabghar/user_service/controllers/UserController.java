package org.kitabghar.user_service.controllers;

import org.kitabghar.user_service.dto.ApiResponse;
import org.kitabghar.user_service.dto.UserDto;
import org.kitabghar.user_service.enums.ResponseStatus;
import org.kitabghar.user_service.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/user")
public class UserController {
   
	@Autowired
	UserService userService;
	
	@PostMapping("/auth/signup")
	public ResponseEntity<ApiResponse<UserDto>> userPostMapper(@RequestBody UserDto userDto){
		UserDto newUserDto = userService.createUser(userDto);
		return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ApiResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, "User Created Successfully", newUserDto));
	}
}
