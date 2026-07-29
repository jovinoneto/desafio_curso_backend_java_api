package br.com.usatec.course_api.startup;

import br.com.usatec.course_api.modules.user.service.UserSupInitializationUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SupportInitializer implements CommandLineRunner {

	private final UserSupInitializationUseCase userSupInitializationUseCase;

	@Override
	public void run(String... args) throws Exception {
		userSupInitializationUseCase.createSupUserIfNotExist();
	}
}
