package br.com.usatec.course_api.modules.user.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Getter
public enum UserRole {
	ADMINISTRATOR(1, "ROLE_ADMIN"),
	COORDINATOR(2, "ROLE_COORDINATOR"),
	SECRETARY(3, "ROLE_SECRETARY"),
	STUDENTS(4, "ROLE_STUDENTS"),
	TEACHER(5, "ROLE_TEACHER"),
	USER(6, "ROLE_USER");

	private final Integer value;

	private final String securityName; //nome que o Spring Security entende

	private static final Map<Integer, UserRole> BY_VALUE = new HashMap<>();

	static {
		for (UserRole r : values()) {
			BY_VALUE.put(r.value, r);
		}
	}

	UserRole(Integer value, String securityName) {
		this.value = value;
		this.securityName = securityName;
	}

	@JsonValue // Indica que este método deve ser usado para serializar o enum em JSON
	public Integer getValue() { return value; }

	@JsonCreator // Indica que este método deve ser usado para desserializar o enum a partir de JSON
	public static UserRole fromStringOrInt(Object value) {
		if(value == null || value.toString().isBlank())
			return null;

		// Tenta converter o valor para um inteiro
		String input = value.toString().trim();

		// Primeiro tenta encontrar por id
		try {
			Integer intValue = Integer.parseInt(input);
			UserRole role = BY_VALUE.get(intValue);

			if(role != null) return role;
		} catch(NumberFormatException e) {
			// Se não for um número, continua para tentar encontrar por nome
		}

		// Tenta encontrar por nome (ignorando maiúsculas/minúsculas)
		try {
			return UserRole.valueOf(input.toUpperCase());
		} catch(IllegalArgumentException e) {

			// Se não for um nome válido, lança uma exceção
			return null;
		}
	}
}
