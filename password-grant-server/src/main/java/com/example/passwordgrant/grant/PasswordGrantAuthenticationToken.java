package com.example.passwordgrant.grant;

import org.springframework.lang.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AuthorizationGrantAuthenticationToken;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Authentication token for the OAuth2 Resource Owner Password Credentials grant
 * (RFC 6749, section 4.3 — {@code grant_type=password}).
 */
public class PasswordGrantAuthenticationToken extends OAuth2AuthorizationGrantAuthenticationToken {

	public static final AuthorizationGrantType PASSWORD = new AuthorizationGrantType("password");

	private final String username;
	private final String password;
	private final Set<String> scopes;

	public PasswordGrantAuthenticationToken(Authentication clientPrincipal,
			@Nullable Set<String> scopes,
			Map<String, Object> additionalParameters) {
		super(PASSWORD, clientPrincipal, additionalParameters);
		this.username = (String) additionalParameters.get(OAuth2ParameterNames.USERNAME);
		this.password = (String) additionalParameters.get(OAuth2ParameterNames.PASSWORD);
		this.scopes = Collections.unmodifiableSet(scopes != null ? new HashSet<>(scopes) : Collections.emptySet());
	}

	public String getUsername() {
		return this.username;
	}

	public String getPassword() {
		return this.password;
	}

	public Set<String> getScopes() {
		return this.scopes;
	}
}
