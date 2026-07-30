package br.com.usatec.course_api.modules.category.service;

import br.com.usatec.course_api.modules.category.dto.CategoryRequestDTO;
import br.com.usatec.course_api.modules.category.dto.CategoryResponseDTO;
import br.com.usatec.course_api.modules.category.entity.Category;
import br.com.usatec.course_api.modules.category.exceptions.CategoryAlreadyExistException;
import br.com.usatec.course_api.modules.category.exceptions.CategoryInUseException;
import br.com.usatec.course_api.modules.category.exceptions.CategoryNotFoundException;
import br.com.usatec.course_api.modules.category.repository.CategoryRepository;
import br.com.usatec.course_api.modules.course.repository.CourseRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
public class CategoryService {

  private final CategoryRepository categoryRepository;
  private final CourseRepository courseRepository;

  @Transactional
  public CategoryResponseDTO create(CategoryRequestDTO request) {
    validateCategoryName(null, request.name());

    Category category = new Category(request.name());
    Category save = categoryRepository.saveAndFlush(category);

    return CategoryResponseDTO.fromEntity(save);
  }

  @Transactional
  public CategoryResponseDTO update(UUID id, CategoryRequestDTO request) {
    //busca a entidade ou lança 404 (Fail Fast)
    Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new CategoryNotFoundException(id));

    if(request.name() != null && !request.name().isEmpty()) {
      validateCategoryName(id, request.name());
    }

    category.updateName(request.name());

    return  CategoryResponseDTO.fromEntity(category);
  }

  @Transactional
  public void delete(UUID id) {
    categoryRepository.findById(id)
            .orElseThrow(() -> new CategoryNotFoundException(id));

    if(courseRepository.existsByCategoryId(id)) {
      throw new CategoryInUseException();
    }

    //deleta diretamente pelo ID
    categoryRepository.deleteById(id);
  }

  @Transactional(readOnly = true)
  public CategoryResponseDTO findById(UUID id) {
    Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new CategoryNotFoundException(id));

    return CategoryResponseDTO.fromEntity(category);
  }

  @Transactional(readOnly = true)
  public List<CategoryResponseDTO> listAll() {
    return categoryRepository.findAll()
            .stream()
            .map(CategoryResponseDTO::fromEntity)
            .toList();
  }

  @Transactional(readOnly = true)
  public List<CategoryResponseDTO> search(String name) {
    name = name == null ? "" : name;
    List<Category> categories = this.categoryRepository.findByNameContainingIgnoreCase(name);

    return categories.stream().map(CategoryResponseDTO::fromEntity).toList();
  }

  private void validateCategoryName(UUID id, String name) {
    boolean nameExists;

    if(id == null) {
      // validação para criação
      nameExists = categoryRepository.existsByNameIgnoreCase(name);
    } else {
      // validação para atualização, ignora o próprio registro
      nameExists = categoryRepository.existsByNameIgnoreCaseAndIdNot(name, id);
    }

    if(nameExists) {
      throw new CategoryAlreadyExistException(name);
    }
  }
}
