package org.octri.authentication.server.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Date;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.web.session.SessionInformationExpiredEvent;

import jakarta.servlet.http.HttpServletResponse;

public class ApplicationSessionExpiredStrategyTest {

	private static final String EXPIRED_URL = "/login?expired";

	private final ApplicationSessionExpiredStrategy strategy = new ApplicationSessionExpiredStrategy(EXPIRED_URL);

	@Test
	public void browserRequestIsRedirected() throws Exception {
		MockHttpServletResponse response = handle("text/html,application/xhtml+xml,*/*;q=0.8");
		assertEquals("/app" + EXPIRED_URL, response.getRedirectedUrl());
	}

	@Test
	public void requestAcceptingAnythingIsRedirected() throws Exception {
		MockHttpServletResponse response = handle("*/*");
		assertEquals("/app" + EXPIRED_URL, response.getRedirectedUrl());
	}

	@Test
	public void jsonRequestReceivesUnauthorized() throws Exception {
		MockHttpServletResponse response = handle("application/json");
		assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertNull(response.getRedirectedUrl(), "JSON requests should not be redirected");
	}

	private MockHttpServletResponse handle(String accept) throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest("GET", "/app/some/page");
		request.setContextPath("/app");
		request.addHeader("Accept", accept);
		MockHttpServletResponse response = new MockHttpServletResponse();
		SessionInformation info = new SessionInformation("principal", "session-1", new Date());
		strategy.onExpiredSessionDetected(
				new SessionInformationExpiredEvent(info, request, response, new MockFilterChain()));
		return response;
	}

}
