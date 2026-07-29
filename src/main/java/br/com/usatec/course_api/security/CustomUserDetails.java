package br.com.usatec.course_api.security;

import br.com.usatec.course_api.modules.user.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public record CustomUserDetails(User user) implements UserDetails {

	public Collection<? extends GrantedAuthority> getAuthorities() {
		// única Role:
		return List.of(new SimpleGrantedAuthority(user.getRole().getSecurityName()));

		// Quando for uma lista (ManyToMany):
		// return user.getRoles().stream()
		//        .map(role -> new SimpleGrantedAuthority(role.getSecurityName()))
		//
	}

	@Override
	public String getPassword() {
		return user.getPassword();
	}

	@Override
	public String getUsername() {
		return user.getEmail();
	}

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isEnabled() {
		return true;
	}
}
