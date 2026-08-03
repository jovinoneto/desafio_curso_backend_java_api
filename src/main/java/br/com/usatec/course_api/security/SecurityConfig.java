package br.com.usatec.course_api.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

	private final SecurityFilter securityFilter;


	@Bean
	public PasswordEncoder passwordEncoder() {
		return  new BCryptPasswordEncoder();
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		return http
				.csrf(AbstractHttpConfigurer::disable) // Desabilitado para APIs REST
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(authorize -> authorize
						.requestMatchers(HttpMethod.POST, "/auth/login").permitAll() // Permite acesso ao endpoint de login sem autenticação
						// 1. O endpoint de cadastro deve ser público para os novos alunos
						.requestMatchers(HttpMethod.POST, "/users").permitAll()
						.requestMatchers(HttpMethod.GET, "/courses", "/courses/**").permitAll()
						.requestMatchers(HttpMethod.GET, "/categories/**").permitAll()
						.requestMatchers(HttpMethod.GET, "/users").permitAll()
						.requestMatchers(HttpMethod.POST, "/auth/logout").authenticated() // Logout exige autenticação, pois precisa do token para invalidar

						// 2. Swagger/Documentação (se usar) costuma ser público
						.requestMatchers(PERMIT_ALL_LIST).permitAll()

						// 3. Qualquer outra requisição exige autenticação
						.anyRequest().authenticated()
				)
				.addFilterBefore(securityFilter, UsernamePasswordAuthenticationFilter.class) // filtro de JWT futuramente
				.build();
	}

	private static  final String[] PERMIT_ALL_LIST = {
			"/v3/api-docs/**",
			"/swagger-ui/**",
			"/swagger-ui.html"
	};
}
