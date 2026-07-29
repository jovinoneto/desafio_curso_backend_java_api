package br.com.usatec.course_api.modules.user.exceptions;

import br.com.usatec.course_api.exceptions.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class UserSupportCannotBeDeletedException extends BusinessException {
	public UserSupportCannotBeDeletedException() {
		super("user.support.cannot.be.deleted");
	}
}
