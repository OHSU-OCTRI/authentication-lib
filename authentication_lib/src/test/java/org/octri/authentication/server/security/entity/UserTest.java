package org.octri.authentication.server.security.entity;

import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

public class UserTest {

	@Test
	public void testToStringExcludesPassword() {
		String passwordHash = "$2a$10$abcdefghijklmnopqrstuuABCDEFGHIJKLMNOPQRSTUVWXYZ012";
		User user = new User();
		user.setUsername("jdoe");
		user.setFirstName("Jane");
		user.setLastName("Doe");
		user.setEmail("jdoe@example.com");
		user.setPassword(passwordHash);

		assertFalse(user.toString().contains(passwordHash), "toString() must not include the password hash");
	}

}
