package org.octri.authentication.server.security;

import org.octri.authentication.server.security.entity.User;

/**
 * Application event published after a user's password has been changed and saved.
 *
 * @param user
 *            the user whose password changed
 * @param reason
 *            how the password was changed
 * @param preservedSessionId
 *            ID of a session that should not be ended, or null to end all of the user's sessions
 * @see PasswordChangedSessionTerminator
 */
public record PasswordChangedEvent(User user, Reason reason, String preservedSessionId) {

	/**
	 * Creates an event that ends all of the user's sessions.
	 *
	 * @param user
	 *            the user whose password changed
	 * @param reason
	 *            how the password was changed
	 */
	public PasswordChangedEvent(User user, Reason reason) {
		this(user, reason, null);
	}

	/**
	 * How a password was changed.
	 */
	public enum Reason {
		/**
		 * The user changed their password.
		 */
		CHANGED,

		/**
		 * The user reset their password using a password reset token.
		 */
		RESET,

		/**
		 * An administrator generated a temporary password for the user.
		 */
		ADMIN_GENERATED
	}

}
