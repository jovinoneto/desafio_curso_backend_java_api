package br.com.usatec.course_api.modules.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record AuthRequestDTO(
		@NotBlank(message = "{field.required}")
		@Email(message = "{field.email.invalid}")
		@Schema(
				description = "User email address",
				example = "user@example.com"
		)
		String email,

		@NotBlank(message = "{field.required}")
		@Schema(
				description = "User password",
				example = "SecurePassword123"
		)
		String password
) {
}
