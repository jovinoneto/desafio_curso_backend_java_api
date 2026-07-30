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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/courses")
@AllArgsConstructor
@Tag(name = "Course", description = "Endpoints for course management")
public class CourseController {

    private final CourseService courseService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
    @Operation(summary = "Create course", responses = {
        @ApiResponse(responseCode = "201", description = "Course created"),
        @ApiResponse(responseCode = "400", description = "Bad request"),
        @ApiResponse(responseCode = "404", description = "Not found")
    })
    public ResponseEntity<CourseResponseDTO> create(@Valid @RequestBody  CourseRequestDTO request) {
        CourseResponseDTO response = courseService.create(request);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
    @Operation(summary = "Update course", responses = {
        @ApiResponse(responseCode = "200", description = "Course updated"),
        @ApiResponse(responseCode = "400", description = "Bad request"),
        @ApiResponse(responseCode = "404", description = "Not found")
    })
    public ResponseEntity<CourseResponseDTO> update(
            @PathVariable UUID id,
            @Valid @RequestBody CourseRequestDTO request) {

        CourseResponseDTO response = courseService.update(id, request);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
    @Operation(summary = "Delete course", responses = {
        @ApiResponse(responseCode = "204", description = "Course deleted"),
        @ApiResponse(responseCode = "400", description = "Bad request"),
        @ApiResponse(responseCode = "404", description = "Not found")
    })
    public ResponseEntity<Void> delete(@PathVariable("id") UUID id) {
        courseService.delete(id);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/active")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
    @Operation(summary = "Toggle course active state", responses = {
        @ApiResponse(responseCode = "200", description = "Course active state toggled"),
        @ApiResponse(responseCode = "400", description = "Bad request"),
        @ApiResponse(responseCode = "404", description = "Not found")
    })
    public ResponseEntity<CourseResponseDTO> toggle(@PathVariable UUID id) {
        CourseResponseDTO response = courseService.toggleActivation(id);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get course by id", responses = {
        @ApiResponse(responseCode = "200", description = "Course found"),
        @ApiResponse(responseCode = "404", description = "Not found")
    })
    public ResponseEntity<CourseResponseDTO> getById(@PathVariable("id") UUID id) {
        CourseResponseDTO response = courseService.findById(id);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "List courses", responses = {
        @ApiResponse(responseCode = "200", description = "List of courses returned")
    })
    public ResponseEntity<List<CourseResponseDTO>> getAll() {
        List<CourseResponseDTO> response = courseService.listAll();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/list")
    @Operation(summary = "List courses with filter", responses = {
        @ApiResponse(responseCode = "200", description = "Filtered list returned")
    })
    public ResponseEntity<List<CourseResponseDTO>> getList(CourseFilterDTO filter) {
        List<CourseResponseDTO> response = courseService.list(filter);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @Operation(summary = "Search courses", responses = {
        @ApiResponse(responseCode = "200", description = "Search results returned")
    })
    public ResponseEntity<List<CourseResponseDTO>> getSearch(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category) {
        List<CourseResponseDTO> response = courseService.search(name, category);

        return ResponseEntity.ok(response);
    }
}
