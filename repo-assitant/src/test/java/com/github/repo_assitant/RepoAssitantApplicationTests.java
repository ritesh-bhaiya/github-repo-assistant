package com.github.repo_assitant;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.github.repo_assitant.services.UserService;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:repoassistant;DB_CLOSE_DELAY=-1",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.ai.openai.api-key=test-only",
		"app.frontend-url=http://localhost:3000",
		"spring.security.oauth2.client.registration.github.client-id=test-client",
		"spring.security.oauth2.client.registration.github.client-secret=test-secret",
		"spring.security.oauth2.client.registration.github.authorization-grant-type=authorization_code",
		"spring.security.oauth2.client.registration.github.redirect-uri={baseUrl}/login/oauth2/code/{registrationId}",
		"spring.security.oauth2.client.registration.github.scope=read:user,user:email"
})
class RepoAssitantApplicationTests {

	@MockitoBean
	private UserService userService;

	@Test
	void contextLoads() {
	}

}
