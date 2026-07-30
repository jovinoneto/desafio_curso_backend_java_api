package br.com.usatec.course_api.modules.category.controller;

import br.com.usatec.course_api.modules.auth.service.TokenService;
import br.com.usatec.course_api.modules.category.dto.CategoryRequestDTO;
import br.com.usatec.course_api.modules.category.entity.Category;
import br.com.usatec.course_api.modules.category.repository.CategoryRepository;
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
@DisplayName("Category Controller E2E Tests")
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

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

    @BeforeEach
    void setUp() {
        categoryRepository.deleteAll();
        userRepository.deleteAll();

        // Create test users
        User adminUser = createUser("Admin User", "admin@test.com", UserRole.ADMINISTRATOR);
        User coordinatorUser = createUser("Coordinator User", "coordinator@test.com", UserRole.COORDINATOR);
        User regularUser = createUser("Regular User", "user@test.com", UserRole.USER);

        // Generate tokens
        adminToken = generateTestToken(adminUser);
        coordinatorToken = generateTestToken(coordinatorUser);
        regularUserToken = generateTestToken(regularUser);
    }

    @AfterEach
    void tearDown() {
        categoryRepository.deleteAll();
        userRepository.deleteAll();
    }

    // ==================== SUCCESS SCENARIOS ====================

    @Test
    @DisplayName("Should create category successfully with admin role")
    void shouldCreateCategoryWithAdmin() throws Exception {
        CategoryRequestDTO request = new CategoryRequestDTO("Java Programming");

        mockMvc.perform(post("/categories")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("JAVA PROGRAMMING"))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.updatedAt").exists());

        assertEquals(1, categoryRepository.count());
    }

    @Test
    @DisplayName("Should create category successfully with coordinator role")
    void shouldCreateCategoryWithCoordinator() throws Exception {
        CategoryRequestDTO request = new CategoryRequestDTO("Python Development");

        mockMvc.perform(post("/categories")
                .header("Authorization", "Bearer " + coordinatorToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("PYTHON DEVELOPMENT"));

        assertEquals(1, categoryRepository.count());
    }

    @Test
    @DisplayName("Should get category by id successfully")
    void shouldGetCategoryById() throws Exception {
        Category category = categoryRepository.save(new Category("Test Category"));

        mockMvc.perform(get("/categories/{id}", category.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(category.getId().toString()))
                .andExpect(jsonPath("$.name").value("TEST CATEGORY"));
    }

    @Test
    @DisplayName("Should list all categories successfully")
    void shouldListAllCategories() throws Exception {
        categoryRepository.save(new Category("Java"));
        categoryRepository.save(new Category("Python"));
        categoryRepository.save(new Category("JavaScript"));

        mockMvc.perform(get("/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].name", containsInAnyOrder("JAVA", "PYTHON", "JAVASCRIPT")));
    }

    @Test
    @DisplayName("Should search categories by name successfully")
    void shouldSearchCategoriesByName() throws Exception {
        categoryRepository.save(new Category("Java Programming"));
        categoryRepository.save(new Category("Python Development"));
        categoryRepository.save(new Category("JavaScript Basics"));

        mockMvc.perform(get("/categories/search")
                .param("name", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("JAVA PROGRAMMING"));
    }

    @Test
    @DisplayName("Should search all categories when name parameter is null")
    void shouldSearchAllCategoriesWhenNameIsNull() throws Exception {
        categoryRepository.save(new Category("Java"));
        categoryRepository.save(new Category("Python"));

        mockMvc.perform(get("/categories/search"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    @DisplayName("Should update category successfully with admin role")
    void shouldUpdateCategoryWithAdmin() throws Exception {
        Category category = categoryRepository.save(new Category("Old Name"));
        CategoryRequestDTO request = new CategoryRequestDTO("New Name");

        mockMvc.perform(put("/categories/{id}", category.getId())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(category.getId().toString()))
                .andExpect(jsonPath("$.name").value("NEW NAME"));

        Category updated = categoryRepository.findById(category.getId()).orElseThrow();
        assertEquals("NEW NAME", updated.getName());
    }

    @Test
    @DisplayName("Should update category successfully with coordinator role")
    void shouldUpdateCategoryWithCoordinator() throws Exception {
        Category category = categoryRepository.save(new Category("Old Name"));
        CategoryRequestDTO request = new CategoryRequestDTO("Updated Name");

        mockMvc.perform(put("/categories/{id}", category.getId())
                .header("Authorization", "Bearer " + coordinatorToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("UPDATED NAME"));
    }

    @Test
    @DisplayName("Should delete category successfully")
    void shouldDeleteCategory() throws Exception {
        Category category = categoryRepository.save(new Category("To Delete"));

        mockMvc.perform(delete("/categories/{id}", category.getId())
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        assertFalse(categoryRepository.existsById(category.getId()));
    }

    // ==================== EXCEPTION SCENARIOS ====================

    @Test
    @DisplayName("Should return 403 when creating category without authentication")
    void shouldReturn403WhenCreatingWithoutAuth() throws Exception {
        CategoryRequestDTO request = new CategoryRequestDTO("Java");

        mockMvc.perform(post("/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 403 when creating category with regular user role")
    void shouldReturn403WhenCreatingWithRegularUser() throws Exception {
        CategoryRequestDTO request = new CategoryRequestDTO("Java");

        mockMvc.perform(post("/categories")
                .header("Authorization", "Bearer " + regularUserToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 403 when updating category without authentication")
    void shouldReturn403WhenUpdatingWithoutAuth() throws Exception {
        Category category = categoryRepository.save(new Category("Test"));
        CategoryRequestDTO request = new CategoryRequestDTO("Updated");

        mockMvc.perform(put("/categories/{id}", category.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 403 when updating category with regular user role")
    void shouldReturn403WhenUpdatingWithRegularUser() throws Exception {
        Category category = categoryRepository.save(new Category("Test"));
        CategoryRequestDTO request = new CategoryRequestDTO("Updated");

        mockMvc.perform(put("/categories/{id}", category.getId())
                .header("Authorization", "Bearer " + regularUserToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 404 when getting non-existent category")
    void shouldReturn404WhenGettingNonExistentCategory() throws Exception {
        UUID nonExistentId = UUID.randomUUID();

        mockMvc.perform(get("/categories/{id}", nonExistentId))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 400 when creating category with blank name")
    void shouldReturn400WhenCreatingWithBlankName() throws Exception {
        CategoryRequestDTO request = new CategoryRequestDTO("");

        mockMvc.perform(post("/categories")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when creating category with name too short")
    void shouldReturn400WhenCreatingWithNameTooShort() throws Exception {
        CategoryRequestDTO request = new CategoryRequestDTO("J");

        mockMvc.perform(post("/categories")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when creating category with name too long")
    void shouldReturn400WhenCreatingWithNameTooLong() throws Exception {
        String longName = "A".repeat(51);
        CategoryRequestDTO request = new CategoryRequestDTO(longName);

        mockMvc.perform(post("/categories")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 409 when creating category with existing name")
    void shouldReturn409WhenCreatingWithExistingName() throws Exception {
        categoryRepository.save(new Category("Java"));
        CategoryRequestDTO request = new CategoryRequestDTO("Java");

        mockMvc.perform(post("/categories")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Should return 404 when updating non-existent category")
    void shouldReturn404WhenUpdatingNonExistentCategory() throws Exception {
        UUID nonExistentId = UUID.randomUUID();
        CategoryRequestDTO request = new CategoryRequestDTO("Updated");

        mockMvc.perform(put("/categories/{id}", nonExistentId)
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 404 when deleting non-existent category")
    void shouldReturn404WhenDeletingNonExistentCategory() throws Exception {
        UUID nonExistentId = UUID.randomUUID();

        mockMvc.perform(delete("/categories/{id}", nonExistentId)
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 400 when updating category with blank name")
    void shouldReturn400WhenUpdatingWithBlankName() throws Exception {
        Category category = categoryRepository.save(new Category("Test"));
        CategoryRequestDTO request = new CategoryRequestDTO("");

        mockMvc.perform(put("/categories/{id}", category.getId())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when updating category with name too short")
    void shouldReturn400WhenUpdatingWithNameTooShort() throws Exception {
        Category category = categoryRepository.save(new Category("Test"));
        CategoryRequestDTO request = new CategoryRequestDTO("J");

        mockMvc.perform(put("/categories/{id}", category.getId())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when updating category with name too long")
    void shouldReturn400WhenUpdatingWithNameTooLong() throws Exception {
        Category category = categoryRepository.save(new Category("Test"));
        String longName = "A".repeat(51);
        CategoryRequestDTO request = new CategoryRequestDTO(longName);

        mockMvc.perform(put("/categories/{id}", category.getId())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 409 when updating category with existing name")
    void shouldReturn409WhenUpdatingWithExistingName() throws Exception {
        categoryRepository.save(new Category("Java"));
        Category category = categoryRepository.save(new Category("Python"));
        CategoryRequestDTO request = new CategoryRequestDTO("Java");

        mockMvc.perform(put("/categories/{id}", category.getId())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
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
