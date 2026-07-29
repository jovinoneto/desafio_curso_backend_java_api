package br.com.usatec.course_api.modules.user.dto;

import br.com.usatec.course_api.modules.user.entity.User;
import br.com.usatec.course_api.modules.user.enums.UserRole;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserResponseDTO(
		UUID id,
		String name,
		String email,
		UserRole role,
		LocalDateTime createdAt,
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
