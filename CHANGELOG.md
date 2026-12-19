# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- End all of a user's sessions when their password is changed, reset, or replaced with an administrator-generated temporary password (AUTHLIB-183)
- `octri.authentication.routes.session-expired-url` property controlling where users are redirected after their session is ended (AUTHLIB-183)
- Logged-in table-based users can change their own password at `/user/password/update`, linked from the navbar. Their current session is kept and their other sessions are ended (AUTHLIB-183)
- `MethodSecurityExpressions.LOGGED_IN` expression (AUTHLIB-183)

### Changed

- **Breaking**: `UserService` constructor requires an `ApplicationEventPublisher`. See [UPGRADING.md](./UPGRADING.md) for details. (AUTHLIB-183)
- **Breaking**: Rename route to change expired table-based passwords from `/user/password/change` to `/user/password/expired` for clarity. See [UPGRADING.md](./UPGRADING.md) for details. (AUTHLIB-182)

## [5.0.1] - 2026-12-15

### Changed

- Use `SecureRandom` to generate random passwords (AUTHLIB-183)

### Removed

- Never log password hashes (AUTHLIB-183)
- Truncate session IDs before logging to mitigate session hijacking (AUTHLIB-183)

### Dependencies

- Upgrade messaging-lib dependency from 1.0.0 to 1.0.1 (CIS-3968)

## [5.0.0] - 2026-11-03

### Changed

- Upgrades from Java 17 to 21 (CIS-3898)

### Dependencies

- Upgrades from spring-boot-starter-parent 3.5.16 to 4.0.8 (CIS-3898)
- Bumps common-lib from 2.1.3 to 3.0.1 (CIS-3898)
- Bumps messaging-lib from 0.2.3 to 1.0.0 (CIS-3898)

## [4.4.0] - 2026-10-01

### Added

- Add polling to unlock accounts after a configurable cooldown period (AUTHLIB-180)
- Email domain validation for LDAP accounts (AUTHLIB-178)
- Allow login by email address in addition to username. See [`UPGRADING.md`](./UPGRADING.md) for details. (AUTHLIB-179)

### Changed

- Extract custom LDAP domain validation class for consistency with other validation (AUTHLIB-178)

### Fixed

- Fix error instantiating `ValidLdapEmailDomainValidator` when updating `User` entities in authentication success/failure handlers (AUTHLIB-181)

## [4.3.0] - 2026-09-16

### Added

- Add a view that displays login attempts during the last month. (COMPASS-333)
- Add the ability to view a user's recent login attempts from the user details / form page. (COMPASS-333)
- Add the next release to UPGRADING.md (CIS-3861)

### Changed

- Make account lookup by username and email address case insensitive. See [`UPGRADING.md`](./UPGRADING.md) for details. (COMPASS-333)
- Make locked account information more prominent on the user form. (COMPASS-333)

### Dependencies

- Bumps common_lib from 2.1.1 to 2.1.3. (CIS-3862)

## [4.2.2] - 2026-08-20

### Fixed

- Reset failed login counter when accounts are unlocked (AUTHLIB-175)

### Dependencies

