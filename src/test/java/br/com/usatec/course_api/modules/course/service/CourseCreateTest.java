package br.com.usatec.course_api.modules.course.service;

import br.com.usatec.course_api.modules.category.entity.Category;
import br.com.usatec.course_api.modules.category.exceptions.CategoryNotFoundException;
import br.com.usatec.course_api.modules.category.repository.CategoryRepository;
import br.com.usatec.course_api.modules.course.dto.CourseRequestDTO;
import br.com.usatec.course_api.modules.course.dto.CourseResponseDTO;
import br.com.usatec.course_api.modules.course.entity.Course;
import br.com.usatec.course_api.modules.course.repository.CourseRepository;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CourseCreateTest {

	@InjectMocks
	private CourseService courseService;

	@Mock
	private CourseRepository courseRepository;

	@Mock
	private CategoryRepository categoryRepository;

	@Test
	@DisplayName("Should be possible to register a course with existing category")
	void shouldCreateCourseWithExistingCategory() {
		UUID categoryId = UUID.randomUUID();

		Category category = new Category("desktop");

		CourseRequestDTO request = new CourseRequestDTO("java", categoryId, null);

		Course save = new Course(request.name(), category, null);

		when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));
		when(courseRepository.saveAndFlush(any(Course.class))).thenReturn(save);

		CourseResponseDTO result = courseService.create(request); //erro ao salvar

		assertThat(result).isNotNull();
		verify(courseRepository, times(1)).saveAndFlush(any(Course.class));
	}

	@Test
	@DisplayName("Should throw exception when trying to register a course without category")
	void shouldThrowExceptionWhenTryingRegisterCourseWithoutCategory() {
		UUID categoryId = UUID.randomUUID();

		CourseRequestDTO request = new CourseRequestDTO(
				"JAVA",
				categoryId,
				null
		);

		when(categoryRepository.findById(categoryId))
				.thenReturn(Optional.empty());

		assertThatThrownBy(() -> courseService.create(request))
				.isInstanceOf(CategoryNotFoundException.class);

		verify(courseRepository, never()).save(any());
	}
}
