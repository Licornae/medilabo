package com.medilabo.assessment;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"gateway.security.username=test-user",
		"gateway.security.password=test-password",
		"app.security.username=test-user",
		"app.security.password=test-password"
})
class AssessmentServiceApplicationTests {

	@Test
	void contextLoads() {
	}

}
