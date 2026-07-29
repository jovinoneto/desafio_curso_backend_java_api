package br.com.usatec.course_api.modules.auth;

import org.springframework.security.core.annotation.AuthenticationPrincipal;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.PARAMETER}) // Indica uso em parâmetros de métodos
@Retention(RetentionPolicy.RUNTIME) // Precisa estar disponível em tempo de execução
@AuthenticationPrincipal(expression = "user") // Extrai o campo 'user' do CustomUserDetails
public @interface CurrentUser {
}
