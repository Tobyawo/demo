package com.codility;

public class UserDto {
	private final String id;
	private final int visits;

	public UserDto(String id, int visits) {
		this.id = id;
		this.visits = visits;
	}

	public String getId() {
		return id;
	}

	public int getVisits() {
		return visits;
	}
}

