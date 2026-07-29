package br.com.usatec.course_api.modules.category.exceptions;

import br.com.usatec.course_api.exceptions.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class CategoryAlreadyExistException extends BusinessException {
  public CategoryAlreadyExistException(String name) {
    super("category.already.exists", "name", new Object[] { "name", name });
  }
}
