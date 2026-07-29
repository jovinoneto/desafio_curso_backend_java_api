package br.com.usatec.course_api.modules.user.service;

import br.com.usatec.course_api.modules.course.repository.CourseRepository;
import br.com.usatec.course_api.modules.user.entity.User;
import br.com.usatec.course_api.modules.user.enums.UserRole;
import br.com.usatec.course_api.modules.user.exceptions.UserAdminCannotBeDeletedException;
import br.com.usatec.course_api.modules.user.exceptions.UserCannotBeDeletedException;
import br.com.usatec.course_api.modules.user.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserDeleteTest {

	@InjectMocks
	private UserService userService;

	@Mock
	private UserRepository userRepository;

	@Mock
	private CourseRepository courseRepository;

	@Test
	@DisplayName("Should be able to delete a common user")
	void shouldDeleteUser() {
		UUID userId = UUID.randomUUID();

		User user = new User("User", "email@email.com", "password", UserRole.USER);

		when(userRepository.findById(userId)).thenReturn(Optional.of(user));
		when(courseRepository.existsByUserId(userId)).thenReturn(false);

		userService.delete(userId);

		verify(userRepository).findById(userId);
		verify(courseRepository).existsByUserId(userId);
		verify(userRepository).delete(user);
	}

	@Test
	@DisplayName("Should throw exception when trying to delete an administrator user")
	void shouldThrowExceptionWhenUserIsAdmin() {
		UUID userId = UUID.randomUUID();

		User user = new User("Administrator", "admin@email.com", "password", UserRole.ADMINISTRATOR);

		when(userRepository.findById(userId)).thenReturn(Optional.of(user));

		UserAdminCannotBeDeletedException exception = assertThrows(UserAdminCannotBeDeletedException.class, () -> userService.delete(userId));
		assertEquals("user.admin.cannot.be.deleted", exception.getErrorCode());

		verify(userRepository).findById(userId);
		verify(courseRepository, never()).existsByUserId(any(UUID.class));
		verify(userRepository, never()).delete(any(User.class));
	}

	@Test
	@DisplayName("Should throw exception when trying to delete a support user")
	void shouldThrowExceptionWhenTryingDeleteUserSupport() {
		UUID userId = UUID.randomUUID();

		User user = new User("User", "email@email.com", "password", UserRole.ADMINISTRATOR);
		user.markAsSystemUser();

		when(userRepository.findById(userId)).thenReturn(Optional.of(user));

		UserAdminCannotBeDeletedException exception = assertThrows(UserAdminCannotBeDeletedException.class, () -> userService.delete(userId));
		assertEquals("user.admin.cannot.be.deleted", exception.getErrorCode());

		verify(userRepository).findById(userId);
		verify(courseRepository, never()).existsByUserId(any(UUID.class));
		verify(userRepository, never()).delete(any(User.class));
	}

	@Test
	@DisplayName("Should throw exception when trying to delete a user with associated course")
	void shouldThrowExceptionWhenTryingDeleteUserWithAssociatedCourse() {
		UUID userId = UUID.randomUUID();

		User user = new User("User", "email@email.com", "password", UserRole.TEACHER);

		when(userRepository.findById(userId)).thenReturn(Optional.of(user));
		when(courseRepository.existsByUserId(userId)).thenReturn(true);

		UserCannotBeDeletedException exception = assertThrows(UserCannotBeDeletedException.class, () -> userService.delete(userId));
		assertEquals("user.cannot.be.deleted.courses", exception.getErrorCode());

		verify(userRepository).findById(userId);
		verify(courseRepository).existsByUserId(userId);
		verify(userRepository, never()).delete(any(User.class));
	}
}
