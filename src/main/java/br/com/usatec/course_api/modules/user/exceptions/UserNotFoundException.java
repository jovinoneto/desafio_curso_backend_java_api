package br.com.usatec.course_api.modules.user.exceptions;

import br.com.usatec.course_api.exceptions.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class UserNotFoundException extends BusinessException {
	public UserNotFoundException(UUID id) {
		super("field.not.found", null, new Object[] { id });
	}
}
