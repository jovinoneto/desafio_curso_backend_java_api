package br.com.usatec.course_api.modules.course.entity;

import br.com.usatec.course_api.modules.category.entity.Category;
import br.com.usatec.course_api.modules.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "course")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Course {
  
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(nullable = false, unique = true)
  private String name;

  @Column(nullable = false) //regra: nasce desativado
  private boolean active = false;

  @ManyToOne(fetch = FetchType.LAZY, optional = false) //relacionamento obrigatório
  @JoinColumn(name = "category_id", nullable = false)
  private Category category;

  @ManyToOne(fetch = FetchType.LAZY) //relacionamento opcional
  @JoinColumn(name = "teacher_id", nullable = true) //pode ser nulo, sem cascade
  private User user;

  @CreationTimestamp
  @Column(name = "created_at", updatable = false, nullable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at")
  private LocalDateTime updatedAt;

  //construtor expressivo
  public Course(String name, Category category, User user) {
    this.name = name;
    this.category = category;
    this.user = user;
    this.active = false; //reforça regra de negócio
  }

  public void update(String newName, Category newCategory, User newTeacher) {
    // Se o novo nome não for nulo nem estiver vazio, atualiza
    if (newName != null && !newName.isBlank()) {
      this.name = newName;
    }

    // Se a nova categoria foi informada, atualiza
    if (newCategory != null) {
      this.category = newCategory;
    }

    // Se o novo professor foi informado, atualiza
    if (newTeacher != null) {
      this.user = newTeacher;
    }
  }

  public boolean isDeleted() {
    return !active;
  }

  @PrePersist
  @PreUpdate
  private void normalize() {
    if (this.name != null) {
      this.name = this.name.trim().toUpperCase();
    }
  }



}
