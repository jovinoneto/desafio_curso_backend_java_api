package br.com.usatec.course_api.modules.user.dto;

import br.com.usatec.course_api.modules.user.entity.User;
import br.com.usatec.course_api.modules.user.enums.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserResponseDTO(
		@Schema(
				description = "Unique identifier of the user",
				example = "550e8400-e29b-41d4-a716-446655440000"
		)
		UUID id,

		@Schema(
				description = "User full name",
				example = "João da Silva"
		)
		String name,

		@Schema(
				description = "User email address",
				example = "joao.silva@example.com"
		)
		String email,

		@Schema(
				description = "User role/permission level",
				example = "STUDENT"
		)
		UserRole role,

		@Schema(
				description = "User creation timestamp",
				example = "2024-07-29T10:30:00",
				pattern = "yyyy-MM-dd'T'HH:mm:ss"
		)
		LocalDateTime createdAt,

		@Schema(
				description = "User last update timestamp",
				example = "2024-07-29T14:45:30",
				pattern = "yyyy-MM-dd'T'HH:mm:ss"
		)
		LocalDateTime updatedAt
) {
	public static UserResponseDTO fromEntity(User entity) {
		if(entity == null) {
			return null;
		}
		return new UserResponseDTO(
				entity.getId(),
				entity.getName(),
				entity.getEmail(),
				entity.getRole(),
				entity.getCreatedAt(),
				entity.getUpdatedAt()
		);
	}
}
