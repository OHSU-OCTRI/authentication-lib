package org.octri.authentication.server.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.anonymous;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.tuple.ImmutablePair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.octri.authentication.server.security.AuthenticationUserDetails;
import org.octri.authentication.server.security.entity.PasswordResetToken;
import org.octri.authentication.server.security.entity.User;
import org.octri.authentication.server.security.exception.UserManagementException;
import org.octri.authentication.server.security.password.Messages;
import org.octri.authentication.server.security.service.EmailNotificationService;
import org.octri.authentication.server.security.service.PasswordGeneratorService;
import org.octri.authentication.server.security.service.PasswordResetTokenService;
import org.octri.authentication.server.security.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import jakarta.servlet.ServletException;

@WebMvcTest
public class UserPasswordControllerTest {

	private static final String UPDATE_ROUTE = "/user/password/update";
	private static final String EXPIRED_ROUTE = "/user/password/expired";
	private static final String RESET_ROUTE = "/user/password/reset";
	private static final String RESET_TOKEN = "valid-token";
	private static final String FORM_VIEW = "user/password/form";
	private static final long USER_ID = 42L;
	private static final String USERNAME = "testuser";

	/**
	 * Loads only the controller under test. The library's DefaultSecurityConfigurer has too many dependencies to load
	 * here, so this enables method security and permits all requests at the filter level, leaving access control to
	 * the controller's @PreAuthorize annotations.
	 */
	@Configuration
	@EnableMethodSecurity
	@Import(UserPasswordController.class)
	static class TestConfig {

