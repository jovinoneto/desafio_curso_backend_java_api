package br.com.usatec.course_api.modules.course.controller;

import br.com.usatec.course_api.modules.course.dto.CourseFilterDTO;
import br.com.usatec.course_api.modules.course.dto.CourseRequestDTO;
import br.com.usatec.course_api.modules.course.dto.CourseResponseDTO;
import br.com.usatec.course_api.modules.course.service.CourseService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/courses")
@AllArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
    public ResponseEntity<CourseResponseDTO> create(@Valid @RequestBody  CourseRequestDTO request) {
        CourseResponseDTO response = courseService.create(request);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
    public ResponseEntity<CourseResponseDTO> update(
            @PathVariable UUID id,
            @Valid @RequestBody CourseRequestDTO request) {

        CourseResponseDTO response = courseService.update(id, request);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
    public ResponseEntity<Void> delete(@PathVariable("id") UUID id) {
        courseService.delete(id);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/active")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
    public ResponseEntity<CourseResponseDTO> toggle(@PathVariable UUID id) {
        CourseResponseDTO response = courseService.toggleActivation(id);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseResponseDTO> getById(@PathVariable("id") UUID id) {
        CourseResponseDTO response = courseService.findById(id);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<CourseResponseDTO>> getAll() {
        List<CourseResponseDTO> response = courseService.listAll();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/list")
    public ResponseEntity<List<CourseResponseDTO>> getList(CourseFilterDTO filter) {
        List<CourseResponseDTO> response = courseService.list(filter);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<List<CourseResponseDTO>> getSearch(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category) {
        List<CourseResponseDTO> response = courseService.search(name, category);

        return ResponseEntity.ok(response);
    }
}
