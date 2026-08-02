package br.com.usatec.course_api.modules.course.repository;

import br.com.usatec.course_api.modules.course.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface CourseRepository extends JpaRepository<Course, UUID> {

    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);
    boolean existsByNameIgnoreCase(String name);
    boolean existsByCategoryId(UUID id);
    boolean existsByUserId(UUID id);

    List<Course> findByNameContainingIgnoreCase(String name);
    List<Course> findByNameContainingIgnoreCaseAndCategoryNameContainingIgnoreCase(String name, String categoryName);

    @Query("""
       SELECT c FROM Course c 
       WHERE (CAST(:name AS string) IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', CAST(:name AS string), '%'))) 
         AND (:active IS NULL OR c.active = :active)
       """)
    List<Course> findByFilter(@Param("name") String name, @Param("active") Boolean active);

    @Query("""
    SELECT c
    FROM Course c
    WHERE (:name IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', :name, '%')))
      AND (:category IS NULL OR LOWER(c.category.name) LIKE LOWER(CONCAT('%', :category, '%')))
    """)
    List<Course> search(@Param("name") String name, @Param("category") String category);
}