		@Bean
		SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
			http.authorizeHttpRequests(authorize -> authorize.anyRequest().permitAll());
			return http.build();
		}
	}

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private UserService userService;

	@MockitoBean
	private PasswordResetTokenService passwordResetTokenService;

	@MockitoBean
	private EmailNotificationService emailNotificationService;

	@MockitoBean
	private PasswordGeneratorService passwordGeneratorService;

	private User user;
	private AuthenticationUserDetails principal;

	@BeforeEach
	public void setUp() {
		user = new User();
		user.setId(USER_ID);
		user.setUsername(USERNAME);
		principal = new AuthenticationUserDetails(user, List.of(new SimpleGrantedAuthority("ROLE_USER")));

		when(userService.find(USER_ID)).thenReturn(user);
		when(userService.findByLoginIdentifier(USERNAME)).thenReturn(user);
		when(userService.canResetPassword(user)).thenReturn(true);
		stubResetToken(RESET_TOKEN, futureDate());
	}

	private MockHttpServletRequestBuilder updatePasswordPost() {
		return post(UPDATE_ROUTE)
				.param("currentPassword", "oldPassword")
				.param("newPassword", "newPassword")
				.param("confirmPassword", "newPassword");
	}

	private MockHttpServletRequestBuilder changeExpiredPasswordPost() {
		return post(EXPIRED_ROUTE)
				.sessionAttr("lastUsername", USERNAME)
				.param("currentPassword", "oldPassword")
				.param("newPassword", "newPassword")
				.param("confirmPassword", "newPassword");
	}

	private MockHttpServletRequestBuilder resetPasswordPost(String token) {
		return post(RESET_ROUTE)
				.param("token", token)
				.param("newPassword", "newPassword")
				.param("confirmPassword", "newPassword");
	}

	@Test
	public void testGetExpiredPasswordFormLoggedInForbidden() throws Exception {
		mockMvc.perform(get(EXPIRED_ROUTE).sessionAttr("lastUsername", USERNAME).with(user(principal)))
				.andExpect(status().isForbidden());
	}

	@Test
	public void testGetExpiredPasswordForm() throws Exception {
		mockMvc.perform(get(EXPIRED_ROUTE).sessionAttr("lastUsername", USERNAME).with(anonymous()))
				.andExpect(status().isOk())
				.andExpect(view().name(FORM_VIEW))
				.andExpect(model().attribute("user", user))
				.andExpect(model().attribute("formTitle", Messages.TITLE_CHANGE_PASSWORD))
				.andExpect(model().attribute("formRoute", EXPIRED_ROUTE));
	}

	@Test
	public void testGetExpiredPasswordFormNoUsernameInSession() {
		ServletException ex = assertThrows(ServletException.class,
				() -> mockMvc.perform(get(EXPIRED_ROUTE).with(anonymous())));
		assertInstanceOf(IllegalArgumentException.class, ex.getCause());
		assertEquals(Messages.COULD_NOT_FIND_USERNAME_IN_SESSION, ex.getCause().getMessage());
	}

	@Test
	public void testGetExpiredPasswordFormUnknownUser() {
		ServletException ex = assertThrows(ServletException.class,
				() -> mockMvc.perform(get(EXPIRED_ROUTE).sessionAttr("lastUsername", "nobody").with(anonymous())));
		assertInstanceOf(IllegalArgumentException.class, ex.getCause());
		assertEquals(Messages.COULD_NOT_FIND_AN_EXISTING_USER, ex.getCause().getMessage());
	}

	@Test
	public void testPostExpiredPasswordChangeLoggedInForbidden() throws Exception {
		mockMvc.perform(changeExpiredPasswordPost().with(user(principal)).with(csrf()))
				.andExpect(status().isForbidden());

		verify(userService, never()).changePassword(any(), anyString(), anyString(), anyString(), anyMap());
	}

	@Test
	public void testPostExpiredPasswordChangeWithoutCsrfForbidden() throws Exception {
		mockMvc.perform(changeExpiredPasswordPost().with(anonymous()))
				.andExpect(status().isForbidden());

		verify(userService, never()).changePassword(any(), anyString(), anyString(), anyString(), anyMap());
	}

	@Test
	public void testPostExpiredPasswordChangeSuccess() throws Exception {
		when(userService.changePassword(eq(user), eq("oldPassword"), eq("newPassword"), eq("newPassword"),
				anyMap())).thenReturn(ImmutablePair.of(user, List.of()));

		mockMvc.perform(changeExpiredPasswordPost().with(anonymous()).with(csrf()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/login"))
				.andExpect(flash().attribute("passwordChanged", true));

		verify(userService).changePassword(eq(user), eq("oldPassword"), eq("newPassword"), eq("newPassword"),
				anyMap());
	}

	@Test
	public void testPostExpiredPasswordChangeValidationErrors() throws Exception {
		List<String> errors = List.of(Messages.CURRENT_PASSWORD_INCORRECT);
		when(userService.changePassword(any(), anyString(), anyString(), anyString(), anyMap()))
				.thenReturn(ImmutablePair.of(user, errors));

		mockMvc.perform(changeExpiredPasswordPost().with(anonymous()).with(csrf()))
				.andExpect(status().isOk())
				.andExpect(view().name(FORM_VIEW))
				.andExpect(model().attribute("user", user))
				.andExpect(model().attribute("formRoute", EXPIRED_ROUTE))
				.andExpect(model().attribute("errorMessages", errors))
				.andExpect(model().attribute("currentPasswordIncorrect", true))
				.andExpect(model().attribute("passwordValidationError", true));
	}

	@Test
	public void testPostExpiredPasswordChangeUserManagementException() throws Exception {
		when(userService.changePassword(any(), anyString(), anyString(), anyString(), anyMap()))
				.thenThrow(new UserManagementException("Could not save user"));

		mockMvc.perform(changeExpiredPasswordPost().with(anonymous()).with(csrf()))
				.andExpect(status().isOk())
				.andExpect(view().name(FORM_VIEW))
				.andExpect(model().attribute("errorMessage", "Could not save user"));
	}

	@Test
	public void testPostExpiredPasswordChangeUnexpectedException() throws Exception {
		when(userService.changePassword(any(), anyString(), anyString(), anyString(), anyMap()))
				.thenThrow(new IllegalStateException("boom"));

		mockMvc.perform(changeExpiredPasswordPost().with(anonymous()).with(csrf()))
				.andExpect(status().isOk())
				.andExpect(view().name(FORM_VIEW))
				.andExpect(model().attribute("errorMessage", Messages.DEFAULT_ERROR_MESSAGE));
	}

	private void stubResetToken(String tokenValue, Date expiryDate) {
		PasswordResetToken token = new PasswordResetToken();
		token.setToken(tokenValue);
		token.setUser(user);
		token.setExpiryDate(expiryDate);
		when(passwordResetTokenService.findByToken(tokenValue)).thenReturn(token);
	}

	private void verifyResetNotAttempted() throws Exception {
		verify(userService, never()).resetPassword(any(), anyString(), anyString(), anyString(), anyMap());
		verify(emailNotificationService, never()).sendPasswordResetEmailConfirmation(anyString(), any());
	}

	@Test
	public void testGetResetFormLoggedInForbidden() throws Exception {
		mockMvc.perform(get(RESET_ROUTE).param("token", RESET_TOKEN).with(user(principal)))
				.andExpect(status().isForbidden());
	}

	@Test
	public void testGetResetForm() throws Exception {
		mockMvc.perform(get(RESET_ROUTE).param("token", RESET_TOKEN).with(anonymous()))
				.andExpect(status().isOk())
				.andExpect(view().name(FORM_VIEW))
				.andExpect(model().attribute("user", user))
				.andExpect(model().attribute("token", RESET_TOKEN))
				.andExpect(model().attribute("formTitle", Messages.TITLE_RESET_PASSWORD))
				.andExpect(model().attribute("formRoute", RESET_ROUTE))
				.andExpect(model().attributeDoesNotExist("errorMessage"));
	}

	@Test
	public void testGetResetFormMissingToken() throws Exception {
		mockMvc.perform(get(RESET_ROUTE).with(anonymous()))
				.andExpect(status().isBadRequest());
	}

	@Test
	public void testGetResetFormUnknownToken() throws Exception {
		mockMvc.perform(get(RESET_ROUTE).param("token", "unknown").with(anonymous()))
				.andExpect(status().isOk())
				.andExpect(view().name(FORM_VIEW))
				.andExpect(model().attribute("errorMessage", Messages.INVALID_PASSWORD_RESET))
				.andExpect(model().attributeDoesNotExist("user"));
	}

	@Test
	public void testGetResetFormExpiredToken() throws Exception {
		stubResetToken("expired", pastDate());

		mockMvc.perform(get(RESET_ROUTE).param("token", "expired").with(anonymous()))
				.andExpect(status().isOk())
				.andExpect(view().name(FORM_VIEW))
				.andExpect(model().attribute("errorMessage", Messages.INVALID_PASSWORD_RESET))
				.andExpect(model().attributeDoesNotExist("user"));
	}

	@Test
	public void testGetResetFormPasswordResetNotAllowed() throws Exception {
		when(userService.canResetPassword(user)).thenReturn(false);

		mockMvc.perform(get(RESET_ROUTE).param("token", RESET_TOKEN).with(anonymous()))
				.andExpect(status().isOk())
				.andExpect(view().name(FORM_VIEW))
				.andExpect(model().attribute("errorMessage", Messages.INVALID_PASSWORD_RESET))
				.andExpect(model().attributeDoesNotExist("user"));
	}

	@Test
	public void testPostResetLoggedInForbidden() throws Exception {
		mockMvc.perform(resetPasswordPost(RESET_TOKEN).with(user(principal)).with(csrf()))
				.andExpect(status().isForbidden());

		verifyResetNotAttempted();
	}

	@Test
	public void testPostResetWithoutCsrfForbidden() throws Exception {
		mockMvc.perform(resetPasswordPost(RESET_TOKEN).with(anonymous()))
				.andExpect(status().isForbidden());

		verifyResetNotAttempted();
	}

	@Test
	public void testPostResetUnknownToken() throws Exception {
		mockMvc.perform(resetPasswordPost("unknown").with(anonymous()).with(csrf()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/login?error=true"));

		verifyResetNotAttempted();
	}

	@Test
	public void testPostResetExpiredToken() throws Exception {
		stubResetToken("expired", pastDate());

		mockMvc.perform(resetPasswordPost("expired").with(anonymous()).with(csrf()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/login?error=true"));

		verifyResetNotAttempted();
	}

	@Test
	public void testPostResetPasswordResetNotAllowed() throws Exception {
		when(userService.canResetPassword(user)).thenReturn(false);

		mockMvc.perform(resetPasswordPost(RESET_TOKEN).with(anonymous()).with(csrf()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/login?error=true"));

		verifyResetNotAttempted();
	}

	@Test
	public void testPostResetSuccess() throws Exception {
		when(userService.resetPassword(eq(user), eq("newPassword"), eq("newPassword"), eq(RESET_TOKEN), anyMap()))
				.thenReturn(ImmutablePair.of(user, List.of()));

		mockMvc.perform(resetPasswordPost(RESET_TOKEN).with(anonymous()).with(csrf()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/login"))
				.andExpect(flash().attribute("passwordReset", true));

		verify(userService).resetPassword(eq(user), eq("newPassword"), eq("newPassword"), eq(RESET_TOKEN),
				anyMap());
		verify(emailNotificationService).sendPasswordResetEmailConfirmation(eq(RESET_TOKEN), any());
	}

	@Test
	public void testPostResetValidationErrors() throws Exception {
		List<String> errors = List.of("Password is too short.");
		when(userService.resetPassword(any(), anyString(), anyString(), anyString(), anyMap()))
				.thenReturn(ImmutablePair.of(user, errors));

		mockMvc.perform(resetPasswordPost(RESET_TOKEN).with(anonymous()).with(csrf()))
				.andExpect(status().isOk())
				.andExpect(view().name(FORM_VIEW))
				.andExpect(model().attribute("user", user))
				.andExpect(model().attribute("token", RESET_TOKEN))
				.andExpect(model().attribute("formRoute", RESET_ROUTE))
				.andExpect(model().attribute("errorMessages", errors))
				.andExpect(model().attribute("passwordValidationError", true));

		verify(emailNotificationService, never()).sendPasswordResetEmailConfirmation(anyString(), any());
	}

	@Test
	public void testPostResetUserManagementException() throws Exception {
		when(userService.resetPassword(any(), anyString(), anyString(), anyString(), anyMap()))
				.thenThrow(new UserManagementException("Could not save user"));

		mockMvc.perform(resetPasswordPost(RESET_TOKEN).with(anonymous()).with(csrf()))
				.andExpect(status().isOk())
				.andExpect(view().name(FORM_VIEW))
				.andExpect(model().attribute("errorMessage", "Could not save user"));

		verify(emailNotificationService, never()).sendPasswordResetEmailConfirmation(anyString(), any());
	}

	@Test
	public void testPostResetUnexpectedException() throws Exception {
		when(userService.resetPassword(any(), anyString(), anyString(), anyString(), anyMap()))
				.thenThrow(new IllegalStateException("boom"));

		mockMvc.perform(resetPasswordPost(RESET_TOKEN).with(anonymous()).with(csrf()))
				.andExpect(status().isOk())
				.andExpect(view().name(FORM_VIEW))
				.andExpect(model().attribute("errorMessage", Messages.DEFAULT_ERROR_MESSAGE));

		verify(emailNotificationService, never()).sendPasswordResetEmailConfirmation(anyString(), any());
	}

	private static Date futureDate() {
		return Date.from(Instant.now().plus(Duration.ofMinutes(30)));
	}

	private static Date pastDate() {
		return Date.from(Instant.now().minus(Duration.ofMinutes(30)));
	}

	@Test
	public void testGetUpdateFormAnonymousForbidden() throws Exception {
		mockMvc.perform(get(UPDATE_ROUTE).with(anonymous()))
				.andExpect(status().isForbidden());
	}

	@Test
	public void testGetUpdateForm() throws Exception {
		mockMvc.perform(get(UPDATE_ROUTE).with(user(principal)))
				.andExpect(status().isOk())
				.andExpect(view().name(FORM_VIEW))
				.andExpect(model().attribute("user", user))
				.andExpect(model().attribute("formTitle", Messages.TITLE_CHANGE_PASSWORD))
				.andExpect(model().attribute("formRoute", UPDATE_ROUTE))
				.andExpect(model().attributeDoesNotExist("errorMessage"));
	}

	@Test
	public void testGetUpdateFormPasswordChangeNotAllowed() throws Exception {
		when(userService.canResetPassword(user)).thenReturn(false);

		mockMvc.perform(get(UPDATE_ROUTE).with(user(principal)))
				.andExpect(status().isOk())
				.andExpect(view().name(FORM_VIEW))
				.andExpect(model().attribute("errorMessage", UserPasswordController.CANNOT_CHANGE_PASSWORD_MESSAGE))
				.andExpect(model().attributeDoesNotExist("user"));
	}

	@Test
	public void testPostUpdateAnonymousForbidden() throws Exception {
		mockMvc.perform(updatePasswordPost().with(anonymous()).with(csrf()))
				.andExpect(status().isForbidden());

		verify(userService, never()).changeOwnPassword(any(), anyString(), anyString(), anyString(), anyString());
	}

	@Test
	public void testPostUpdateWithoutCsrfForbidden() throws Exception {
		mockMvc.perform(updatePasswordPost().with(user(principal)))
				.andExpect(status().isForbidden());

		verify(userService, never()).changeOwnPassword(any(), anyString(), anyString(), anyString(), anyString());
	}

	@Test
	public void testPostUpdateSuccess() throws Exception {
		MockHttpSession session = new MockHttpSession();
		when(userService.changeOwnPassword(user, "oldPassword", "newPassword", "newPassword", session.getId()))
				.thenReturn(ImmutablePair.of(user, List.of()));

		mockMvc.perform(updatePasswordPost().session(session).with(user(principal)).with(csrf()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/"))
				.andExpect(flash().attribute("successMessage", UserPasswordController.PASSWORD_UPDATED_MESSAGE));

		verify(userService).changeOwnPassword(user, "oldPassword", "newPassword", "newPassword", session.getId());
	}

	@Test
	public void testPostUpdateValidationErrors() throws Exception {
		List<String> errors = List.of(Messages.CURRENT_PASSWORD_INCORRECT);
		when(userService.changeOwnPassword(any(), anyString(), anyString(), anyString(), anyString()))
				.thenReturn(ImmutablePair.of(user, errors));

		mockMvc.perform(updatePasswordPost().with(user(principal)).with(csrf()))
				.andExpect(status().isOk())
				.andExpect(view().name(FORM_VIEW))
				.andExpect(model().attribute("user", user))
				.andExpect(model().attribute("errorMessages", errors))
				.andExpect(model().attribute("currentPasswordIncorrect", true))
				.andExpect(model().attribute("passwordValidationError", true));
	}

	@Test
	public void testPostUpdateUserManagementException() throws Exception {
		when(userService.changeOwnPassword(any(), anyString(), anyString(), anyString(), anyString()))
				.thenThrow(new UserManagementException("Could not save user"));

		mockMvc.perform(updatePasswordPost().with(user(principal)).with(csrf()))
				.andExpect(status().isOk())
				.andExpect(view().name(FORM_VIEW))
				.andExpect(model().attribute("errorMessage", "Could not save user"));
	}

	@Test
	public void testPostUpdateUnexpectedException() throws Exception {
		when(userService.changeOwnPassword(any(), anyString(), anyString(), anyString(), anyString()))
				.thenThrow(new IllegalStateException("boom"));

		mockMvc.perform(updatePasswordPost().with(user(principal)).with(csrf()))
				.andExpect(status().isOk())
				.andExpect(view().name(FORM_VIEW))
				.andExpect(model().attribute("errorMessage", Messages.DEFAULT_ERROR_MESSAGE));
	}

	@Test
	public void testPostUpdatePasswordChangeNotAllowed() throws Exception {
		when(userService.canResetPassword(user)).thenReturn(false);

		mockMvc.perform(updatePasswordPost().with(user(principal)).with(csrf()))
				.andExpect(status().isOk())
				.andExpect(view().name(FORM_VIEW))
				.andExpect(model().attribute("errorMessage", UserPasswordController.CANNOT_CHANGE_PASSWORD_MESSAGE))
				.andExpect(model().attributeDoesNotExist("user"));

		verify(userService, never()).changeOwnPassword(any(), anyString(), anyString(), anyString(), anyString());
	}
}
