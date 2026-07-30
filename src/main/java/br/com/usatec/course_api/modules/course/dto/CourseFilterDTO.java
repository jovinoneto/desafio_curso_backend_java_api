package br.com.usatec.course_api.modules.course.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record CourseFilterDTO(
		@Schema(
				description = "Filter courses by name",
				example = "Spring",
				nullable = true
		)
		String name,

		@Schema(
				description = "Filter courses by active status",
				example = "true",
				nullable = true
		)
		Boolean active
) {}
