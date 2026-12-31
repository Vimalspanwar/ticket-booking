package com.vimal.ticketbooking.user;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vimal.ticketbooking.common.NotFoundException;

@Service
public class UserService {

	private final UserRepository userRepository;

	public UserService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Transactional(readOnly = true)
	public UserResponse getUser(Long userId) {
		return userRepository.findById(userId)
			.map(UserResponse::from)
			.orElseThrow(() -> new NotFoundException("User " + userId + " was not found."));
	}

}
