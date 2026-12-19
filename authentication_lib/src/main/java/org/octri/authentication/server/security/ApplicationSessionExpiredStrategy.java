package org.octri.authentication.server.security;

import java.io.IOException;
import java.util.Set;

import org.springframework.http.MediaType;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.RedirectStrategy;
import org.springframework.security.web.session.SessionInformationExpiredEvent;
import org.springframework.security.web.session.SessionInformationExpiredStrategy;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;

import jakarta.servlet.http.HttpServletResponse;

/**
 * Handles requests made with a session that has been expired, e.g. after the user's password changed. Requests that
 * accept JSON receive a 401 Unauthorized status. All other requests are redirected to the session expired URL.
 */
public class ApplicationSessionExpiredStrategy implements SessionInformationExpiredStrategy {

	private final String sessionExpiredUrl;

	private final MediaTypeRequestMatcher jsonRequestMatcher;

	private final RedirectStrategy redirectStrategy = new DefaultRedirectStrategy();

	/**
	 * Creates a strategy that redirects non-JSON requests to the given URL.
	 *
	 * @param sessionExpiredUrl
	 *            the URL to redirect to
	 */
	public ApplicationSessionExpiredStrategy(String sessionExpiredUrl) {
		this.sessionExpiredUrl = sessionExpiredUrl;
		this.jsonRequestMatcher = new MediaTypeRequestMatcher(MediaType.APPLICATION_JSON);
		// Without this, browser requests that accept */* would be treated as JSON requests
		this.jsonRequestMatcher.setIgnoredMediaTypes(Set.of(MediaType.ALL));
	}

	@Override
	public void onExpiredSessionDetected(SessionInformationExpiredEvent event) throws IOException {
		if (jsonRequestMatcher.matches(event.getRequest())) {
			event.getResponse().sendError(HttpServletResponse.SC_UNAUTHORIZED);
		} else {
			redirectStrategy.sendRedirect(event.getRequest(), event.getResponse(), sessionExpiredUrl);
		}
	}

}
