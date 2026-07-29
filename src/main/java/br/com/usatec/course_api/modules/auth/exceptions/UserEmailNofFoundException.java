package br.com.usatec.course_api.modules.auth.exceptions;

import br.com.usatec.course_api.exceptions.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class UserEmailNofFoundException extends BusinessException {
	public UserEmailNofFoundException(String message) {
		super("field.not.found", message);
	}
}
