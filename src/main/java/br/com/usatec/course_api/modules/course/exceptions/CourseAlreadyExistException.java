package br.com.usatec.course_api.modules.course.exceptions;

import br.com.usatec.course_api.exceptions.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class CourseAlreadyExistException extends BusinessException {
    public CourseAlreadyExistException(String name) {
        super("course.already.exists", "name", new Object[] { "name", name });
    }
}
