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

  //construtor público para criação
  public Category(String name) {
    this.name = name;
  }

  //metodo para atualizar categoria
  public void update(String newName) {
    this.name = newName;
  }

  //padronização automática antes de salvar ou atualizar no banco
  @PrePersist
  @PreUpdate
  private void normalize() {
    if (this.name != null) {
      this.name = this.name.trim().toUpperCase();
    }
  }
}

