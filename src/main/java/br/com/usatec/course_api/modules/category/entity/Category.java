package br.com.usatec.course_api.modules.category.entity;

import br.com.usatec.course_api.modules.course.entity.Course;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "category")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // Substitui o construtor protegido manual
public class Category {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(nullable = false, unique = true) // Garante integridade no nível do banco
  private String name;

  // Inicialize com ArrayList para evitar NullPointerException
  @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Course> courses = new ArrayList<>();

  @CreationTimestamp
  @Column(name = "created_at", updatable = false, nullable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at")
  private LocalDateTime updatedAt;

  // construtor público para criação e atualização
  public Category(String name) {
    setName(name);
  }

  public void updateName(String name) {
    setName(name);
  }

  private void setName(String name) {
    this.name = name == null ? null : name.trim().toUpperCase();
  }
}

