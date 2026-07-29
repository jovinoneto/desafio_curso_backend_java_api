package br.com.usatec.course_api.modules.user.repository;

import br.com.usatec.course_api.modules.user.entity.User;
import br.com.usatec.course_api.modules.user.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {



	boolean existsByEmailIgnoreCaseAndIdNot(String email, UUID id);
	boolean existsByEmailIgnoreCase(String email);

	Optional<User> findByEmail(String email);

	@Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM User u WHERE u.role = :role")
	boolean existsByRole(@Param("role") UserRole role);

	@Query("SELECT u FROM User u WHERE " +
			"(:name IS NULL OR :name = '' OR LOWER(u.name) LIKE LOWER(CONCAT('%', :name, '%'))) " +
			"AND (:role IS NULL OR u.role = :role)")
	List<User> findByNameOrRole(@Param("name") String name, @Param("role") UserRole role);
	List<User> findByRole(UserRole role);
}
