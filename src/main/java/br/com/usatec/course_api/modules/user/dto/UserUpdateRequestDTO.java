package br.com.usatec.course_api.modules.user.dto;

import br.com.usatec.course_api.modules.user.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserUpdateRequestDTO(

		@NotBlank(message = "{field.required}")
		@Size(min = 6, max = 100, message = "{user.name.size}")
		String name,

		@NotBlank(message = "{field.required}")
		@Email(message = "{field.email.invalid}")
		String email,

		@NotBlank(message = "{field.requerid}")
		UserRole role
) {}
