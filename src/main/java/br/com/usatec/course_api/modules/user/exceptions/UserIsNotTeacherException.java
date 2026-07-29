package br.com.usatec.course_api.modules.user.exceptions;

import br.com.usatec.course_api.exceptions.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class UserIsNotTeacherException extends BusinessException {
	public UserIsNotTeacherException(UUID id) {
		super("field.user.is.not.teacher", null, new Object[] { id });
	}
}
