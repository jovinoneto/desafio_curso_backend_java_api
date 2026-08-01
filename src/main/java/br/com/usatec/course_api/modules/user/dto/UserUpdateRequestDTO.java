package br.com.usatec.course_api.modules.user.dto;

import br.com.usatec.course_api.modules.user.enums.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UserUpdateRequestDTO(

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

		@NotNull(message = "{field.requerid}")
		@Schema(
				description = "User role/permission level",
				example = "STUDENT"
		)
		UserRole role
) {}
