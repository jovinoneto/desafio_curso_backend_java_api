package br.com.usatec.course_api.modules.user.controller;

import br.com.usatec.course_api.modules.auth.CurrentUser;
import br.com.usatec.course_api.modules.user.dto.*;
import br.com.usatec.course_api.modules.user.entity.User;
import br.com.usatec.course_api.modules.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

	private final UserService userService;

	@PostMapping
	public ResponseEntity<UserResponseDTO> create(@Valid @RequestBody UserRequestDTO request) {
		UserResponseDTO response = userService.create(request);

		return ResponseEntity.ok(response);
	}

	@PutMapping("/me")
	public ResponseEntity<UserResponseDTO> updateMe(@Valid @CurrentUser User user, @RequestBody UserUpdateMeRequestDTO request) {
		UserResponseDTO response = userService.updateMe(user.getId(), request);

		return ResponseEntity.ok(response);
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
	public ResponseEntity<UserResponseDTO> update(@Valid @PathVariable UUID id, @RequestBody UserUpdateRequestDTO request) {
		UserResponseDTO response = userService.update(id, request);

		return ResponseEntity.ok(response);
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
	public ResponseEntity<Void> delete(@Valid @PathVariable UUID id) {
		userService.delete(id);

		return ResponseEntity.noContent().build();
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
	public ResponseEntity<UserResponseDTO> getById(@PathVariable UUID id) {
		UserResponseDTO response = userService.findById(id);

		return ResponseEntity.ok(response);
	}

	@GetMapping
	public ResponseEntity<List<UserResponseDTO>> getUsers() {
		List<UserResponseDTO> response = userService.listAll();

		return ResponseEntity.ok(response);
	}

	@GetMapping("/me")
	public ResponseEntity<UserResponseDTO> getMe(@CurrentUser User user) {
		UserResponseDTO response = userService.findById(user.getId());

		return ResponseEntity.ok(response);
	}

	@GetMapping("/filter")
	public ResponseEntity<List<UserResponseDTO>> search(UserFilterDTO filter) {
		List<UserResponseDTO> response = userService.search(filter);

		return ResponseEntity.ok(response);
	}

	@GetMapping("/teachers")
	@PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
	public ResponseEntity<List<UserResponseDTO>> getTeachers() {
		List<UserResponseDTO> response = userService.listTeachers();

		return ResponseEntity.ok(response);
	}
}