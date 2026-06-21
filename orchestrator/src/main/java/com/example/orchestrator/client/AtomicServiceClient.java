package com.example.orchestrator.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * REST client used by the orchestrator to call the downstream atomic component (simple).
 *
 * <p>Implements <strong>token relay</strong>: the caller's bearer token (the JWT the orchestrator
 * itself validated as a Resource Server) is forwarded on the outgoing request, so the atomic
 * component can validate the same token against the same Authorization Server.
 */
@Component
public class AtomicServiceClient {

	private final RestClient restClient;

	public AtomicServiceClient(RestClient.Builder builder,
			@Value("${atomic.base-url}") String baseUrl) {
		this.restClient = builder.baseUrl(baseUrl).build();
	}

	/**
	 * Calls {@code GET /say-hello} on the atomic component, relaying {@code bearerToken}.
	 *
	 * @param bearerToken the raw JWT value (without the "Bearer " prefix)
	 * @return the response body produced by the atomic component
	 */
	public String sayHello(String bearerToken) {
		return this.restClient.get()
				.uri("/say-hello")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + bearerToken)
				.retrieve()
				.body(String.class);
	}
}
