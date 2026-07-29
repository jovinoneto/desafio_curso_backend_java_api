package br.com.usatec.course_api.modules.user.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class UserRolesConverter implements AttributeConverter<UserRole, Integer> {

	@Override
	public Integer convertToDatabaseColumn(UserRole role) {
		return (role == null) ? null : role.getValue();
	}

	@Override
	public UserRole convertToEntityAttribute(Integer value) {
		return (value == null) ? null : UserRole.fromStringOrInt(value);
	}
}
