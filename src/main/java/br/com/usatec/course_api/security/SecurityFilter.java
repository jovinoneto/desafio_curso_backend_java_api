package br.com.usatec.course_api.security;

import br.com.usatec.course_api.modules.auth.exceptions.UserEmailNofFoundException;
import br.com.usatec.course_api.modules.auth.service.TokenService;
import br.com.usatec.course_api.modules.user.entity.User;
import br.com.usatec.course_api.modules.user.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class SecurityFilter extends OncePerRequestFilter {

	private final TokenService tokenService;
	private final UserRepository userRepository;

	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		var token = this.recoverToken(request);

		// 1. Só tenta validar se o token existir de verdade e for estruturalmente um JWT válido
		if (token != null && !token.isBlank() && !token.equalsIgnoreCase("null")) {
			try {
				var email = tokenService.validateToken(token);

				// Se o token service retornar vazio, tratamos como inválido
				if (email != null && !email.isEmpty()) {
					User user = userRepository.findByEmail(email)
							.orElseThrow(() -> new UserEmailNofFoundException("User not found"));

					CustomUserDetails userDetails = new CustomUserDetails(user);

					var authentication = new UsernamePasswordAuthenticationToken(
							userDetails, null, userDetails.getAuthorities());

					SecurityContextHolder.getContext().setAuthentication(authentication);
				}
			} catch (Exception e) {
				// 2. Se o token estiver expirado ou corrompido, mas a rota acessada for PÚBLICA,
				// nós NÃO devemos travar a requisição aqui. Apenas limpamos o contexto e deixamos passar.
				// O Spring Security decidirá na cadeia seguinte se barra ou não baseado no SecurityConfig.
				SecurityContextHolder.clearContext();
			}
		}

		filterChain.doFilter(request, response);
	}

	private String recoverToken(HttpServletRequest request) {
		var authHeader = request.getHeader("Authorization");

		// 3. Validação robusta: o cabeçalho DEVE começar explicitamente com "Bearer "
		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			return null;
		}

		return authHeader.substring(7); // Remove o "Bearer " de forma limpa
	}
}
