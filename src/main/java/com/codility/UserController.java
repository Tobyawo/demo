package com.codility;

/**
 * Local sample class to allow the Codility-style test to compile and run.
 * On Codility, the platform provides these classes; this file is only for local verification.
 */
public class UserController {
	private final UserService userService;

	public UserController(UserService userService) {
		this.userService = userService;
	}

	public UserDto incrementVisit(UserDto user) {
		return userService.incrementUserVisits(user.getId(), user.getVisits());
	}
}

