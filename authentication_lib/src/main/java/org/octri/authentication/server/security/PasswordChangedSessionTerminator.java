package org.octri.authentication.server.security;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.context.event.EventListener;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

/**
 * Expires a user's sessions when their password changes, except the session named by
 * {@link PasswordChangedEvent#preservedSessionId()}, if any.
 *
 * Expired sessions are logged out on their next request by the
 * {@link org.springframework.security.web.session.ConcurrentSessionFilter}, which is added to the filter chain by
 * {@link org.octri.authentication.DefaultSecurityConfigurer#configureSessionManagementWithDefaults}.
 */
@Component
public class PasswordChangedSessionTerminator {

	private static final Log log = LogFactory.getLog(PasswordChangedSessionTerminator.class);

	private final SessionRegistry sessionRegistry;

	public PasswordChangedSessionTerminator(SessionRegistry sessionRegistry) {
		this.sessionRegistry = sessionRegistry;
	}

	/**
	 * Expires the sessions of the user whose password changed.
	 *
	 * @param event
	 *            the password changed event
	 */
	@EventListener
	public void onPasswordChanged(PasswordChangedEvent event) {
		String username = event.user().getUsername();
		int expiredCount = 0;

		// The event carries the User entity rather than a principal, so registered principals are matched by username.
		for (Object principal : sessionRegistry.getAllPrincipals()) {
			if (principal instanceof UserDetails userDetails && username.equalsIgnoreCase(userDetails.getUsername())) {
				for (SessionInformation session : sessionRegistry.getAllSessions(principal, false)) {
					if (session.getSessionId().equals(event.preservedSessionId())) {
						continue;
					}
					session.expireNow();
					expiredCount++;
				}
			}
		}

		log.info("Expired " + expiredCount + " session(s) for user " + username + " after password "
				+ event.reason().toString().toLowerCase());
	}

}
