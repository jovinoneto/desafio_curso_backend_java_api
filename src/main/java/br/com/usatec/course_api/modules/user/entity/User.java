package br.com.usatec.course_api.modules.user.entity;

import br.com.usatec.course_api.modules.user.enums.UserRole;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(nullable = false)
	private String name;

	@Column(nullable = false, unique = true)
	private String email;

	@Column(nullable = false)
	private String password;

	//o Converter cuidará de transformar o Enum em Integer no banco
	@Column(nullable = false)
	private UserRole role;

	@Column(name ="user_system", nullable = false) // regra: nasce desativado
	private boolean systemUser = false;

	@CreationTimestamp
	@Column(name = "created_at", updatable = false, nullable = false)
	private LocalDateTime createdAt;

	@UpdateTimestamp
	@Column(name = "updated_at")
	private LocalDateTime updatedAt;

	//construtor para criação via Service
	public User(String name, String email, String password, UserRole role) {
		this.name = name;
		this.email = email;
		this.password = password;
		this.role = (role == null) ? UserRole.USER : role;
	}

	public void markAsSystemUser() {
		this.systemUser = true;
	}

	//método para atualizar usuário logado
	public void updateMe(String newName, String newEmail) {
		if( newName != null && !newName.isBlank()) {this.name = newName;}
		if( newEmail != null && !newEmail.isBlank()) {this.email = newEmail;}
		this.updatedAt = LocalDateTime.now();
	}

	//método para atualizar usuário
	public void update(String newName, String newEmail, UserRole newRole) {
		if (newName != null && !newName.isBlank()) {
			this.name = newName.trim();
		}
		if (newEmail != null && !newEmail.isBlank()) {
			this.email = newEmail.trim();
		}
		if (newRole != null ) {
			this.role = newRole;
		}
		this.updatedAt = LocalDateTime.now();
	}

	public boolean isAdmin() {
		return this.role == UserRole.ADMINISTRATOR;
	}

	public boolean isDeletable() {
		return !isAdmin();
	}

	//método para trocar senha
	public void updatePassword(String encryptedPassword) {
		this.password = encryptedPassword;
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
