package com.example.atomic.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * The atomic capability: a single protected greeting endpoint. Reached only with a valid JWT.
 */
@RestController
public class HelloController {

	@GetMapping("/say-hello")
	public String sayHello() {
		return "Ola, mundo!";
	}
}
