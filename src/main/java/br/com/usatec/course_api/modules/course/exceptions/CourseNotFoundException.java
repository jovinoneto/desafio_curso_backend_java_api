package br.com.usatec.course_api.modules.course.exceptions;

import br.com.usatec.course_api.exceptions.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class CourseNotFoundException extends BusinessException {
    public CourseNotFoundException(UUID id) {
        super("course.not.found", null, new Object[] { id });
    }
}
