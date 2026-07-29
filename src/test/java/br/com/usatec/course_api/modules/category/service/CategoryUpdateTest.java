package br.com.usatec.course_api.modules.category.service;

import br.com.usatec.course_api.modules.category.dto.CategoryRequestDTO;
import br.com.usatec.course_api.modules.category.dto.CategoryResponseDTO;
import br.com.usatec.course_api.modules.category.entity.Category;
import br.com.usatec.course_api.modules.category.exceptions.CategoryNotFoundException;
import br.com.usatec.course_api.modules.category.repository.CategoryRepository;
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
public class CategoryUpdateTest {

	@InjectMocks
	private CategoryService categoryService;

	@Mock
	private CategoryRepository categoryRepository;

	@Test
	@DisplayName("Should throw exception when trying to update a category not found")
	void shouldThrowExceptionWhenTryingUpdateCategoryNotFound() {
		UUID categoryId = UUID.randomUUID();

		CategoryRequestDTO request = new CategoryRequestDTO("New Category Name");

		when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> categoryService.update(categoryId, request))
				.isInstanceOf(CategoryNotFoundException.class);

		verify(categoryRepository).findById(categoryId);
		verify(categoryRepository, never()).existsByNameIgnoreCaseAndIdNot(anyString(), any());
		verify(categoryRepository, never()).saveAndFlush(any(Category.class));
	}

	@Test
	@DisplayName("Should update an existing category")
	void shouldUpdateCategory() {
		UUID categoryId = UUID.randomUUID();

		Category oldCategory = new Category("Old Category Name");

		CategoryRequestDTO request = new CategoryRequestDTO("New Category Name");

		when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(oldCategory));
		when(categoryRepository.existsByNameIgnoreCaseAndIdNot(request.name(), categoryId)).thenReturn(false);

		CategoryResponseDTO response = categoryService.update(categoryId, request);

		assertThat(response.name()).isEqualTo("New Category Name");
		assertThat(oldCategory.getName()).isEqualTo("New Category Name");

		verify(categoryRepository).findById(categoryId);
		verify(categoryRepository).existsByNameIgnoreCaseAndIdNot(request.name(), categoryId);
	}
}
