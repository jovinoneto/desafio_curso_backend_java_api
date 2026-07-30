package br.com.usatec.course_api.modules.category.dto;

import br.com.usatec.course_api.modules.category.entity.Category;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

public record CategoryResponseDTO(
  @Schema(
          description = "Unique identifier of the category",
          example = "550e8400-e29b-41d4-a716-446655440000"
  )
  UUID id,

  @Schema(
          description = "Category name",
          example = "Java"
  )
  String name,

  @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
  @Schema(
          description = "Category creation timestamp",
          example = "2024-07-29T10:30:00",
          pattern = "yyyy-MM-dd'T'HH:mm:ss"
  )
  LocalDateTime createdAt,

  @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
  @Schema(
          description = "Category last update timestamp",
          example = "2024-07-29T14:45:30",
          pattern = "yyyy-MM-dd'T'HH:mm:ss"
  )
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