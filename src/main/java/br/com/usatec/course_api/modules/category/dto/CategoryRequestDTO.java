package br.com.usatec.course_api.modules.category.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequestDTO(

        @NotBlank(message = "{field.required}")
        @Size(min =  2, max = 50)
        @Schema(
                description = "Category name",
                example = "Java",
                minLength = 2,
                maxLength = 50
        )
        String name)
{}