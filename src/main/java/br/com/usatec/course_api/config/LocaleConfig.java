package br.com.usatec.course_api.config;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;

@Configuration
public class LocaleConfig {

	@Bean
	public MessageSource messageSource() {
		ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
		// Define o nome base dos arquivos (e.g., messages.properties, messages_pt.properties, etc.)
		messageSource.setBasename("classpath:messages");
		messageSource.setDefaultEncoding("UTF-8"); // Garante o encoding correto
		// Se não achar a chave, mostra a própria chave em vez de dar erro 500
		messageSource.setUseCodeAsDefaultMessage(true);
		return messageSource;
	}
}
