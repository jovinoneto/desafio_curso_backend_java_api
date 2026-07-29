package br.com.usatec.course_api.modules.auth.service;

import br.com.usatec.course_api.exceptions.BusinessException;
import br.com.usatec.course_api.modules.auth.dto.AuthRequestDTO;
import br.com.usatec.course_api.modules.auth.dto.AuthResponseDTO;
import br.com.usatec.course_api.modules.user.dto.UserResponseDTO;
import br.com.usatec.course_api.modules.user.entity.User;
import br.com.usatec.course_api.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthUseCase {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final TokenService tokenService;

	public AuthResponseDTO execute(AuthRequestDTO request) {
		// 1. Busca o usuário
		User user = userRepository.findByEmail(request.email())
				.orElseThrow(() -> new BusinessException("user.login.invalid"));

		// 2. Verifica se a senha enviada (plana) bate com o hash do banco
		if (!passwordEncoder.matches(request.password(), user.getPassword())) {
			throw new BusinessException("user.login.invalid");
		}

		// 3. Gera o Token JWT
		String token = tokenService.generateToken(user);

		// 4. Retorna a resposta completa
		return new AuthResponseDTO(
				token,
				"Bearer",
				UserResponseDTO.fromEntity(user)
		);
	}
}
