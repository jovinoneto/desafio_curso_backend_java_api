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

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

	private final AuthUseCase authUseCase;

	@PostMapping("/login")
	public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody AuthRequestDTO request) {
		AuthResponseDTO response = authUseCase.execute(request);

		return ResponseEntity.ok(response);
	}

	@PostMapping("/logout")
	public ResponseEntity<Void> logout(HttpServletRequest request) {
		// No modo Stateless, retorna sucesso para o front limpar o cache.
		// Usando Redis, aqui chamaría authUseCase.logout(token);
		// Pesquisar como seria usando o Redis para invalidar o token.
		return ResponseEntity.noContent().build();
	}
}
