package br.com.usatec.course_api.modules.auth.dto;

import br.com.usatec.course_api.modules.user.dto.UserResponseDTO;

public record AuthResponseDTO(
		String token,
		String type, // "Bearer"

		// criar posteriormente Opcional: útil para o Front já ter os dados básicos
		UserResponseDTO user
) {
	public AuthResponseDTO(String token, UserResponseDTO user) {
		this(token, "Bearer", user);
	}
}
