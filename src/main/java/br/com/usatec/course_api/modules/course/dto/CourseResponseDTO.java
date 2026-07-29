package br.com.usatec.course_api.modules.course.dto;

import br.com.usatec.course_api.modules.category.dto.CategoryResponseDTO;
import br.com.usatec.course_api.modules.course.entity.Course;
import br.com.usatec.course_api.modules.user.dto.UserResponseDTO;

import java.time.LocalDateTime;
import java.util.UUID;

public record CourseResponseDTO(
        UUID id,
        String name,
        Boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        CategoryResponseDTO category,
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
