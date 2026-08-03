package br.com.usatec.course_api.modules.course.service;

import br.com.usatec.course_api.modules.category.entity.Category;
import br.com.usatec.course_api.modules.category.exceptions.CategoryNotFoundException;
import br.com.usatec.course_api.modules.category.repository.CategoryRepository;
import br.com.usatec.course_api.modules.course.dto.CourseRequestDTO;
import br.com.usatec.course_api.modules.course.dto.CourseResponseDTO;
import br.com.usatec.course_api.modules.course.entity.Course;
import br.com.usatec.course_api.modules.course.exceptions.CourseNotFoundException;
import br.com.usatec.course_api.modules.course.repository.CourseRepository;
import br.com.usatec.course_api.modules.user.entity.User;
import br.com.usatec.course_api.modules.user.enums.UserRole;
import br.com.usatec.course_api.modules.user.exceptions.UserIsNotTeacherException;
import br.com.usatec.course_api.modules.user.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CourseUpdateTest {

	@InjectMocks
	private CourseService courseService;

	@Mock
	private CourseRepository courseRepository;

	@Mock
	private CategoryRepository categoryRepository;

	@Mock
	private UserRepository userRepository;

	@Test
	@DisplayName("Should throw exception when trying to update a not found course")
	void shouldThrowExceptionWhenTryingUpdateCourseNotFound() {
		UUID courseId = UUID.randomUUID();
		UUID categoryId =  UUID.randomUUID();
		UUID teacherId = UUID.randomUUID();

		CourseRequestDTO request = new CourseRequestDTO("New Name", categoryId, teacherId);

		when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> courseService.update(courseId, request))
				.isInstanceOf(CourseNotFoundException.class);

		verify(courseRepository).findById(courseId);
		verifyNoMoreInteractions(courseRepository);
		verifyNoInteractions(categoryRepository);
	}

	@Test
	@DisplayName("Should be possible to update an existing course")
	void shouldUpdateExistingCourse() {
		UUID courseId = UUID.randomUUID();
		UUID categoryId =  UUID.randomUUID();
		UUID teacherId = UUID.randomUUID();

		Category oldCategory = new Category("WEB");
		Category newCategory = new Category("DESKTOP");
		User oldTeacher = new User( "Teacher", "teacherf@email.com", "123456", UserRole.TEACHER);
		User newTeacher = new User( "substitute teacher ", "subteacherf@email.com", "123456", UserRole.TEACHER);

		Course course = new Course("CSS", oldCategory, oldTeacher);

		when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
		when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(newCategory));
		when(userRepository.findById(teacherId)).thenReturn(Optional.of(newTeacher));

		CourseRequestDTO request = new CourseRequestDTO("New Name", categoryId, teacherId);

		CourseResponseDTO response = courseService.update(courseId, request);

		assertThat(course.getName()).isEqualTo("NEW NAME");
		assertThat(course.getCategory()).isEqualTo(newCategory);
		assertThat(course.getUser()).isEqualTo(newTeacher);

		assertThat(response.name()).isEqualTo("NEW NAME");
	}

	@Test
	@DisplayName("Should throw exception when trying to update a course with a not found category")
	void shouldThrowExceptionWhenTryingUpdateCourseWithNotFoundCategory() {
		UUID courseId = UUID.randomUUID();
		UUID categoryId = UUID.randomUUID();
		UUID teacherId = UUID.randomUUID();

		Category category = mock(Category.class);
		User user = mock(User.class);

		Course course = new Course("JAVA", category, user);

		when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
		when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

		CourseRequestDTO request = new CourseRequestDTO("New Name", categoryId, teacherId);

		assertThatThrownBy(() -> courseService.update(courseId, request))
				.isInstanceOf(CategoryNotFoundException.class);

		verify(courseRepository).findById(courseId);
		verify(categoryRepository).findById(categoryId);
		verify(userRepository, never()).findById(any());
	}

	@Test
	@DisplayName("Should be possible to update a course with an existing category")
	void shouldUpdateCourseWithExistingCategory() {
		UUID courseId = UUID.randomUUID();
		UUID categoryId = UUID.randomUUID();
		UUID teacherId = UUID.randomUUID();

		Category oldCategory = new Category(	"DESKTOP");
		Category newCategory = mock(Category.class);
		User user = new User(
				"Professor",
				"prof@email.com",
				"123456",
				UserRole.TEACHER);

		Course course = new Course("JAVA", oldCategory, user);

		when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
		when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(newCategory));
		when(userRepository.findById(teacherId)).thenReturn(Optional.of(user));

		CourseRequestDTO request = new CourseRequestDTO("New Name", categoryId, teacherId);

		courseService.update(courseId, request);

		assertThat(course.getName()).isEqualTo("NEW NAME");
		assertThat(course.getCategory()).isEqualTo(newCategory);
		assertThat(course.getUser()).isEqualTo(user);

		verify(courseRepository).findById(courseId);
		verify(categoryRepository).findById(categoryId);
		verify(userRepository).findById(teacherId);
	}

	@Test
	@DisplayName("Should throw exception when trying to update a course with a user that is not a teacher")
	void shouldThrowExceptionWhenUserIsNotTeacher() {
		UUID courseId = UUID.randomUUID();
		UUID categoryId = UUID.randomUUID();
		UUID UserId = UUID.randomUUID();

		Category category = mock(Category.class);
		User user = new User("Administrador", "adm@email.com", "123456", UserRole.ADMINISTRATOR);

		Course course = new Course("JAVA", category, user);

		when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
		when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));
		when(userRepository.findById(UserId)).thenReturn(Optional.of(user));

		assertThatThrownBy(() -> courseService.update(courseId, new CourseRequestDTO("New Name", categoryId, UserId)))
				.isInstanceOf(UserIsNotTeacherException.class);

		verify(courseRepository).findById(courseId);
		verify(categoryRepository).findById(categoryId);
		verify(userRepository).findById(UserId);
	}

	@Test
	@DisplayName("Should be possible to update a course with a user that is a teacher")
	void shouldUpdateCourseWhenUserIsTeacher() {
		UUID courseId = UUID.randomUUID();
		UUID categoryId = UUID.randomUUID();
		UUID teacherId = UUID.randomUUID();

		Category category = mock(Category.class);
		User user = new User("Professor", "prof@email.com", "123456", UserRole.TEACHER);
		Course course = new Course("JAVA", category, user);

		when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
		when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));
		when(userRepository.findById(teacherId)).thenReturn(Optional.of(user));

		CourseRequestDTO request = new CourseRequestDTO("New Name", categoryId, teacherId);

		courseService.update(courseId, request);

		assertThat(course.getName()).isEqualTo("NEW NAME");
		assertThat(course.getUser()).isEqualTo(user);

		verify(courseRepository).findById(courseId);
		verify(categoryRepository).findById(categoryId);
		verify(userRepository).findById(teacherId);
	}

}
