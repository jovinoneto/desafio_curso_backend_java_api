package br.com.usatec.course_api.modules.course.service;

import br.com.usatec.course_api.exceptions.BusinessException;
import br.com.usatec.course_api.modules.category.dto.CategoryResponseDTO;
import br.com.usatec.course_api.modules.category.entity.Category;
import br.com.usatec.course_api.modules.category.exceptions.CategoryNotFoundException;
import br.com.usatec.course_api.modules.category.repository.CategoryRepository;
import br.com.usatec.course_api.modules.course.dto.CourseFilterDTO;
import br.com.usatec.course_api.modules.course.dto.CourseRequestDTO;
import br.com.usatec.course_api.modules.course.dto.CourseResponseDTO;
import br.com.usatec.course_api.modules.course.entity.Course;
import br.com.usatec.course_api.modules.course.exceptions.CourseAlreadyExistException;
import br.com.usatec.course_api.modules.course.exceptions.CourseCannotBeDeleteException;
import br.com.usatec.course_api.modules.course.exceptions.CourseNotFoundException;
import br.com.usatec.course_api.modules.course.repository.CourseRepository;
import br.com.usatec.course_api.modules.user.dto.UserResponseDTO;
import br.com.usatec.course_api.modules.user.entity.User;
import br.com.usatec.course_api.modules.user.enums.UserRole;
import br.com.usatec.course_api.modules.user.exceptions.UserIsNotTeacherException;
import br.com.usatec.course_api.modules.user.exceptions.UserNotFoundException;
import br.com.usatec.course_api.modules.user.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@org.springframework.stereotype.Service
@AllArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    @Transactional
    public CourseResponseDTO create(CourseRequestDTO request) {
        validateCourseName(null, request.name());

        Category categoryEntity = findCategory(request.categoryId());
        User userEntity = findTeacher(request.userId());

        Course course = new Course(request.name(), categoryEntity, userEntity);
        Course savedCourse = courseRepository.saveAndFlush(course);

        return responseDTO(savedCourse);
    }

    @Transactional
    public CourseResponseDTO update(UUID id, CourseRequestDTO request) {
        Course course = findCourse(id);

        if(!request.name().equalsIgnoreCase(course.getName())) {
            validateCourseName(id, request.name());
        }

        course.update(
                request.name(),
                findCategory(request.categoryId()),
                request.userId() != null ? findTeacher(request.userId()) : null
        );

        return responseDTO(course);
    }

    @Transactional
    public CourseResponseDTO toggleActivation(UUID id) {
        Course course = findCourse(id);

        course.setActive(!course.isActive());

        return responseDTO(course);
    }

    @Transactional
    public void delete(UUID id) {
        Course course = findCourse(id);

        if(!course.isDeleted()) {
            throw new CourseCannotBeDeleteException();
        }

        courseRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public CourseResponseDTO findById(UUID id) {
        Course course = findCourse(id);
        return responseDTO(course);
    }

    @Transactional(readOnly = true)
    public List<CourseResponseDTO> listAll() {
        List<Course> courses = courseRepository.findAll();

        return courses.stream().map(this::responseDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<CourseResponseDTO> search(String name, String category) {
        if((name == null || name.isBlank()) && (category == null || category.isBlank())) {
            throw new BusinessException("At least one of the parameters 'name' or 'category' must be provided and not blank.");
        }

        name = (name == null) ? "" : name.trim();
        category = (category == null || category.isBlank()) ? null : category.trim();

        return courseRepository.search(name, category)
                .stream()
                .map(this::responseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CourseResponseDTO> list(CourseFilterDTO filter) {
        List<Course> courses = this.courseRepository.findByFilter(filter.name(), filter.active());

        return courses.stream().map(this::responseDTO).toList();
    }

    private CourseResponseDTO responseDTO(Course course) {
        CategoryResponseDTO categoryDto = CategoryResponseDTO.fromEntity(course.getCategory());
        UserResponseDTO userDto = UserResponseDTO.fromEntity(course.getUser());

        return CourseResponseDTO.fromEntity(course,  categoryDto, userDto);
    }

    private void validateCourseName(UUID id, String name) {
        boolean exists = (id == null)
                ? courseRepository.existsByNameIgnoreCase(name)
                : courseRepository.existsByNameIgnoreCaseAndIdNot(name, id);

        if(exists) {
            throw new CourseAlreadyExistException(name);
        }
    }

    private Course findCourse(UUID id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException(id));
    }

    private Category findCategory(UUID categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException(categoryId));
    }

    private User findTeacher(UUID userId) {
        if(userId == null) {
            return null;
        }

        User teacher = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        if(!UserRole.TEACHER.equals(teacher.getRole())) {
            throw new UserIsNotTeacherException(userId);
        }

        return teacher;
    }
}
