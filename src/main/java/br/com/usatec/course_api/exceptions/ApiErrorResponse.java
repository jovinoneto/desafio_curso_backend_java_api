package br.com.usatec.course_api.exceptions;

import java.time.LocalDateTime;

// Um record é perfeito para DTOs: imutável e conciso
public record ApiErrorResponse(
		LocalDateTime timestamp,
		int status,
		String message,
		Object errors // Para detalhes adicionais, como erros de validação
) {}