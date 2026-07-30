package br.com.usatec.course_api.modules.category.controller;

import br.com.usatec.course_api.modules.category.dto.CategoryRequestDTO;
import br.com.usatec.course_api.modules.category.dto.CategoryResponseDTO;
import br.com.usatec.course_api.modules.category.service.CategoryService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/categories")
@AllArgsConstructor
@Tag(name = "Category", description = "Endpoints for category management")
public class CategoryController {

  private final CategoryService categoryService;
 
  @PostMapping
  @PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
  @Operation(summary = "Create category", responses = {
      @ApiResponse(responseCode = "201", description = "Category created"),
      @ApiResponse(responseCode = "400", description = "Bad request"),
      @ApiResponse(responseCode = "404", description = "Not found")
  })
  public ResponseEntity<CategoryResponseDTO> create(@Valid @RequestBody CategoryRequestDTO request) {
    CategoryResponseDTO response = categoryService.create(request);

    return ResponseEntity.ok(response);
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
  @Operation(summary = "Update category", responses = {
      @ApiResponse(responseCode = "200", description = "Category updated"),
      @ApiResponse(responseCode = "400", description = "Bad request"),
      @ApiResponse(responseCode = "404", description = "Not found")
  })
  public ResponseEntity<CategoryResponseDTO> update(@PathVariable("id") UUID id, @Valid @RequestBody CategoryRequestDTO request) {
    CategoryResponseDTO response = categoryService.update(id, request);

    return ResponseEntity.ok(response);
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
  @Operation(summary = "Delete category", responses = {
      @ApiResponse(responseCode = "204", description = "Category deleted"),
      @ApiResponse(responseCode = "400", description = "Bad request"),
      @ApiResponse(responseCode = "404", description = "Not found")
  })
  public ResponseEntity<Void> delete(@Valid @PathVariable("id") UUID id) {
    categoryService.delete(id);

    return ResponseEntity.noContent().build();
  }

  @GetMapping("/{id}")
  @Operation(summary = "Get category by id", responses = {
      @ApiResponse(responseCode = "200", description = "Category found"),
      @ApiResponse(responseCode = "404", description = "Not found")
  })
  public ResponseEntity<CategoryResponseDTO> getById(@PathVariable UUID id) {
   CategoryResponseDTO response = categoryService.findById(id);

    return ResponseEntity.ok(response);
  }

  @GetMapping
  @Operation(summary = "List categories", responses = {
      @ApiResponse(responseCode = "200", description = "List of categories returned")
  })
  public ResponseEntity<List<CategoryResponseDTO>> getList() {
    List<CategoryResponseDTO> categories = categoryService.listAll();

    return ResponseEntity.ok(categories);
  }

  @GetMapping("/search")
  @Operation(summary = "Search categories", responses = {
      @ApiResponse(responseCode = "200", description = "Search results returned")
  })
  public ResponseEntity<List<CategoryResponseDTO>> getSearch(@RequestParam(value = "name", required = false) String name) {
    List<CategoryResponseDTO> categories = categoryService.search(name);

    return ResponseEntity.ok(categories);
  }
}
