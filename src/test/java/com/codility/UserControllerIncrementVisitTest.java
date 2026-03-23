package com.codility;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;

class UserControllerIncrementVisitTest {
	@Test
	void incrementVisit_callsDependencyOnceAndReturnsItsResult() throws Exception {
		UserService userServiceMock = Mockito.mock(UserService.class);
		UserController userController = new UserController(userServiceMock);

		// input user: new UserDto(id, visits)
		String userId = "user-1";
		int userVisits = 7;
		UserDto userDto = new UserDto(userId, userVisits);

		// expected return value from dependency
        int expectedVisits = userVisits + 10;
		UserDto expectedDto = new UserDto(userId, expectedVisits);

		// Stub: when dependency is called -> expectedDto
		Mockito.when(userServiceMock.incrementUserVisits(userId, userVisits)).thenReturn(expectedDto);

		// Call SUT
		UserDto actual = userController.incrementVisit(userDto);

		// Must return the same object instance returned by the dependency
		assertSame(expectedDto, actual);

		// Must call dependency exactly once with correct args
		Mockito.verify(userServiceMock, Mockito.times(1))
			.incrementUserVisits(userId, userVisits);
		Mockito.verifyNoMoreInteractions(userServiceMock);
	}

	@Test
	void incrementVisit_callsDependencyWithTheExactProvidedUserFields() {
		UserService userServiceMock = Mockito.mock(UserService.class);
		UserController userController = new UserController(userServiceMock);

		String userId = "abc";
		int userVisits = 0;
		UserDto userDto = new UserDto(userId, userVisits);

		UserDto expectedDto = new UserDto(userId, userVisits + 10);
		Mockito.when(userServiceMock.incrementUserVisits(userId, userVisits)).thenReturn(expectedDto);

		UserDto actual = userController.incrementVisit(userDto);

		assertSame(expectedDto, actual);
		Mockito.verify(userServiceMock, Mockito.times(1))
			.incrementUserVisits(userId, userVisits);
		Mockito.verifyNoMoreInteractions(userServiceMock);
	}

	@Test
	void incrementVisit_returnsNullIfDependencyReturnsNull() {
		UserService userServiceMock = Mockito.mock(UserService.class);
		UserController userController = new UserController(userServiceMock);

		String userId = "null-case";
		int userVisits = 123;
		UserDto userDto = new UserDto(userId, userVisits);

		Mockito.when(userServiceMock.incrementUserVisits(userId, userVisits)).thenReturn(null);

		UserDto actual = userController.incrementVisit(userDto);

		assertNull(actual);
		Mockito.verify(userServiceMock, Mockito.times(1))
			.incrementUserVisits(userId, userVisits);
		Mockito.verifyNoMoreInteractions(userServiceMock);
	}

	@Test
	void incrementVisit_callsDependencyExactlyOncePerInvocation() {
		UserService userServiceMock = Mockito.mock(UserService.class);
		UserController userController = new UserController(userServiceMock);

		String userId1 = "user-A";
		int userVisits1 = 1;
		UserDto userDto1 = new UserDto(userId1, userVisits1);
		UserDto expectedDto1 = new UserDto(userId1, userVisits1 + 10);

		String userId2 = "user-B";
		int userVisits2 = 999;
		UserDto userDto2 = new UserDto(userId2, userVisits2);
		UserDto expectedDto2 = new UserDto(userId2, userVisits2 + 10);

		Mockito.when(userServiceMock.incrementUserVisits(userId1, userVisits1)).thenReturn(expectedDto1);
		Mockito.when(userServiceMock.incrementUserVisits(userId2, userVisits2)).thenReturn(expectedDto2);

		assertSame(expectedDto1, userController.incrementVisit(userDto1));
		assertSame(expectedDto2, userController.incrementVisit(userDto2));

		Mockito.verify(userServiceMock, Mockito.times(1))
			.incrementUserVisits(userId1, userVisits1);
		Mockito.verify(userServiceMock, Mockito.times(1))
			.incrementUserVisits(userId2, userVisits2);
		Mockito.verifyNoMoreInteractions(userServiceMock);
	}
}

