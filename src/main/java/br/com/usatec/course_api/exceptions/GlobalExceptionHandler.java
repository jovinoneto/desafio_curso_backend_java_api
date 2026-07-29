package br.com.usatec.course_api.exceptions;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@ControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final MessageSource messageSource;

    // 1. Captura todas as nossas exceções de negócio (400, 404, 409, etc)
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiErrorResponse> handleBusinessException(BusinessException ex) {
        String translatedMessage = messageSource.getMessage(
                ex.getErrorCode(),
                ex.getArgs(),
                LocaleContextHolder.getLocale()
        );

        // Identifica o status HTTP da exceção
        ResponseStatus responseStatus = AnnotatedElementUtils.findMergedAnnotation(ex.getClass(), ResponseStatus.class);
        HttpStatus status = (responseStatus != null) ? responseStatus.value() : HttpStatus.BAD_REQUEST;

        // Monta o mapa de erros
        Map<String, String> errors = new HashMap<>();

        // Se a sua exceção específica for do tipo que possui um campo (ex: CourseAlreadyExistException)
        if (StringUtils.hasText(ex.getField())) {
            errors.put(ex.getField(), translatedMessage);
        } else {
            // Caso seja uma exceção de negócio genérica sem campo definido
            errors.put("global", translatedMessage);
        }

        // Passamos "" no segundo parâmetro para zerar o campo "message" global
        return buildResponse(status, "", errors);
    }

    // 2. Captura validações automáticas (@Valid no DTO)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error -> {
            String errorMessage = messageSource.getMessage(error, LocaleContextHolder.getLocale());
            errors.put(error.getField(), errorMessage);
        });

        return buildResponse(HttpStatus.BAD_REQUEST, "", errors);
    }

    // 3. Captura exceção de JSON/UUID inválido
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidJson(HttpMessageNotReadableException ex) {
        String translatedMessage = messageSource.getMessage(
                "error.json.invalid.format",
                null,
                LocaleContextHolder.getLocale()
        );

        Map<String, String> errors = new HashMap<>();
        errors.put("format", translatedMessage);

        return buildResponse(HttpStatus.BAD_REQUEST, "", errors);
    }

    // 4. Captura erros de permissão (@PreAuthorize, hasRole)
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleAccessDeniedException(AccessDeniedException ex) {
        String translatedMessage = messageSource.getMessage(
                "error.access.denied",
                null,
                LocaleContextHolder.getLocale()
        );

        Map<String, String> errors = new HashMap<>();
        errors.put("security", translatedMessage);

        return buildResponse(HttpStatus.FORBIDDEN, "", errors);
    }

    // 5. Captura exceção de IllegalArgument (ex: Enum/Role inválida)
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
        Map<String, String> errors = new HashMap<>();
        errors.put("argument", ex.getMessage());

        return buildResponse(HttpStatus.BAD_REQUEST, "", errors);
    }

    // Captura exceção de Integridade
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> handleDataIntegrity(DataIntegrityViolationException ex) {

        // O ProblemDetail substitui o antigo padrão de criar uma classe ErrorResponse do zero
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                "could not delete the record because it has linked dependencies."
        );

        problemDetail.setTitle("Data Integrity Breach");

        return ResponseEntity.status(HttpStatus.CONFLICT).body(problemDetail);
    }

    // 6. Captura erros inesperados (500) SEM mostrar o trace
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGenericException(Exception ex) {
        log.error("Erro inesperado: {}", ex.getMessage(), ex);

        Map<String, String> errors = new HashMap<>();
        errors.put("internal", "Ocorreu um erro interno no servidor.");

        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "", errors);
    }

    // Alterado o tipo de 'Object details' para 'Map<String, String> errors' para manter consistência estrita
    private ResponseEntity<ApiErrorResponse> buildResponse(HttpStatus status, String message, Map<String, String> errors) {
        ApiErrorResponse error = new ApiErrorResponse(
                LocalDateTime.now(),
                status.value(),
                message,
                errors
        );
        return ResponseEntity.status(status).body(error);
    }
}
