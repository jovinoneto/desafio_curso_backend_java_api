package br.com.usatec.course_api.modules.category.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequestDTO(

        @NotBlank(message = "{field.required}")
        @Size(min =  2, max = 50)
        String name)
{}