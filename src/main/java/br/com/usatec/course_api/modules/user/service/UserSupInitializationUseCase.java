package br.com.usatec.course_api.modules.user.service;

import br.com.usatec.course_api.modules.user.entity.User;
import br.com.usatec.course_api.modules.user.enums.UserRole;
import br.com.usatec.course_api.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserSupInitializationUseCase {

	private  final UserRepository userRepository;
	private  final PasswordEncoder passwordEncoder;

	@Value("${support.email}")
	private String defaultAdminEmail;

	@Value("${support.password}")
	private String password;

	public void createSupUserIfNotExist() {
		boolean userExists = userRepository.existsByRole(UserRole.ADMINISTRATOR);

		if(!userExists) {
			User user = new User(
					"Support",
					defaultAdminEmail,
					passwordEncoder.encode(password),
					UserRole.ADMINISTRATOR
			);
			user.markAsSystemUser();

			userRepository.saveAndFlush(user);
			System.out.printf("SUP user created with email: %s%n", defaultAdminEmail);
		}


	}
}
