package br.com.usatec.course_api.modules.user.service;

import br.com.usatec.course_api.modules.course.repository.CourseRepository;
import br.com.usatec.course_api.modules.user.dto.*;
import br.com.usatec.course_api.modules.user.entity.User;
import br.com.usatec.course_api.modules.user.enums.UserRole;
import br.com.usatec.course_api.modules.user.exceptions.*;
import br.com.usatec.course_api.modules.user.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;


@Service
@AllArgsConstructor
public class UserService {

	private final UserRepository userRepository;
	private final CourseRepository courseRepository;
	private final PasswordEncoder passwordEncoder;

	@Transactional
	public UserResponseDTO create(UserRequestDTO request) {
		boolean userExists = userRepository.existsByEmailIgnoreCase(request.email());

		if(userExists) {
			throw new UserAlreadyExistException(request.email());
		}
		UserRole defaultRole = UserRole.USER;
		User user = new User(
				request.name(),
				request.email(),
				passwordEncoder.encode(request.password()),
				defaultRole
		);
		User save = userRepository.saveAndFlush(user);

		return UserResponseDTO.fromEntity(save);
	}

	@Transactional
	public UserResponseDTO updateMe(UUID id, UserUpdateMeRequestDTO request) {
		User entityUser = findUser(id); // Busca o utilizador pelo ‘ID’

		validateEmail(id, request.email());
		entityUser.updateMe(request.name(), request.email()); // Atualiza o nome e email do utilizador

		return UserResponseDTO.fromEntity(entityUser);
	}

	@Transactional
	public UserResponseDTO update(UUID id, UserUpdateRequestDTO request) {
		User entityUser = findUser(id);

		validateEmail(id, request.email());
		validateSystemUser(entityUser, request);

		UserRole role = UserRole.fromStringOrInt(request.role());
		entityUser.update(request.name(), request.email(), role);

		return UserResponseDTO.fromEntity(entityUser);
	}

	@Transactional
	public void delete(UUID id) {
		User entityUser = findUser(id);

		if(!entityUser.isDeletable()) {
			throw new UserAdminCannotBeDeletedException();
		}
		if(entityUser.isSystemUser()) {
			throw new UserSupportCannotBeDeletedException();
		}
		if(courseRepository.existsByUserId(id)) {
			throw new UserCannotBeDeletedException();
		}

		userRepository.delete(entityUser);
	}

	@Transactional(readOnly = true)
	public UserResponseDTO findById(UUID id) {
		User entityUser = findUser(id);

		return UserResponseDTO.fromEntity(entityUser);
	}

	@Transactional(readOnly = true)
	public List<UserResponseDTO> listAll() {
		List<User> users = userRepository.findAll();

		return users.stream()
				.map(UserResponseDTO::fromEntity)
				.toList();
	}

	@Transactional(readOnly = true)
	public List<UserResponseDTO> search(UserFilterDTO filter) {
		UserRole userRole = UserRole.fromStringOrInt(filter.role());

		String searchName = filter.name() != null ? filter.name().trim() : null;
		List<User> users = userRepository.findByNameOrRole(searchName, userRole);

		return users.stream()
				.map(UserResponseDTO::fromEntity)
				.toList();
	}

	private User findUser(UUID id) {
		return userRepository.findById(id)
				.orElseThrow(() -> new UserNotFoundException(id));
	}

	@Transactional(readOnly = true)
	public List<UserResponseDTO> listTeachers() {
		List<User> teachers = userRepository.findByRole(UserRole.TEACHER);

		return teachers.stream()
				.map(UserResponseDTO::fromEntity)
				.toList();
	}

	private void validateEmail(UUID id, String value) {
		// Verifica se o email já existe para outro utilizador (ignorando o próprio utilizador)
		boolean emailAlreadyExists = userRepository.existsByEmailIgnoreCaseAndIdNot(value, id);

		if(emailAlreadyExists) {
			throw new UserAlreadyExistException(value);
		}
	}

	private void validateSystemUser(User user, UserUpdateRequestDTO request) {
		if(!user.isSystemUser()) {
			return;
		}

		UserRole newRole = UserRole.fromStringOrInt(request.role());

		if(!user.getEmail().equalsIgnoreCase(request.email())) {
			throw new UserSupportCannotBeChangedException();
		}

		if(user.getRole() != newRole) {
			throw new UserSupportCannotBeChangedException();
		}
	}
}
