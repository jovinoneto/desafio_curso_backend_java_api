package br.com.usatec.course_api.modules.auth.service;

import br.com.usatec.course_api.modules.user.entity.User;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
public class TokenService {

	@Value("${security.token.secret}")
	private String secret; // Chave secreta definida no application.properties

	public String generateToken(User user) {
		try {
			Algorithm algorithm = Algorithm.HMAC256(secret);
			return JWT.create()
					.withIssuer("course-api") // Nome da aplicação
					.withSubject(user.getEmail()) // Identificador do usuário
					.withExpiresAt(genExpirationDate()) // Tempo de expiração
					.withClaim("role", user.getRole().getSecurityName()) // Role para o Front
					.sign(algorithm);
		} catch (JWTCreationException exception) {
			throw new RuntimeException("Erro ao gerar token", exception);
		}
	}

	public String validateToken(String token) {
		try {
			Algorithm algorithm = Algorithm.HMAC256(secret);
			return JWT.require(algorithm)
					.withIssuer("course-api")
					.build()
					.verify(token)
					.getSubject(); // Retorna o email se o token for válido
		} catch (JWTVerificationException exception) {
			return ""; // Token inválido ou expirado
		}
	}

	private Instant genExpirationDate() {
		// Token válido por 2 horas
		return LocalDateTime.now().plusHours(24).toInstant(ZoneOffset.of("-03:00"));
	}
}