- Bumps org.sonatype.central:central-publishing-maven-plugin from 0.10.0 to 0.11.0 (#85)

## [4.2.1] - 2026-07-29

### Changed

- Use shared GitHub Actions workflows (CIS-3773)
- Create a test build workflow to handle PRs (CIS-3773)

### Dependencies

- Bump org.passay:passay from 1.6.6 to 2.0.0
- Bumps org.springframework.boot:spring-boot-starter-parent from 3.5.14 to 3.5.15
- Bumps org.octri.messaging:messaging_lib from 0.2.1 to 0.2.2
- Bumps org.octri.common:common_lib from 2.1.0 to 2.1.1
- Bumps org.springframework.boot:spring-boot-starter-parent from 3.5.15 to 3.5.16
- Bumps org.octri.messaging:messaging_lib from 0.2.2 to 0.2.3

## [4.2.0] - 2026-05-29

### Added

- Add the ability to toggle password visibility. See [UPGRADING.md](./UPGRADING.md) for details. (AUTHLIB-173)

### Changed

- Add GitHub Actions workflow to automatically add Dependabot updates to CHANGELOG.md.

### Dependencies

- Bump softprops/action-gh-release from 2 to 3 #73
- Bump org.springframework.boot:spring-boot-starter-parent from 3.5.11 to 3.5.14 #76
- Bump common-lib from 2.0.1 to 2.1.0

## [4.1.1] - 2026-05-06

### Fixed

- Extract client IP address correctly when `X-Forwarded-For` header contains a list of IP addresses. (AUTHLIB-172)

## [4.1.0] - 2026-04-17

### Added

- Added a custom event handler to the session timeout modal JS to allow applications to trigger keepalive requests. (AUTHLIB-171)
- Added the ability to configure the debounce timeout of the `octri.keepalive` event. (AUTHLIB-171)

### Changed

- Upgrade to common-lib 2.0.1 (CIS-3679)

## [4.0.0] - 2026-03-17

### Changed

- Moved several front-end dependencies into the common-lib and updated WebJar name for DataTables (CIS-3626)

## [3.2.0] - 2026-02-19

### Added

- Added a hook for specifying logout path to the session-timeout-modal (AUTHLIB-167)

### Changed

- Remove `/actuator/prometheus` from default public routes. See [UPGRADING.md](./UPGRADING.md) for details. (AUTHLIB-169)
- Merge Dependabot PR to upgrade to messaging-lib 0.2.1
- Merge Dependabot PR to upgrade to central-publishing-maven-plugin 0.10.0
- Upgrade to Spring Boot 3.5.10

## [3.1.0] - 2025-11-24

### Added

- Provide an `ApplicationEventPublisher` if one is not already present (AUTHLIB-168).

### Changed

- Upgrade to messaging-lib 0.2.0 for email subject prefix support. (CIS-3351)
- Use the value of `octri.messaging.email.default-sender-address` property if `octri.authentication.account-message-email` is not set.
- Publish -SNAPSHOT releases to Maven Central. (CIS-3368)
- Merge Dependabot PR to upgrade to Spring Boot 3.5.7.
- Merge Dependabot PR to upgrade to common-lib 1.8.0
- Merge Dependabot PR to upgrade from actions/checkout@5 to actions/checkout@6

### Fixed

- Fix incorrect messaging-lib property name in default sender address fallback logic. (CIS-3351)

## [3.0.0] - 2025-09-29

### Added

- Add a note about messaging-lib configuration to CONFIGURATION_PROPERTIES.md (AUTHLIB-162)

### Changed

- Update URLs after transferring repository (AUTHLIB-162)
- **Breaking**: Refactor to derive entity classes from the common-lib `AbstractEntity`. Consuming applications must add [a migration to add new auditing properties](./setup/migrations/V20250924124000__add_auditing_to_entities.sql). See [UPGRADING.md](./UPGRADING.md) for details. (AUTHLIB-161)
- Refactor to use view utilities from common-lib. (AUTHLIB-161)
- Upgrade to central-publishing-maven-plugin 0.9.0
- Upgrade to Spring Boot 3.5

### Removed

- **Breaking**: Remove code and properties deprecated in version 2.3.0. See [UPGRADING.md](./UPGRADING.md) for details. (AUTHLIB-161)

## [2.3.0] - 2025-09-24

### Added

- Add `octri.authentication.account-message-email` to replace deprecated `spring.mail.from` property. (AUTHLIB-162)

### Changed

- Use a more descriptive deployment name when publishing to Maven Central.
- Document release process. (AUTHLIB-156)
- Deprecate classes replaced by common-lib alternatives. (AUTHLIB-161)
- Use messaging-lib to deliver password reset emails. (AUTHLIB-162)
- Deprecate email delivery properties. (AUTHLIB-162)

### Fixed

- Throw an exception when sending email when email is required but the user's address is blank (AUTHLIB-162)

## [2.2.1] - 2025-07-11

### Fixed

- Fix a bug in the expression used to detect when a tag is being built. (CIS-3194)

## [2.2.0] - 2025-07-11

### Added

- Add "sessionTimeoutSeconds" attribute to the default template advice. (CIS-1329)
- Add JavaScript to notify users when their session is about to expire. See [UPGRADING.md](UPGRADING.md) for detailed instructions on how to use this feature in your application. (CIS-1329)
- Add a template fragment with the required `<meta>` tags.
- Add dummy code to the Bootstrap 5 UI package to ensure that a Javadoc jar is built for Maven Central. (CIS-3194)

### Changed

- Enable Dependabot updates to Maven and GitHub Actions dependencies.
- Add POM metadata required for publishing to Maven Central. (CIS-3192)
- Enable building Javadoc and source jars and fix Javadoc issues. (CIS-3193)
- Upgrade to webjars-locator 0.52.
- Upgrade to jQuery 3.7.1.
- Upgrade to jQuery UI 1.14.1.
- Upgrade to Font Awesome 6.7.2.
- Upgrade to Bootstrap 5.3.7.
- Upgrade to prettytime 5.0.9.
- Upgrade to passay 1.6.6.
- Sign artifacts with GPG. (CIS-3191)
- Publish releases to Maven Central. (CIS-3194)

## [2.1.2] - 2024-12-20

### Fixed

- Limited table header styling to the user list. Fixes an issue where library styles were interfering with application table styles. (AUTHLIB-154)

## [2.1.1] - 2024-10-08

### Fixed

- Removed the default value for `server.servlet.session.cookie.max-age`, which was causing sessions to time out twenty minutes after login instead of after twenty minutes of inactivity. (AUTHLIB-151)

## [2.1.0] - 2024-10-03

### Added

- Added the ability to configure the user form's role selection UI, enabling applications to choose an input type that fits their permission model (radio buttons, checkboxes, or something custom). For backward compatibility with existing applications, this defaults to rendering a checkbox for each role. See [docs/USER_ROLE_CONFIGURATION.md](docs/USER_ROLE_CONFIGURATION.md) for details. (AUTHLIB-138)

### Fixed

- There is now front end validation to ensure that users have at least one role. (AUTHLIB-60)

## [2.0.0] - 2024-09-11

### Added

- Added the [`UserManagementCustomizer`](authentication_lib/src/main/java/org/octri/authentication/server/customizer/UserManagementCustomizer.java) interface, which provides hooks to modify behavior when user accounts are created or updated. See [docs/USER_MANAGEMENT_CUSTOMIZATION.md](./docs/USER_MANAGEMENT_CUSTOMIZATION.md) for details. (AUTHLIB-136)
- **Breaking**: Added a required property to the `User` entity that explicitly identifies the method used to authenticate the user. Consuming applications must add [a migration to add the field and backfill data for existing accounts](setup/migrations/V20240910090000__add_user_auth_type.sql). (AUTHLIB-73)

### Changed

- **Breaking**: Removed requirement for institution field on User. Consuming apps must add [a migration to remove the constraint](setup/migrations/V20240731121000__alter_user_optional_institution.sql) since the form will no longer validate. (AUTHLIB-57)
- **Breaking**: The following UserService methods have been moved to [`EmailNotificationService`](authentication_lib/src/main/java/org/octri/authentication/server/security/service/EmailNotificationService.java) and the method signature changed: sendPasswordResetTokenEmail, sendPasswordResetEmailConfirmation. For both methods, the dryRun parameter has been removed and replaced with the configuration property octri.authentication.email-dry-run.
- **Breaking**: Support for the Spring profile 'noemail' was removed and replaced with the configuration property octri.authentication.email-required. Applications relying on the profile should update their configuration accordingly.
- **Breaking**: The interface of `UserController` has changed to return `ModelAndView` objects instead of strings. This will break applications that extend this class. Applications that rely on extending `UserController` should update the affected methods to return a `ModelAndView` or implement a [`UserManagementCustomizer`](authentication_lib/src/main/java/org/octri/authentication/server/customizer/UserManagementCustomizer.java) instead. (AUTHLIB-136)
- Logic for the default user management workflow has been extracted from `UserController.java` and moved to the [`DefaultUserManagementCustomizer`](authentication_lib/src/main/java/org/octri/authentication/server/customizer/DefaultUserManagementCustomizer.java) class. See [docs/USER_MANAGEMENT_CUSTOMIZATION.md](docs/USER_MANAGEMENT_CUSTOMIZATION.md) for details. (AUTHLIB-136)
- **Breaking**: The user controller has been refactored to separate the logic for creating new users from the logic used to update existing users, with different URLs. Applications should update their templates to reflect the new URLs. The new user form has been relocated to `{{req.contextPath}}/admin/user/new`, and the edit form has been relocated to `{{req.contextPath}}/admin/user/{{id}}`. (AUTHLIB-146)
- **Breaking**: Support for Bootstrap 4 has been dropped. Applications should upgrade to`authentication_ui_bootstrap5` and update their templates for Bootstrap 5 or [override all of the AuthLib templates](docs/CONFIGURATION_PROPERTIES.md#template-configuration). (AUTHLIB-135)
- **Breaking**: Dropped redundant boolean flags for account and credential expiration from the user entity. Consuming applications must add [a migration to drop the columns and reconcile expiration dates](setup/migrations/V20240904110000__drop_redundant_user_metadata.sql). (AUTHLIB-143)

### Removed

- **Breaking**: The `PasswordResetToken` convenience constructors have been removed. Applications should construct a token and set its properties explicitly or use one of the methods in [`PasswordResetTokenService`](authentication_lib/src/main/java/org/octri/authentication/server/security/service/PasswordResetTokenService.java) to construct tokens instead.
- **Breaking**: The two-argument version of `PasswordResetTokenService.generatePasswordResetToken` that passes the token duration as an integer has been removed. Applications should use one of the other convenience methods of [`PasswordResetTokenService`](authentication_lib/src/main/java/org/octri/authentication/server/security/service/PasswordResetTokenService.java) to construct tokens instead.
- **Breaking**: The deprecated `User` convenience constructor has been removed. Applications should construct a User and set its properties explicitly.
- **Breaking**: Deprecated `User` entity methods have been removed. For a similar interface, use an instance of `AuthenticationUserDetails` instead.
  - `isAccountNonLocked`
  - `getAccountNonLocked`
  - `setAccountNonLocked`
  - `isAccountNonExpired`
  - `getAccountNonExpired`
  - `setAccountNonExpired`
  - `isCredentialsNonExpired`
  - `isCredentialsExpired`
  - `getCredentialsNonExpired`
  - `setCredentialsNonExpired`
- **Breaking**: The `UserService` method `sendNotificationEmail` has been removed. Applications should send their own notifications for use cases that aren't fully supported by this library.
- **Breaking**: The `UserService` method `isLdapUser` has been removed. The methods `User.isLdapUser` or `User.getLdapUser` can be used to reliably determine whether the user authenticates with LDAP.

## [1.3.0] - 2024-09-11

### Deprecated

The following methods have been deprecated and will be removed in version 2.0.0.

- The `User` convenience constructor is deprecated. Applications should construct a User and set its properties explicitly.
- The `UserService` method `sendNotificationEmail` is deprecated. Applications should send their own notifications for use cases that aren't fully supported by this library.
- The `UserService` method `isLdapUser` is deprecated. As of version 2.0.0, whether a user authenticates using LDAP can be determined reliably using methods of the `User` entity directly.

## [1.2.0] - 2024-07-25

### Added

- Added a configuration property that controls how long password reset tokens are valid, `octri.authentication.password-token-valid-for`. The property defaults to 30 minutes to preserve the behavior of existing applications. See [`CONFIGURATION_PROPERTIES.md`](docs/CONFIGURATION_PROPERTIES.md) for valid values. (AUTHLIB-119)

### Deprecated

The following methods have been deprecated and will be removed in version 2.0.0.

- The `PasswordResetToken` convenience constructors are deprecated. Applications should construct a token and set its properties explicitly or use one of the methods in [`PasswordResetTokenService`](authentication_lib/src/main/java/org/octri/authentication/server/security/service/PasswordResetTokenService.java) to construct tokens instead.
- The two-argument version of `PasswordResetTokenService.generatePasswordResetToken` that passes the token duration as an integer number of minutes is deprecated. Applications should use one of the other convenience methods of [`PasswordResetTokenService`](authentication_lib/src/main/java/org/octri/authentication/server/security/service/PasswordResetTokenService.java) to construct tokens instead.

## [1.1.0] - 2024-07-11

### Added

- Add a custom `RequestRejectedHandler` implementation that returns an error response without throwing an exception. To use this implementation in your application, add a `@Bean` method that returns an instance of `LoggingRequestRejectedHandler`. (CIS-2703)

- Allow using email addresses as usernames. To avoid breaking changes, this is disabled by default. See [UPGRADING.md](./UPGRADING.md) for details on how to enable this feature. (AUTHLIB-134)

## [1.0.1] - 2024-04-18

### Fixed

- Correct session cookie properties (`server.session.cookie.*` -> `server.servlet.session.cookie.*`). To prevent making a breaking change, the default property values are unchanged. (AUTHLIB-129) For most applications, you should consider adopting the following secure values:

  ```properties
  server.servlet.session.cookie.http-only=true
  server.servlet.session.cookie.same-site=strict
  server.servlet.session.cookie.secure=true
  ```

## [1.0.0] - 2024-01-11

### Changed

- **Breaking**: Upgrade to Spring Boot 3.2 and Java 17. Consuming apps will also need to upgrade their Spring Boot and Java versions. (AUTHLIB-124)
- **Breaking**: Remove `@EnableJpaAuditing` annotation from `DefaultSecurityConfigurer`. This eliminates the need to set `spring.main.allow-bean-definition-overriding=true` in every consuming app, but it requires consuming apps to set `@EnableJpaAuditing`. (AUTHLIB-122)

### Fixed

- Implement `Serializable` in `AbstractEntity` to fix warnings when applications reference the `User` entity (AUTHLIB-120)

### Removed

- Remove unused, long-deprecated `isValidResetToken` method from the `PasswordResetTokenService`. This was replaced by the `isExpired` method of the `PasswordResetToken` entity.
- Remove unused three-argument version of the `sendPasswordResetTokenEmail` method from the `UserService`. This was only ever used by SHIFT, and was replaced by the four-argument version.

## [0.11.0] - 2023-10-25

### Added

- **Breaking**: Integrate session event logging from SHIFT. Consuming apps must add a migration for a new table. (AUTHLIB-128)

## [0.10.0] - 2023-08-07

### Changed

- **Breaking**: Upgrade to Spring Security 5.8. Consuming apps must override the Spring Security version in `pom.xml`. (AUTHLIB-123)

## [0.9.3] - 2023-06-09

### Changed

- Upgrade to Spring Boot 2.7.12 (AUTHLIB-121)

## [0.9.2] - 2023-01-23

### Fixed

- Fix authentication failure when only LDAP is enabled (AUTHLIB-118)

## [0.9.1] - 2022-08-08

### Added

- Refine SAML support (AUTHLIB-116)

### Fixed

- Ensure SAML logout configuration is generated (AUTHLIB-117)

## [0.9.0] - 2022-07-28

### Added

- Integrate SAML support developed for Opt Out Portal (AUTHLIB-96)

### Changed

- **Breaking**: Refactor to remove use of `WebSecurityConfigurerAdapter`. Consuming apps must refactor their security configuration. (AUTHLIB-103)

### Fixed

- Fix crash when `spring.main.allow-bean-definition-overriding=false` (AUTHLIB-104)

## [0.8.1] - 2022-07-18

### Fixed

- Fix missing "Forgot password" link (AUTHLIB-118)

## [0.8.0] - 2022-07-14

### Added

- **Breaking**: Require configuring the email domain associated with LDAP accounts. Consuming apps must add a configuration property to prevent a crash at startup. (AUTHLIB-110)
- Add support for content security policy (AUTHLIB-113)

### Changed

- Reduce log level of expected exceptions (AUTHLIB-91)
- Don't log when unknown email is submitted in "forgot password" (AUTHLIB-77)

### Fixed

- Fix crash when only table-based auth is enabled (AUTHLIB-112)

## [0.7.3] - 2022-06-30

### Added

- Add built-in Kubernetes probes to default public routes (AUTHLIB-88)

### Fixed

- Replace inline scripts that caues content security policy violations (CVSS-47)

## [0.7.2] - 2022-06-23

### Fixed

- Ensure that generated URLs contain the context path (AUTHLIB-108)

## [0.7.1] - 2022-06-21

### Added

- Log an error if table-based auth is enabled, but `octri.authentication.base-url` is not set (AUTHLIB-105)

### Fixed

- Fix circular reference error involving `PasswordResetTokenService` (AUTHLIB-106)
- Fix circular reference error involving `FilterBasedLdapUserSearch` (AUTHLIB-107)

## [0.7.0] - 2022-06-16

### Changed

- Upgrade to Spring Boot 2.6 (AUTHLIB-101)
- Use new `snake_case` ID convention in forms

### Fixed

- Fix circular bean reference involving `PasswordEncoder` (AUTHLIB-92)

## [0.6.0] 2022-04-09

### Changed

- **Breaking**: Support UI with Bootstrap 4 and Bootstrap 5. Consuming apps must add a UI dependency to `pom.xml`. (AUTHLIB-99)

## [0.5.5] - 2020-03-09

## Fixed

- Fix a bug in 0.5.4 that prevents application startup (AUTHLIB-87)

## [0.5.4] - 2020-03-09

_DO NOT USE: This release contains a bug that prevents application startup in some cases. Use release 0.5.5 instead._

### Fixed

- Prevent disabled and locked users from resetting their password (AUTHLIB-80)
- Prevent entry of duplicate email addresses (AUTHLIB-83)
- Prevent password reset using an expired reset token (AUTHLIB-86)

## [0.5.3] - 2020-02-25

### Fixed

- Prevent runtime exceptions when passwords fail validation (AUTHLIB-82)

## [0.5.2] - 2020-02-10

### Fixed

- Prevent creation of users with duplicate email addresses (AUTHLIB-78)

## [0.5.1] - 2019-10-18

### Added

- Include the application's `displayName` in email subjects to better indicate the source of messages (AUTHLIB-76)

## [0.5.0] - 2019-10-07

### Added

- Enable users to change their email address and reset their password (SHIFT-186)

### Removed

- **Breaking**: Remove automatic migrations. Consuming apps must opt into migrations by adding files to their migration directory. (AUTHLIB-75)

## [0.4.0] - 2019-09-27

### Added

- Add support for generating random, single-use passwords matching a pattern (SHIFT-185)
- If missing, require user to set email address on initial login (SHIFT-189)

## [0.3.0] - 2019-08-29

### Added

- Improve visibility of password validation rules and give better feedback about invalid passwords (AUTHLIB-31)

## [0.2.1] - 2019-08-06

### Fixed

- Reset consecutive login failures on password reset (AUTHLIB-67)

## [0.2.0] - 2019-07-11

### Added

- **Breaking**: Add required `octri.authentication.base-url` property. Consuming apps must add this configuration property to prevent a crash at startup.
- Allow creating users without an email address (SHIFT-102)

### Changed

- Expose Actuator health and Prometheus metrics endpoints

## [0.1.4] - 2019-01-02

- Return to user list when canceling user create / edit form (AUTHLIB-54)

## [0.1.3] - 2018-12-13

### Changed

- Upgrade to Spring Boot 2.1.0 (AUTHLIB-52)

## [0.1.2] - 2018-08-14

### Added

- Improve behavior of the LDAP user button (AUTHLIB-41)

## [0.1.1] - 2018-08-13

### Changed

- Minor changes for Cognitive Demands (AUTHLIB-36)
- Update dependencies (AUTHLIB-41)

## [0.1.0] - 2018-08-10

### Changed

- Update dependencies (AUTHLIB-41)
- **Breaking**: Use mustache for templates

## [0.0.2] - 2018-06-21

### Added

- Distinguish LDAP from table-based users (AUTHLIB-1)
- Configurable session timeout (AUTHLIB-4)
- Allow table-based users to reset their own password (AUTHLIB-5)
- Update password logic to handle LDAP users correctly (AUTHLIB-7)

### Changed

- Extract business logic from `UserController` (AUTHLIB-24)

### Fixed

- Hide navbar items based on roles (AUTHLIB-25)
- Prevent creation of table-based users when table-based auth is disabled (AUTHLIB-36)

[unreleased]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v5.0.1...HEAD
[5.0.1]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v5.0.0...v5.0.1
[5.0.0]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v4.4.0...v5.0.0
[4.4.0]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v4.3.0...v4.4.0
[4.3.0]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v4.2.2...v4.3.0
[4.2.2]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v4.2.1...v4.2.2
[4.2.1]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v4.2.0...v4.2.1
[4.2.0]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v4.1.1...v4.2.0
[4.1.1]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v4.1.0...v4.1.1
[4.1.0]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v4.0.0...v4.1.0
[4.0.0]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v3.2.0...v4.0.0
[3.2.0]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v3.1.0...v3.2.0
[3.1.0]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v3.0.0...v3.1.0
[3.0.0]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v2.3.0...v3.0.0
[2.3.0]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v2.2.1...v2.3.0
[2.2.1]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v2.2.0...v2.2.1
[2.2.0]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v2.1.2...v2.2.0
[2.1.2]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v2.1.1...v2.1.2
[2.1.1]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v2.1.0...v2.1.1
[2.1.0]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v2.0.0...v2.1.0
[2.0.0]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v1.3.0...v2.0.0
[1.3.0]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v1.2.0...v1.3.0
[1.2.0]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v1.1.0...v1.2.0
[1.1.0]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v1.0.0...v1.1.0
[1.0.1]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v1.0.0...v1.0.1
[1.0.0]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v0.11.0...v1.0.0
[0.11.0]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v0.10.0...v0.11.0
[0.10.0]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v0.9.3...v0.10.0
[0.9.3]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v0.9.2...v0.9.3
[0.9.2]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v0.9.1...v0.9.2
[0.9.1]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v0.9.0...v0.9.1
[0.9.0]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v0.8.1...v0.9.0
[0.8.1]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v0.8.0...v0.8.1
[0.8.0]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v0.7.3...v0.8.0
[0.7.3]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v0.7.2...v0.7.3
[0.7.2]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v0.7.1...v0.7.2
[0.7.1]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v0.7.0...v0.7.0
[0.7.0]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v0.6.0...v0.7.0
[0.6.0]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v0.5.5...v0.6.0
[0.5.5]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v0.5.4...v0.5.5
[0.5.4]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v0.5.3...v0.5.4
[0.5.3]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v0.5.2...v0.5.3
[0.5.2]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v0.5.1...v0.5.2
[0.5.1]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v0.5.0...v0.5.1
[0.5.0]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v0.4.0...v0.5.0
[0.4.0]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v0.3.0...v0.4.0
[0.3.0]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v0.2.1...v0.3.0
[0.2.1]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v0.2.0...v0.2.1
[0.2.0]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v0.1.4...v0.2.0
[0.1.4]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v0.1.3...v0.1.4
[0.1.3]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v0.1.2...v0.1.3
[0.1.2]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v0.1.1...v0.1.2
[0.1.1]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v0.1.0...v0.1.1
[0.1.0]: https://github.com/OHSU-OCTRI/authentication-lib/compare/v0.0.2...v0.1.0
[0.0.2]: https://github.com/OHSU-OCTRI/authentication-lib/releases/tag/v0.0.2
