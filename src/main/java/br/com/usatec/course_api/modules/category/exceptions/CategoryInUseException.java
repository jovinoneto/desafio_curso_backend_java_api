package br.com.usatec.course_api.modules.category.exceptions;

import br.com.usatec.course_api.exceptions.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class CategoryInUseException extends BusinessException {
    public CategoryInUseException() {
        super("category.in.use");
    }
}
