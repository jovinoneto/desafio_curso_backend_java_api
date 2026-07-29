package br.com.usatec.course_api.modules.category.service;

import br.com.usatec.course_api.modules.category.entity.Category;
import br.com.usatec.course_api.modules.category.exceptions.CategoryInUseException;
import br.com.usatec.course_api.modules.category.repository.CategoryRepository;
import br.com.usatec.course_api.modules.course.repository.CourseRepository;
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
public class CategoryDeleteTest {

	@InjectMocks
	private CategoryService categoryService;

	@Mock
	private CategoryRepository categoryRepository;

	@Mock
	private CourseRepository courseRepository;

	@Test
	@DisplayName("Should be able to delete category")
	void shouldDeleteCategory() {
		UUID categoryId = UUID.randomUUID();

		Category category = new Category("Test Category");

		when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));
		when(courseRepository.existsByCategoryId(categoryId)).thenReturn(false);

		categoryService.delete(categoryId);

		verify(categoryRepository).findById(categoryId);
		verify(courseRepository).existsByCategoryId(categoryId);
		verify(categoryRepository).deleteById(categoryId);
	}

	@Test
	@DisplayName("Should throw exception when trying to delete a category that has associated courses")
	void shouldThrowExceptionWhenTryingDeleteCategoryInCourses() {
		UUID categoryId = UUID.randomUUID();

		Category category = mock(Category.class);

		when(categoryRepository.findById(categoryId)).thenReturn(java.util.Optional.of(category));
		when(courseRepository.existsByCategoryId(categoryId)).thenReturn(true);

		CategoryInUseException exception = assertThrows(CategoryInUseException.class, () -> categoryService.delete(categoryId));
		assertEquals("category.in.use", exception.getErrorCode());

		verify(categoryRepository).findById(categoryId);
		verify(courseRepository).existsByCategoryId(categoryId);
		verify(categoryRepository, never()).deleteById(categoryId);
	}

}
