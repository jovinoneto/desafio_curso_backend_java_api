package br.com.usatec.course_api.modules.user.controller;

import br.com.usatec.course_api.modules.auth.service.TokenService;
import br.com.usatec.course_api.modules.user.dto.UserRequestDTO;
import br.com.usatec.course_api.modules.user.dto.UserUpdateMeRequestDTO;
import br.com.usatec.course_api.modules.user.dto.UserUpdateRequestDTO;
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
@DisplayName("User Controller E2E Tests")
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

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
    private String teacherToken;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();

        // Create test users
        User adminUser = createUser("Admin User", "admin@test.com", UserRole.ADMINISTRATOR);
        User coordinatorUser = createUser("Coordinator User", "coordinator@test.com", UserRole.COORDINATOR);
        User regularUser = createUser("Regular User", "user@test.com", UserRole.USER);
        User teacherUser = createUser("Teacher User", "teacher@test.com", UserRole.TEACHER);

        // Generate tokens
        adminToken = generateTestToken(adminUser);
        coordinatorToken = generateTestToken(coordinatorUser);
        regularUserToken = generateTestToken(regularUser);
        teacherToken = generateTestToken(teacherUser);
    }

    @AfterEach
    void tearDown() {
        userRepository.deleteAll();
    }

    // ==================== POST /users - CREATE USER ====================

    @Test
    @DisplayName("Should create user successfully with valid payload")
    void shouldCreateUserSuccessfully() throws Exception {
        UserRequestDTO request = new UserRequestDTO("João da Silva", "joao.silva@example.com", "SecurePassword123");

        mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                //.andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("JOÃO DA SILVA"))
                .andExpect(jsonPath("$.email").value("joao.silva@example.com"))
                .andExpect(jsonPath("$.role").value(UserRole.USER.getValue()))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.updatedAt").exists());

        assertEquals(5, userRepository.count());
    }

    @Test
    @DisplayName("Should return 400 when creating user with missing name")
    void shouldReturn400WhenCreatingWithMissingName() throws Exception {
        UserRequestDTO request = new UserRequestDTO("", "test@example.com", "password123");

        mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when creating user with name too short")
    void shouldReturn400WhenCreatingWithNameTooShort() throws Exception {
        UserRequestDTO request = new UserRequestDTO("João", "test@example.com", "password123");

        mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when creating user with name too long")
    void shouldReturn400WhenCreatingWithNameTooLong() throws Exception {
        String longName = "A".repeat(101);
        UserRequestDTO request = new UserRequestDTO(longName, "test@example.com", "password123");

        mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when creating user with missing email")
    void shouldReturn400WhenCreatingWithMissingEmail() throws Exception {
        UserRequestDTO request = new UserRequestDTO("João da Silva", "", "password123");

        mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when creating user with invalid email")
    void shouldReturn400WhenCreatingWithInvalidEmail() throws Exception {
        UserRequestDTO request = new UserRequestDTO("João da Silva", "invalid-email", "password123");

        mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when creating user with missing password")
    void shouldReturn400WhenCreatingWithMissingPassword() throws Exception {
        UserRequestDTO request = new UserRequestDTO("João da Silva", "test@example.com", "");

        mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when creating user with password too short")
    void shouldReturn400WhenCreatingWithPasswordTooShort() throws Exception {
        UserRequestDTO request = new UserRequestDTO("João da Silva", "test@example.com", "12345");

        mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 409 when creating user with existing email")
    void shouldReturn409WhenCreatingWithExistingEmail() throws Exception {
        UserRequestDTO request = new UserRequestDTO("João da Silva", "admin@test.com", "password123");

        mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    // ==================== PUT /users/me - UPDATE OWN USER ====================

    @Test
    @DisplayName("Should update own user successfully with valid payload")
    void shouldUpdateOwnUserSuccessfully() throws Exception {
        UserUpdateMeRequestDTO request = new UserUpdateMeRequestDTO("Updated Name", "updated@example.com");

        mockMvc.perform(put("/users/me")
                .header("Authorization", "Bearer " + regularUserToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("UPDATED NAME"))
                .andExpect(jsonPath("$.email").value("updated@example.com"));
    }

    @Test
    @DisplayName("Should return 403 when updating own user without authentication")
    void shouldReturn403WhenUpdatingOwnUserWithoutAuth() throws Exception {
        UserUpdateMeRequestDTO request = new UserUpdateMeRequestDTO("Updated Name", "updated@example.com");

        mockMvc.perform(put("/users/me")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 400 when updating own user with missing name")
    void shouldReturn400WhenUpdatingOwnUserWithMissingName() throws Exception {
        UserUpdateMeRequestDTO request = new UserUpdateMeRequestDTO("", "updated@example.com");

        mockMvc.perform(put("/users/me")
                .header("Authorization", "Bearer " + regularUserToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when updating own user with name too short")
    void shouldReturn400WhenUpdatingOwnUserWithNameTooShort() throws Exception {
        UserUpdateMeRequestDTO request = new UserUpdateMeRequestDTO("João", "updated@example.com");

        mockMvc.perform(put("/users/me")
                .header("Authorization", "Bearer " + regularUserToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when updating own user with missing email")
    void shouldReturn400WhenUpdatingOwnUserWithMissingEmail() throws Exception {
        UserUpdateMeRequestDTO request = new UserUpdateMeRequestDTO("Updated Name", "");

        mockMvc.perform(put("/users/me")
                .header("Authorization", "Bearer " + regularUserToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when updating own user with invalid email")
    void shouldReturn400WhenUpdatingOwnUserWithInvalidEmail() throws Exception {
        UserUpdateMeRequestDTO request = new UserUpdateMeRequestDTO("Updated Name", "invalid-email");

        mockMvc.perform(put("/users/me")
                .header("Authorization", "Bearer " + regularUserToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 409 when updating own user with existing email")
    void shouldReturn409WhenUpdatingOwnUserWithExistingEmail() throws Exception {
        UserUpdateMeRequestDTO request = new UserUpdateMeRequestDTO("Updated Name", "admin@test.com");

        mockMvc.perform(put("/users/me")
                .header("Authorization", "Bearer " + regularUserToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    // ==================== PUT /users/{id} - UPDATE USER BY ID ====================

    @Test
    @DisplayName("Should update user by id successfully with admin role")
    void shouldUpdateUserByIdWithAdmin() throws Exception {
        User userToEdit = createUser("User To Edit", "edit@test.com", UserRole.USER);
        UserUpdateRequestDTO request = new UserUpdateRequestDTO("Updated Name", "newemail@example.com", UserRole.TEACHER);

        mockMvc.perform(put("/users/{id}", userToEdit.getId())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userToEdit.getId().toString()))
                .andExpect(jsonPath("$.name").value("UPDATED NAME"))
                .andExpect(jsonPath("$.email").value("newemail@example.com"))
                .andExpect(jsonPath("$.role").value(UserRole.TEACHER.getValue()));
    }

    @Test
    @DisplayName("Should update user by id successfully with coordinator role")
    void shouldUpdateUserByIdWithCoordinator() throws Exception {
        User userToEdit = createUser("User To Edit", "edit@test.com", UserRole.USER);
        UserUpdateRequestDTO request = new UserUpdateRequestDTO("Updated Name", "newemail@example.com", UserRole.STUDENTS);

        mockMvc.perform(put("/users/{id}", userToEdit.getId())
                .header("Authorization", "Bearer " + coordinatorToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("UPDATED NAME"));
    }

    @Test
    @DisplayName("Should return 403 when updating user by id without authentication")
    void shouldReturn403WhenUpdatingUserByIdWithoutAuth() throws Exception {
        User userToEdit = createUser("User To Edit", "edit@test.com", UserRole.USER);
        UserUpdateRequestDTO request = new UserUpdateRequestDTO("Updated Name", "newemail@example.com", UserRole.USER);

        mockMvc.perform(put("/users/{id}", userToEdit.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 403 when updating user by id with regular user role")
    void shouldReturn403WhenUpdatingUserByIdWithRegularUser() throws Exception {
        User userToEdit = createUser("User To Edit", "edit@test.com", UserRole.USER);
        UserUpdateRequestDTO request = new UserUpdateRequestDTO("Updated Name", "newemail@example.com", UserRole.USER);

        mockMvc.perform(put("/users/{id}", userToEdit.getId())
                .header("Authorization", "Bearer " + regularUserToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 404 when updating non-existent user")
    void shouldReturn404WhenUpdatingNonExistentUser() throws Exception {
        UUID nonExistentId = UUID.randomUUID();
        UserUpdateRequestDTO request = new UserUpdateRequestDTO("Updated Name", "newemail@example.com", UserRole.USER);

        mockMvc.perform(put("/users/{id}", nonExistentId)
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 400 when updating user with missing name")
    void shouldReturn400WhenUpdatingUserWithMissingName() throws Exception {
        User userToEdit = createUser("User To Edit", "edit@test.com", UserRole.USER);
        UserUpdateRequestDTO request = new UserUpdateRequestDTO("", "newemail@example.com", UserRole.USER);

        mockMvc.perform(put("/users/{id}", userToEdit.getId())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when updating user with missing email")
    void shouldReturn400WhenUpdatingUserWithMissingEmail() throws Exception {
        User userToEdit = createUser("User To Edit", "edit@test.com", UserRole.USER);
        UserUpdateRequestDTO request = new UserUpdateRequestDTO("Updated Name", "", UserRole.USER);

        mockMvc.perform(put("/users/{id}", userToEdit.getId())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when updating user with missing role")
    void shouldReturn400WhenUpdatingUserWithMissingRole() throws Exception {
        User userToEdit = createUser("User To Edit", "edit@test.com", UserRole.USER);
        UserUpdateRequestDTO request = new UserUpdateRequestDTO("Updated Name", "newemail@example.com", null);

        mockMvc.perform(put("/users/{id}", userToEdit.getId())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 409 when updating user with existing email")
    void shouldReturn409WhenUpdatingUserWithExistingEmail() throws Exception {
        User userToEdit = createUser("User To Edit", "edit@test.com", UserRole.USER);
        UserUpdateRequestDTO request = new UserUpdateRequestDTO("Updated Name", "admin@test.com", UserRole.USER);

        mockMvc.perform(put("/users/{id}", userToEdit.getId())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Should return 409 when updating system user email")
    void shouldReturn409WhenUpdatingSystemUserEmail() throws Exception {
        User systemUser = createSystemUser("System User", "system@test.com", UserRole.USER);
        UserUpdateRequestDTO request = new UserUpdateRequestDTO("Updated Name", "newemail@example.com", UserRole.USER);

        mockMvc.perform(put("/users/{id}", systemUser.getId())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Should return 409 when updating system user role")
    void shouldReturn409WhenUpdatingSystemUserRole() throws Exception {
        User systemUser = createSystemUser("System User", "system@test.com", UserRole.USER);
        UserUpdateRequestDTO request = new UserUpdateRequestDTO("System User", "system@test.com", UserRole.TEACHER);

        mockMvc.perform(put("/users/{id}", systemUser.getId())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    // ==================== DELETE /users/{id} - DELETE USER ====================

    @Test
    @DisplayName("Should delete user successfully with admin role")
    void shouldDeleteUserWithAdmin() throws Exception {
        User userToDelete = createUser("User To Delete", "delete@test.com", UserRole.USER);

        mockMvc.perform(delete("/users/{id}", userToDelete.getId())
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        assertFalse(userRepository.existsById(userToDelete.getId()));
    }

    @Test
    @DisplayName("Should delete user successfully with coordinator role")
    void shouldDeleteUserWithCoordinator() throws Exception {
        User userToDelete = createUser("User To Delete", "delete@test.com", UserRole.USER);

        mockMvc.perform(delete("/users/{id}", userToDelete.getId())
                .header("Authorization", "Bearer " + coordinatorToken))
                .andExpect(status().isNoContent());

        assertFalse(userRepository.existsById(userToDelete.getId()));
    }

    @Test
    @DisplayName("Should return 403 when deleting user without authentication")
    void shouldReturn403WhenDeletingUserWithoutAuth() throws Exception {
        User userToDelete = createUser("User To Delete", "delete@test.com", UserRole.USER);

        mockMvc.perform(delete("/users/{id}", userToDelete.getId()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 403 when deleting user with regular user role")
    void shouldReturn403WhenDeletingUserWithRegularUser() throws Exception {
        User userToDelete = createUser("User To Delete", "delete@test.com", UserRole.USER);

        mockMvc.perform(delete("/users/{id}", userToDelete.getId())
                .header("Authorization", "Bearer " + regularUserToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 404 when deleting non-existent user")
    void shouldReturn404WhenDeletingNonExistentUser() throws Exception {
        UUID nonExistentId = UUID.randomUUID();

        mockMvc.perform(delete("/users/{id}", nonExistentId)
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 409 when deleting admin user")
    void shouldReturn409WhenDeletingAdminUser() throws Exception {
        User adminToDelete = createUser("Admin To Delete", "admin2@test.com", UserRole.ADMINISTRATOR);

        mockMvc.perform(delete("/users/{id}", adminToDelete.getId())
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Should return 409 when deleting system user")
    void shouldReturn409WhenDeletingSystemUser() throws Exception {
        User systemUser = createSystemUser("System User", "system@test.com", UserRole.USER);

        mockMvc.perform(delete("/users/{id}", systemUser.getId())
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isConflict());
    }

    // ==================== GET /users/{id} - GET USER BY ID ====================

    @Test
    @DisplayName("Should get user by id successfully with admin role")
    void shouldGetUserByIdWithAdmin() throws Exception {
        User user = createUser("Test User", "get@test.com", UserRole.USER);

        mockMvc.perform(get("/users/{id}", user.getId())
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(user.getId().toString()))
                .andExpect(jsonPath("$.name").value("TEST USER"))
                .andExpect(jsonPath("$.email").value("get@test.com"))
                .andExpect(jsonPath("$.role").value(UserRole.USER.getValue()));
    }

    @Test
    @DisplayName("Should get user by id successfully with coordinator role")
    void shouldGetUserByIdWithCoordinator() throws Exception {
        User user = createUser("Test User", "get@test.com", UserRole.TEACHER);

        mockMvc.perform(get("/users/{id}", user.getId())
                .header("Authorization", "Bearer " + coordinatorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("TEST USER"));
    }

    @Test
    @DisplayName("Should return 403 when getting user by id without authentication")
    void shouldReturn403WhenGettingUserByIdWithoutAuth() throws Exception {
        User user = createUser("Test User", "get@test.com", UserRole.USER);

        mockMvc.perform(get("/users/{id}", user.getId()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 403 when getting user by id with regular user role")
    void shouldReturn403WhenGettingUserByIdWithRegularUser() throws Exception {
        User user = createUser("Test User", "get@test.com", UserRole.USER);

        mockMvc.perform(get("/users/{id}", user.getId())
                .header("Authorization", "Bearer " + regularUserToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 404 when getting non-existent user")
    void shouldReturn404WhenGettingNonExistentUser() throws Exception {
        UUID nonExistentId = UUID.randomUUID();

        mockMvc.perform(get("/users/{id}", nonExistentId)
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound());
    }

    // ==================== GET /users - LIST ALL USERS ====================

    @Test
    @DisplayName("Should list all users successfully without authentication")
    void shouldListAllUsers() throws Exception {
        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[*].name", containsInAnyOrder("ADMIN USER", "COORDINATOR USER", "REGULAR USER", "TEACHER USER")));
    }

    @Test
    @DisplayName("Should return empty list when no users exist")
    void shouldReturnEmptyListWhenNoUsersExist() throws Exception {
        userRepository.deleteAll();

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ==================== GET /users/me - GET CURRENT USER ====================

    @Test
    @DisplayName("Should get current user successfully")
    void shouldGetCurrentUser() throws Exception {
        mockMvc.perform(get("/users/me")
                .header("Authorization", "Bearer " + regularUserToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("user@test.com"))
                .andExpect(jsonPath("$.name").value("REGULAR USER"));
    }

    @Test
    @DisplayName("Should return 403 when getting current user without authentication")
    void shouldReturn403WhenGettingCurrentUserWithoutAuth() throws Exception {
        mockMvc.perform(get("/users/me"))
                .andExpect(status().isForbidden());
    }

    // ==================== GET /users/filter - FILTER USERS ====================

    @Test
    @DisplayName("Should filter users by name successfully")
    void shouldFilterUsersByName() throws Exception {
        mockMvc.perform(get("/users/filter")
                .header("Authorization", "Bearer " + adminToken)
                .param("name", "Admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("ADMIN USER"));
    }

    @Test
    @DisplayName("Should filter users by role successfully")
    void shouldFilterUsersByRole() throws Exception {
        mockMvc.perform(get("/users/filter")
                .header("Authorization", "Bearer " + adminToken)
                .param("role", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].role").value(UserRole.TEACHER.getValue()));
    }

    @Test
    @DisplayName("Should filter users by name and role successfully")
    void shouldFilterUsersByNameAndRole() throws Exception {
        mockMvc.perform(get("/users/filter")
                .header("Authorization", "Bearer " + adminToken)
                .param("name", "User")
                .param("role", "6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("REGULAR USER"));
    }

    @Test
    @DisplayName("Should return all users when filter parameters are null")
    void shouldReturnAllUsersWhenFilterParametersAreNull() throws Exception {
        mockMvc.perform(get("/users/filter")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)));
    }

    @Test
    @DisplayName("Should return empty list when filter matches no users")
    void shouldReturnEmptyListWhenFilterMatchesNoUsers() throws Exception {
        mockMvc.perform(get("/users/filter")
                .header("Authorization", "Bearer " + adminToken)
                .param("name", "NonExistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ==================== GET /users/teachers - LIST TEACHERS ====================

    @Test
    @DisplayName("Should list teachers successfully with admin role")
    void shouldListTeachersWithAdmin() throws Exception {
        mockMvc.perform(get("/users/teachers")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].role").value(UserRole.TEACHER.getValue()));
    }

    @Test
    @DisplayName("Should list teachers successfully with coordinator role")
    void shouldListTeachersWithCoordinator() throws Exception {
        mockMvc.perform(get("/users/teachers")
                .header("Authorization", "Bearer " + coordinatorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    @DisplayName("Should return 403 when listing teachers without authentication")
    void shouldReturn403WhenListingTeachersWithoutAuth() throws Exception {
        mockMvc.perform(get("/users/teachers"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 403 when listing teachers with regular user role")
    void shouldReturn403WhenListingTeachersWithRegularUser() throws Exception {
        mockMvc.perform(get("/users/teachers")
                .header("Authorization", "Bearer " + regularUserToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return empty list when no teachers exist")
    void shouldReturnEmptyListWhenNoTeachersExist() throws Exception {
		User teacher = userRepository.findByEmail("teacher@test.com").orElseThrow();
		userRepository.delete(teacher);

        mockMvc.perform(get("/users/teachers")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ==================== HELPER METHODS ====================

    private User createSystemUser(String name, String email, UserRole role) {
        User user = new User(name, email, passwordEncoder.encode("password"), role);
        user.markAsSystemUser();
        return userRepository.save(user);
    }

    private User createUser(String name, String email, UserRole role) {
        User user = new User(name, email, passwordEncoder.encode("password"), role);
        return userRepository.save(user);
    }

    private String generateTestToken(User user) {
        return tokenService.generateToken(user);
    }
}
