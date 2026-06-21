package com.example.passwordgrant.user;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * Loads users from the {@code user_account} MySQL table. The {@code pwd} column carries an
 * encoder id prefix ({noop}, {bcrypt}, ...), resolved by the {@code DelegatingPasswordEncoder}.
 *
 * <p>This is the "simple" variant: it does NOT load any roles/authorities — every user is
 * authenticated with an empty authority list.
 */
@Service
public class UserAccountDetailsService implements UserDetailsService {

	private final UserAccountRepository userAccountRepository;

	public UserAccountDetailsService(UserAccountRepository userAccountRepository) {
		this.userAccountRepository = userAccountRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		UserAccount account = userAccountRepository.findByEmail(username)
				.orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

		boolean removed = Boolean.TRUE.equals(account.getRemoved());

		return User.withUsername(account.getEmail())
				.password(account.getPwd())
				.authorities(Collections.emptyList())
				.disabled(removed)
				.build();
	}
}
