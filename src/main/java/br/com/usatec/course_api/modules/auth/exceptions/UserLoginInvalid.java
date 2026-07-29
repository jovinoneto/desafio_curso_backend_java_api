package br.com.usatec.course_api.modules.auth.exceptions;

import br.com.usatec.course_api.exceptions.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class UserLoginInvalid extends BusinessException {
	public UserLoginInvalid(String message) {
		super("field.not.found", message);
	}
}
