package br.com.usatec.course_api.modules.category.repository;

import br.com.usatec.course_api.modules.category.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, UUID> {

  boolean existsByNameIgnoreCase(String name);

  // Verifica se existe alguém com este nome, ignorando o ID atual
  boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

  List<Category> findByNameContainingIgnoreCase(String name);
}
