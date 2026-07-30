package br.com.usatec.course_api.modules.course.dto;

import br.com.usatec.course_api.modules.category.dto.CategoryResponseDTO;
import br.com.usatec.course_api.modules.course.entity.Course;
import br.com.usatec.course_api.modules.user.dto.UserResponseDTO;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

public record CourseResponseDTO(
        @Schema(
                description = "Unique identifier of the course",
                example = "550e8400-e29b-41d4-a716-446655440000"
        )
        UUID id,

        @Schema(
                description = "Course name",
                example = "Advanced Java Spring Boot"
        )
        String name,

        @Schema(
                description = "Course active status",
                example = "true"
        )
        Boolean active,

        @Schema(
                description = "Course creation timestamp",
                example = "2024-07-29T10:30:00",
                pattern = "yyyy-MM-dd'T'HH:mm:ss"
        )
        LocalDateTime createdAt,

        @Schema(
                description = "Course last update timestamp",
                example = "2024-07-29T14:45:30",
                pattern = "yyyy-MM-dd'T'HH:mm:ss"
        )
        LocalDateTime updatedAt,

        @Schema(
                description = "Associated category",
                implementation = CategoryResponseDTO.class
        )
        CategoryResponseDTO category,

        @Schema(
                description = "Associated instructor/teacher",
                implementation = UserResponseDTO.class,
                nullable = true
        )
        UserResponseDTO user
) {
        public static CourseResponseDTO fromEntity(Course course, CategoryResponseDTO category, UserResponseDTO user) {
			if(course == null) return null;
            return new CourseResponseDTO(
                        course.getId(),
                        course.getName(),
                        course.isActive(),
						course.getCreatedAt(),
						course.getUpdatedAt(),
						category,
						user
            );
         }
}
