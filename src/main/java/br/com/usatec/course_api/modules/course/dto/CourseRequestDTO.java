package br.com.usatec.course_api.modules.course.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CourseRequestDTO(

        @Size(min = 2, max = 50)
        @NotBlank(message = "{field.required}")
        String name,

        @NotNull(message = "{field.required}")
        UUID categoryId,

        UUID userId
) {}
