package br.com.usatec.course_api.modules.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record AuthRequestDTO(
		@NotBlank(message = "{field.required}")
		@Email(message = "{field.email.invalid}")
		String email,

		@NotBlank(message = "{field.required}")
		String password
) {
}
