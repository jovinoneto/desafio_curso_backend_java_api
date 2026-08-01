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
		setName(name);
		this.email = email;
		this.password = password;
		this.role = (role == null) ? UserRole.USER : role;
	}

	//metodo para atualizar usuario logado
	public void updateMe(String newName, String newEmail) {
		if( newName != null && !newName.isBlank()) {
			setName(newName);
		}
		if( newEmail != null && !newEmail.isBlank()) {
			this.email = newEmail;
		}
		this.updatedAt = LocalDateTime.now();
	}

	//metodo para atualizar usuario
	public void update(String newName, String newEmail, UserRole newRole) {
		if (newName != null && !newName.isBlank()) {
			setName(newName);
		}
		if (newEmail != null && !newEmail.isBlank()) {
			this.email = newEmail.trim();
		}
		if (newRole != null ) {
			this.role = newRole;
		}
		this.updatedAt = LocalDateTime.now();
	}

	// salva o nome normalizado
	private void setName(String name) {
		this.name = name == null ? null : name.trim().toUpperCase();
	}

	public void markAsSystemUser() {
		this.systemUser = true;
	}

	public boolean isAdmin() {
		return this.role == UserRole.ADMINISTRATOR;
	}

	public boolean isDeletable() {
		return !isAdmin();
	}

	//metodo para troca de senha
	public void updatePassword(String encryptedPassword) {
		this.password = encryptedPassword;
	}


}
