package br.com.usatec.course_api.modules.user.exceptions;

import br.com.usatec.course_api.exceptions.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class UserAlreadyExistException extends BusinessException {
	public UserAlreadyExistException(String email) {
		super("field.already.exists", "email", new Object[] {
				"email", email }
		);
	}
}
