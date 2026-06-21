package com.example.orchestrator.web;

import com.example.orchestrator.client.AtomicServiceClient;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientException;

/**
 * Endpoints exposed by the orchestrator (simple). All require a valid JWT (enforced by the
 * Resource Server configuration). No role/authority checks.
 */
@RestController
public class HelloController {

	private final AtomicServiceClient atomicServiceClient;

	public HelloController(AtomicServiceClient atomicServiceClient) {
		this.atomicServiceClient = atomicServiceClient;
	}

	/**
	 * Returns the greeting directly. Requires a valid access token from the AS.
	 */
	@GetMapping("/say-hello")
	public String sayHello() {
		return "Ola, mundo!";
	}

	/**
	 * Orchestration endpoint: relays the caller's token to the downstream atomic component
	 * and returns its response. Until the atomic component is up, this returns 502.
	 */
	@GetMapping("/orchestrate/say-hello")
	public ResponseEntity<String> orchestrateSayHello(@AuthenticationPrincipal Jwt jwt) {
		try {
			String downstream = this.atomicServiceClient.sayHello(jwt.getTokenValue());
			return ResponseEntity.ok("orchestrator -> atomic: " + downstream);
		}
		catch (RestClientException ex) {
			return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
					.body("Atomic component unavailable: " + ex.getMessage());
		}
	}
}
