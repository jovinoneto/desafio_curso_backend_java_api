package br.com.usatec.course_api.modules.course.service;

import br.com.usatec.course_api.modules.category.entity.Category;
import br.com.usatec.course_api.modules.course.entity.Course;
import br.com.usatec.course_api.modules.course.exceptions.CourseCannotBeDeleteException;
import br.com.usatec.course_api.modules.course.repository.CourseRepository;
import br.com.usatec.course_api.modules.user.entity.User;
import br.com.usatec.course_api.modules.user.enums.UserRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CourseDeleteTest {

	@InjectMocks
	private CourseService courseService;

	@Mock
	private CourseRepository courseRepository;

	@Test
	@DisplayName("Should throw exception when trying to delete an active course")
	void shouldThrowExceptionWhenTryingDeleteActiveCourse() {
		UUID courseId = UUID.randomUUID();

		Category category = mock(Category.class);
		User user = new User("teacher", "teacher", "123456", UserRole.TEACHER);

		Course course =  new Course("JAVA", category, user);
		course.setActive(true);

		when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));

		CourseCannotBeDeleteException exception = assertThrows(CourseCannotBeDeleteException.class, () -> courseService.delete(courseId));

		assertEquals("course.cannot.be.deleted.active", exception.getErrorCode());

		verify(courseRepository, never()).deleteById(any(UUID.class));
	}

	@Test
	@DisplayName("Should be possible to delete an inactive course")
	void shouldDeleteInactiveCourse() {
		UUID courseId = UUID.randomUUID();

		Course course = mock(Course.class);

		when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
		when(course.isDeleted()).thenReturn(true);

		courseService.delete(courseId);

		verify(courseRepository).deleteById(courseId);
	}
}
