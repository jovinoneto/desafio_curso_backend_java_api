package br.com.usatec.course_api.modules.category.dto;

import br.com.usatec.course_api.modules.category.entity.Category;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.UUID;

public record CategoryResponseDTO(
  UUID id,
  String name,

  @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
  LocalDateTime createdAt,

  @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
  LocalDateTime updatedAt
) {
	public static CategoryResponseDTO fromEntity(Category category) {
		if(category == null) return null;
		return new CategoryResponseDTO(
				category.getId(),
				category.getName(),
				category.getCreatedAt(),
				category.getUpdatedAt()
		);
	}
}