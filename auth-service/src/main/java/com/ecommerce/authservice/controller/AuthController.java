package com.ecommerce.authservice.controller;

import com.ecommerce.authservice.dto.LoginRequestDTO;
import com.ecommerce.authservice.dto.LoginResponseDTO;
import com.ecommerce.authservice.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RequiredArgsConstructor
@RestController
@RequestMapping("/auth")
public class AuthController {

	private final AuthService authService;

	@PostMapping("/login")
	public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginRequestDTO loginRequestDTO) {
		Optional<String> tokenOptional = authService.authenticate(loginRequestDTO);

		if (tokenOptional.isEmpty()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		String token = tokenOptional.get();
		return ResponseEntity.ok(new LoginResponseDTO(token));
	}

	@GetMapping("/validate")
	public ResponseEntity<Void> validateToken(@RequestHeader("Authorization") String authHeader) {
		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		return authService.validateToken(authHeader.substring(7)) ?
				ResponseEntity.ok().build() :
				ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
	}
}