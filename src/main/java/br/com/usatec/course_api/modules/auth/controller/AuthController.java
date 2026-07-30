package br.com.usatec.course_api.modules.auth.controller;

import br.com.usatec.course_api.modules.auth.dto.AuthRequestDTO;
import br.com.usatec.course_api.modules.auth.dto.AuthResponseDTO;
import br.com.usatec.course_api.modules.auth.service.AuthUseCase;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Authentication endpoints")
public class AuthController {

	private final AuthUseCase authUseCase;

	@PostMapping("/login")
	@Operation(summary = "Authenticate user and obtain a token", responses = {
		@ApiResponse(responseCode = "200", description = "Authenticated"),
		@ApiResponse(responseCode = "400", description = "Bad request"),
		@ApiResponse(responseCode = "404", description = "Not found")
	})
	public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody AuthRequestDTO request) {
		AuthResponseDTO response = authUseCase.execute(request);

		return ResponseEntity.ok(response);
	}

	@PostMapping("/logout")
	@Operation(summary = "Logout (stateless) - client should clear token", responses = {
		@ApiResponse(responseCode = "204", description = "Logged out"),
		@ApiResponse(responseCode = "400", description = "Bad request")
	})
	public ResponseEntity<Void> logout(HttpServletRequest request) {
		// No modo Stateless, retorna sucesso para o front limpar o cache.
		// Usando Redis, aqui chamaría authUseCase.logout(token);
		// Pesquisar como seria usando o Redis para invalidar o token.
		return ResponseEntity.noContent().build();
	}
}
