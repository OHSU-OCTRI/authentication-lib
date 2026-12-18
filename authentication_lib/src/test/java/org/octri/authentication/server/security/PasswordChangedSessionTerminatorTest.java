package org.octri.authentication.server.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.octri.authentication.server.security.entity.User;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;

public class PasswordChangedSessionTerminatorTest {

	private SessionRegistry sessionRegistry;
	private PasswordChangedSessionTerminator terminator;
	private User user;

	@BeforeEach
	public void beforeEach() {
		sessionRegistry = new SessionRegistryImpl();
		terminator = new PasswordChangedSessionTerminator(sessionRegistry);
		user = buildUser(1L, "foo");
	}

	@Test
	public void expiresAllSessionsForUser() {
		sessionRegistry.registerNewSession("session-1", principal(user));
		sessionRegistry.registerNewSession("session-2", principal(user));

		terminator.onPasswordChanged(new PasswordChangedEvent(user, PasswordChangedEvent.Reason.CHANGED));

		assertTrue(sessionRegistry.getSessionInformation("session-1").isExpired(), "First session should be expired");
		assertTrue(sessionRegistry.getSessionInformation("session-2").isExpired(), "Second session should be expired");
	}

	@Test
	public void doesNotExpireOtherUsersSessions() {
		User otherUser = buildUser(2L, "bar");
		sessionRegistry.registerNewSession("session-1", principal(user));
		sessionRegistry.registerNewSession("other-session", principal(otherUser));

		terminator.onPasswordChanged(new PasswordChangedEvent(user, PasswordChangedEvent.Reason.RESET));

		assertTrue(sessionRegistry.getSessionInformation("session-1").isExpired(), "User's session should be expired");
		assertFalse(sessionRegistry.getSessionInformation("other-session").isExpired(),
				"Other user's session should not be expired");
	}

	@Test
	public void doesNotExpirePreservedSession() {
		sessionRegistry.registerNewSession("current-session", principal(user));
		sessionRegistry.registerNewSession("other-session", principal(user));

		terminator.onPasswordChanged(
				new PasswordChangedEvent(user, PasswordChangedEvent.Reason.CHANGED, "current-session"));

		assertFalse(sessionRegistry.getSessionInformation("current-session").isExpired(),
				"Preserved session should not be expired");
		assertTrue(sessionRegistry.getSessionInformation("other-session").isExpired(),
				"User's other session should be expired");
	}

	@Test
	public void handlesUserWithNoSessions() {
		terminator.onPasswordChanged(new PasswordChangedEvent(user, PasswordChangedEvent.Reason.ADMIN_GENERATED));

		List<SessionInformation> sessions = sessionRegistry.getAllSessions(principal(user), true);
		assertTrue(sessions.isEmpty(), "No sessions should exist");
	}

	private User buildUser(Long id, String username) {
		User newUser = new User();
		newUser.setId(id);
		newUser.setUsername(username);
		newUser.setPassword("password");
		return newUser;
	}

	private AuthenticationUserDetails principal(User principalUser) {
		return new AuthenticationUserDetails(principalUser, List.of());
	}

}
