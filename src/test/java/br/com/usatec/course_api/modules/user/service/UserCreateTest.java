package br.com.usatec.course_api.modules.user.service;

import br.com.usatec.course_api.modules.user.dto.UserRequestDTO;
import br.com.usatec.course_api.modules.user.dto.UserResponseDTO;
import br.com.usatec.course_api.modules.user.entity.User;
import br.com.usatec.course_api.modules.user.enums.UserRole;
import br.com.usatec.course_api.modules.user.exceptions.UserAlreadyExistException;
import br.com.usatec.course_api.modules.user.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserCreateTest {

	@InjectMocks
	private UserService userService;

	@Mock
	private UserRepository userRepository;

	@Mock
	private PasswordEncoder passwordEncoder;

	@Test
	@DisplayName("Should throw exception when trying to register a user with existing email")
	void shouldThrowExceptionWhenTryingRegisterUserWithExistsEmail() {
		UserRequestDTO request = new UserRequestDTO("New User", "user@email", "password");

		when(userRepository.existsByEmailIgnoreCase(request.email())).thenReturn(true);

		assertThrows(UserAlreadyExistException.class, () -> userService.create(request));

		verify(userRepository, never()).saveAndFlush(any(User.class));
	}

	@Test
	@DisplayName("Should be possible to register a user with a new email")
	void shouldRegisterUserWithNewEmail() {
		UserRequestDTO request = new UserRequestDTO("New User", "user@email", "password");

		User save = new User(request.name(), request.email(), "encodedPassword", UserRole.USER);

		when(userRepository.existsByEmailIgnoreCase(request.email())).thenReturn(false);
		when(passwordEncoder.encode(request.password())).thenReturn("encodedPassword");
		when(userRepository.saveAndFlush(any(User.class))).thenReturn(save);

		UserResponseDTO result = userService.create(request);

		assertNotNull(result);

		verify(passwordEncoder).encode(request.password());
		verify(userRepository).existsByEmailIgnoreCase(request.email());
		verify(userRepository).saveAndFlush(any(User.class));
	}
}