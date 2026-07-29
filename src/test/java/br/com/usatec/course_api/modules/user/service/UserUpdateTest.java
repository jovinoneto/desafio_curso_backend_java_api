package br.com.usatec.course_api.modules.user.service;

import br.com.usatec.course_api.exceptions.BusinessException;
import br.com.usatec.course_api.modules.course.repository.CourseRepository;
import br.com.usatec.course_api.modules.user.dto.UserResponseDTO;
import br.com.usatec.course_api.modules.user.dto.UserUpdateRequestDTO;
import br.com.usatec.course_api.modules.user.entity.User;
import br.com.usatec.course_api.modules.user.enums.UserRole;
import br.com.usatec.course_api.modules.user.exceptions.UserAlreadyExistException;
import br.com.usatec.course_api.modules.user.exceptions.UserNotFoundException;
import br.com.usatec.course_api.modules.user.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserUpdateTest {

	@InjectMocks
	private UserService userService;

	@Mock
	private UserRepository userRepository;

	@Mock
	private CourseRepository courseRepository;

	@Test
	@DisplayName("Deve ser possível atualizar um usuário")
	void shouldUpdateUser() {
		UUID userId = UUID.randomUUID();

		User oldUser = new User("Old User", "olduser@email.com", "password", UserRole.USER);

		UserUpdateRequestDTO request =
				new UserUpdateRequestDTO(
						"New User",
						"user@email.com",
						UserRole.ADMINISTRATOR);

		when(userRepository.findById(userId)).thenReturn(Optional.of(oldUser));
		when(userRepository.existsByEmailIgnoreCaseAndIdNot(request.email(), userId)).thenReturn(false);

		UserResponseDTO response = userService.update(userId, request);

		assertThat(oldUser.getName()).isEqualTo("New User");
		assertThat(oldUser.getEmail()).isEqualTo("user@email.com");
		assertThat(oldUser.getRole()).isEqualTo(UserRole.ADMINISTRATOR);

		assertThat(response.name()).isEqualTo("New User");
		assertThat(response.email()).isEqualTo("user@email.com");
		assertThat(response.role()).isEqualTo(UserRole.ADMINISTRATOR);

		verify(userRepository).findById(userId);
		verify(userRepository).existsByEmailIgnoreCaseAndIdNot(request.email(), userId);
	}

	@Test
	@DisplayName("Deve lançar exceção quando usuário não existir")
	void shouldThrowExceptionWhenUserDoesNotExist() {
		UUID userId = UUID.randomUUID();

		UserUpdateRequestDTO request =
				new UserUpdateRequestDTO(
						"User",
						"email@email.com",
						UserRole.USER);

		when(userRepository.findById(userId)).thenReturn(Optional.empty());

		assertThrows(
				UserNotFoundException.class,
				() -> userService.update(userId, request));

		verify(userRepository, never()).existsByEmailIgnoreCaseAndIdNot(anyString(), any());
	}

	@Test
	@DisplayName("Deve lançar exceção quando email já existir")
	void shouldThrowExceptionWhenEmailAlreadyExists() {
		UUID userId = UUID.randomUUID();

		User user = mock(User.class);

		UserUpdateRequestDTO request =
				new UserUpdateRequestDTO(
						"Name",
						"email@email.com",
						UserRole.USER);

		when(userRepository.findById(userId)).thenReturn(Optional.of(user));
		when(userRepository.existsByEmailIgnoreCaseAndIdNot(request.email(), userId)).thenReturn(true);

		assertThrows(
				UserAlreadyExistException.class,
				() -> userService.update(userId, request));

		verify(courseRepository, never()).existsByUserId(any());
	}

	@Test
	@DisplayName("Não deve permitir alterar o usuário do sistema")
	void shouldNotAllowUpdateSystemUser() {
		UUID userId = UUID.randomUUID();

		User systemUser = new User(
				"Support",
				"suporte@email.com",
				"password",
				UserRole.ADMINISTRATOR);
		systemUser.markAsSystemUser();

		UserUpdateRequestDTO request =
				new UserUpdateRequestDTO(
						"Other Name",
						"other@email.com",
						UserRole.ADMINISTRATOR);

		when(userRepository.findById(userId)).thenReturn(Optional.of(systemUser));
		when(userRepository.existsByEmailIgnoreCaseAndIdNot(request.email(), userId)).thenReturn(false);

		BusinessException exception = assertThrows(
				BusinessException.class,
				() -> userService.update(userId, request));

		assertThat(exception.getErrorCode())
				.isEqualTo("The support user's email cannot be changed.");
	}

	@Test
	@DisplayName("Não deve permitir alterar o papel do usuário do sistema")
	void shouldNotAllowChangeSystemUserRole() {
		UUID userId = UUID.randomUUID();

		User user = new User(
				"Support",
				"support@email.com",
				"password",
				UserRole.ADMINISTRATOR);
		user.markAsSystemUser();

		UserUpdateRequestDTO request = new UserUpdateRequestDTO(
				"Support",
				"support@email.com",
				UserRole.USER);

		when(userRepository.findById(userId)).thenReturn(Optional.of(user));
		when(userRepository.existsByEmailIgnoreCaseAndIdNot(request.email(), userId))
				.thenReturn(false);

		BusinessException exception = assertThrows(
				BusinessException.class,
				() -> userService.update(userId, request));

		assertThat(exception.getErrorCode())
				.isEqualTo("The support user's cannot be changed.");
	}
}
