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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "User", description = "Endpoints for user management")
public class UserController {

	private final UserService userService;

	@PostMapping
	@Operation(summary = "Create user", responses = {
		@ApiResponse(responseCode = "201", description = "User created"),
		@ApiResponse(responseCode = "400", description = "Bad request")
	})
	public ResponseEntity<UserResponseDTO> create(@Valid @RequestBody UserRequestDTO request) {
		UserResponseDTO response = userService.create(request);

		return ResponseEntity.ok(response);
	}

	@PutMapping("/me")
	@Operation(summary = "Update own user data", responses = {
		@ApiResponse(responseCode = "200", description = "User updated"),
		@ApiResponse(responseCode = "400", description = "Bad request"),
		@ApiResponse(responseCode = "404", description = "Not found")
	})
	public ResponseEntity<UserResponseDTO> updateMe(@Valid @RequestBody UserUpdateMeRequestDTO request, @CurrentUser User user) {
		UserResponseDTO response = userService.updateMe(user.getId(), request);

		return ResponseEntity.ok(response);
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
	@Operation(summary = "Update user by id", responses = {
		@ApiResponse(responseCode = "200", description = "User updated"),
		@ApiResponse(responseCode = "400", description = "Bad request"),
		@ApiResponse(responseCode = "404", description = "Not found")
	})
	public ResponseEntity<UserResponseDTO> update(@Valid @RequestBody UserUpdateRequestDTO request, @PathVariable UUID id) {
		UserResponseDTO response = userService.update(id, request);

		return ResponseEntity.ok(response);
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
	@Operation(summary = "Delete user", responses = {
		@ApiResponse(responseCode = "204", description = "User deleted"),
		@ApiResponse(responseCode = "400", description = "Bad request"),
		@ApiResponse(responseCode = "404", description = "Not found")
	})
	public ResponseEntity<Void> delete(@Valid @PathVariable UUID id) {
		userService.delete(id);

		return ResponseEntity.noContent().build();
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
	@Operation(summary = "Get user by id", responses = {
		@ApiResponse(responseCode = "200", description = "User found"),
		@ApiResponse(responseCode = "404", description = "Not found")
	})
	public ResponseEntity<UserResponseDTO> getById(@PathVariable UUID id) {
		UserResponseDTO response = userService.findById(id);

		return ResponseEntity.ok(response);
	}

	@GetMapping
	@Operation(summary = "List users", responses = {
		@ApiResponse(responseCode = "200", description = "List of users returned")
	})
	public ResponseEntity<List<UserResponseDTO>> getUsers() {
		List<UserResponseDTO> response = userService.listAll();

		return ResponseEntity.ok(response);
	}

	@GetMapping("/me")
	@Operation(summary = "Get current user", responses = {
		@ApiResponse(responseCode = "200", description = "Current user returned"),
		@ApiResponse(responseCode = "404", description = "Not found")
	})
	public ResponseEntity<UserResponseDTO> getMe(@CurrentUser User user) {
		UserResponseDTO response = userService.findById(user.getId());

		return ResponseEntity.ok(response);
	}

	@GetMapping("/filter")
	@PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
	@Operation(summary = "Filter users", responses = {
		@ApiResponse(responseCode = "200", description = "Filtered users returned")
	})
	public ResponseEntity<List<UserResponseDTO>> search(UserFilterDTO filter) {
		List<UserResponseDTO> response = userService.search(filter);

		return ResponseEntity.ok(response);
	}

	@GetMapping("/teachers")
	@PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
	@Operation(summary = "List teachers", responses = {
		@ApiResponse(responseCode = "200", description = "List of teachers returned")
	})
	public ResponseEntity<List<UserResponseDTO>> getTeachers() {
		List<UserResponseDTO> response = userService.listTeachers();

		return ResponseEntity.ok(response);
	}
}