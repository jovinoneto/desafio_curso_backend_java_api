package br.com.usatec.course_api.modules.user.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequestDTO(

		@NotBlank(message = "{field.required}")
		@Size(min = 6, max = 100, message = "{user.name.size}")
		@Schema(
				description = "User full name",
				example = "João da Silva",
				minLength = 6,
				maxLength = 100
		)
		String name,

		@NotBlank(message = "{field.required}")
		@Email(message = "{field.email.invalid}")
		@Schema(
				description = "User email address",
				example = "joao.silva@example.com"
		)
		String email,

		@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
		@NotBlank(message = "{field.required}")
		@Size(min = 6, message = "{user.password.size}")
		@Schema(
				description = "User password (write-only, not returned in responses)",
				example = "SecurePassword123",
				minLength = 6
		)
		String password
) {}
