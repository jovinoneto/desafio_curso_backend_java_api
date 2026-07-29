package br.com.usatec.course_api.modules.category.service;

import br.com.usatec.course_api.modules.category.dto.CategoryRequestDTO;
import br.com.usatec.course_api.modules.category.dto.CategoryResponseDTO;
import br.com.usatec.course_api.modules.category.entity.Category;
import br.com.usatec.course_api.modules.category.exceptions.CategoryAlreadyExistException;
import br.com.usatec.course_api.modules.category.repository.CategoryRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CategoryCreateTest {

	@InjectMocks
	private CategoryService categoryService;

	@Mock
	private CategoryRepository categoryRepository;

	@Test
	@DisplayName("Should be able to register a new category")
	void shouldRegisterCategory(){
		CategoryRequestDTO request = new CategoryRequestDTO("New Category");

		Category save = new Category(request.name());

		when(categoryRepository.existsByNameIgnoreCase(request.name())).thenReturn(false);
		when(categoryRepository.saveAndFlush(any(Category.class))).thenReturn(save);

		CategoryResponseDTO result = categoryService.create(request);

		assertNotNull(result);

		verify(categoryRepository).existsByNameIgnoreCase(request.name());
		verify(categoryRepository).saveAndFlush(any(Category.class));
	}

	@Test
	@DisplayName("Should throw exception when trying to create a category with existing name")
	void shouldThrowExceptionWhenTryingRegisterCategoryWithExistsName(){
		CategoryRequestDTO request = new CategoryRequestDTO("New Category");

		when(categoryRepository.existsByNameIgnoreCase(request.name())).thenReturn(true);

		assertThrows(CategoryAlreadyExistException.class, () -> categoryService.create(request));

		verify(categoryRepository, never()).saveAndFlush(any(Category.class));
	}
}
