package br.com.usatec.course_api.modules.course.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CourseRequestDTO(

        @Size(min = 2, max = 50)
        @NotBlank(message = "{field.required}")
        @Schema(
                description = "Course name",
                example = "Advanced Java Spring Boot",
                minLength = 2,
                maxLength = 50
        )
        String name,

        @NotNull(message = "{field.required}")
        @Schema(
                description = "UUID of the category",
                example = "550e8400-e29b-41d4-a716-446655440000"
        )
        UUID categoryId,

        @Schema(
                description = "UUID of the instructor/teacher (optional)",
                example = "550e8400-e29b-41d4-a716-446655440001",
                nullable = true
        )
        UUID userId
) {}
