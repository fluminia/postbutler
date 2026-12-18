package io.github.fluminia.postbutler;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"postbutler.mailbox.host=localhost",
		"postbutler.mailbox.username=test",
		"postbutler.mailbox.password=test"
})
class PostbutlerApplicationTests {

	@Test
	void contextLoads() {
	}

}
