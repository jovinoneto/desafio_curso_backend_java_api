package br.com.usatec.course_api.modules.category.exceptions;

import br.com.usatec.course_api.exceptions.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class CategoryNotFoundException extends BusinessException {
    public CategoryNotFoundException(UUID id) {
        // Passa a chave e o nome da categoria como argumento
        super("category.not.found", null, new Object[] { id });
    }
}
