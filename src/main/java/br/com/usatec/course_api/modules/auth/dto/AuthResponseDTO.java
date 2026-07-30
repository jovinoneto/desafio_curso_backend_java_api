package br.com.usatec.course_api.modules.auth.dto;

import br.com.usatec.course_api.modules.user.dto.UserResponseDTO;
import io.swagger.v3.oas.annotations.media.Schema;

public record AuthResponseDTO(
		@Schema(
				description = "JWT token for authentication",
				example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIn0.dozjgNryP4J3jVmNHl0w5N_XgL0n3I9PlFUP0THsR8U"
		)
		String token,

		@Schema(
				description = "Token type",
				example = "Bearer"
		)
		String type,

		@Schema(
				description = "Authenticated user data",
				implementation = UserResponseDTO.class
		)
		UserResponseDTO user
) {
	public AuthResponseDTO(String token, UserResponseDTO user) {
		this(token, "Bearer", user);
	}
}
