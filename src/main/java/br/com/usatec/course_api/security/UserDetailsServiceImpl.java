package br.com.usatec.course_api.security;

import br.com.usatec.course_api.modules.user.entity.User;
import br.com.usatec.course_api.modules.user.exceptions.UserNotFoundException;
import br.com.usatec.course_api.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

	private final UserRepository userRepository;

	public UserDetails loadUserByUsername(String email) throws UserNotFoundException {
		User user = userRepository.findByEmail(email)
				.orElseThrow();

		return new CustomUserDetails(user);
	}
}
