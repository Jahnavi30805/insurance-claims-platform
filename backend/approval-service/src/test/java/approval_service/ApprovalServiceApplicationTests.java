package approval_service;

import com.insurance.approval.ApprovalServiceApplication;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ContextConfiguration(classes = ApprovalServiceApplication.class)
class ApprovalServiceApplicationTests {

	@DynamicPropertySource
	static void jwtProperties(DynamicPropertyRegistry registry) {
		JwtTestSupport.registerProperties(registry);
	}

	@Test
	void contextLoads() {
	}

}
