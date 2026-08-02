package br.com.usatec.course_api.modules.course.controller;

import br.com.usatec.course_api.modules.auth.service.TokenService;
import br.com.usatec.course_api.modules.category.entity.Category;
import br.com.usatec.course_api.modules.category.repository.CategoryRepository;
import br.com.usatec.course_api.modules.course.dto.CourseRequestDTO;
import br.com.usatec.course_api.modules.course.entity.Course;
import br.com.usatec.course_api.modules.course.repository.CourseRepository;
import br.com.usatec.course_api.modules.user.entity.User;
import br.com.usatec.course_api.modules.user.enums.UserRole;
import br.com.usatec.course_api.modules.user.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Course Controller E2E Tests")
class CourseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    private String adminToken;
    private String coordinatorToken;
    private String regularUserToken;

    private Category testCategory;
    private User testTeacher;

    @BeforeEach
    void setUp() {
        courseRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();

        // Create test users
        User adminUser = createUser("Admin User", "admin@test.com", UserRole.ADMINISTRATOR);
        User coordinatorUser = createUser("Coordinator User", "coordinator@test.com", UserRole.COORDINATOR);
        User regularUser = createUser("Regular User", "user@test.com", UserRole.USER);
        testTeacher = createUser("Teacher User", "teacher@test.com", UserRole.TEACHER);

        // Create test category
        testCategory = categoryRepository.save(new Category("Java Programming"));

        // Generate tokens
        adminToken = generateTestToken(adminUser);
        coordinatorToken = generateTestToken(coordinatorUser);
        regularUserToken = generateTestToken(regularUser);
    }

    @AfterEach
    void tearDown() {
        courseRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();
    }

    // ==================== POST /courses - CREATE COURSE ====================

    @Test
    @DisplayName("Should create course successfully with admin role")
    void shouldCreateCourseWithAdmin() throws Exception {
        CourseRequestDTO request = new CourseRequestDTO("Advanced Java", testCategory.getId(), testTeacher.getId());

        mockMvc.perform(post("/courses")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("ADVANCED JAVA"))
                .andExpect(jsonPath("$.active").value(false))
                .andExpect(jsonPath("$.category.id").value(testCategory.getId().toString()))
                .andExpect(jsonPath("$.category.name").value("JAVA PROGRAMMING"))
                .andExpect(jsonPath("$.user.id").value(testTeacher.getId().toString()))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.updatedAt").exists());

        assertEquals(1, courseRepository.count());
    }

    @Test
    @DisplayName("Should create course successfully with coordinator role")
    void shouldCreateCourseWithCoordinator() throws Exception {
        CourseRequestDTO request = new CourseRequestDTO("Python Basics", testCategory.getId(), testTeacher.getId());

        mockMvc.perform(post("/courses")
                .header("Authorization", "Bearer " + coordinatorToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("PYTHON BASICS"));

        assertEquals(1, courseRepository.count());
    }

    @Test
    @DisplayName("Should create course successfully without teacher")
    void shouldCreateCourseWithoutTeacher() throws Exception {
        CourseRequestDTO request = new CourseRequestDTO("JavaScript Course", testCategory.getId(), null);

        mockMvc.perform(post("/courses")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("JAVASCRIPT COURSE"))
                .andExpect(jsonPath("$.user").isEmpty());
    }

    @Test
    @DisplayName("Should return 403 when creating course without authentication")
    void shouldReturn403WhenCreatingWithoutAuth() throws Exception {
        CourseRequestDTO request = new CourseRequestDTO("Java Course", testCategory.getId(), testTeacher.getId());

        mockMvc.perform(post("/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 403 when creating course with regular user role")
    void shouldReturn403WhenCreatingWithRegularUser() throws Exception {
        CourseRequestDTO request = new CourseRequestDTO("Java Course", testCategory.getId(), testTeacher.getId());

        mockMvc.perform(post("/courses")
                .header("Authorization", "Bearer " + regularUserToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 400 when creating course with missing name")
    void shouldReturn400WhenCreatingWithMissingName() throws Exception {
        CourseRequestDTO request = new CourseRequestDTO("", testCategory.getId(), testTeacher.getId());

        mockMvc.perform(post("/courses")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when creating course with name too short")
    void shouldReturn400WhenCreatingWithNameTooShort() throws Exception {
        CourseRequestDTO request = new CourseRequestDTO("J", testCategory.getId(), testTeacher.getId());

        mockMvc.perform(post("/courses")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when creating course with name too long")
    void shouldReturn400WhenCreatingWithNameTooLong() throws Exception {
        String longName = "A".repeat(51);
        CourseRequestDTO request = new CourseRequestDTO(longName, testCategory.getId(), testTeacher.getId());

        mockMvc.perform(post("/courses")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when creating course with missing category")
    void shouldReturn400WhenCreatingWithMissingCategory() throws Exception {
        CourseRequestDTO request = new CourseRequestDTO("Java Course", null, testTeacher.getId());

        mockMvc.perform(post("/courses")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 404 when creating course with non-existent category")
    void shouldReturn404WhenCreatingWithNonExistentCategory() throws Exception {
        UUID nonExistentCategoryId = UUID.randomUUID();
        CourseRequestDTO request = new CourseRequestDTO("Java Course", nonExistentCategoryId, testTeacher.getId());

        mockMvc.perform(post("/courses")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 404 when creating course with non-existent teacher")
    void shouldReturn404WhenCreatingWithNonExistentTeacher() throws Exception {
        UUID nonExistentUserId = UUID.randomUUID();
        CourseRequestDTO request = new CourseRequestDTO("Java Course", testCategory.getId(), nonExistentUserId);

        mockMvc.perform(post("/courses")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 409 when creating course with non-teacher user")
    void shouldReturn409WhenCreatingWithNonTeacherUser() throws Exception {
        User regularUser = createUser("Regular User", "regular@test.com", UserRole.USER);
        CourseRequestDTO request = new CourseRequestDTO("Java Course", testCategory.getId(), regularUser.getId());

        mockMvc.perform(post("/courses")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Should return 409 when creating course with existing name")
    void shouldReturn409WhenCreatingWithExistingName() throws Exception {
        courseRepository.save(new Course("Java Course", testCategory, testTeacher));
        CourseRequestDTO request = new CourseRequestDTO("Java Course", testCategory.getId(), testTeacher.getId());

        mockMvc.perform(post("/courses")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    // ==================== PUT /courses/{id} - UPDATE COURSE ====================

    @Test
    @DisplayName("Should update course successfully with admin role")
    void shouldUpdateCourseWithAdmin() throws Exception {
        Course course = courseRepository.save(new Course("Old Name", testCategory, testTeacher));
        CourseRequestDTO request = new CourseRequestDTO("New Name", testCategory.getId(), testTeacher.getId());

        mockMvc.perform(put("/courses/{id}", course.getId())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(course.getId().toString()))
                .andExpect(jsonPath("$.name").value("NEW NAME"));
    }

    @Test
    @DisplayName("Should update course successfully with coordinator role")
    void shouldUpdateCourseWithCoordinator() throws Exception {
        Course course = courseRepository.save(new Course("Old Name", testCategory, testTeacher));
        CourseRequestDTO request = new CourseRequestDTO("Updated Name", testCategory.getId(), testTeacher.getId());

        mockMvc.perform(put("/courses/{id}", course.getId())
                .header("Authorization", "Bearer " + coordinatorToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("UPDATED NAME"));
    }

    @Test
    @DisplayName("Should return 403 when updating course without authentication")
    void shouldReturn403WhenUpdatingWithoutAuth() throws Exception {
        Course course = courseRepository.save(new Course("Old Name", testCategory, testTeacher));
        CourseRequestDTO request = new CourseRequestDTO("New Name", testCategory.getId(), testTeacher.getId());

        mockMvc.perform(put("/courses/{id}", course.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 403 when updating course with regular user role")
    void shouldReturn403WhenUpdatingWithRegularUser() throws Exception {
        Course course = courseRepository.save(new Course("Old Name", testCategory, testTeacher));
        CourseRequestDTO request = new CourseRequestDTO("New Name", testCategory.getId(), testTeacher.getId());

        mockMvc.perform(put("/courses/{id}", course.getId())
                .header("Authorization", "Bearer " + regularUserToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 404 when updating non-existent course")
    void shouldReturn404WhenUpdatingNonExistentCourse() throws Exception {
        UUID nonExistentId = UUID.randomUUID();
        CourseRequestDTO request = new CourseRequestDTO("New Name", testCategory.getId(), testTeacher.getId());

        mockMvc.perform(put("/courses/{id}", nonExistentId)
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 400 when updating course with missing name")
    void shouldReturn400WhenUpdatingWithMissingName() throws Exception {
        Course course = courseRepository.save(new Course("Old Name", testCategory, testTeacher));
        CourseRequestDTO request = new CourseRequestDTO("", testCategory.getId(), testTeacher.getId());

        mockMvc.perform(put("/courses/{id}", course.getId())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when updating course with missing category")
    void shouldReturn400WhenUpdatingWithMissingCategory() throws Exception {
        Course course = courseRepository.save(new Course("Old Name", testCategory, testTeacher));
        CourseRequestDTO request = new CourseRequestDTO("New Name", null, testTeacher.getId());

        mockMvc.perform(put("/courses/{id}", course.getId())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 409 when updating course with existing name")
    void shouldReturn409WhenUpdatingWithExistingName() throws Exception {
        courseRepository.save(new Course("Existing Course", testCategory, testTeacher));
        Course course = courseRepository.save(new Course("Another Course", testCategory, testTeacher));
        CourseRequestDTO request = new CourseRequestDTO("Existing Course", testCategory.getId(), testTeacher.getId());

        mockMvc.perform(put("/courses/{id}", course.getId())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    // ==================== DELETE /courses/{id} - DELETE COURSE ====================

    @Test
    @DisplayName("Should delete inactive course successfully with admin role")
    void shouldDeleteInactiveCourseWithAdmin() throws Exception {
        Course course = courseRepository.save(new Course("To Delete", testCategory, testTeacher));
        assertEquals(false, course.isActive());

        mockMvc.perform(delete("/courses/{id}", course.getId())
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        assertFalse(courseRepository.existsById(course.getId()));
    }

    @Test
    @DisplayName("Should delete inactive course successfully with coordinator role")
    void shouldDeleteInactiveCourseWithCoordinator() throws Exception {
        Course course = courseRepository.save(new Course("To Delete", testCategory, testTeacher));

        mockMvc.perform(delete("/courses/{id}", course.getId())
                .header("Authorization", "Bearer " + coordinatorToken))
                .andExpect(status().isNoContent());

        assertFalse(courseRepository.existsById(course.getId()));
    }

    @Test
    @DisplayName("Should return 403 when deleting course without authentication")
    void shouldReturn403WhenDeletingWithoutAuth() throws Exception {
        Course course = courseRepository.save(new Course("To Delete", testCategory, testTeacher));

        mockMvc.perform(delete("/courses/{id}", course.getId()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 403 when deleting course with regular user role")
    void shouldReturn403WhenDeletingWithRegularUser() throws Exception {
        Course course = courseRepository.save(new Course("To Delete", testCategory, testTeacher));

        mockMvc.perform(delete("/courses/{id}", course.getId())
                .header("Authorization", "Bearer " + regularUserToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 404 when deleting non-existent course")
    void shouldReturn404WhenDeletingNonExistentCourse() throws Exception {
        UUID nonExistentId = UUID.randomUUID();

        mockMvc.perform(delete("/courses/{id}", nonExistentId)
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 409 when deleting active course")
    void shouldReturn409WhenDeletingActiveCourse() throws Exception {
        Course course = courseRepository.save(new Course("Active Course", testCategory, testTeacher));
        course.setActive(true);
        courseRepository.save(course);

        mockMvc.perform(delete("/courses/{id}", course.getId())
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isConflict());
    }

    // ==================== PATCH /courses/{id}/active - TOGGLE ACTIVE ====================

    @Test
    @DisplayName("Should toggle course to active successfully with admin role")
    void shouldToggleCourseToActiveWithAdmin() throws Exception {
        Course course = courseRepository.save(new Course("Test Course", testCategory, testTeacher));
        assertEquals(false, course.isActive());

        mockMvc.perform(patch("/courses/{id}/active", course.getId())
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    @DisplayName("Should toggle course to inactive successfully with admin role")
    void shouldToggleCourseToInactiveWithAdmin() throws Exception {
        Course course = courseRepository.save(new Course("Test Course", testCategory, testTeacher));
        course.setActive(true);
        courseRepository.save(course);

        mockMvc.perform(patch("/courses/{id}/active", course.getId())
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));
    }

    @Test
    @DisplayName("Should toggle course successfully with coordinator role")
    void shouldToggleCourseWithCoordinator() throws Exception {
        Course course = courseRepository.save(new Course("Test Course", testCategory, testTeacher));

        mockMvc.perform(patch("/courses/{id}/active", course.getId())
                .header("Authorization", "Bearer " + coordinatorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    @DisplayName("Should return 403 when toggling course without authentication")
    void shouldReturn403WhenTogglingWithoutAuth() throws Exception {
        Course course = courseRepository.save(new Course("Test Course", testCategory, testTeacher));

        mockMvc.perform(patch("/courses/{id}/active", course.getId()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 403 when toggling course with regular user role")
    void shouldReturn403WhenTogglingWithRegularUser() throws Exception {
        Course course = courseRepository.save(new Course("Test Course", testCategory, testTeacher));

        mockMvc.perform(patch("/courses/{id}/active", course.getId())
                .header("Authorization", "Bearer " + regularUserToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 404 when toggling non-existent course")
    void shouldReturn404WhenTogglingNonExistentCourse() throws Exception {
        UUID nonExistentId = UUID.randomUUID();

        mockMvc.perform(patch("/courses/{id}/active", nonExistentId)
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound());
    }

    // ==================== GET /courses/{id} - GET COURSE BY ID ====================

    @Test
    @DisplayName("Should get course by id successfully without authentication")
    void shouldGetCourseById() throws Exception {
        Course course = courseRepository.save(new Course("Test Course", testCategory, testTeacher));

        mockMvc.perform(get("/courses/{id}", course.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(course.getId().toString()))
                .andExpect(jsonPath("$.name").value("TEST COURSE"))
                .andExpect(jsonPath("$.active").value(false))
                .andExpect(jsonPath("$.category.id").value(testCategory.getId().toString()))
                .andExpect(jsonPath("$.user.id").value(testTeacher.getId().toString()));
    }

    @Test
    @DisplayName("Should return 404 when getting non-existent course")
    void shouldReturn404WhenGettingNonExistentCourse() throws Exception {
        UUID nonExistentId = UUID.randomUUID();

        mockMvc.perform(get("/courses/{id}", nonExistentId))
                .andExpect(status().isNotFound());
    }

    // ==================== GET /courses - LIST ALL COURSES ====================

    @Test
    @DisplayName("Should list all courses successfully without authentication")
    void shouldListAllCourses() throws Exception {
        courseRepository.save(new Course("Java Course", testCategory, testTeacher));
        courseRepository.save(new Course("Python Course", testCategory, testTeacher));
        courseRepository.save(new Course("JavaScript Course", testCategory, null));

        mockMvc.perform(get("/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].name", containsInAnyOrder("JAVA COURSE", "PYTHON COURSE", "JAVASCRIPT COURSE")));
    }

    @Test
    @DisplayName("Should return empty list when no courses exist")
    void shouldReturnEmptyListWhenNoCoursesExist() throws Exception {
        mockMvc.perform(get("/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ==================== GET /courses/list - LIST COURSES WITH FILTER ====================

    @Test
    @DisplayName("Should filter courses by name successfully")
    void shouldFilterCoursesByName() throws Exception {
        courseRepository.save(new Course("Java Advanced", testCategory, testTeacher));
        courseRepository.save(new Course("Python Basics", testCategory, testTeacher));
        courseRepository.save(new Course("Java Fundamentals", testCategory, testTeacher));

        mockMvc.perform(get("/courses/list")
                .param("name", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].name", containsInAnyOrder("JAVA ADVANCED", "JAVA FUNDAMENTALS")));
    }

    @Test
    @DisplayName("Should filter courses by active status successfully")
    void shouldFilterCoursesByActiveStatus() throws Exception {
        Course activeCourse = courseRepository.save(new Course("Active Course", testCategory, testTeacher));
        activeCourse.setActive(true);
        courseRepository.save(activeCourse);
        courseRepository.save(new Course("Inactive Course", testCategory, testTeacher));

        mockMvc.perform(get("/courses/list")
                .param("active", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].active").value(true));
    }

    @Test
    @DisplayName("Should filter courses by name and active status successfully")
    void shouldFilterCoursesByNameAndActiveStatus() throws Exception {
        Course activeJava = courseRepository.save(new Course("Java Active", testCategory, testTeacher));
        activeJava.setActive(true);
        courseRepository.save(activeJava);
        courseRepository.save(new Course("Java Inactive", testCategory, testTeacher));
        courseRepository.save(new Course("Python Active", testCategory, testTeacher));

        mockMvc.perform(get("/courses/list")
                .param("name", "Java")
                .param("active", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("JAVA ACTIVE"));
    }

    @Test
    @DisplayName("Should return all courses when filter parameters are null")
    void shouldReturnAllCoursesWhenFilterParametersAreNull() throws Exception {
        courseRepository.save(new Course("Java Course", testCategory, testTeacher));
        courseRepository.save(new Course("Python Course", testCategory, testTeacher));

        mockMvc.perform(get("/courses/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    @DisplayName("Should return empty list when filter matches no courses")
    void shouldReturnEmptyListWhenFilterMatchesNoCourses() throws Exception {
        mockMvc.perform(get("/courses/list")
                .param("name", "NonExistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ==================== GET /courses/search - SEARCH COURSES ====================

    @Test
    @DisplayName("Should search courses by name successfully")
    void shouldSearchCoursesByName() throws Exception {
        courseRepository.save(new Course("Java Programming", testCategory, testTeacher));
        courseRepository.save(new Course("Python Development", testCategory, testTeacher));
        courseRepository.save(new Course("JavaScript Basics", testCategory, testTeacher));

        mockMvc.perform(get("/courses/search")
                .param("name", "Python"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("PYTHON DEVELOPMENT"));
    }

    @Test
    @DisplayName("Should search courses by category successfully")
    void shouldSearchCoursesByCategory() throws Exception {
        Category pythonCategory = categoryRepository.save(new Category("Python"));
        courseRepository.save(new Course("Java Course", testCategory, testTeacher));
        courseRepository.save(new Course("ReactJS Course", pythonCategory, testTeacher));

        mockMvc.perform(get("/courses/search")
                .param("category", "Python"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].category.name").value("PYTHON"));
    }

    @Test
    @DisplayName("Should search courses by name and category successfully")
    void shouldSearchCoursesByNameAndCategory() throws Exception {
        Category pythonCategory = categoryRepository.save(new Category("Python"));
        courseRepository.save(new Course("Java Advanced", testCategory, testTeacher));
        courseRepository.save(new Course("Python Advanced", pythonCategory, testTeacher));
        courseRepository.save(new Course("Python Basics", pythonCategory, testTeacher));

        mockMvc.perform(get("/courses/search")
                .param("name", "Advanced")
                .param("category", "Python"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("PYTHON ADVANCED"));
    }

    @Test
    @DisplayName("Should return 400 when searching without parameters")
    void shouldReturn400WhenSearchingWithoutParameters() throws Exception {
        mockMvc.perform(get("/courses/search"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when searching with blank parameters")
    void shouldReturn400WhenSearchingWithBlankParameters() throws Exception {
        mockMvc.perform(get("/courses/search")
                .param("name", "")
                .param("category", ""))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return empty list when search matches no courses")
    void shouldReturnEmptyListWhenSearchMatchesNoCourses() throws Exception {
        mockMvc.perform(get("/courses/search")
                .param("name", "NonExistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ==================== HELPER METHODS ====================

    private User createUser(String name, String email, UserRole role) {
        User user = new User(name, email, passwordEncoder.encode("password"), role);
        user.markAsSystemUser();
        return userRepository.save(user);
    }

    private String generateTestToken(User user) {
        return tokenService.generateToken(user);
    }
}
