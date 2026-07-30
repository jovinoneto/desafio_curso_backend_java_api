package br.com.usatec.course_api.modules.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record UserFilterDTO(
		@Schema(
				description = "Filter users by name (partial match)",
				example = "João",
				nullable = true
		)
		String name,

		@Schema(
				description = "Filter users by role (0=ADMIN, 1=COORDINATOR, 2=STUDENT, 3=TEACHER)",
				example = "2",
				nullable = true
		)
		Integer role
) {}
