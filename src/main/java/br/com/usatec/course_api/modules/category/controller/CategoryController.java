package br.com.usatec.course_api.modules.category.controller;

import br.com.usatec.course_api.modules.category.dto.CategoryRequestDTO;
import br.com.usatec.course_api.modules.category.dto.CategoryResponseDTO;
import br.com.usatec.course_api.modules.category.service.CategoryService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/categories")
@AllArgsConstructor
public class CategoryController {

  private final CategoryService categoryService;
 
  @PostMapping
  @PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
  public ResponseEntity<CategoryResponseDTO> create(@Valid @RequestBody CategoryRequestDTO request) {
    CategoryResponseDTO response = categoryService.create(request);

    return ResponseEntity.ok(response);
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
  public ResponseEntity<CategoryResponseDTO> update(@PathVariable("id") UUID id, @Valid @RequestBody CategoryRequestDTO request) {
    CategoryResponseDTO response = categoryService.update(id, request);

    return ResponseEntity.ok(response);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@Valid @PathVariable("id") UUID id) {
    categoryService.delete(id);

    return ResponseEntity.noContent().build();
  }

  @GetMapping("/{id}")
  public ResponseEntity<CategoryResponseDTO> getById(@PathVariable UUID id) {
   CategoryResponseDTO response = categoryService.findById(id);

    return ResponseEntity.ok(response);
  }

  @GetMapping
  public ResponseEntity<List<CategoryResponseDTO>> getList() {
    List<CategoryResponseDTO> categories = categoryService.listAll();

    return ResponseEntity.ok(categories);
  }

  @GetMapping("/search")
  public ResponseEntity<List<CategoryResponseDTO>> getSearch(@RequestParam(value = "name", required = false) String name) {
    List<CategoryResponseDTO> categories = categoryService.search(name);

    return ResponseEntity.ok(categories);
  }
}
