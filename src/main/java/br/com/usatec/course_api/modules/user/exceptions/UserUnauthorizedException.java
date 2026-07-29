package br.com.usatec.course_api.modules.user.exceptions;

import br.com.usatec.course_api.exceptions.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

@ResponseStatus(HttpStatus.UNAUTHORIZED)
public class UserUnauthorizedException extends BusinessException {
	public UserUnauthorizedException(UUID id) {
		super("user.Unauthorized", "user", new Object[] { id });
	}
}
