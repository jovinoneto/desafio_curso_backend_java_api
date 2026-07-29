package br.com.usatec.course_api.modules.user.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequestDTO(

		@NotBlank(message = "{field.required}")
		@Size(min = 6, max = 100, message = "{user.name.size}")
		String name,

		@NotBlank(message = "{field.required}")
		@Email(message = "{field.email.invalid}")
		String email,

		@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
		@NotBlank(message = "{field.required}")
		@Size(min = 6, message = "{user.password.size}")
		String password
) {}
